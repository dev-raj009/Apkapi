import { FieldValue } from "firebase-admin/firestore";
import { NextRequest, NextResponse } from "next/server";
import { getAdminDb, verifyAdminRequest } from "@/lib/firebase-admin";

export async function GET(req: NextRequest) {
  try {
    await verifyAdminRequest(req);
    const snap = await getAdminDb().collection("categories").get();
    const categories = snap.docs
      .map((d) => ({ id: d.id, ...d.data() }))
      .sort((a: Record<string, unknown>, b: Record<string, unknown>) =>
        Number(a.displayOrder || 0) - Number(b.displayOrder || 0)
      );
    return NextResponse.json({ categories });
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
    if (!name) {
      return NextResponse.json({ error: "Category name required" }, { status: 400 });
    }
    const id =
      String(body.id || "")
        .trim()
        .replace(/[^a-zA-Z0-9_-]/g, "_") ||
      name.toLowerCase().replace(/[^a-z0-9]+/g, "_");

    await getAdminDb().collection("categories").doc(id).set({
      name: name.slice(0, 80),
      description: String(body.description || "").slice(0, 240),
      iconKey: String(body.iconKey || "general").slice(0, 60),
      displayOrder: Math.max(0, Math.min(10000, Number(body.displayOrder || 0))),
      enabled: body.enabled !== false,
      createdAt: FieldValue.serverTimestamp(),
      updatedAt: FieldValue.serverTimestamp()
    });
    return NextResponse.json({ id, ok: true }, { status: 201 });
  } catch (err) {
    const message = err instanceof Error ? err.message : "Error";
    const status = message === "FORBIDDEN" ? 403 : message === "UNAUTHORIZED" ? 401 : 500;
    return NextResponse.json({ error: message }, { status });
  }
}
