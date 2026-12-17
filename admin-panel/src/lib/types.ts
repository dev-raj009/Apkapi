export interface InstitutionDto {
  id: string;
  name: string;
  description: string;
  websiteUrl: string;
  customTitle: string;
  logoUrl?: string;
  logoKey?: string;
  categoryId: string;
  categoryName?: string;
  tagline?: string;
  highlights?: string[];
  displayOrder: number;
  enabled: boolean;
  featured: boolean;
  trending: boolean;
  createdAt?: string | null;
  updatedAt?: string | null;
}

export interface CategoryDto {
  id: string;
  name: string;
  description?: string;
  iconKey?: string;
  displayOrder: number;
  enabled: boolean;
}

export interface NotificationDto {
  id: string;
  title: string;
  description: string;
  type: "course" | "exam" | "tip" | "announcement";
  destinationUrl?: string;
  institutionId?: string;
  enabled: boolean;
  createdAt?: string | null;
}

export interface PopupSettingsDto {
  id: "whatsapp" | "telegram";
  enabled: boolean;
  heading: string;
  description: string;
  primaryButtonText: string;
  secondaryButtonText: string;
  destinationUrl: string;
  frequency: "first_launch" | "every_session" | "always";
}

export interface AppSettingsDto {
  appName: string;
  tagline: string;
  logoUrl?: string;
  splashSoundEnabled: boolean;
  primaryColorHex: string;
  accentColorHex: string;
  telegramUrl: string;
  whatsappUrl: string;
  contactEmail: string;
  privacyPolicyUrl?: string;
  termsUrl?: string;
  aboutDescription?: string;
  bannerTitle?: string;
  bannerSubtitle?: string;
}
