# SmartDocs Pro Android

Capture documents with your camera, extract structured data (AI-simulated), and export to Excel / PDF.

![Screenshot](screenshots/SmartDocsPro.jpg)

## Overview

SmartDocs Pro is a native Android app built with Kotlin and Jetpack Compose. It guides the user through a complete document-scanning flow: pick the document type, capture via camera or gallery, preview, process with type-aware data extraction, review editable fields, and share the result as PDF or Excel.

## Features

- **Home** – Document type selection and recent history
- **Capture** – Camera or gallery picker with document type awareness
- **Preview** – Confirm image before processing
- **Processing** – Simulated AI extraction tailored to the selected document type
- **Result** – Editable structured fields + export actions (PDF / Excel via share intent)
- **Dark shadcn/ui-inspired theme** – Consistent with the rest of the suite

## Tech Stack

| Layer | Libraries |
|-------|-----------|
| Language | Kotlin |
| UI Toolkit | Jetpack Compose (BOM 2024.02.00) |
| Design | Material3 + custom dark theme |
| Architecture | MVVM + ViewModel + StateFlow |
| Navigation | `androidx.navigation:navigation-compose:2.7.7` |
| Image Loading | Coil Compose 2.5.0 |
| Camera / Gallery | Activity Result API |
| Networking | Retrofit 2.9.0 + OkHttp Logging Interceptor |
| Serialization | Kotlinx Serialization JSON |
| Icons | Material Icons Extended |

## Requirements

- Android Studio Hedgehog or newer
- compileSdk 34
- minSdk 26
- Java 17

## Build

```bash
./gradlew assembleDebug
```

## Project Structure

```
app/src/main/java/com/cauaalves/smartdocspro/
├── presentation/
│   ├── navigation/      # NavHost & routes
│   ├── screens/         # Home, Capture, Preview, Processing, Result
│   ├── theme/           # Colors, Typography, Theme
│   └── components/      # Reusable UI components
├── data/
│   ├── model/           # Data classes
│   ├── repository/      # Repository pattern
│   └── remote/          # API interface
└── MainActivity.kt
```

## Author

**Cauã Alves** – AI Solutions Developer | Kotlin · Jetpack Compose | Python · LLMs

- [LinkedIn](https://www.linkedin.com/in/cau%C3%A3-alves-0975a129b/)
- [Portfolio](https://cauadev-portfolio.vercel.app/)
- [Freelancer](https://www.freelancer.com/u/CauaAlves)
