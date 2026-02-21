# logic_engine.py

BASE_LIMITS = {
    "calories": 300,
    "sugar_g": 25,
    "fat_g": 20,
    "saturated_fat_g": 10,
    "trans_fat_g": 1,
    "sodium_mg": 600,
    "cholesterol_mg": 200,
    "protein_g": 5,
    "fiber_g": 5,
}

# -------------------------
# CONDITION MODIFIERS
# -------------------------

CONDITION_RULES = {
    "diabetes": {
        "sugar_g": 0.5,
        "calories": 0.8
    },
    "heart": {
        "fat_g": 0.7,
        "saturated_fat_g": 0.6,
        "trans_fat_g": 0.5,
        "cholesterol_mg": 0.6
    },
    "bp": {
        "sodium_mg": 0.5
    },
    "obesity": {
        "calories": 0.6,
        "fat_g": 0.7
    },
    "kidney": {
        "sodium_mg": 0.6,
        "protein_g": 0.8
    }
}

# -------------------------
# GOAL MODIFIERS
# -------------------------

GOAL_RULES = {
    "weight_loss": {
        "calories": 0.7,
        "sugar_g": 0.7,
        "fat_g": 0.8
    },
    "weight_gain": {
        "calories": 1.2,
        "protein_g": 1.3
    },
    "muscle_gain": {
        "protein_g": 1.5
    },
    "heart_health": {
        "saturated_fat_g": 0.6,
        "trans_fat_g": 0.5
    },
    "low_sodium": {
        "sodium_mg": 0.5
    },
    "high_fiber": {
        "fiber_g": 1.5
    }
}

# -------------------------
# INGREDIENT RISKS
# -------------------------

INGREDIENT_RISKS = {
    "palm oil": "Contains palm oil (high saturated fat)",
    "hydrogenated": "Contains trans fats",
    "added sugar": "Contains added sugars",
    "high fructose": "Contains high fructose syrup",
    "msg": "Contains MSG",
    "preservative": "Contains preservatives",
    "artificial": "Contains artificial additives"
}


# -------------------------
# MAIN ENGINE
# -------------------------

def analyze_product(product, user_profile):

    score = 100
    warnings = []

    user_limits = BASE_LIMITS.copy()

    conditions = user_profile.get("conditions", [])
    goals = user_profile.get("goals", [])
    age = user_profile.get("age", 30)

    # ------------------------------------
    # AGE ADJUSTMENT
    # ------------------------------------

    if age < 18:
        user_limits["sugar_g"] *= 0.8
        user_limits["sodium_mg"] *= 0.8
    elif age > 60:
        user_limits["fat_g"] *= 0.8
        user_limits["sodium_mg"] *= 0.7

    # ------------------------------------
    # APPLY CONDITIONS
    # ------------------------------------

    for condition in conditions:
        rule = CONDITION_RULES.get(condition.lower())
        if rule:
            for nutrient, factor in rule.items():
                user_limits[nutrient] *= factor

    # ------------------------------------
    # APPLY GOALS
    # ------------------------------------

    for goal in goals:
        rule = GOAL_RULES.get(goal.lower())
        if rule:
            for nutrient, factor in rule.items():
                user_limits[nutrient] *= factor

    # ------------------------------------
    # NUTRITION CHECK
    # ------------------------------------

    for nutrient, limit in user_limits.items():
        value = product.get(nutrient, 0) or 0

        # Penalize if above limit
        if value > limit:
            penalty = min(30, int((value / limit) * 8))
            score -= penalty
            warnings.append(f"High {nutrient.replace('_g','').replace('_mg','')}")

    # ------------------------------------
    # POSITIVE NUTRIENTS BONUS
    # ------------------------------------

    if "muscle_gain" in goals and product.get("protein_g", 0) > 10:
        score += 5

    if "high_fiber" in goals and product.get("fiber_g", 0) > 5:
        score += 5

    # ------------------------------------
    # INGREDIENT CHECK
    # ------------------------------------

    ingredients_text = product.get("ingredients", "")
    if ingredients_text:
        ingredients_text = ingredients_text.lower()

        for keyword, message in INGREDIENT_RISKS.items():
            if keyword in ingredients_text:
                score -= 5
                warnings.append(message)

    # ------------------------------------
    # NORMALIZE SCORE
    # ------------------------------------

    if score > 100:
        score = 100
    if score < 0:
        score = 0

    rating = (
        "Excellent" if score >= 85 else
        "Good" if score >= 70 else
        "Moderate" if score >= 50 else
        "Poor"
    )

    return {
        "score": score,
        "rating": rating,
        "warnings": list(set(warnings))
    }