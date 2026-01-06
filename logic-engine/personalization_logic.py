def personalize_alerts(alerts, user_profile):
    personalized_alerts = []

    conditions = user_profile.get("conditions", [])
    goal = user_profile.get("goal", "")

    for alert in alerts:
        if "sugar" in alert.lower() and "diabetes" in conditions:
            personalized_alerts.append("Not recommended for diabetes")

        if "fat" in alert.lower() and goal == "weight_management":
            personalized_alerts.append("May affect weight management goal")

    return list(set(personalized_alerts))
