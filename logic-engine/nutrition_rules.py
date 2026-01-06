def check_nutrition_risk(nutrition):
    alerts = []

    sugar = nutrition.get("sugar_g", 0)
    fat = nutrition.get("fat_g", 0)
    salt = nutrition.get("salt_mg", 0)

    if sugar > 25:
        alerts.append("High sugar content")

    if fat > 20:
        alerts.append("High fat content")

    if salt > 400:
        alerts.append("High sodium content")

    return alerts
