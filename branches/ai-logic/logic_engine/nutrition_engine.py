from logic_engine.base_thresholds import BASE_THRESHOLDS
from logic_engine.condition_thresholds import CONDITION_THRESHOLDS

def analyze_nutrition(nutrition, user_profile):
    alerts = []

    for nutrient, value in nutrition.items():
        if nutrient not in BASE_THRESHOLDS:
            continue

        limits = BASE_THRESHOLDS[nutrient]

        # Apply condition-specific overrides (GENERIC)
        for condition in user_profile.get("conditions", []):
            condition_limits = CONDITION_THRESHOLDS.get(condition, {}).get(nutrient)
            if condition_limits:
                limits = condition_limits

        if value >= limits["high"]:
            alerts.append({"nutrient": nutrient, "level": "HIGH"})
        elif value >= limits["medium"]:
            alerts.append({"nutrient": nutrient, "level": "MEDIUM"})

    return alerts
