def extract_ingredients(ingredient_text):
    if not ingredient_text:
        return []

    ingredients = ingredient_text.lower().split(",")
    ingredients = [i.strip() for i in ingredients if i.strip() != ""]
    return ingredients
