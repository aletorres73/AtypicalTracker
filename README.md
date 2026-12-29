# AtypicalTracker

Production **Android application** for a wholesale apparel & footwear factory — part of the **Wholesale Stock & Order Suite** alongside the Kotlin Multiplatform desktop console [ManagementTrackServer](https://github.com/aletorres73/ManagementTrackServer).

## Key Features
- **Wholesale Order Management:** Create and track multi-article wholesale orders by full size runs with clear status flow (Pending, In Progress, Completed).
- **Live Size-Run Inventory:** Real-time stock queries synchronized with Firebase Cloud Firestore and the factory desktop console.
- **Automated PDF Catalogs & Order Exports:** Generate shareable PDF catalogs and order summaries directly from the app.

## Tech Stack
- **Mobile & UI:** Kotlin, Android SDK, Coroutines
- **Cloud & Persistence:** Firebase (Cloud Firestore, Cloud Storage, Auth)
- **Companion Desktop Console:** [ManagementTrackServer](https://github.com/aletorres73/ManagementTrackServer) (Kotlin Multiplatform / Compose Multiplatform)

## Local Setup
1. Clone the repository and open it in Android Studio.
2. Place your Firebase Android config file at `app/google-services.json` (excluded from version control via `.gitignore`).
3. Build and run via Android Studio or `./gradlew assembleDebug`.
