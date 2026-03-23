from fastapi import FastAPI, UploadFile, File, Form
from database import get_connection
from models import BarcodeRequest
from logic_engine import analyze_product
from nutrition import (
    nutrition_for_package,
    recommend_serving,
    nutrition_for_serving
)

import os
import json
import re
from dotenv import load_dotenv
from openai import OpenAI

# Azure Vision
from azure.ai.vision.imageanalysis import ImageAnalysisClient
from azure.ai.vision.imageanalysis.models import VisualFeatures
from azure.core.credentials import AzureKeyCredential


load_dotenv()
app = FastAPI(title="AI Food Nutrition API")

# ---------------------------------------------------------
# AZURE OPENAI CLIENT
# ---------------------------------------------------------

client = OpenAI(
    base_url=os.getenv("AZURE_OPENAI_ENDPOINT"),
    api_key=os.getenv("AZURE_OPENAI_KEY")
)

# ---------------------------------------------------------
# AZURE VISION CLIENT (OCR)
# ---------------------------------------------------------
vision_client = ImageAnalysisClient(
    endpoint=os.getenv("AZURE_VISION_ENDPOINT"),
    credential=AzureKeyCredential(os.getenv("AZURE_VISION_KEY"))
)

# ---------------------------------------------------------
# UTIL: CLEAN OCR TEXT
# ---------------------------------------------------------
def clean_ingredients_text(text: str) -> str:
    lines = text.split("\n")
    filtered = []

    for line in lines:
        line = line.strip()

        # remove noise (numbers, addresses, etc.)
        if len(line) > 3 and not re.search(r'\d{4,}', line):
            filtered.append(line)

    return "\n".join(filtered)


# ---------------------------------------------------------
# OCR FUNCTION
# ---------------------------------------------------------
def extract_text_from_image(image_bytes: bytes) -> str:
    try:
        result = vision_client.analyze(
            image_data=image_bytes,
            visual_features=[VisualFeatures.READ]
        )

        extracted_text = ""

        if result.read:
            for block in result.read.blocks:
                for line in block.lines:
                    extracted_text += line.text + "\n"

        return extracted_text.strip()

    except Exception as e:
        return ""


# ---------------------------------------------------------
# HOME
# ---------------------------------------------------------
@app.get("/")
def home():
    return {"status": "API running"}


# ---------------------------------------------------------
# BARCODE ANALYSIS
# ---------------------------------------------------------
@app.post("/analyze-barcode")
def analyze_barcode(request: BarcodeRequest):

    conn = get_connection()
    cur = conn.cursor()

    try:
        cur.execute(
            """
            SELECT
                product_name,
                brand,
                package_quantity,
                serving_size,
                calories,
                sugar_g,
                protein_g,
                fat_g,
                sodium_mg,
                ingredients
            FROM public.products
            WHERE barcode = %s
            """,
            (request.barcode,)
        )

        row = cur.fetchone()

        if not row:
            return {"error": "Product not found"}

        product = {
            "name": row[0],
            "brand": row[1],
            "package_quantity": float(row[2]),
            "serving_size": float(row[3]) if row[3] else None,
            "calories": float(row[4]),
            "sugar_g": float(row[5]),
            "protein_g": float(row[6]),
            "fat_g": float(row[7]),
            "sodium_mg": float(row[8]),
            "ingredients": row[9],
        }

        package_nutrition = nutrition_for_package(product)
        recommended_serving = recommend_serving(product)
        serving_nutrition = nutrition_for_serving(product, recommended_serving)

        label_servings_per_pack = None
        if product["serving_size"]:
            label_servings_per_pack = round(
                product["package_quantity"] / product["serving_size"], 2
            )

        ai_servings_per_pack = round(
            product["package_quantity"] / recommended_serving, 2
        )

        analysis = analyze_product(serving_nutrition)

        return {
            "product": {
                "name": product["name"],
                "brand": product["brand"]
            },
            "package_quantity_g": product["package_quantity"],
            "label_serving_g": product["serving_size"],
            "label_servings_per_pack": label_servings_per_pack,
            "recommended_serving_g": recommended_serving,
            "recommended_servings_per_pack": ai_servings_per_pack,
            "package_nutrition": package_nutrition,
            "nutrition_per_recommended_serving": serving_nutrition,
            "analysis": analysis
        }

    except Exception as e:
        conn.rollback()
        return {"error": str(e)}

    finally:
        cur.close()
        conn.close()


# ---------------------------------------------------------
# INGREDIENT SCAN (OCR + AI)
# ---------------------------------------------------------
@app.post("/scan-ingredients")
async def scan_ingredients(
    image: UploadFile = File(...),
    age: int = Form(...),
    conditions: str = Form(""),
    goal: str = Form("")
):
    try:
        contents = await image.read()

        # ---------------- OCR ----------------
        raw_text = extract_text_from_image(contents)

        if not raw_text:
            return {"error": "No text detected from image"}

        clean_text = clean_ingredients_text(raw_text)

        # ---------------- PROMPT ----------------
        system_prompt = f"""
You are a nutrition expert AI.

You will be given food ingredient text.

Tasks:
1. Extract ingredients
2. Identify harmful ingredients
3. Explain why harmful
4. Give personalized suggestions
5. Only include actual ingredients (not nutrition values like fat, sugar %, calories)

You MUST always return output.
You MUST NOT return empty response.

If you cannot find ingredients, return:

{{
 "ingredients": [],
 "harmful_ingredients": [],
 "suggestions": ["Unable to analyze clearly. Try better image"]
}}

User Profile:
- Age: {age}
- Conditions: {conditions}
- Goal: {goal}

Return STRICT JSON only.

Limit:
- ingredients: max 20
- harmful_ingredients: max 5
- suggestions: max 5

Be concise. Avoid long explanations.

{{
 "ingredients": [],
 "harmful_ingredients": [
   {{
     "name": "",
     "reason": ""
   }}
 ],
 "suggestions": []
}}
"""

        messages = [
            {"role": "system", "content": system_prompt},
            {
                "role": "user",
                "content": f""" 
                {clean_text}"""
            }
        ]

        # ---------------- AI CALL ----------------
        response = client.chat.completions.create(
            model=os.getenv("AZURE_OPENAI_DEPLOYMENT"),
            messages=messages,
            max_completion_tokens=1500,
            response_format={"type": "json_object"} 
        )

        ai_output = response.choices[0].message.content or ""
        import logging

        logging.basicConfig(level=logging.INFO)

        logging.info("EXTRACTED TEXT:\n%s", clean_text)
        logging.info("AI RAW RESPONSE:\n%s", ai_output)
                # ---------------- SAFE JSON PARSE ----------------
        try:
            parsed_output = json.loads(ai_output)
        except:
            parsed_output = {
                "raw_output": ai_output,
                "error": "Invalid JSON from AI"
            }
        
        # ---------------- RESPONSE ----------------
        """return {
            "product": {
                "name": "Scanned Product"
            },
            "extracted_text": extracted_text,
            "analysis": parsed_output   # ✅ CLEAN JSON
        }
        return {
            "debug_raw_ai": ai_output,   # 🔥 ADD THIS
            "product": {"name": "Scanned Product"},
            "extracted_text": clean_text,
        }"""
        return {
            "product": {"name": "Scanned Product"},
            "extracted_text": clean_text,
            "debug_raw_ai": ai_output,
            "analysis": parsed_output
        }

    except Exception as e:
        return {"error": str(e)}
    



# ---------------------------------------------------------
# MEDICINE SCAN (OCR + AI ONLY PERSONALIZATION)
# ---------------------------------------------------------
@app.post("/scan-medicine")
async def scan_medicine(
    image: UploadFile = File(...),
    age: int = Form(...),
    conditions: str = Form(""),
    allergies: str = Form("")
):
    try:
        contents = await image.read()

        # ---------------- OCR ----------------
        raw_text = extract_text_from_image(contents)

        if not raw_text:
            return {"error": "No text detected from image"}

        # ---------------- CLEAN TEXT ----------------
        def clean_medicine_text(text: str) -> str:
            text = text.lower()
            text = re.sub(r'[^a-z0-9\s\-]', ' ', text)
            text = re.sub(r'\s+', ' ', text)
            return text.strip()

        clean_text = clean_medicine_text(raw_text)

        # ---------------- PROMPT (PERSONALIZED AI) ----------------
        system_prompt = f"""
You are a medical safety assistant AI.

Analyze the medicine from OCR text and provide SAFE, PERSONALIZED insights.

User Profile:
- Age: {age}
- Conditions: {conditions}
- Allergies: {allergies}

STRICT RULES:
- If medicine name is unclear → return "unknown"
- Do NOT guess
- Do NOT provide dosage
- Do NOT prescribe
- Only general safe information
- PERSONALIZE warnings based on user profile
- Add strong disclaimer in doctors_note

Return STRICT JSON only:

{{
  "medicine_name": "",
  "confidence": 0,
  "uses": [],
  "side_effects": [],
  "warnings": [],
  "personalized_warnings": [],
  "contraindications": [],
  "risk_level": "low | medium | high",
  "requires_doctor": false,
  "doctors_note": ""
}}

Limits:
- uses: max 5
- side_effects: max 5
- warnings: max 5
- personalized_warnings: max 5
"""

        messages = [
            {"role": "system", "content": system_prompt},
            {"role": "user", "content": clean_text}
        ]

        # ---------------- AI CALL ----------------
        response = client.chat.completions.create(
            model=os.getenv("AZURE_OPENAI_DEPLOYMENT"),
            messages=messages,
            max_completion_tokens=2000,
            response_format={"type": "json_object"}
        )

        ai_output = response.choices[0].message.content or ""

        import logging
        logging.basicConfig(level=logging.INFO)

        logging.info("MEDICINE OCR TEXT:\n%s", clean_text)
        logging.info("AI RAW RESPONSE:\n%s", ai_output)

        # ---------------- SAFE JSON PARSE ----------------
        try:
            parsed_output = json.loads(ai_output)
        except:
            parsed_output = {
                "error": "Invalid JSON from AI",
                "raw_output": ai_output
            }

        # ---------------- VALIDATION (LIGHT) ----------------
        def validate_medicine_data(data: dict):
            defaults = {
                "medicine_name": "unknown",
                "confidence": 0,
                "uses": [],
                "side_effects": [],
                "warnings": [],
                "personalized_warnings": [],
                "contraindications": [],
                "risk_level": "medium",
                "requires_doctor": False,
                "doctors_note": "Consult a doctor before use"
            }

            for key, value in defaults.items():
                if key not in data:
                    data[key] = value

            return data

        if "error" not in parsed_output:
            parsed_output = validate_medicine_data(parsed_output)

        # ---------------- FINAL RESPONSE ----------------
        return {
            "product": {"name": "Scanned Medicine"},
            "extracted_text": clean_text,
            "debug_raw_ai": ai_output,
            "analysis": parsed_output
        }

    except Exception as e:
        return {"error": str(e)}