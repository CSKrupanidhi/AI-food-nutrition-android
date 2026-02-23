from fastapi import FastAPI
from database import get_connection
from models import BarcodeRequest
from logic_engine import analyze_product
from nutrition import (
    nutrition_for_package,
    recommend_serving,
    nutrition_for_serving
)

app = FastAPI(title="AI Food Nutrition API")


@app.get("/")
def home():
    return {"status": "API running"}


@app.post("/analyze-barcode")
def analyze_barcode(request: BarcodeRequest):

    conn = get_connection()
    cur = conn.cursor()

    try:
        # 🔎 Fetch product from DB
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

        # 🧮 Nutrition for entire package
        package_nutrition = nutrition_for_package(product)

        # 🍽️ AI recommended serving
        recommended_serving = recommend_serving(product)

        # 📊 Nutrition per AI serving
        serving_nutrition = nutrition_for_serving(
            product,
            recommended_serving
        )

        # 🏷️ Label servings per pack
        label_servings_per_pack = None
        if product["serving_size"]:
            label_servings_per_pack = round(
                product["package_quantity"] / product["serving_size"],
                2
            )

        # 🤖 AI servings per pack
        ai_servings_per_pack = round(
            product["package_quantity"] / recommended_serving,
            2
        )

        # 🧠 Logic engine scoring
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