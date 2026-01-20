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
    goal_messages = evaluate_goals(nutrition_alerts, user_profile.get("goals", []))
    age_note = age_guidance(user_profile.get("age", 30))

    return {
        "nutrition_alerts": nutrition_alerts,
        "ingredient_alerts": ingredient_alerts,
        "goal_messages": goal_messages,
        "age_note": age_note,
        "disclaimer": "This information is for awareness only and not medical advice."
    }


# ---- LOCAL TEST ----
if __name__ == "__main__":
    sample_product = {
        "nutrition_per_100g": {
            "sugar": 50,
            "fat": 30,
            "salt": 500,
            "calories": 520
        },
        "packet_weight_g": 25,
        "ingredients": [
            "sugar",
            "citric acid",
            "artificial flavour"
        ]
    }

    user_profile = {
        "age": 45,
        "conditions": ["diabetes", "gastric"],
        "goals": ["weight_loss", "gut_health"]
    }

    result = analyze_product(sample_product, user_profile)
    print(result)
