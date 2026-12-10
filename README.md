# Tech Vehicle (TVA — Tech Vehicle Assistance)

Native **Android** workshop diagnostics, OEM spare-parts comparison, field engineer dispatch, and fleet maintenance platform built with **Kotlin**, **Jetpack Compose (Material 3)**, **Firebase Authentication**, and **Cloud Firestore**.

## Key Features

- **Google Sign-In & Cloud Sync**: Secure authentication via Jetpack **Credential Manager** (`GetSignInWithGoogleOption` / `GetGoogleIdOption`) with real-time per-user **Cloud Firestore** sync and hardened zero-trust security rules (`firestore.rules`).
- **Workshop Hub & SOS Emergency Dispatch**: Location hub selector, unified fault/part search, equipment domain selector (`JCB Backhoe`, `Electric Vehicle`, `CRDi Car & SUV`, `Commercial`), 12-tile workshop service grid, and 24/7 Emergency SOS breakdown recovery.
- **Diagnostics & Triage Hub**:
  - **System Folders & Verified DTC Catalog**: Search SAE OBD-II (`P`, `B`, `C`, `U`) and JCB Stage V / J1939 SPN-FMI fault codes with pinout specs, multimeter procedures, and safety lockouts.
  - **4-Step Interactive Symptom & Gauge Workbench Wizard**: Select vehicle/machine specs, check field symptoms, enter live pressure/voltage/resistance measurements against nominal min/max tolerances, and generate a cloud-synced Repair Order dossier.
  - **Gemini AI Workshop Explainer (English & Hindi)**: Structured workshop explanations powered by `gemini-3.5-flash` with deterministic OEM fallback when offline or unconfigured.
- **OEM Spare Parts & Marketplace Compare**: Genuine component catalog (`JCB 250-Bar MRV`, `JCB MECU`, `Garrett VGT Turbo`, `EV 500A Contactor`, `Hydraulic Lift Cylinder`) with multi-marketplace price comparison across Boodmo, Autozilla, Amazon India, IndiaMART, and Alibaba.
- **Field Engineers & Home Repairs**: Direct phone dial, WhatsApp chat, and Firestore-synced mobile technician dispatch alongside electrical, HVAC, plumbing, and solar/genset repair scheduling.
- **Garage Vault & Fleet Ledger**: Zero-permission Android Photo Picker (`PickVisualMedia`) document locker (`RC`, `INSURANCE`, `POLLUTION`, `FITNESS_CERT`), preventive maintenance checklist, and `₹90,000` monthly fleet expense tracker synced across devices.
- **Live CameraX Engine Bay Scanner & Secondary Modules**: Real-time **CameraX Engine Component Scanner** (HUD targeting reticle, tap-to-focus, torch worklight, lens switcher, and **Gemini 3.5 Flash** multimodal defect & wear identification with one-tap Cloud Repair Order logging), **OEM Manuals & ECU Pinouts Library**, and **Official `@techvehicle` Video Masterclasses**.

## Tech Stack

- **UI**: Jetpack Compose, Material Design 3, Adaptive `NavigationBar` / `NavigationRail` (`WindowSizeClass`)
- **Navigation**: Type-safe Jetpack Navigation Compose with `@Serializable` routes
- **Auth & Persistence**: Firebase Authentication (Jetpack Credential Manager Google Sign-In) & Cloud Firestore (`firebase-bom` 34.x)
- **Networking & AI**: Retrofit + OkHttp + `kotlinx.serialization` calling Gemini REST API (`gemini-3.5-flash`)
- **Secrets Management**: Google Secrets Gradle Plugin reading from `.env` / `.env.example` into `BuildConfig`

## API Key Configuration

Set `GEMINI_API_KEY` via the **Secrets panel in Google AI Studio** (mapped from `.env.example` into `BuildConfig.GEMINI_API_KEY`). If no key is provided, the app automatically falls back to its built-in deterministic OEM diagnostic knowledge base.
