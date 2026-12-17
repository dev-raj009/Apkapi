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
    if (body.title !== undefined) updates.title = String(body.title).slice(0, 120);
    if (body.description !== undefined) updates.description = String(body.description).slice(0, 500);
    if (body.type !== undefined) updates.type = String(body.type);
    if (body.destinationUrl !== undefined) updates.destinationUrl = String(body.destinationUrl).slice(0, 1000);
    if (body.institutionId !== undefined) updates.institutionId = String(body.institutionId).slice(0, 128);
    if (body.enabled !== undefined) updates.enabled = Boolean(body.enabled);
    await getAdminDb().collection("notifications").doc(id).update(updates);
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
    await getAdminDb().collection("notifications").doc(id).delete();
    return NextResponse.json({ ok: true });
  } catch (err) {
    const message = err instanceof Error ? err.message : "Error";
    const status = message === "FORBIDDEN" ? 403 : message === "UNAUTHORIZED" ? 401 : 500;
    return NextResponse.json({ error: message }, { status });
  }
}
