def nutrition_for_package(product):
    factor = product["package_quantity"] / 100

    return {
        "calories": round(product["calories"] * factor, 2),
        "sugar_g": round(product["sugar_g"] * factor, 2),
        "protein_g": round(product["protein_g"] * factor, 2),
        "fat_g": round(product["fat_g"] * factor, 2),
        "sodium_mg": round(product["sodium_mg"] * factor, 2),
    }


def recommend_serving(product):
    """
    Simple smart serving logic
    (You can upgrade later)
    """

    calories_per_100g = product["calories"]

    if calories_per_100g > 450:
        return 30
    elif calories_per_100g > 300:
        return 40
    elif calories_per_100g > 150:
        return 60
    else:
        return 100


def nutrition_for_serving(product, serving_g):
    factor = serving_g / 100

    return {
        "calories": round(product["calories"] * factor, 2),
        "sugar_g": round(product["sugar_g"] * factor, 2),
        "protein_g": round(product["protein_g"] * factor, 2),
        "fat_g": round(product["fat_g"] * factor, 2),
        "sodium_mg": round(product["sodium_mg"] * factor, 2),
        "serving_g": serving_g,
        "ingredients": product["ingredients"]
    }