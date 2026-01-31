from fastapi import FastAPI
from pydantic import BaseModel
from typing import List

from logic_engine.main_logic import analyze_product

app = FastAPI(title="AI Food Nutrition API")


# -------- DATA MODELS --------

class Nutrition(BaseModel):
    sugar_g: float
    fat_g: float
    salt_mg: float
    calories_kcal: float


class Product(BaseModel):
    nutrition_per_100g: Nutrition
    packet_weight_g: float
    ingredients: List[str]


class UserProfile(BaseModel):
    age: int
    conditions: List[str]
    goals: List[str]


class AnalyzeRequest(BaseModel):
    product: Product
    user_profile: UserProfile


# -------- API ENDPOINT --------

@app.post("/analyze")
def analyze(req: AnalyzeRequest):

    # Map API nutrition → logic nutrition
    nutrition_per_100g = {
        "sugar": req.product.nutrition_per_100g.sugar_g,
        "fat": req.product.nutrition_per_100g.fat_g,
        "salt": req.product.nutrition_per_100g.salt_mg,
        "calories": req.product.nutrition_per_100g.calories_kcal
    }

    product_data = {
        "nutrition_per_100g": nutrition_per_100g,
        "packet_weight_g": req.product.packet_weight_g,
        "ingredients": req.product.ingredients
    }

    user_profile = req.user_profile.dict()

    result = analyze_product(product_data, user_profile)

    return {
        "analysis": result
    }
