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

    const updates: Record<string, unknown> = {
      updatedAt: FieldValue.serverTimestamp()
    };
    if (body.name !== undefined) updates.name = String(body.name).slice(0, 100);
    if (body.description !== undefined) updates.description = String(body.description).slice(0, 300);
    if (body.websiteUrl !== undefined) {
      const url = String(body.websiteUrl).trim();
      if (!url.startsWith("https://")) {
        return NextResponse.json({ error: "websiteUrl must start with https://" }, { status: 400 });
      }
      updates.websiteUrl = url.slice(0, 1000);
    }
    if (body.customTitle !== undefined) updates.customTitle = String(body.customTitle).slice(0, 100);
    if (body.logoUrl !== undefined) updates.logoUrl = String(body.logoUrl).slice(0, 1000);
    if (body.logoKey !== undefined) updates.logoKey = String(body.logoKey).slice(0, 60);
    if (body.categoryId !== undefined) updates.categoryId = String(body.categoryId).slice(0, 128);
    if (body.categoryName !== undefined) updates.categoryName = String(body.categoryName).slice(0, 80);
    if (body.tagline !== undefined) updates.tagline = String(body.tagline).slice(0, 160);
    if (Array.isArray(body.highlights)) {
      updates.highlights = body.highlights.slice(0, 6).map((x: unknown) => String(x));
    }
    if (body.displayOrder !== undefined) {
      updates.displayOrder = Math.max(0, Math.min(10000, Number(body.displayOrder)));
    }
    if (body.enabled !== undefined) updates.enabled = Boolean(body.enabled);
    if (body.featured !== undefined) updates.featured = Boolean(body.featured);
    if (body.trending !== undefined) updates.trending = Boolean(body.trending);

    await getAdminDb().collection("institutions").doc(id).update(updates);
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
    await getAdminDb().collection("institutions").doc(id).delete();
    return NextResponse.json({ ok: true });
  } catch (err) {
    const message = err instanceof Error ? err.message : "Error";
    const status = message === "FORBIDDEN" ? 403 : message === "UNAUTHORIZED" ? 401 : 500;
    return NextResponse.json({ error: message }, { status });
  }
}
