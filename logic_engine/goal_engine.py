from logic_engine.goal_rules import GOAL_RULES


def evaluate_goals(nutrition_alerts, goals):
    messages = []

    for goal in goals:
        affected = GOAL_RULES.get(goal, [])
        for alert in nutrition_alerts:
            if alert["nutrient"] in affected:
                messages.append(f"May impact your goal: {goal}")

    return list(set(messages))
