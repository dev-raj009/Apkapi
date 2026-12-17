"use client";

import React, { useCallback, useEffect, useState } from "react";
import { onAuthStateChanged, signInWithPopup, signOut, User } from "firebase/auth";
import {
  Bell,
  Building2,
  Database,
  FolderKanban,
  LayoutDashboard,
  LogOut,
  Megaphone,
  Plus,
  RefreshCw,
  Send,
  Settings,
  Star,
  Trash2
} from "lucide-react";
import { clientAuth, googleProvider } from "@/lib/firebase-client";
import type {
  AppSettingsDto,
  CategoryDto,
  InstitutionDto,
  NotificationDto,
  PopupSettingsDto
} from "@/lib/types";

type TabId = "dashboard" | "institutions" | "categories" | "popups" | "notifications" | "settings";

interface DashboardStats {
  totalInstitutions: number;
  activeInstitutions: number;
  totalCategories: number;
  totalNotifications: number;
  activeNotifications: number;
  totalFavorites: number;
  recentUpdates: Array<{
    id: string;
    title: string;
    description: string;
    type: string;
    enabled: boolean;
    createdAt: string | null;
  }>;
}

export default function AdminDashboardPage() {
  const [user, setUser] = useState<User | null>(null);
  const [authReady, setAuthReady] = useState(false);
  const [activeTab, setActiveTab] = useState<TabId>("dashboard");
  const [busy, setBusy] = useState(false);
  const [statusMsg, setStatusMsg] = useState<string | null>(null);
  const [errorMsg, setErrorMsg] = useState<string | null>(null);

  const [stats, setStats] = useState<DashboardStats | null>(null);
  const [institutions, setInstitutions] = useState<InstitutionDto[]>([]);
  const [categories, setCategories] = useState<CategoryDto[]>([]);
  const [notifications, setNotifications] = useState<NotificationDto[]>([]);
  const [waPopup, setWaPopup] = useState<PopupSettingsDto>({
    id: "whatsapp",
    enabled: true,
    heading: "Join Our WhatsApp Channel",
    description: "Get Latest Updates, Study Material & Offers!",
    primaryButtonText: "Join WhatsApp Channel",
    secondaryButtonText: "Maybe Later",
    destinationUrl: "https://whatsapp.com/channel/freestudy",
    frequency: "first_launch"
  });
  const [tgPopup, setTgPopup] = useState<PopupSettingsDto>({
    id: "telegram",
    enabled: true,
    heading: "Join Our Telegram Channel",
    description: "Get important updates and the latest study resources.",
    primaryButtonText: "Join Telegram Channel",
    secondaryButtonText: "Continue to App",
    destinationUrl: "https://t.me/freestudy_official",
    frequency: "always"
  });
  const [appSettings, setAppSettings] = useState<AppSettingsDto>({
    appName: "Free Study",
    tagline: "LEARN • PREPARE • GROW",
    logoUrl: "",
    splashSoundEnabled: true,
    primaryColorHex: "#542A18",
    accentColorHex: "#F3B52C",
    telegramUrl: "https://t.me/freestudy_official",
    whatsappUrl: "https://whatsapp.com/channel/freestudy",
    contactEmail: "support@freestudy.codxraj.site",
    privacyPolicyUrl: "https://freestudy.codxraj.site/privacy",
    termsUrl: "https://freestudy.codxraj.site/terms",
    aboutDescription:
      "A premium education app for students. Get the best study resources, courses and updates in one place.",
    bannerTitle: "Study Smart",
    bannerSubtitle: "Achieve More"
  });

  // Institution Editor Form State
  const [editingInstId, setEditingInstId] = useState<string | null>(null);
  const [instForm, setInstForm] = useState({
    name: "",
    description: "",
    websiteUrl: "https://",
    customTitle: "",
    logoUrl: "",
    logoKey: "",
    categoryId: "jee_neet",
    categoryName: "JEE & NEET",
    tagline: "Learn. Prepare. Succeed.",
    highlightsText: "Live Classes, Recorded Lectures, Study Notes",
    displayOrder: 1,
    enabled: true,
    featured: true,
    trending: false
  });

  // Category Form State
  const [catForm, setCatForm] = useState({ name: "", description: "", iconKey: "science", displayOrder: 1 });

  // Notification Form State
  const [notifForm, setNotifForm] = useState({
    title: "",
    description: "",
    type: "course" as "course" | "exam" | "tip" | "announcement",
    destinationUrl: "",
    institutionId: "",
    sendPush: true
  });

  useEffect(() => {
    const unsub = onAuthStateChanged(clientAuth, (u) => {
      setUser(u);
      setAuthReady(true);
    });
    return () => unsub();
  }, []);

  const authFetch = useCallback(
    async (url: string, options: RequestInit = {}) => {
      const currentUser = clientAuth.currentUser;
      if (!currentUser) throw new Error("Not signed in");
      const token = await currentUser.getIdToken();
      const res = await fetch(url, {
        ...options,
        headers: {
          "Content-Type": "application/json",
          Authorization: `Bearer ${token}`,
          ...(options.headers || {})
        }
      });
      const json = await res.json();
      if (!res.ok) {
        throw new Error(json.error || `Request failed (${res.status})`);
      }
      return json;
    },
    []
  );

  const loadAllData = useCallback(async () => {
    if (!clientAuth.currentUser) return;
    setBusy(true);
    setErrorMsg(null);
    try {
      const [dashData, instData, catData, notifData, popupData, settingsData] = await Promise.all([
        authFetch("/api/dashboard"),
        authFetch("/api/institutions"),
        authFetch("/api/categories"),
        authFetch("/api/notifications"),
        authFetch("/api/popups"),
        authFetch("/api/settings")
      ]);
      setStats(dashData);
      setInstitutions(instData.institutions || []);
      setCategories(catData.categories || []);
      setNotifications(notifData.notifications || []);
      if (popupData.whatsapp) setWaPopup({ ...popupData.whatsapp, id: "whatsapp" });
      if (popupData.telegram) setTgPopup({ ...popupData.telegram, id: "telegram" });
      if (settingsData.settings) setAppSettings((prev) => ({ ...prev, ...settingsData.settings }));
    } catch (err) {
      setErrorMsg(err instanceof Error ? err.message : "Failed to load admin data");
    } finally {
      setBusy(false);
    }
  }, [authFetch]);

  useEffect(() => {
    if (user) {
      loadAllData();
    }
  }, [user, loadAllData]);

  const handleSignIn = async () => {
    setErrorMsg(null);
    try {
      await signInWithPopup(clientAuth, googleProvider);
    } catch (err) {
      setErrorMsg(err instanceof Error ? err.message : "Sign-in failed");
    }
  };

  const handleSeedDatabase = async () => {
    setBusy(true);
    setErrorMsg(null);
    try {
      await authFetch("/api/seed", { method: "POST" });
      setStatusMsg("Default institutions, categories, popups, and settings seeded to Firestore!");
      await loadAllData();
    } catch (err) {
      setErrorMsg(err instanceof Error ? err.message : "Seed failed");
    } finally {
      setBusy(false);
    }
  };

  const handleSaveInstitution = async (e: React.FormEvent) => {
    e.preventDefault();
    setBusy(true);
    setErrorMsg(null);
    try {
      const selectedCat = categories.find((c) => c.id === instForm.categoryId);
      const body = {
        ...instForm,
        categoryName: selectedCat?.name || instForm.categoryName,
        highlights: instForm.highlightsText
          .split(",")
          .map((s) => s.trim())
          .filter(Boolean)
          .slice(0, 6)
      };
      if (editingInstId) {
        await authFetch(`/api/institutions/${editingInstId}`, {
          method: "PATCH",
          body: JSON.stringify(body)
        });
        setStatusMsg("Institution updated!");
      } else {
        await authFetch("/api/institutions", {
          method: "POST",
          body: JSON.stringify(body)
        });
        setStatusMsg("Institution created!");
      }
      setEditingInstId(null);
      setInstForm({
        name: "",
        description: "",
        websiteUrl: "https://",
        customTitle: "",
        logoUrl: "",
        logoKey: "",
        categoryId: categories[0]?.id || "jee_neet",
        categoryName: categories[0]?.name || "JEE & NEET",
        tagline: "Learn. Prepare. Succeed.",
        highlightsText: "Live Classes, Recorded Lectures, Study Notes",
        displayOrder: institutions.length + 1,
        enabled: true,
        featured: true,
        trending: false
      });
      await loadAllData();
    } catch (err) {
      setErrorMsg(err instanceof Error ? err.message : "Failed to save institution");
    } finally {
      setBusy(false);
    }
  };

  const toggleInstFlag = async (inst: InstitutionDto, field: "enabled" | "featured" | "trending") => {
    try {
      await authFetch(`/api/institutions/${inst.id}`, {
        method: "PATCH",
        body: JSON.stringify({ [field]: !inst[field] })
      });
      await loadAllData();
    } catch (err) {
      setErrorMsg(err instanceof Error ? err.message : "Update failed");
    }
  };

  const deleteInstitution = async (id: string) => {
    try {
      await authFetch(`/api/institutions/${id}`, { method: "DELETE" });
      setStatusMsg("Institution deleted");
      await loadAllData();
    } catch (err) {
      setErrorMsg(err instanceof Error ? err.message : "Delete failed");
    }
  };

  const handleSaveCategory = async (e: React.FormEvent) => {
    e.preventDefault();
    try {
      await authFetch("/api/categories", {
        method: "POST",
        body: JSON.stringify(catForm)
      });
      setCatForm({ name: "", description: "", iconKey: "science", displayOrder: categories.length + 1 });
      setStatusMsg("Category added!");
      await loadAllData();
    } catch (err) {
      setErrorMsg(err instanceof Error ? err.message : "Failed to add category");
    }
  };

  const handleSavePopup = async (popup: PopupSettingsDto) => {
    try {
      await authFetch("/api/popups", { method: "PUT", body: JSON.stringify(popup) });
      setStatusMsg(`${popup.id === "whatsapp" ? "WhatsApp" : "Telegram"} popup updated!`);
      await loadAllData();
    } catch (err) {
      setErrorMsg(err instanceof Error ? err.message : "Failed to update popup");
    }
  };

  const handleCreateNotification = async (e: React.FormEvent) => {
    e.preventDefault();
    try {
      const res = await authFetch("/api/notifications", {
        method: "POST",
        body: JSON.stringify(notifForm)
      });
      setNotifForm({
        title: "",
        description: "",
        type: "course",
        destinationUrl: "",
        institutionId: "",
        sendPush: true
      });
      setStatusMsg(res.pushSent ? "Notification created & push sent!" : "Notification published!");
      await loadAllData();
    } catch (err) {
      setErrorMsg(err instanceof Error ? err.message : "Failed to publish notification");
    }
  };

  const handleSaveAppSettings = async (e: React.FormEvent) => {
    e.preventDefault();
    try {
      await authFetch("/api/settings", { method: "PUT", body: JSON.stringify(appSettings) });
      setStatusMsg("App settings updated!");
      await loadAllData();
    } catch (err) {
      setErrorMsg(err instanceof Error ? err.message : "Failed to save settings");
    }
  };

  if (!authReady) {
    return (
      <div className="flex min-h-screen items-center justify-center bg-[#32180F] text-[#FFF5E8]">
        Loading Free Study Console...
      </div>
    );
  }

  if (!user) {
    return (
      <div className="flex min-h-screen items-center justify-center bg-gradient-to-b from-[#24130D] to-[#542A18] p-6">
        <div className="w-full max-w-md rounded-3xl bg-[#FFF5E8] p-8 text-center shadow-2xl">
          <div className="mx-auto mb-4 flex h-16 w-16 items-center justify-center rounded-2xl bg-[#32180F] text-[#F3B52C] text-2xl font-extrabold">
            FS
          </div>
          <h1 className="text-2xl font-bold text-[#28170F]">Free Study Admin Panel</h1>
          <p className="mt-2 text-sm text-[#806B5A]">
            Sign in with your authorized Administrator Google Account to manage institutions,
            popups, notifications, and app configuration.
          </p>
          {errorMsg && (
            <p className="mt-4 rounded-xl bg-red-100 p-3 text-xs text-red-700">{errorMsg}</p>
          )}
          <button
            onClick={handleSignIn}
            className="mt-6 w-full rounded-2xl bg-[#542A18] px-6 py-3.5 text-sm font-bold text-white shadow-md transition hover:bg-[#32180F]"
          >
            Sign in with Google
          </button>
        </div>
      </div>
    );
  }

  const navItems: Array<{ id: TabId; label: string; icon: React.ReactNode }> = [
    { id: "dashboard", label: "Dashboard", icon: <LayoutDashboard className="h-4 w-4" /> },
    { id: "institutions", label: "Institutions", icon: <Building2 className="h-4 w-4" /> },
    { id: "categories", label: "Categories", icon: <FolderKanban className="h-4 w-4" /> },
    { id: "popups", label: "Popups", icon: <Megaphone className="h-4 w-4" /> },
    { id: "notifications", label: "Notifications", icon: <Bell className="h-4 w-4" /> },
    { id: "settings", label: "App Settings", icon: <Settings className="h-4 w-4" /> }
  ];

  return (
    <div className="flex min-h-screen flex-col md:flex-row bg-[#FFF5E8]">
      {/* Sidebar */}
      <aside className="w-full md:w-64 bg-[#32180F] text-[#FFF5E8] flex flex-col">
        <div className="p-6 border-b border-[#542A18]">
          <h1 className="text-xl font-extrabold tracking-tight">
            Free <span className="text-[#F3B52C]">Study</span>
          </h1>
          <p className="text-xs text-[#E9D9C6]/80 mt-1">Admin Console & API</p>
        </div>
        <nav className="flex-1 p-3 space-y-1">
          {navItems.map((item) => (
            <button
              key={item.id}
              onClick={() => setActiveTab(item.id)}
              className={`w-full flex items-center gap-3 px-4 py-2.5 rounded-xl text-sm font-medium transition ${
                activeTab === item.id
                  ? "bg-[#F3B52C] text-[#24130D] font-bold"
                  : "text-[#FFF5E8]/85 hover:bg-[#542A18]"
              }`}
            >
              {item.icon}
              {item.label}
            </button>
          ))}
        </nav>
        <div className="p-4 border-t border-[#542A18] text-xs space-y-2">
          <div className="truncate text-[#E9D9C6]">{user.email}</div>
          <button
            onClick={() => signOut(clientAuth)}
            className="flex items-center gap-2 text-[#F3B52C] hover:underline font-semibold"
          >
            <LogOut className="h-4 w-4" /> Sign Out
          </button>
        </div>
      </aside>

      {/* Main Content */}
      <main className="flex-1 p-6 md:p-8 max-w-6xl">
        <div className="flex flex-wrap items-center justify-between gap-4 mb-6">
          <h2 className="text-2xl font-bold text-[#28170F] capitalize">{activeTab}</h2>
          <div className="flex items-center gap-2">
            <button
              onClick={handleSeedDatabase}
              disabled={busy}
              className="inline-flex items-center gap-2 rounded-xl bg-[#F3B52C] px-4 py-2 text-xs font-bold text-[#24130D] hover:brightness-95"
            >
              <Database className="h-4 w-4" /> Seed Initial Data
            </button>
            <button
              onClick={loadAllData}
              disabled={busy}
              className="inline-flex items-center gap-2 rounded-xl bg-[#542A18] px-4 py-2 text-xs font-bold text-white hover:bg-[#32180F]"
            >
              <RefreshCw className={`h-4 w-4 ${busy ? "animate-spin" : ""}`} /> Refresh
            </button>
          </div>
        </div>

        {statusMsg && (
          <div className="mb-4 rounded-xl bg-emerald-100 border border-emerald-300 px-4 py-3 text-sm text-emerald-900">
            {statusMsg}
          </div>
        )}
        {errorMsg && (
          <div className="mb-4 rounded-xl bg-red-100 border border-red-300 px-4 py-3 text-sm text-red-900">
            {errorMsg}
          </div>
        )}

        {activeTab === "dashboard" && (
          <div className="space-y-6">
            <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
              {[
                { label: "Total Institutions", val: stats?.totalInstitutions ?? institutions.length },
                { label: "Active Institutions", val: stats?.activeInstitutions ?? 0 },
                { label: "Total Categories", val: stats?.totalCategories ?? categories.length },
                { label: "Active Notifications", val: stats?.activeNotifications ?? 0 }
              ].map((card) => (
                <div
                  key={card.label}
                  className="rounded-2xl bg-[#FFFAF3] border border-[#E9D9C6] p-5 shadow-sm"
                >
                  <p className="text-xs font-semibold uppercase tracking-wide text-[#806B5A]">
                    {card.label}
                  </p>
                  <p className="mt-2 text-3xl font-extrabold text-[#542A18]">{card.val}</p>
                </div>
              ))}
            </div>

            <div className="rounded-2xl bg-[#FFFAF3] border border-[#E9D9C6] p-6">
              <h3 className="text-lg font-bold text-[#28170F] mb-3">Recent Updates & API Endpoints</h3>
              <p className="text-xs text-[#806B5A] mb-4">
                Public Android/Web Bootstrap Endpoint:{" "}
                <code className="bg-[#FFF5E8] px-2 py-1 rounded text-[#542A18] font-semibold">
                  GET /api/public/bootstrap
                </code>
              </p>
              <div className="space-y-2">
                {(stats?.recentUpdates || []).map((u) => (
                  <div
                    key={u.id}
                    className="flex items-center justify-between rounded-xl bg-[#FFF5E8] px-4 py-3 border border-[#E9D9C6]"
                  >
                    <div>
                      <p className="font-semibold text-sm text-[#28170F]">{u.title}</p>
                      <p className="text-xs text-[#806B5A]">{u.description}</p>
                    </div>
                    <span className="text-xs font-bold uppercase px-2.5 py-1 rounded-full bg-[#542A18] text-white">
                      {u.type}
                    </span>
                  </div>
                ))}
              </div>
            </div>
          </div>
        )}

        {activeTab === "institutions" && (
          <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
            <form
              onSubmit={handleSaveInstitution}
              className="rounded-2xl bg-[#FFFAF3] border border-[#E9D9C6] p-5 space-y-3 h-fit"
            >
              <h3 className="font-bold text-lg text-[#28170F]">
                {editingInstId ? "Edit Institution" : "Add Institution"}
              </h3>
              <input
                required
                placeholder="Institution Name (e.g. Physics Wallah)"
                value={instForm.name}
                onChange={(e) => setInstForm({ ...instForm, name: e.target.value })}
                className="w-full rounded-xl border border-[#E9D9C6] bg-white px-3 py-2 text-sm"
              />
              <input
                required
                placeholder="Custom WebView Title"
                value={instForm.customTitle}
                onChange={(e) => setInstForm({ ...instForm, customTitle: e.target.value })}
                className="w-full rounded-xl border border-[#E9D9C6] bg-white px-3 py-2 text-sm"
              />
              <input
                required
                placeholder="Website URL (https://...)"
                value={instForm.websiteUrl}
                onChange={(e) => setInstForm({ ...instForm, websiteUrl: e.target.value })}
                className="w-full rounded-xl border border-[#E9D9C6] bg-white px-3 py-2 text-sm"
              />
              <input
                placeholder="Short Description"
                value={instForm.description}
                onChange={(e) => setInstForm({ ...instForm, description: e.target.value })}
                className="w-full rounded-xl border border-[#E9D9C6] bg-white px-3 py-2 text-sm"
              />
              <input
                placeholder="Logo URL (https://... optional)"
                value={instForm.logoUrl}
                onChange={(e) => setInstForm({ ...instForm, logoUrl: e.target.value })}
                className="w-full rounded-xl border border-[#E9D9C6] bg-white px-3 py-2 text-sm"
              />
              <select
                value={instForm.categoryId}
                onChange={(e) => setInstForm({ ...instForm, categoryId: e.target.value })}
                className="w-full rounded-xl border border-[#E9D9C6] bg-white px-3 py-2 text-sm"
              >
                {categories.map((c) => (
                  <option key={c.id} value={c.id}>
                    {c.name}
                  </option>
                ))}
              </select>
              <input
                type="number"
                placeholder="Display Order"
                value={instForm.displayOrder}
                onChange={(e) => setInstForm({ ...instForm, displayOrder: Number(e.target.value) })}
                className="w-full rounded-xl border border-[#E9D9C6] bg-white px-3 py-2 text-sm"
              />
              <input
                placeholder="Highlights (comma separated)"
                value={instForm.highlightsText}
                onChange={(e) => setInstForm({ ...instForm, highlightsText: e.target.value })}
                className="w-full rounded-xl border border-[#E9D9C6] bg-white px-3 py-2 text-sm"
              />
              <div className="flex flex-wrap gap-4 text-xs pt-1">
                <label className="flex items-center gap-1.5">
                  <input
                    type="checkbox"
                    checked={instForm.enabled}
                    onChange={(e) => setInstForm({ ...instForm, enabled: e.target.checked })}
                  />{" "}
                  Enabled
                </label>
                <label className="flex items-center gap-1.5">
                  <input
                    type="checkbox"
                    checked={instForm.featured}
                    onChange={(e) => setInstForm({ ...instForm, featured: e.target.checked })}
                  />{" "}
                  Featured
                </label>
                <label className="flex items-center gap-1.5">
                  <input
                    type="checkbox"
                    checked={instForm.trending}
                    onChange={(e) => setInstForm({ ...instForm, trending: e.target.checked })}
                  />{" "}
                  Trending
                </label>
              </div>
              <button
                type="submit"
                disabled={busy}
                className="w-full inline-flex items-center justify-center gap-2 rounded-xl bg-[#542A18] py-2.5 text-sm font-bold text-white hover:bg-[#32180F]"
              >
                <Plus className="h-4 w-4" />{" "}
                {editingInstId ? "Update Institution" : "Add Institution"}
              </button>
            </form>

            <div className="lg:col-span-2 space-y-3">
              {institutions.map((inst) => (
                <div
                  key={inst.id}
                  className="rounded-2xl bg-[#FFFAF3] border border-[#E9D9C6] p-4 flex flex-wrap items-center justify-between gap-4"
                >
                  <div>
                    <div className="flex items-center gap-2">
                      <h4 className="font-bold text-[#28170F]">{inst.name}</h4>
                      <span className="text-xs px-2 py-0.5 rounded-full bg-[#FFF5E8] border border-[#E9D9C6] text-[#542A18]">
                        #{inst.displayOrder}
                      </span>
                    </div>
                    <p className="text-xs text-[#806B5A]">
                      {inst.customTitle} • {inst.websiteUrl}
                    </p>
                  </div>
                  <div className="flex flex-wrap items-center gap-2 text-xs">
                    <button
                      onClick={() => toggleInstFlag(inst, "enabled")}
                      className={`px-3 py-1 rounded-full font-semibold ${
                        inst.enabled ? "bg-emerald-100 text-emerald-800" : "bg-gray-200 text-gray-600"
                      }`}
                    >
                      {inst.enabled ? "Active" : "Disabled"}
                    </button>
                    <button
                      onClick={() => toggleInstFlag(inst, "featured")}
                      className={`px-3 py-1 rounded-full font-semibold inline-flex items-center gap-1 ${
                        inst.featured ? "bg-amber-100 text-amber-900" : "bg-gray-100 text-gray-600"
                      }`}
                    >
                      <Star className="h-3 w-3" /> Featured
                    </button>
                    <button
                      onClick={() => {
                        setEditingInstId(inst.id);
                        setInstForm({
                          name: inst.name,
                          description: inst.description,
                          websiteUrl: inst.websiteUrl,
                          customTitle: inst.customTitle,
                          logoUrl: inst.logoUrl || "",
                          logoKey: inst.logoKey || "",
                          categoryId: inst.categoryId,
                          categoryName: inst.categoryName || "",
                          tagline: inst.tagline || "",
                          highlightsText: (inst.highlights || []).join(", "),
                          displayOrder: inst.displayOrder,
                          enabled: inst.enabled,
                          featured: inst.featured,
                          trending: inst.trending
                        });
                      }}
                      className="px-3 py-1 rounded-full bg-[#542A18] text-white font-semibold"
                    >
                      Edit
                    </button>
                    <button
                      onClick={() => deleteInstitution(inst.id)}
                      className="p-2 rounded-full text-red-600 hover:bg-red-50"
                      title="Delete"
                    >
                      <Trash2 className="h-4 w-4" />
                    </button>
                  </div>
                </div>
              ))}
            </div>
          </div>
        )}

        {activeTab === "categories" && (
          <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
            <form
              onSubmit={handleSaveCategory}
              className="rounded-2xl bg-[#FFFAF3] border border-[#E9D9C6] p-5 space-y-3 h-fit"
            >
              <h3 className="font-bold text-lg text-[#28170F]">Create Category</h3>
              <input
                required
                placeholder="Category Name"
                value={catForm.name}
                onChange={(e) => setCatForm({ ...catForm, name: e.target.value })}
                className="w-full rounded-xl border border-[#E9D9C6] bg-white px-3 py-2 text-sm"
              />
              <input
                placeholder="Description"
                value={catForm.description}
                onChange={(e) => setCatForm({ ...catForm, description: e.target.value })}
                className="w-full rounded-xl border border-[#E9D9C6] bg-white px-3 py-2 text-sm"
              />
              <button
                type="submit"
                className="w-full rounded-xl bg-[#542A18] py-2.5 text-sm font-bold text-white"
              >
                Add Category
              </button>
            </form>
            <div className="space-y-3">
              {categories.map((cat) => (
                <div
                  key={cat.id}
                  className="rounded-2xl bg-[#FFFAF3] border border-[#E9D9C6] p-4 flex items-center justify-between"
                >
                  <div>
                    <p className="font-bold text-[#28170F]">{cat.name}</p>
                    <p className="text-xs text-[#806B5A]">{cat.description}</p>
                  </div>
                  <button
                    onClick={async () => {
                      await authFetch(`/api/categories/${cat.id}`, { method: "DELETE" });
                      await loadAllData();
                    }}
                    className="p-2 text-red-600 hover:bg-red-50 rounded-full"
                  >
                    <Trash2 className="h-4 w-4" />
                  </button>
                </div>
              ))}
            </div>
          </div>
        )}

        {activeTab === "popups" && (
          <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
            {[
              { title: "WhatsApp Channel Popup", state: waPopup, setState: setWaPopup },
              { title: "Pre-Study Telegram Dialog", state: tgPopup, setState: setTgPopup }
            ].map(({ title, state, setState }) => (
              <div
                key={state.id}
                className="rounded-2xl bg-[#FFFAF3] border border-[#E9D9C6] p-5 space-y-3"
              >
                <div className="flex items-center justify-between">
                  <h3 className="font-bold text-lg text-[#28170F]">{title}</h3>
                  <label className="flex items-center gap-2 text-xs font-bold">
                    <input
                      type="checkbox"
                      checked={state.enabled}
                      onChange={(e) => setState({ ...state, enabled: e.target.checked })}
                    />
                    Enabled
                  </label>
                </div>
                <input
                  value={state.heading}
                  onChange={(e) => setState({ ...state, heading: e.target.value })}
                  placeholder="Heading"
                  className="w-full rounded-xl border border-[#E9D9C6] bg-white px-3 py-2 text-sm"
                />
                <textarea
                  value={state.description}
                  onChange={(e) => setState({ ...state, description: e.target.value })}
                  placeholder="Description"
                  rows={2}
                  className="w-full rounded-xl border border-[#E9D9C6] bg-white px-3 py-2 text-sm"
                />
                <input
                  value={state.primaryButtonText}
                  onChange={(e) => setState({ ...state, primaryButtonText: e.target.value })}
                  placeholder="Primary Button Text"
                  className="w-full rounded-xl border border-[#E9D9C6] bg-white px-3 py-2 text-sm"
                />
                <input
                  value={state.secondaryButtonText}
                  onChange={(e) => setState({ ...state, secondaryButtonText: e.target.value })}
                  placeholder="Secondary Button Text"
                  className="w-full rounded-xl border border-[#E9D9C6] bg-white px-3 py-2 text-sm"
                />
                <input
                  value={state.destinationUrl}
                  onChange={(e) => setState({ ...state, destinationUrl: e.target.value })}
                  placeholder="Official Channel URL"
                  className="w-full rounded-xl border border-[#E9D9C6] bg-white px-3 py-2 text-sm"
                />
                <select
                  value={state.frequency}
                  onChange={(e) =>
                    setState({
                      ...state,
                      frequency: e.target.value as PopupSettingsDto["frequency"]
                    })
                  }
                  className="w-full rounded-xl border border-[#E9D9C6] bg-white px-3 py-2 text-sm"
                >
                  <option value="first_launch">First Launch Only</option>
                  <option value="every_session">Every Session</option>
                  <option value="always">Always</option>
                </select>
                <button
                  onClick={() => handleSavePopup(state)}
                  className="w-full rounded-xl bg-[#542A18] py-2.5 text-sm font-bold text-white"
                >
                  Save {state.id === "whatsapp" ? "WhatsApp" : "Telegram"} Popup
                </button>
              </div>
            ))}
          </div>
        )}

        {activeTab === "notifications" && (
          <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
            <form
              onSubmit={handleCreateNotification}
              className="rounded-2xl bg-[#FFFAF3] border border-[#E9D9C6] p-5 space-y-3 h-fit"
            >
              <h3 className="font-bold text-lg text-[#28170F]">Send Notification</h3>
              <input
                required
                placeholder="Title"
                value={notifForm.title}
                onChange={(e) => setNotifForm({ ...notifForm, title: e.target.value })}
                className="w-full rounded-xl border border-[#E9D9C6] bg-white px-3 py-2 text-sm"
              />
              <textarea
                required
                placeholder="Description"
                rows={3}
                value={notifForm.description}
                onChange={(e) => setNotifForm({ ...notifForm, description: e.target.value })}
                className="w-full rounded-xl border border-[#E9D9C6] bg-white px-3 py-2 text-sm"
              />
              <select
                value={notifForm.type}
                onChange={(e) =>
                  setNotifForm({
                    ...notifForm,
                    type: e.target.value as NotificationDto["type"]
                  })
                }
                className="w-full rounded-xl border border-[#E9D9C6] bg-white px-3 py-2 text-sm"
              >
                <option value="course">Course Update</option>
                <option value="exam">Exam Update</option>
                <option value="tip">Study Tip</option>
                <option value="announcement">Announcement</option>
              </select>
              <select
                value={notifForm.institutionId}
                onChange={(e) => setNotifForm({ ...notifForm, institutionId: e.target.value })}
                className="w-full rounded-xl border border-[#E9D9C6] bg-white px-3 py-2 text-sm"
              >
                <option value="">No Linked Institution</option>
                {institutions.map((i) => (
                  <option key={i.id} value={i.id}>
                    {i.name}
                  </option>
                ))}
              </select>
              <input
                placeholder="Optional Click URL (https://...)"
                value={notifForm.destinationUrl}
                onChange={(e) => setNotifForm({ ...notifForm, destinationUrl: e.target.value })}
                className="w-full rounded-xl border border-[#E9D9C6] bg-white px-3 py-2 text-sm"
              />
              <label className="flex items-center gap-2 text-xs font-semibold">
                <input
                  type="checkbox"
                  checked={notifForm.sendPush}
                  onChange={(e) => setNotifForm({ ...notifForm, sendPush: e.target.checked })}
                />
                Broadcast Push Notification (FCM)
              </label>
              <button
                type="submit"
                className="w-full inline-flex items-center justify-center gap-2 rounded-xl bg-[#542A18] py-2.5 text-sm font-bold text-white"
              >
                <Send className="h-4 w-4" /> Publish Notification
              </button>
            </form>

            <div className="lg:col-span-2 space-y-3">
              {notifications.map((n) => (
                <div
                  key={n.id}
                  className="rounded-2xl bg-[#FFFAF3] border border-[#E9D9C6] p-4 flex items-center justify-between gap-4"
                >
                  <div>
                    <p className="font-bold text-[#28170F]">{n.title}</p>
                    <p className="text-xs text-[#806B5A]">{n.description}</p>
                  </div>
                  <button
                    onClick={async () => {
                      await authFetch(`/api/notifications/${n.id}`, { method: "DELETE" });
                      await loadAllData();
                    }}
                    className="p-2 text-red-600 hover:bg-red-50 rounded-full"
                  >
                    <Trash2 className="h-4 w-4" />
                  </button>
                </div>
              ))}
            </div>
          </div>
        )}

        {activeTab === "settings" && (
          <form
            onSubmit={handleSaveAppSettings}
            className="rounded-2xl bg-[#FFFAF3] border border-[#E9D9C6] p-6 grid grid-cols-1 md:grid-cols-2 gap-4"
          >
            <div>
              <label className="text-xs font-bold text-[#806B5A]">App Name</label>
              <input
                value={appSettings.appName}
                onChange={(e) => setAppSettings({ ...appSettings, appName: e.target.value })}
                className="mt-1 w-full rounded-xl border border-[#E9D9C6] bg-white px-3 py-2 text-sm"
              />
            </div>
            <div>
              <label className="text-xs font-bold text-[#806B5A]">Tagline</label>
              <input
                value={appSettings.tagline}
                onChange={(e) => setAppSettings({ ...appSettings, tagline: e.target.value })}
                className="mt-1 w-full rounded-xl border border-[#E9D9C6] bg-white px-3 py-2 text-sm"
              />
            </div>
            <div>
              <label className="text-xs font-bold text-[#806B5A]">Featured Banner Title</label>
              <input
                value={appSettings.bannerTitle || ""}
                onChange={(e) => setAppSettings({ ...appSettings, bannerTitle: e.target.value })}
                className="mt-1 w-full rounded-xl border border-[#E9D9C6] bg-white px-3 py-2 text-sm"
              />
            </div>
            <div>
              <label className="text-xs font-bold text-[#806B5A]">Featured Banner Subtitle</label>
              <input
                value={appSettings.bannerSubtitle || ""}
                onChange={(e) => setAppSettings({ ...appSettings, bannerSubtitle: e.target.value })}
                className="mt-1 w-full rounded-xl border border-[#E9D9C6] bg-white px-3 py-2 text-sm"
              />
            </div>
            <div>
              <label className="text-xs font-bold text-[#806B5A]">Official Telegram URL</label>
              <input
                value={appSettings.telegramUrl}
                onChange={(e) => setAppSettings({ ...appSettings, telegramUrl: e.target.value })}
                className="mt-1 w-full rounded-xl border border-[#E9D9C6] bg-white px-3 py-2 text-sm"
              />
            </div>
            <div>
              <label className="text-xs font-bold text-[#806B5A]">Official WhatsApp URL</label>
              <input
                value={appSettings.whatsappUrl}
                onChange={(e) => setAppSettings({ ...appSettings, whatsappUrl: e.target.value })}
                className="mt-1 w-full rounded-xl border border-[#E9D9C6] bg-white px-3 py-2 text-sm"
              />
            </div>
            <div>
              <label className="text-xs font-bold text-[#806B5A]">Support Email</label>
              <input
                value={appSettings.contactEmail}
                onChange={(e) => setAppSettings({ ...appSettings, contactEmail: e.target.value })}
                className="mt-1 w-full rounded-xl border border-[#E9D9C6] bg-white px-3 py-2 text-sm"
              />
            </div>
            <div>
              <label className="text-xs font-bold text-[#806B5A]">Custom App Logo URL (optional)</label>
              <input
                value={appSettings.logoUrl || ""}
                onChange={(e) => setAppSettings({ ...appSettings, logoUrl: e.target.value })}
                className="mt-1 w-full rounded-xl border border-[#E9D9C6] bg-white px-3 py-2 text-sm"
              />
            </div>
            <div className="md:col-span-2">
              <label className="text-xs font-bold text-[#806B5A]">About Description</label>
              <textarea
                rows={3}
                value={appSettings.aboutDescription || ""}
                onChange={(e) => setAppSettings({ ...appSettings, aboutDescription: e.target.value })}
                className="mt-1 w-full rounded-xl border border-[#E9D9C6] bg-white px-3 py-2 text-sm"
              />
            </div>
            <div className="md:col-span-2 flex items-center justify-between pt-2">
              <label className="flex items-center gap-2 text-sm font-semibold">
                <input
                  type="checkbox"
                  checked={appSettings.splashSoundEnabled}
                  onChange={(e) =>
                    setAppSettings({ ...appSettings, splashSoundEnabled: e.target.checked })
                  }
                />
                Default Splash Sound Enabled
              </label>
              <button
                type="submit"
                className="rounded-xl bg-[#542A18] px-6 py-2.5 text-sm font-bold text-white"
              >
                Save Global Settings
              </button>
            </div>
          </form>
        )}
      </main>
    </div>
  );
}
