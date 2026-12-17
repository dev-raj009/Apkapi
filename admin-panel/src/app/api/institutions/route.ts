import { FieldValue } from "firebase-admin/firestore";
import { NextRequest, NextResponse } from "next/server";
import { getAdminDb, verifyAdminRequest } from "@/lib/firebase-admin";

export async function GET(req: NextRequest) {
  try {
    await verifyAdminRequest(req);
    const snap = await getAdminDb().collection("institutions").get();
    const items = snap.docs
      .map((d) => ({
        id: d.id,
        ...d.data(),
        createdAt: d.data().createdAt?.toDate?.()?.toISOString?.() || null,
        updatedAt: d.data().updatedAt?.toDate?.()?.toISOString?.() || null
      }))
      .sort((a: Record<string, unknown>, b: Record<string, unknown>) =>
        Number(a.displayOrder || 0) - Number(b.displayOrder || 0)
      );
    return NextResponse.json({ institutions: items });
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

    const name = String(body.name || "").trim();
    const websiteUrl = String(body.websiteUrl || "").trim();
    if (!name || !websiteUrl.startsWith("https://")) {
      return NextResponse.json(
        { error: "Name and valid https:// websiteUrl are required" },
        { status: 400 }
      );
    }

    const docId =
      String(body.id || "")
        .trim()
        .replace(/[^a-zA-Z0-9_-]/g, "_") ||
      name
        .toLowerCase()
        .replace(/[^a-z0-9]+/g, "_")
        .replace(/^_|_$/g, "");

    const payload: Record<string, unknown> = {
      name: name.slice(0, 100),
      description: String(body.description || "").slice(0, 300),
      websiteUrl: websiteUrl.slice(0, 1000),
      customTitle: String(body.customTitle || name).slice(0, 100),
      logoUrl: body.logoUrl && String(body.logoUrl).startsWith("https://") ? String(body.logoUrl).slice(0, 1000) : "",
      logoKey: String(body.logoKey || "").slice(0, 60),
      categoryId: String(body.categoryId || "general").slice(0, 128),
      categoryName: String(body.categoryName || "General").slice(0, 80),
      tagline: String(body.tagline || "Learn. Prepare. Succeed.").slice(0, 160),
      highlights: Array.isArray(body.highlights)
        ? body.highlights.slice(0, 6).map((x: unknown) => String(x))
        : [],
      displayOrder: Math.max(0, Math.min(10000, Number(body.displayOrder || 0))),
      enabled: body.enabled !== false,
      featured: Boolean(body.featured),
      trending: Boolean(body.trending),
      createdAt: FieldValue.serverTimestamp(),
      updatedAt: FieldValue.serverTimestamp()
    };

    await getAdminDb().collection("institutions").doc(docId).set(payload);
    return NextResponse.json({ id: docId, ok: true }, { status: 201 });
  } catch (err) {
    const message = err instanceof Error ? err.message : "Error";
    const status = message === "FORBIDDEN" ? 403 : message === "UNAUTHORIZED" ? 401 : 500;
    return NextResponse.json({ error: message }, { status });
  }
}
