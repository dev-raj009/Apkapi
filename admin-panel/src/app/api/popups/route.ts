import { FieldValue } from "firebase-admin/firestore";
import { NextRequest, NextResponse } from "next/server";
import { getAdminDb, verifyAdminRequest } from "@/lib/firebase-admin";

export async function GET(req: NextRequest) {
  try {
    await verifyAdminRequest(req);
    const db = getAdminDb();
    const [wa, tg] = await Promise.all([
      db.collection("popup_settings").doc("whatsapp").get(),
      db.collection("popup_settings").doc("telegram").get()
    ]);
    return NextResponse.json({
      whatsapp: wa.exists ? { id: "whatsapp", ...wa.data() } : null,
      telegram: tg.exists ? { id: "telegram", ...tg.data() } : null
    });
  } catch (err) {
    const message = err instanceof Error ? err.message : "Error";
    const status = message === "FORBIDDEN" ? 403 : message === "UNAUTHORIZED" ? 401 : 500;
    return NextResponse.json({ error: message }, { status });
  }
}

export async function PUT(req: NextRequest) {
  try {
    await verifyAdminRequest(req);
    const body = await req.json();
    const popupId = body.id === "telegram" ? "telegram" : "whatsapp";
    const frequency = ["first_launch", "every_session", "always"].includes(body.frequency)
      ? body.frequency
      : "first_launch";

    await getAdminDb()
      .collection("popup_settings")
      .doc(popupId)
      .set({
        enabled: Boolean(body.enabled),
        heading: String(body.heading || "").slice(0, 120),
        description: String(body.description || "").slice(0, 400),
        primaryButtonText: String(body.primaryButtonText || "").slice(0, 60),
        secondaryButtonText: String(body.secondaryButtonText || "").slice(0, 60),
        destinationUrl: String(body.destinationUrl || "").slice(0, 500),
        frequency,
        updatedAt: FieldValue.serverTimestamp()
      });

    return NextResponse.json({ ok: true });
  } catch (err) {
    const message = err instanceof Error ? err.message : "Error";
    const status = message === "FORBIDDEN" ? 403 : message === "UNAUTHORIZED" ? 401 : 500;
    return NextResponse.json({ error: message }, { status });
  }
}
