from fastapi import FastAPI
from pydantic import BaseModel
from typing import List, Dict

from logic_engine.main_logic import analyze_product

app = FastAPI(title="AI Food Nutrition API")


# -------- DATA MODELS --------

class Product(BaseModel):
    nutrition_per_100g: Dict[str, float]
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

@app.post("/analyze-food")
def analyze_food(request: AnalyzeRequest):
    result = analyze_product(
        product=request.product.dict(),
        user_profile=request.user_profile.dict()
    )

    return {
        "analysis": result
    }
