def calculate_health_score(nutrition):
    score = 100

    if nutrition.get("sugar_g", 0) > 25:
        score -= 20
    if nutrition.get("fat_g", 0) > 20:
        score -= 20
    if nutrition.get("salt_mg", 0) > 400:
        score -= 20

    return max(score, 0)
