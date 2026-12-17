import { NextResponse } from "next/server";
import { getAdminDb } from "@/lib/firebase-admin";

export async function GET() {
  try {
    const db = getAdminDb();
    const [instSnap, catSnap, notifSnap, appSnap, waSnap, tgSnap] = await Promise.all([
      db.collection("institutions").where("enabled", "==", true).get(),
      db.collection("categories").where("enabled", "==", true).get(),
      db.collection("notifications").where("enabled", "==", true).get(),
      db.collection("app_settings").doc("global").get(),
      db.collection("popup_settings").doc("whatsapp").get(),
      db.collection("popup_settings").doc("telegram").get()
    ]);

    const institutions = instSnap.docs
      .map((d) => ({ id: d.id, ...d.data() }))
      .sort((a: Record<string, unknown>, b: Record<string, unknown>) =>
        Number(a.displayOrder || 0) - Number(b.displayOrder || 0)
      );

    const categories = catSnap.docs
      .map((d) => ({ id: d.id, ...d.data() }))
      .sort((a: Record<string, unknown>, b: Record<string, unknown>) =>
        Number(a.displayOrder || 0) - Number(b.displayOrder || 0)
      );

    const notifications = notifSnap.docs.map((d) => ({ id: d.id, ...d.data() }));

    return NextResponse.json({
      institutions,
      categories,
      notifications,
      appSettings: appSnap.exists ? appSnap.data() : null,
      popups: {
        whatsapp: waSnap.exists ? waSnap.data() : null,
        telegram: tgSnap.exists ? tgSnap.data() : null
      }
    });
  } catch (error) {
    console.error("Bootstrap API error:", error);
    return NextResponse.json({ error: "Failed to load Free Study data" }, { status: 500 });
  }
}
