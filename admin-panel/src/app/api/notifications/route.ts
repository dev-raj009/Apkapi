import { FieldValue } from "firebase-admin/firestore";
import { NextRequest, NextResponse } from "next/server";
import { getAdminDb, getAdminMessaging, verifyAdminRequest } from "@/lib/firebase-admin";

export async function GET(req: NextRequest) {
  try {
    await verifyAdminRequest(req);
    const snap = await getAdminDb().collection("notifications").get();
    const notifications = snap.docs.map((d) => ({
      id: d.id,
      ...d.data(),
      createdAt: d.data().createdAt?.toDate?.()?.toISOString?.() || null
    }));
    return NextResponse.json({ notifications });
  } catch (err) {
    const message = err instanceof Error ? err.message : "Error";
    const status = message === "FORBIDDEN" ? 403 : message === "UNAUTHORIZED" ? 401 : 500;
    return NextResponse.json({ error: message }, { status });
  }
}

export async function POST(req: NextRequest) {
  try {
    await verifyAdminRequest(req);
    const body = await req.json();
    const title = String(body.title || "").trim();
    const description = String(body.description || "").trim();
    if (!title || !description) {
      return NextResponse.json({ error: "Title and description are required" }, { status: 400 });
    }

    const type = ["course", "exam", "tip", "announcement"].includes(body.type)
      ? body.type
      : "announcement";

    const docRef = getAdminDb().collection("notifications").doc();
    await docRef.set({
      title: title.slice(0, 120),
      description: description.slice(0, 500),
      type,
      destinationUrl:
        body.destinationUrl && String(body.destinationUrl).startsWith("https://")
          ? String(body.destinationUrl).slice(0, 1000)
          : "",
      institutionId: String(body.institutionId || "").slice(0, 128),
      enabled: body.enabled !== false,
      createdAt: FieldValue.serverTimestamp(),
      updatedAt: FieldValue.serverTimestamp()
    });

    let pushSent = false;
    if (body.sendPush === true) {
      try {
        await getAdminMessaging().send({
          topic: "free_study_updates",
          notification: { title: title.slice(0, 120), body: description.slice(0, 500) },
          data: {
            notificationId: docRef.id,
            institutionId: String(body.institutionId || ""),
            destinationUrl: String(body.destinationUrl || "")
          }
        });
        pushSent = true;
      } catch (fcmErr) {
        console.warn("FCM topic broadcast skipped:", fcmErr);
      }
    }

    return NextResponse.json({ id: docRef.id, ok: true, pushSent }, { status: 201 });
  } catch (err) {
    const message = err instanceof Error ? err.message : "Error";
    const status = message === "FORBIDDEN" ? 403 : message === "UNAUTHORIZED" ? 401 : 500;
    return NextResponse.json({ error: message }, { status });
  }
}
