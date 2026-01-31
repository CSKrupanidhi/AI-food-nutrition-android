from logic_engine.nutrition_normalizer import normalize_nutrition
from logic_engine.nutrition_engine import analyze_nutrition
from logic_engine.ingredient_engine import analyze_ingredients
from logic_engine.goal_engine import evaluate_goals
from logic_engine.age_guidance import age_guidance

def analyze_product(product, user_profile):
    nutrition = normalize_nutrition(
        product["nutrition_per_100g"],
        product["packet_weight_g"]
    )

    nutrition_alerts = analyze_nutrition(nutrition, user_profile)
    ingredient_alerts = analyze_ingredients(product["ingredients"])
    goal_messages = evaluate_goals(nutrition_alerts, user_profile["goals"])
    age_note = age_guidance(user_profile["age"])

    return {
        "nutrition_alerts": nutrition_alerts,
        "ingredient_alerts": ingredient_alerts,
        "goal_messages": goal_messages,
        "age_note": age_note,
        "disclaimer": "This information is for awareness only and not medical advice."
    }
