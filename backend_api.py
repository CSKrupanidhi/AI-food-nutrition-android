from fastapi import FastAPI
from pydantic import BaseModel
from typing import List

from logic_engine.main_logic import analyze_product

app = FastAPI(title="Food Health Analysis API")


# ---------- REQUEST MODELS ----------
class Nutrition(BaseModel):
    sugar_g: float | None = None
    fat_g: float | None = None
    salt_mg: float | None = None
    calories_kcal: float | None = None


class Product(BaseModel):
    nutrition_per_100g: Nutrition | None = None
    packet_weight_g: float | None = None
    ingredients: List[str] | None = []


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
    return analyze_product(
        product=req.product.dict(),
        user_profile=req.user_profile.dict()
    )


@app.get("/")
def health():
    return {"status": "Backend running"}
