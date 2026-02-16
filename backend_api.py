from fastapi import FastAPI, HTTPException
from pydantic import BaseModel
from typing import List, Dict
import psycopg2
import os
from dotenv import load_dotenv

from logic_engine.main_logic import analyze_product
load_dotenv()
app = FastAPI(title="AI Food Nutrition API")

# -------- DATABASE CONNECTION --------

DATABASE_URL = os.getenv("DATABASE_URL")

if not DATABASE_URL:
    raise ValueError("DATABASE_URL not set")

try:
    conn = psycopg2.connect(DATABASE_URL)
    print("Database connected successfully")
except Exception as e:
    print("Database connection failed:", e)

# -------- DATA MODELS --------

class UserProfile(BaseModel):
    age: int
    conditions: List[str]
    goals: List[str]


class BarcodeAnalyzeRequest(BaseModel):
    barcode: str
    user_profile: UserProfile


# -------- BARCODE ANALYSIS ENDPOINT --------

@app.post("/analyze-barcode")
def analyze_barcode(request: BarcodeAnalyzeRequest):

    cur = conn.cursor()

    # Fetch product from DB
    cur.execute(
        "SELECT product_name, brand, calories, ingredients, package_quantity "
        "FROM products WHERE barcode = %s",
        (request.barcode,)
    )

    row = cur.fetchone()

    if not row:
        raise HTTPException(status_code=404, detail="Product not found")

    product_data = {
        "product_name": row[0],
        "brand": row[1],
        "nutrition_per_100g": {
            "calories": row[2]
        },
        "packet_weight_g": float(row[4]) if row[4] else 100,
        "ingredients": row[3].split(",") if row[3] else []
    }

    # Send to AI engine
    result = analyze_product(
        product=product_data,
        user_profile=request.user_profile.dict()
    )

    return {
        "product": product_data,
        "analysis": result
    }