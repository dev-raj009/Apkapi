import { cert, getApps, initializeApp, applicationDefault } from "firebase-admin/app";
import { getAuth, DecodedIdToken } from "firebase-admin/auth";
import { getFirestore } from "firebase-admin/firestore";
import { getMessaging } from "firebase-admin/messaging";
import { NextRequest } from "next/server";

const DATABASE_ID =
  process.env.FIRESTORE_DATABASE_ID ||
  "ai-studio-android-freestud-5df2cc25-86a7-46c9-9969-6a5cf48e6eae";

function getAdminApp() {
  if (getApps().length > 0) {
    return getApps()[0];
  }

  const serviceJson = process.env.FIREBASE_SERVICE_ACCOUNT_JSON;
  if (serviceJson && serviceJson.trim().startsWith("{")) {
    const parsed = JSON.parse(serviceJson);
    return initializeApp({
      credential: cert(parsed),
      projectId: parsed.project_id || process.env.FIREBASE_PROJECT_ID
    });
  }

  const projectId = process.env.FIREBASE_PROJECT_ID;
  const clientEmail = process.env.FIREBASE_CLIENT_EMAIL;
  const privateKey = process.env.FIREBASE_PRIVATE_KEY?.replace(/\\n/g, "\n");

  if (projectId && clientEmail && privateKey) {
    return initializeApp({
      credential: cert({ projectId, clientEmail, privateKey }),
      projectId
    });
  }

  return initializeApp({
    credential: applicationDefault(),
    projectId: projectId || "gen-lang-client-0776796275"
  });
}

export function getAdminDb() {
  const app = getAdminApp();
  return getFirestore(app, DATABASE_ID);
}

export function getAdminAuth() {
  return getAuth(getAdminApp());
}

export function getAdminMessaging() {
  return getMessaging(getAdminApp());
}

export async function verifyAdminRequest(req: NextRequest): Promise<DecodedIdToken> {
  const authHeader = req.headers.get("authorization") || "";
  const token = authHeader.startsWith("Bearer ") ? authHeader.slice(7).trim() : "";
  if (!token) {
    throw new Error("UNAUTHORIZED");
  }

  const decoded = await getAdminAuth().verifyIdToken(token);
  const allowlistedEmails = (process.env.ADMIN_EMAILS || "ayushsingh112280@gmail.com")
    .split(",")
    .map((e) => e.trim().toLowerCase())
    .filter(Boolean);

  if (
    decoded.email &&
    decoded.email_verified &&
    allowlistedEmails.includes(decoded.email.toLowerCase())
  ) {
    return decoded;
  }

  const roleDoc = await getAdminDb().collection("admin_roles").doc(decoded.uid).get();
  if (!roleDoc.exists) {
    throw new Error("FORBIDDEN");
  }

  return decoded;
}
