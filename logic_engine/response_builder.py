def build_response(
    nutrition_alerts,
    ingredient_alerts,
    sources,
    recommendations
):
    # SUMMARY
    if nutrition_alerts or ingredient_alerts:
        overall_verdict = "Consume in moderation"
        confidence = "HIGH" if nutrition_alerts and ingredient_alerts else "MEDIUM"
    else:
        overall_verdict = "No major concerns detected"
        confidence = "LOW"

    return {
        "summary": {
            "overall_verdict": overall_verdict,
            "confidence": confidence,
            "source": sources
        },
        "nutrition_analysis": {
            "available": bool(nutrition_alerts),
            "alerts": nutrition_alerts or []
        },
        "ingredient_analysis": {
            "available": bool(ingredient_alerts),
            "alerts": ingredient_alerts or []
        },
        "recommendations": recommendations or [],
        "disclaimer": "This information is for awareness only and not medical advice."
    }
