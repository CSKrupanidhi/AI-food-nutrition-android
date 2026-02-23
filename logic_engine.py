# logic_engine.py

import re

BASE_LIMITS = {
    "calories": 180,
    "sugar_g": 8,
    "fat_g": 8,
    "sodium_mg": 250,
}

INGREDIENT_RISKS = {
    "palm oil": "Contains palm oil (high saturated fat)",
    "hydrogenated": "Contains trans fats",
    "high fructose": "Contains high fructose syrup",
    "msg": "Contains MSG",
    "preservative": "Contains preservatives",
    "artificial": "Contains artificial additives",
    "color": "Contains artificial colors",
    "colour": "Contains artificial colors",
    "flavor": "Contains artificial flavors",
    "flavour": "Contains artificial flavors",
    "emulsifier": "Contains emulsifiers (ultra-processed)",
    "stabilizer": "Contains stabilizers",
    "stabiliser": "Contains stabilizers",
    "maida": "Made from refined flour (maida)",
    "refined wheat": "Made from refined flour (maida)",
    "maltodextrin": "Contains high glycemic additive",
    "raising agent": "Contains raising agents",
    "firming agent": "Contains firming agents",
}

ULTRA_PROCESSED_KEYWORDS = [
    "emulsifier", "stabilizer", "stabiliser",
    "flavor", "flavour",
    "color", "colour",
    "preservative", "raising agent",
    "maltodextrin", "additive"
]


# =====================================================
# 🔵 TEXT NORMALIZATION FUNCTION
# =====================================================

def normalize_ingredients(text):
    text = text.lower()
    text = re.sub(r"\(.*?\)", "", text)        # remove bracket contents
    text = re.sub(r"[^a-z0-9\s]", " ", text)  # remove special chars
    text = re.sub(r"\s+", " ", text)          # remove extra spaces
    return text.strip()


# =====================================================
# 🔵 ADDITIVE NUMBER DETECTION
# =====================================================

def detect_additives(text):
    return re.findall(r"\b\d{3}[a-z]?\b", text.lower())


# =====================================================
# 🔴 MAIN ANALYSIS FUNCTION
# =====================================================

def analyze_product(product):

    score = 100
    warnings = []

    calories = product.get("calories", 0)
    sugar = product.get("sugar_g", 0)
    fat = product.get("fat_g", 0)
    sodium = product.get("sodium_mg", 0)
    protein = product.get("protein_g", 0)

    raw_ingredients = product.get("ingredients", "")
    ingredients = normalize_ingredients(raw_ingredients)

    # =====================================================
    # 1️⃣ SERVING LIMIT CHECK
    # =====================================================

    for nutrient, limit in BASE_LIMITS.items():
        value = product.get(nutrient, 0)

        if value > limit:
            excess_ratio = value / limit
            penalty = min(35, int(excess_ratio * 15))
            score -= penalty
            warnings.append(f"High {nutrient.replace('_g','').replace('_mg','')}")

    # =====================================================
    # 2️⃣ HIGH SUGAR
    # =====================================================

    if sugar >= 10:
        score -= 25
        warnings.append("Very high sugar")
    elif sugar >= 7:
        score -= 15
        warnings.append("High sugar")

    # =====================================================
    # 3️⃣ HIGH FAT
    # =====================================================

    if fat >= 10:
        score -= 15
        warnings.append("High fat")

    # =====================================================
    # 4️⃣ LOW PROTEIN
    # =====================================================

    if protein < 3:
        score -= 15
        warnings.append("Low protein")

    # =====================================================
    # 5️⃣ REFINED FLOUR + SUGAR
    # =====================================================

    if ("maida" in ingredients or "refined wheat" in ingredients) and sugar > 5:
        score -= 20
        warnings.append("Refined flour + sugar combination")

    # =====================================================
    # 6️⃣ ULTRA-PROCESSED DETECTION
    # =====================================================

    ultra_count = sum(keyword in ingredients for keyword in ULTRA_PROCESSED_KEYWORDS)

    if ultra_count >= 2:
        score -= 20
        warnings.append("Ultra-processed food")

    # =====================================================
    # 7️⃣ INGREDIENT RISK KEYWORDS
    # =====================================================

    for keyword, message in INGREDIENT_RISKS.items():
        if keyword in ingredients:
            score -= 5
            warnings.append(message)

    # =====================================================
    # 8️⃣ ADDITIVE NUMBER CHECK (NEW)
    # =====================================================

    additives_found = detect_additives(raw_ingredients)

    if additives_found:
        score -= min(15, len(additives_found) * 3)
        warnings.append("Contains food additives (E-numbers)")

    # =====================================================
    # FINAL SCORE LIMIT
    # =====================================================

    score = max(0, min(score, 100))

    # =====================================================
    # STRICT RATING SCALE
    # =====================================================

    rating = (
        "Excellent" if score >= 90 else
        "Good" if score >= 75 else
        "Moderate" if score >= 50 else
        "Poor"
    )

    return {
        "score": score,
        "rating": rating,
        "warnings": sorted(list(set(warnings)))
    }