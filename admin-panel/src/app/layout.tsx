import type { Metadata } from "next";
import "./globals.css";

export const metadata: Metadata = {
  title: "Free Study — Admin Panel & API",
  description: "Firebase-powered Admin Console and REST API for the Free Study Android application."
};

export default function RootLayout({
  children
}: Readonly<{
  children: React.ReactNode;
}>) {
  return (
    <html lang="en">
      <body className="min-h-screen antialiased">{children}</body>
    </html>
  );
}
