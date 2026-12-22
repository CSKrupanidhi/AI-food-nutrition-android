def normalize_nutrition(per_100g, packet_weight_g):
    normalized = {}
    for nutrient, value in per_100g.items():
        normalized[nutrient] = round((packet_weight_g / 100) * value, 2)
    return normalized
