# Farmer Friend – Offline Plant Disease Detection App

A mobile-based plant disease detection system using CNNs and TensorFlow Lite, deployed in an Android app (Kotlin) for offline leaf disease identification.

## Overview
This project implements a mobile plant disease detection system that leverages Convolutional Neural Networks (CNNs), integrated with TensorFlow Lite for lightweight, on-device inference. The Android application is developed in Kotlin and enables real-time plant leaf disease identification directly from the device’s camera. The app works fully offline, assisting farmers in early disease detection, even in regions with limited internet connectivity.

Currently, the app identifies plant diseases using a trained model. (Treatment recommendation functionality is under development.)

## Features
- **Real-time detection**: Classifies plant leaf diseases using a CNN model.
- **Android app in Kotlin**: Native, smooth user experience.
- **TensorFlow Lite optimized**: Efficient on-device inference.
- **Offline-first**: Works without internet connectivity.
- **Lightweight**: Suitable for low-end smartphones.

## System Architecture
- **Data Collection & Model Training**
  - Dataset sourced from PlantVillage and other repositories.
  - CNN model trained in Python using TensorFlow/Keras.
  - Model converted to TensorFlow Lite for mobile deployment.
- **Mobile Application (Frontend)**
  - Developed in Kotlin for Android.
  - Camera integration to capture leaf images.
  - Disease classification via embedded TensorFlow Lite model.
- **Backend (Offline Database)**
  - Local JSON-based data storing disease classes.
  - Currently maps detected diseases (future scope: add treatment recommendations).

## Tech Stack
- **Languages**: Python, Kotlin
- **Frameworks/Libraries**: TensorFlow, TensorFlow Lite, Keras
- **Tools**: Android Studio, Jupyter Notebook
- **Platform**: Android (min SDK 21+)

## Installation & Usage
1. **Clone the repository**
   ```bash
   git clone https://github.com/Dhruvchandwani0307/PROJECT_EXHIBITION_1_FARMER_FRIEND.git
   cd PROJECT_EXHIBITION_1_FARMER_FRIEND/FarmerFriendApp
   ```
2. **Open in Android Studio**
   - File → Open → select the `FarmerFriendApp` directory.
   - Let Gradle sync finish.
3. **Build & Run**
   - Connect an Android device (or start an emulator).
   - Click Run ▶️ in Android Studio.
4. **Use the App**
   - Allow camera permissions.
   - Capture or select a leaf image.
   - View the predicted disease class offline.

## Project Structure (App)
- `app/src/main/java/` – Kotlin source code
- `app/src/main/assets/` – Model files (`.tflite`), labels, and config
- `app/src/main/res/` – Resources (layouts, drawables, etc.)
- `app/src/main/AndroidManifest.xml` – App manifest

## Notes
- All inference runs on-device using TensorFlow Lite; no network required.
- Treatment recommendation module is planned for a future update.

## License
This project is for educational and demonstration purposes. Add a license file if you intend to distribute.
