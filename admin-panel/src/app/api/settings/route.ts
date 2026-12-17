import { FieldValue } from "firebase-admin/firestore";
import { NextRequest, NextResponse } from "next/server";
import { getAdminDb, verifyAdminRequest } from "@/lib/firebase-admin";

export async function GET(req: NextRequest) {
  try {
    await verifyAdminRequest(req);
    const doc = await getAdminDb().collection("app_settings").doc("global").get();
    return NextResponse.json({ settings: doc.exists ? doc.data() : null });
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

    await getAdminDb()
      .collection("app_settings")
      .doc("global")
      .set({
        appName: String(body.appName || "Free Study").slice(0, 60),
        tagline: String(body.tagline || "LEARN • PREPARE • GROW").slice(0, 120),
        logoUrl: String(body.logoUrl || "").slice(0, 1000),
        splashSoundEnabled: body.splashSoundEnabled !== false,
        primaryColorHex: String(body.primaryColorHex || "#542A18").slice(0, 7),
        accentColorHex: String(body.accentColorHex || "#F3B52C").slice(0, 7),
        telegramUrl: String(body.telegramUrl || "").slice(0, 500),
        whatsappUrl: String(body.whatsappUrl || "").slice(0, 500),
        contactEmail: String(body.contactEmail || "").slice(0, 160),
        privacyPolicyUrl: String(body.privacyPolicyUrl || "").slice(0, 500),
        termsUrl: String(body.termsUrl || "").slice(0, 500),
        aboutDescription: String(body.aboutDescription || "").slice(0, 1000),
        bannerTitle: String(body.bannerTitle || "Study Smart").slice(0, 100),
        bannerSubtitle: String(body.bannerSubtitle || "Achieve More").slice(0, 140),
        updatedAt: FieldValue.serverTimestamp()
      });

    return NextResponse.json({ ok: true });
  } catch (err) {
    const message = err instanceof Error ? err.message : "Error";
    const status = message === "FORBIDDEN" ? 403 : message === "UNAUTHORIZED" ? 401 : 500;
    return NextResponse.json({ error: message }, { status });
  }
}
