import { FieldValue } from "firebase-admin/firestore";
import { NextRequest, NextResponse } from "next/server";
import { getAdminDb, verifyAdminRequest } from "@/lib/firebase-admin";

export async function PATCH(
  req: NextRequest,
  context: { params: Promise<{ id: string }> }
) {
  try {
    await verifyAdminRequest(req);
    const { id } = await context.params;
    const body = await req.json();
    const updates: Record<string, unknown> = { updatedAt: FieldValue.serverTimestamp() };
    if (body.name !== undefined) updates.name = String(body.name).slice(0, 80);
    if (body.description !== undefined) updates.description = String(body.description).slice(0, 240);
    if (body.iconKey !== undefined) updates.iconKey = String(body.iconKey).slice(0, 60);
    if (body.displayOrder !== undefined) updates.displayOrder = Number(body.displayOrder);
    if (body.enabled !== undefined) updates.enabled = Boolean(body.enabled);
    await getAdminDb().collection("categories").doc(id).update(updates);
    return NextResponse.json({ ok: true });
  } catch (err) {
    const message = err instanceof Error ? err.message : "Error";
    const status = message === "FORBIDDEN" ? 403 : message === "UNAUTHORIZED" ? 401 : 500;
    return NextResponse.json({ error: message }, { status });
  }
}

export async function DELETE(
  req: NextRequest,
  context: { params: Promise<{ id: string }> }
) {
  try {
    await verifyAdminRequest(req);
    const { id } = await context.params;
    await getAdminDb().collection("categories").doc(id).delete();
    return NextResponse.json({ ok: true });
  } catch (err) {
    const message = err instanceof Error ? err.message : "Error";
    const status = message === "FORBIDDEN" ? 403 : message === "UNAUTHORIZED" ? 401 : 500;
    return NextResponse.json({ error: message }, { status });
  }
}
