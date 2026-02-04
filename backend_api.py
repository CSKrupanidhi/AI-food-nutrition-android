from fastapi import FastAPI
from pydantic import BaseModel
from typing import List
from typing import Optional

from logic_engine.main_logic import analyze_product

app = FastAPI(title="Food Health Analysis API")


# ---------- REQUEST MODELS ----------
class Nutrition(BaseModel):
    sugar_g: Optional[float] = None
    fat_g: Optional[float] = None
    salt_mg: Optional[float] = None
    calories_kcal: Optional[float] = None


class Product(BaseModel):
    nutrition_per_100g: Optional[Nutrition] = None
    packet_weight_g: Optional[float] = None
    ingredients: List[str] = []



class UserProfile(BaseModel):
    age: int
    conditions: List[str] = []
    goals: List[str] = []



class AnalyzeRequest(BaseModel):
    product: Product
    user_profile: UserProfile


# ---------- API ----------
@app.post("/analyze")
def analyze(req: AnalyzeRequest):

    # ---------- MAP NUTRITION FIELDS ----------
    nutrition_per_100g = {}

    if req.product.nutrition_per_100g:
        n = req.product.nutrition_per_100g
        nutrition_per_100g = {
            "sugar": n.sugar_g,
            "fat": n.fat_g,
            "salt": n.salt_mg,
            "calories": n.calories_kcal
        }

    product_data = {
        "nutrition_per_100g": nutrition_per_100g,
        "packet_weight_g": req.product.packet_weight_g,
        "ingredients": req.product.ingredients or []
    }

    return analyze_product(
        product=product_data,
        user_profile=req.user_profile.dict()
    )


@app.get("/")
def health():
    return {"status": "Backend running"}
