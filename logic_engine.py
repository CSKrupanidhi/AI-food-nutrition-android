def analyze_product(product, user_profile):
    score = 100
    warnings = []

    sugar = product.get("sugar", 0)
    calories = product.get("calories", 0)

    # Diabetes check
    if "diabetes" in user_profile["conditions"]:
        if sugar > 10:
            score -= 40
            warnings.append("High sugar — not recommended for diabetes")

    # Weight loss goal
    if "weight_loss" in user_profile["goals"]:
        if calories > 200:
            score -= 30
            warnings.append("High calories — not ideal for weight loss")

    rating = (
        "Excellent" if score >= 80 else
        "Good" if score >= 60 else
        "Moderate" if score >= 40 else
        "Poor"
    )

    return {
        "score": score,
        "rating": rating,
        "warnings": warnings
    }