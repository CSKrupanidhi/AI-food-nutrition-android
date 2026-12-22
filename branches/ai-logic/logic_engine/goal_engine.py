from logic_engine.goal_rules import GOAL_RULES


def analyze_goals(nutrition_alerts, ingredient_alerts, goals):
    messages = []

    if "weight_loss" in goals:
        if any(a.get("nutrient") == "Calories" for a in nutrition_alerts):
            messages.append("High calorie content conflicts with weight loss goal")

    if "diabetes_control" in goals:
        if any(a.get("nutrient") == "Sugar" for a in nutrition_alerts):
            messages.append("Sugar content conflicts with diabetes control goal")

    if "heart_health" in goals:
        if any("oil" in a.get("message", "").lower() for a in ingredient_alerts):
            messages.append("Fat source may not align with heart health goal")

    return messages
