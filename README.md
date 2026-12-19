# AIwolfie V10 Android Native source
Native Java app: chat, Android speech recognition intent, Indonesian TTS, configurable backend URL.
Open this folder in Android Studio; Build > Build APK(s). APK not compiled/included.
Backend V9: set URL to `http://10.0.2.2:8000` for emulator, or computer LAN IP for phone on same Wi-Fi. App POSTs `/api/chat` JSON `{message}`.
Keep API keys on server. Use HTTPS for remote deployments.

## Build APK via GitHub Actions (cloud)
1. Create a GitHub repository and upload/push this project contents to its `main` branch.
2. Open repository → Actions tab → `Build AIwolfie V10 APK` workflow.
3. Run workflow manually (`Run workflow`) if it has not triggered on push.
4. Open successful workflow run and download `AIwolfie-V10-debug-apk` under Artifacts.
5. Transfer APK to Android, open it, and allow install from that source if Android asks.
This produces a debug APK, not Play Store release-signed. Configure backend V9 URL inside app before chatting.
