# HealthLens: AI Food & Nutrition Intelligence

HealthLens is an Android-based food, nutrition, and health-awareness application. It helps users understand food and medicine labels by combining barcode scanning, camera-based label capture, OCR, nutrition calculations, personalized risk rules, and smart alternatives.

> **Project status:** The Android app, backend, AI logic, and docs branch snapshots are available under [`branches/`](branches/). The original Git branches remain available for ongoing development and history.

## What the project does

The planned user experience is:

1. The user opens the Android app and signs in.
2. The user selects a food or medicine scanning workflow.
3. The app captures a barcode or label image, or accepts a barcode manually.
4. The backend retrieves product information, extracts label text with OCR, and runs nutrition and ingredient analysis.
5. The app displays a result containing nutrition information, health alerts, a score/verdict, ingredient details, and safer or more suitable alternatives.

The application is intended for health awareness and education. It is not a diagnostic tool and does not replace professional medical advice.

## Repository branches

| Branch | Responsibility | Main technologies |
| --- | --- | --- |
| `main` | Integration point and project documentation. | Markdown |
| `android-dev` | [`branches/android-dev/`](branches/android-dev/): Android mobile application, navigation, camera scanning, barcode/manual entry, result screens, and API clients. | Kotlin, Jetpack Compose, CameraX, ML Kit, Retrofit, Moshi |
| `backend-dev` | [`branches/backend-dev/`](branches/backend-dev/): HTTP API, database-backed barcode lookup, nutrition calculations, OCR-based ingredient scanning, and medicine-label scanning. | Python, FastAPI, PostgreSQL, Azure Vision, Azure OpenAI |
| `ai-logic` | [`branches/ai-logic/`](branches/ai-logic/): reusable analysis rules for nutrition, ingredients, age, health conditions, goals, normalization, recommendations, and response formatting. | Python |
| `docs` | [`branches/docs/`](branches/docs/): snapshot of the original documentation scaffold. | Markdown |

These are source snapshots, not nested Git repositories; their source commit IDs are recorded in [`branches/README.md`](branches/README.md). Continue development on the corresponding Git branch to retain its history.

### Branch integration flow

The intended integration direction is:

```text
android-dev  --->  backend-dev  --->  ai-logic
       \              |                 |
        \------ API contracts and analysis responses
```

The Android client consumes backend endpoints. The backend uses database and OCR services and connects the analysis engine to produce structured results. Before merging into `main`, keep request/response models synchronized between the Android `data/remote` package and the backend API.

## Android application

The Android branch uses the application ID `com.krupanidhi.healthlensapp` and supports Android API 24 and above. The main navigation includes:

- Splash and sign-in screens
- Home and profile screens
- Food and medicine scan selection
- Camera capture with permission handling
- Barcode scanning and manual barcode entry
- Ingredient/label image capture
- Analysis and result screens
- Nutrition score, alerts, ingredients, verdicts, and alternatives

Important Android libraries include:

- Jetpack Compose and Material 3 for the UI
- CameraX for camera capture
- Google ML Kit for barcode and text recognition
- Retrofit, Moshi, and OkHttp for API communication
- Kotlin coroutines for asynchronous work
- Coil for image loading

## Backend API

The `backend-dev` branch provides a FastAPI service named **AI Food Nutrition API**. Current routes include:

| Method | Route | Purpose |
| --- | --- | --- |
| `GET` | `/` | Health check |
| `POST` | `/analyze-barcode` | Finds a product by barcode and returns package nutrition, recommended serving nutrition, and analysis |
| `POST` | `/scan-ingredients` | Uses Azure Vision OCR and AI to identify ingredients, harmful ingredients, and suggestions |
| `POST` | `/scan-medicine` | Uses the medicine-label scanning workflow to return label analysis |

The backend uses PostgreSQL product data, Azure AI Vision for OCR, and Azure OpenAI for label interpretation. It also contains serving-size normalization and recommendation logic.

### Backend configuration

Configure these values in the backend environment; never commit real credentials:

```dotenv
DATABASE_URL=postgresql://...
AZURE_OPENAI_ENDPOINT=https://...
AZURE_OPENAI_KEY=...
AZURE_OPENAI_DEPLOYMENT=...
AZURE_VISION_ENDPOINT=https://...
AZURE_VISION_KEY=...
```

Install and run the backend snapshot:

```bash
cd branches/backend-dev
python -m venv .venv
source .venv/bin/activate
pip install -r requirements.txt
uvicorn main:app --reload
```

The API will be available at `http://127.0.0.1:8000`. Interactive API documentation is available at `/docs`.

## AI analysis engine

The `ai-logic` branch separates health-analysis rules from the web API. Its modules cover:

- Nutrition normalization and threshold analysis
- Ingredient categories and ingredient risk detection
- Age-based guidance
- Health-condition thresholds
- Goal-based recommendations
- Structured response building
- A constrained prompt for friendly, non-diagnostic explanations

The engine should receive structured product data and a user profile containing age, conditions, and goals. Results should remain explainable, supportive, and limited to health awareness rather than diagnosis or prescriptions.

## Local development

Clone the repository and inspect the available branches:

```bash
git clone https://github.com/CSKrupanidhi/AI-food-nutrition-android.git
cd AI-food-nutrition-android
git branch -a
```

The checked-in snapshots are under `branches/`. For work that should retain branch history, switch to the corresponding Git branch:

```bash
git switch android-dev   # Android client
git switch backend-dev   # FastAPI service
git switch ai-logic      # Analysis engine
git switch docs          # Documentation
```

For Android development, open `branches/android-dev` in Android Studio, allow Gradle to synchronize, configure an emulator or physical device, and grant camera permission when testing scan flows. The Android app requires access to the backend API; use a device-reachable backend URL rather than assuming `localhost` from an emulator or phone.

## Security and privacy

- Keep `.env`, API keys, database URLs, keystores, and `google-services.json` out of commits.
- Use environment variables or a local secret manager for Azure and database credentials.
- Avoid logging uploaded label images or personally identifying profile data.
- Validate uploaded files and API input before sending them to external services.
- Show the health-awareness disclaimer in user-facing analysis results.

## Testing and quality

The Android branch contains unit and instrumented-test locations under `app/src/test` and `app/src/androidTest`. Backend and AI changes should include focused tests for API contracts, nutrition normalization, serving recommendations, ingredient-risk rules, and malformed or incomplete OCR input.

## License

No license has been selected for this repository yet. Add a license before distributing the application or accepting external contributions.
