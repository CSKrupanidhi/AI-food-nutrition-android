from ingredient_extraction import extract_ingredients
from nutrition_rules import check_nutrition_risk
from personalization_logic import personalize_alerts
from health_score import calculate_health_score

def analyze_product(product_data):
    ingredients = extract_ingredients(product_data.get("ingredients", ""))
    nutrition = product_data.get("nutrition", {})
    user_profile = product_data.get("user_profile", {})

    alerts = check_nutrition_risk(nutrition)
    personalized = personalize_alerts(alerts, user_profile)
    score = calculate_health_score(nutrition)

    return {
        "ingredients": ingredients,
        "alerts": alerts,
        "personalized_alerts": personalized,
        "health_score": score
    }



if __name__ == "__main__":
    sample_data = {
        "ingredients": "Sugar, Palm Oil, Wheat Flour, Salt",
        "nutrition": {
            "sugar_g": 28,
            "fat_g": 22,
            "salt_mg": 420
        },
        "user_profile": {
            "goal": "weight_management",
            "conditions": ["diabetes"]
        }
    }

    result = analyze_product(sample_data)
    print(result)
