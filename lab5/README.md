# Lab05 Fitness Tracker (WearOS)

Minimal setup for building the WearOS fitness tracker app.

## Requirements
- Android Studio (latest stable)
- WearOS emulator or device

## Configure Gemini
- Open `app/src/main/java/com/example/lab05/presentation/AppConstants.kt`
- Replace `GEMINI_API_KEY` with your key

## Build
```powershell
cd D:\UIT\Mobile_app_dev\Lab\lab5
.\gradlew.bat :app:assembleDebug
```

## Run
- Run the `app` module on a WearOS emulator/device.

