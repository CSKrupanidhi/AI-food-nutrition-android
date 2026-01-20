from logic_engine.ingredient_categories import INGREDIENT_CATEGORIES
from logic_engine.ingredient_risks import CATEGORY_ALERTS

def analyze_ingredients(ingredients):
    detected = set()

    for ing in ingredients:
        ing = ing.lower()
        for category, keywords in INGREDIENT_CATEGORIES.items():
            if any(k in ing for k in keywords):
                detected.add(category)

    return [CATEGORY_ALERTS[c] for c in detected]
