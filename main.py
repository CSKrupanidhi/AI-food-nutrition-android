from fastapi import FastAPI
from database import get_connection
from models import BarcodeRequest
from logic_engine import analyze_product

app = FastAPI(title="AI Food Nutrition API")


@app.get("/")
def home():
    return {"status": "API running"}


@app.post("/analyze-barcode")
def analyze_barcode(request: BarcodeRequest):

    conn = get_connection()
    cur = conn.cursor()

    try:
        # 🔎 Fetch product by barcode
        cur.execute(
            """
            SELECT
                product_name,
                brand,
                calories,
                sugar_g,
                protein_g,
                fat_g,
                ingredients
            FROM public.products
            WHERE barcode = %s
            """,
            (request.barcode,)
        )

        row = cur.fetchone()

        if not row:
            return {"error": "Product not found in database"}

        product = {
            "name": row[0],
            "brand": row[1],
            "calories": row[2],
            "sugar": row[3],
            "protein": row[4],
            "fat": row[5],
            "ingredients": row[6],
        }

        # 🧠 AI Analysis
        analysis = analyze_product(
            product,
            request.user_profile.dict()
        )

        return {
            "product": product,
            "analysis": analysis
        }

    except Exception as e:
        conn.rollback()   # ⭐ prevents transaction errors
        return {"error": str(e)}

    finally:
        cur.close()
        conn.close()