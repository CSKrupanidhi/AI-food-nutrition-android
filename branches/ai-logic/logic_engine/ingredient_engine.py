from logic_engine.ingredient_categories import INGREDIENT_CATEGORIES
from logic_engine.ingredient_risks import CATEGORY_ALERTS

def analyze_ingredients(ingredients, user_profile):
    alerts = []

    conditions = user_profile.get("conditions", [])
    goals = user_profile.get("goals", [])

    text = " ".join(ingredients).lower()

    if "palm oil" in text:
        if "heart" in conditions:
            alerts.append({
                "type": "RISK",
                "message": "Contains palm oil – not suitable for heart conditions"
            })
        else:
            alerts.append({
                "type": "RISK",
                "message": "Contains refined oils – limit frequent intake"
            })

    if "sugar" in text and "diabetes" in conditions:
        alerts.append({
            "type": "RISK",
            "message": "Contains added sugar – not suitable for diabetes"
        })

    if "milk" in text:
        alerts.append({
            "type": "ALLERGEN",
            "message": "Contains milk ingredients"
        })

    return alerts
