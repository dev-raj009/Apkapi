import { getApps, initializeApp } from "firebase/app";
import { getAuth, GoogleAuthProvider } from "firebase/auth";

const firebaseConfig = {
  apiKey: process.env.NEXT_PUBLIC_FIREBASE_API_KEY || "",
  authDomain:
    process.env.NEXT_PUBLIC_FIREBASE_AUTH_DOMAIN ||
    "gen-lang-client-0776796275.firebaseapp.com",
  projectId:
    process.env.NEXT_PUBLIC_FIREBASE_PROJECT_ID || "gen-lang-client-0776796275",
  storageBucket:
    process.env.NEXT_PUBLIC_FIREBASE_STORAGE_BUCKET ||
    "gen-lang-client-0776796275.firebasestorage.app",
  appId: process.env.NEXT_PUBLIC_FIREBASE_APP_ID || ""
};

const app = getApps().length > 0 ? getApps()[0] : initializeApp(firebaseConfig);

export const clientAuth = getAuth(app);
export const googleProvider = new GoogleAuthProvider();
