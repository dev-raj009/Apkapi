import { FieldValue } from "firebase-admin/firestore";
import { NextRequest, NextResponse } from "next/server";
import { getAdminDb, verifyAdminRequest } from "@/lib/firebase-admin";

export async function POST(req: NextRequest) {
  try {
    await verifyAdminRequest(req);
    const db = getAdminDb();
    const now = FieldValue.serverTimestamp();

    const categories = [
      { id: "jee_neet", name: "JEE & NEET", description: "Engineering and medical entrance preparation", iconKey: "science", displayOrder: 1, enabled: true },
      { id: "upsc", name: "UPSC & PCS", description: "Civil services & state administrative exams", iconKey: "upsc", displayOrder: 2, enabled: true },
      { id: "ssc_banking", name: "SSC & Banking", description: "Government, railway, and banking exams", iconKey: "ssc", displayOrder: 3, enabled: true },
      { id: "foundation", name: "Boards & Foundation", description: "Class 6-12 NCERT & Olympiads", iconKey: "foundation", displayOrder: 4, enabled: true }
    ];

    for (const c of categories) {
      const { id, ...data } = c;
      await db.collection("categories").doc(id).set({ ...data, createdAt: now, updatedAt: now }, { merge: true });
    }

    const institutions = [
      {
        id: "physics_wallah",
        name: "Physics Wallah",
        description: "Best Study Material",
        websiteUrl: "https://www.pw.live",
        customTitle: "Physics Wallah Courses",
        logoKey: "pw",
        categoryId: "jee_neet",
        categoryName: "JEE & NEET",
        tagline: "Learn. Prepare. Succeed.",
        highlights: ["JEE / NEET / UPSC", "Live Classes", "Recorded Lectures"],
        displayOrder: 1,
        enabled: true,
        featured: true,
        trending: true
      },
      {
        id: "unacademy",
        name: "Unacademy",
        description: "Crack Exams Easily",
        websiteUrl: "https://unacademy.com",
        customTitle: "Unacademy Live Classes",
        logoKey: "unacademy",
        categoryId: "upsc",
        categoryName: "UPSC & PCS",
        tagline: "Let's Crack It!",
        highlights: ["Top Educators", "Interactive Live Classes", "Structured Batches"],
        displayOrder: 2,
        enabled: true,
        featured: true,
        trending: true
      },
      {
        id: "study_iq",
        name: "Study IQ",
        description: "Smart Study Plan",
        websiteUrl: "https://www.studyiq.com",
        customTitle: "Study IQ Courses",
        logoKey: "studyiq",
        categoryId: "upsc",
        categoryName: "UPSC & PCS",
        tagline: "Smart Preparation for Competitive Exams",
        highlights: ["Current Affairs Daily", "UPSC & State PCS", "PDF Notes"],
        displayOrder: 3,
        enabled: true,
        featured: true,
        trending: true
      },
      {
        id: "drishti_ias",
        name: "Drishti IAS",
        description: "UPSC Preparation",
        websiteUrl: "https://www.drishtiias.com",
        customTitle: "Drishti IAS Portal",
        logoKey: "drishti",
        categoryId: "upsc",
        categoryName: "UPSC & PCS",
        tagline: "Trusted Guidance for Civil Services",
        highlights: ["Mains Test Series", "Editorial Analysis", "Hindi & English"],
        displayOrder: 4,
        enabled: true,
        featured: true,
        trending: false
      },
      {
        id: "careerwill",
        name: "Careerwill",
        description: "SSC & Govt Exams",
        websiteUrl: "https://www.careerwill.com",
        customTitle: "Careerwill Learning",
        logoKey: "careerwill",
        categoryId: "ssc_banking",
        categoryName: "SSC & Banking",
        tagline: "Quality Coaching for Government Jobs",
        highlights: ["SSC CGL / CHSL", "Maths & Reasoning", "Mock Tests"],
        displayOrder: 5,
        enabled: true,
        featured: true,
        trending: true
      },
      {
        id: "khan_global_studies",
        name: "Khan Global Studies",
        description: "GS & Foundation",
        websiteUrl: "https://www.khanglobalstudies.com",
        customTitle: "Khan Global Studies",
        logoKey: "kgs",
        categoryId: "foundation",
        categoryName: "Boards & Foundation",
        tagline: "Accessible & Affordable Quality Education",
        highlights: ["General Studies", "NDA / CDS / BPSC", "Concept Clarity"],
        displayOrder: 6,
        enabled: true,
        featured: true,
        trending: false
      }
    ];

    for (const inst of institutions) {
      const { id, ...data } = inst;
      await db.collection("institutions").doc(id).set({ ...data, createdAt: now, updatedAt: now }, { merge: true });
    }

    await db.collection("app_settings").doc("global").set(
      {
        appName: "Free Study",
        tagline: "LEARN • PREPARE • GROW",
        splashSoundEnabled: true,
        primaryColorHex: "#542A18",
        accentColorHex: "#F3B52C",
        telegramUrl: "https://t.me/freestudy_official",
        whatsappUrl: "https://whatsapp.com/channel/freestudy",
        contactEmail: "support@freestudy.codxraj.site",
        privacyPolicyUrl: "https://freestudy.codxraj.site/privacy",
        termsUrl: "https://freestudy.codxraj.site/terms",
        aboutDescription: "A premium education app for students. Get the best study resources, courses and updates in one place.",
        bannerTitle: "Study Smart",
        bannerSubtitle: "Achieve More",
        updatedAt: now
      },
      { merge: true }
    );

    await db.collection("popup_settings").doc("whatsapp").set({
      enabled: true,
      heading: "Join Our WhatsApp Channel",
      description: "Get Latest Updates, Study Material & Offers!",
      primaryButtonText: "Join WhatsApp Channel",
      secondaryButtonText: "Maybe Later",
      destinationUrl: "https://whatsapp.com/channel/freestudy",
      frequency: "first_launch",
      updatedAt: now
    });

    await db.collection("popup_settings").doc("telegram").set({
      enabled: true,
      heading: "Join Our Telegram Channel",
      description: "Get important updates and the latest study resources.",
      primaryButtonText: "Join Telegram Channel",
      secondaryButtonText: "Continue to App",
      destinationUrl: "https://t.me/freestudy_official",
      frequency: "always",
      updatedAt: now
    });

    return NextResponse.json({ ok: true, seeded: institutions.length });
  } catch (err) {
    const message = err instanceof Error ? err.message : "Error";
    const status = message === "FORBIDDEN" ? 403 : message === "UNAUTHORIZED" ? 401 : 500;
    return NextResponse.json({ error: message }, { status });
  }
}
