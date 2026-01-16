from ingredient_risks import INGREDIENT_RISKS

def analyze_ingredients(ingredients):
    alerts = []

    for ing in ingredients:
        ing = ing.lower()
        if ing in INGREDIENT_RISKS:
            alerts.append(INGREDIENT_RISKS[ing])

    return alerts
