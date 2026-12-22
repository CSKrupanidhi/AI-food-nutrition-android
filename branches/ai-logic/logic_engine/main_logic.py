from logic_engine.nutrition_engine import analyze_nutrition
from logic_engine.ingredient_engine import analyze_ingredients
from logic_engine.goal_engine import analyze_goals
from logic_engine.response_builder import build_response
from logic_engine.nutrition_normalizer import normalize_nutrition


def analyze_product(product, user_profile):
    nutrition_alerts = []
    ingredient_alerts = []
    recommendations = []
    sources = []

    # Nutrition
    if product.get("nutrition_per_100g") and product.get("packet_weight_g") is not None:
        normalized = normalize_nutrition(
            product["nutrition_per_100g"],
            product["packet_weight_g"]
        )
        nutrition_alerts = analyze_nutrition(normalized, user_profile)
        sources.append("barcode")

    # Ingredients
    if product.get("ingredients"):
        ingredient_alerts = analyze_ingredients(
            product["ingredients"],
            user_profile
        )
        sources.append("ocr")

    # Goals → recommendations
    recommendations = analyze_goals(
        nutrition_alerts,
        ingredient_alerts,
        user_profile.get("goals", [])
    )

    return build_response(
        nutrition_alerts,
        ingredient_alerts,
        sources,
        recommendations
    )
