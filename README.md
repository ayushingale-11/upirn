# UPIRN — Universal Product Identity & Recovery Network

An Android application built with **Kotlin**, **Jetpack Compose**, and **Firebase** for registering physical assets, tracking warranties and maintenance history, managing recovery status, and storing proof-of-purchase records in an isolated personal cloud vault.

---

## Features

- **Google Sign-In & Isolated Cloud Vault**: Authenticates users via Jetpack Credential Manager (`GetSignInWithGoogleOption`) and Firebase Auth, isolating each user's profile, products, and privacy requests in Cloud Firestore.
- **Portfolio Dashboard**: Real-time summary telemetry (registered assets, active warranties, warranties expiring within 30 days, and protected/recovery-ready devices), quick actions, global asset search, and telemetry notifications.
- **Product Registration & Identifier Scanning**: Register products across categories (`Electronics`, `Home Appliances`, `Clothing`, `Footwear`, `Accessories`, `Other`) with serial number, IMEI, GTIN/barcode, QR code, or SKU lookup, duplicate detection, and document references.
- **Product Detail & Maintenance Timeline**: View UPIRN record IDs, warranty countdowns, attached proof-of-purchase documents, repair/maintenance logs, and toggle **Active Search / Lost Mode** recovery status.
- **Product AI Co-pilot**: Grounded asset support view with product context switching, quick diagnostic prompts, and safety escalation alerts.
- **Personalized Deals & Recommendations**: Category-matched accessory, repair service, and warranty extension recommendations with saved-deal toggles.
- **Privacy & Data Governance**: Manage consent preferences (personalized recommendations, analytics, marketing, third-party sharing), edit profile details, and submit GDPR/CCPA privacy requests (`Access`, `Correction`, `Export`, `Deletion`).
- **Adaptive Dark UI**: Material 3 dark ("Midnight & Neon Purple") theme with responsive `NavigationBar` on phones and `NavigationRail` on tablets (`>= 600dp`).

---

## Tech Stack

- **Language & Build**: Kotlin (`2.2.10`), Android Gradle Plugin (`9.1.1`), Gradle Version Catalog (`gradle/libs.versions.toml`), `minSdk 24`, `targetSdk 36`
- **UI**: Jetpack Compose (Material 3, Navigation, `BoxWithConstraints` adaptive layouts, custom typography with Inter, Space Grotesk, and JetBrains Mono)
- **Architecture**: MVVM with `ViewModel`, `StateFlow`, `collectAsStateWithLifecycle`, and `Result<T>` repository operations
- **Backend & Security**:
  - Firebase Authentication (Google Sign-In via `androidx.credentials` & `googleid`)
  - Cloud Firestore (named database configured in `app/src/main/res/values/firebase_applet_config.xml`)
  - Zero-trust owner-scoped Firestore Security Rules (`firestore.rules`) validated via `@firebase/rules-unit-testing`
- **Testing**:
  - JVM & Robolectric unit tests (`app/src/test/java/com/example/`)
  - Firestore Security Rules test suite (`firestore.test.js`)

---

## Project Structure

```text
.
├── app/
│   ├── build.gradle.kts              # App dependencies and build config
│   ├── google-services.json          # Firebase client configuration
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml
│       │   ├── java/com/example/
│       │   │   ├── MainActivity.kt
│       │   │   ├── data/             # FirestoreRepository, ProductRepository, error handling
│       │   │   ├── model/            # Domain models & Firestore DTOs
│       │   │   └── ui/
│       │   │       ├── UpirnApp.kt
│       │   │       ├── UpirnViewModel.kt
│       │       │       ├── auth/         # Credential Manager Google Sign-In helper
│       │       │       ├── components/   # Reusable cards, badges, dialogs, top bar
│       │       │       ├── screens/      # Dashboard, Inventory, Add Product, Detail, Co-pilot, Deals, Privacy
│       │       │       └── theme/        # Material 3 color scheme, typography, shapes
│       │       └── res/              # Fonts, drawables, strings, firebase_applet_config.xml
│       └── test/                     # Unit and Robolectric tests
├── firebase-blueprint.json           # Firestore entity and collection schema
├── firebase.json                     # Firebase Firestore & local emulator config
├── firestore.rules                   # Owner-isolated Firestore security rules
└── firestore.test.js                 # Node.js security rules test suite
```

---

## Getting Started

### Prerequisites

- **Android Studio** (supporting AGP 9.1.1 / JDK 11+)
- **Android SDK** with API 36
- **Firebase Project** with Firestore and Google Sign-In enabled (if using your own Firebase project)
- **Node.js** & **Firebase CLI** (optional, for running local Firestore security rules tests)

### Setup

1. **Clone the repository**
   ```bash
   git clone <your-repo-url>
   cd <repo-directory>
   ```

2. **Firebase Configuration**
   - Ensure `app/google-services.json` matches your Firebase Android app (`applicationId`: `com.aistudio.upirn.lntjxb`) and includes your debug/release SHA-1 and SHA-256 signing fingerprints for Google Sign-In.
   - Verify the target Firestore database ID in `app/src/main/res/values/firebase_applet_config.xml` (`firestore_database_id`).
   - Deploy `firestore.rules` to your Firestore database.

3. **Environment Variables (Optional)**
   - Copy `.env.example` to `.env` if you configure optional build-time properties via the Secrets Gradle Plugin (`.env` is gitignored).

---

## Building & Testing

### Build Debug APK
```bash
./gradlew :app:assembleDebug
```

### Run Android Unit & Robolectric Tests
```bash
./gradlew :app:testDebugUnitTest
```

### Run Firestore Security Rules Tests
Start the local Firestore emulator on port `8085` and run the Node test suite:
```bash
firebase emulators:start --only firestore --project demo-no-project
FIRESTORE_EMULATOR_HOST="127.0.0.1:8085" node --test firestore.test.js
```

---

## Security & Privacy Model

- **Strict Owner Isolation**: `firestore.rules` enforces `request.auth != null && request.auth.uid == userId` on `/users/{userId}` and its subcollections (`products`, `privacyRequests`), with default-deny fallback.
- **Schema & Immutability Guards**: Rules validate field types, string lengths, server timestamps (`<= request.time`), and immutable fields (`userId`, `productUid`, `createdAt`).
- **Git Hygiene**: Sensitive files such as `.env`, `local.properties`, `debug.keystore`, and emulator debug logs (`*-debug.log`) are excluded via `.gitignore`.
