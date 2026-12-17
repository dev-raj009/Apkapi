# Free Study — Setup, Firebase, Admin Panel & APK Build Guide

## 1. Project Structure
- **Android App (`/app`)**: Kotlin, Jetpack Compose, Material 3, Navigation Compose, Android WebView, DataStore, Firebase Auth (Credential Manager Google Sign-In), Cloud Firestore (`ai-studio-android-freestud-5df2cc25-86a7-46c9-9969-6a5cf48e6eae`).
- **Admin Panel & REST API (`/admin-panel`)**: Next.js 15, TypeScript, Tailwind CSS, Firebase Admin SDK (`firebase-admin`) + Firebase Web Auth.
- **Firestore Schema & Rules**: `/firebase-blueprint.json` and `/firestore.rules`.

---

## 2. Deploy the Backend API & Admin Panel (`Freestudy.codxraj.site`)

The `/admin-panel` app works out-of-the-box on **Vercel**, **Render**, **Heroku**, or any Node 20+ server.

### Environment Variables
Copy `/admin-panel/.env.example` to `.env` (or configure in your host dashboard):
- `FIREBASE_SERVICE_ACCOUNT_JSON` — One-line JSON of your Firebase service account key from **Firebase Console -> Project Settings -> Service Accounts**
- `FIRESTORE_DATABASE_ID=ai-studio-android-freestud-5df2cc25-86a7-46c9-9969-6a5cf48e6eae`
- `ADMIN_EMAILS=ayushsingh112280@gmail.com`
- `NEXT_PUBLIC_FIREBASE_API_KEY`, `NEXT_PUBLIC_FIREBASE_APP_ID` — Web app config from Firebase Console

### Deploy Options
1. **Vercel**: Import `/admin-panel` as Root Directory, set env vars, attach domain `Freestudy.codxraj.site`.
2. **Render**: Use `/admin-panel/render.yaml` (`npm install && npm run build` / `npm run start`, health check `/api/health`).
3. **Heroku**: Uses `/admin-panel/Procfile` (`web: npm run start`).

Once live, sign in at `https://freestudy.codxraj.site` and click **Seed Initial Data** to populate Firestore with Physics Wallah, Unacademy, Study IQ, Drishti IAS, Careerwill, Khan Global Studies, categories, popups, and settings.

---

## 3. Build the Android APK
From the workspace root:
```bash
# Build Debug APK (signed with debug.keystore)
./gradlew :app:assembleDebug
```
Output APK location:
`app/build/outputs/apk/debug/app-debug.apk`

For a signed Release APK/AAB:
```bash
./gradlew :app:assembleRelease
```
