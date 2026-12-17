import { NextRequest, NextResponse } from "next/server";
import { getAdminDb, verifyAdminRequest } from "@/lib/firebase-admin";

export async function GET(req: NextRequest) {
  try {
    await verifyAdminRequest(req);
    const db = getAdminDb();

    const [instSnap, catSnap, notifSnap, favSnap] = await Promise.all([
      db.collection("institutions").get(),
      db.collection("categories").get(),
      db.collection("notifications").get(),
      db.collection("favorites").get()
    ]);

    const institutions = instSnap.docs.map((d) => d.data());
    const activeInstitutions = institutions.filter((i) => i.enabled === true).length;
    const recentNotifications = notifSnap.docs
      .map((d) => ({
        id: d.id,
        title: d.data().title,
        description: d.data().description,
        type: d.data().type,
        enabled: d.data().enabled,
        createdAt: d.data().createdAt?.toDate?.()?.toISOString?.() || null
      }))
      .slice(0, 6);

    return NextResponse.json({
      totalInstitutions: institutions.length,
      activeInstitutions,
      totalCategories: catSnap.size,
      totalNotifications: notifSnap.size,
      activeNotifications: notifSnap.docs.filter((d) => d.data().enabled === true).length,
      totalFavorites: favSnap.size,
      recentUpdates: recentNotifications
    });
  } catch (err) {
    const message = err instanceof Error ? err.message : "Unauthorized";
    const status = message === "FORBIDDEN" ? 403 : message === "UNAUTHORIZED" ? 401 : 500;
    return NextResponse.json({ error: message }, { status });
  }
}
