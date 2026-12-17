package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

@Keep
@IgnoreExtraProperties
data class Institution(
    @DocumentId val id: String = "",
    val name: String = "",
    val description: String = "",
    val websiteUrl: String = "",
    val customTitle: String = "",
    val logoUrl: String = "",
    val logoKey: String = "",
    val categoryId: String = "",
    val categoryName: String = "",
    val tagline: String = "",
    val highlights: List<String> = emptyList(),
    val displayOrder: Long = 0L,
    val enabled: Boolean = true,
    val featured: Boolean = false,
    val trending: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Category(
    @DocumentId val id: String = "",
    val name: String = "",
    val description: String = "",
    val iconKey: String = "",
    val displayOrder: Long = 0L,
    val enabled: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String = "",
    val photoUrl: String = "",
    val appearanceMode: String = "light",
    val soundEnabled: Boolean = true,
    val notificationsEnabled: Boolean = true,
    val language: String = "en",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FavoriteItem(
    @DocumentId val id: String = "",
    val userId: String = "",
    val institutionId: String = "",
    val institutionName: String = "",
    val institutionDescription: String = "",
    val websiteUrl: String = "",
    val customTitle: String = "",
    val logoUrl: String = "",
    val logoKey: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class NotificationItem(
    @DocumentId val id: String = "",
    val title: String = "",
    val description: String = "",
    val type: String = "announcement",
    val destinationUrl: String = "",
    val institutionId: String = "",
    val enabled: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class NotificationState(
    @DocumentId val id: String = "",
    val notificationId: String = "",
    val read: Boolean = false,
    val dismissed: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

data class MergedNotification(
    val item: NotificationItem,
    val read: Boolean,
    val dismissed: Boolean
)

@Keep
@IgnoreExtraProperties
data class AppSettings(
    @DocumentId val id: String = "",
    val appName: String = "Free Study",
    val tagline: String = "LEARN • PREPARE • GROW",
    val logoUrl: String = "",
    val splashSoundEnabled: Boolean = true,
    val primaryColorHex: String = "#542A18",
    val accentColorHex: String = "#F3B52C",
    val telegramUrl: String = "https://t.me/freestudy_official",
    val whatsappUrl: String = "https://whatsapp.com/channel/freestudy",
    val contactEmail: String = "support@freestudy.codxraj.site",
    val privacyPolicyUrl: String = "https://freestudy.codxraj.site/privacy",
    val termsUrl: String = "https://freestudy.codxraj.site/terms",
    val aboutDescription: String = "A premium education app for students. Get the best study resources, courses and updates in one place.",
    val bannerTitle: String = "Study Smart",
    val bannerSubtitle: String = "Achieve More",
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PopupSettings(
    @DocumentId val id: String = "",
    val enabled: Boolean = true,
    val heading: String = "",
    val description: String = "",
    val primaryButtonText: String = "",
    val secondaryButtonText: String = "",
    val destinationUrl: String = "",
    val frequency: String = "first_launch",
    @ServerTimestamp val updatedAt: Timestamp? = null
)

data class BannerSlide(
    val title: String,
    val subtitle: String,
    val ctaText: String,
    val targetCategoryId: String
)

object DefaultSeedData {
    val defaultCategories: List<Category> = listOf(
        Category(id = "jee_neet", name = "JEE & NEET", description = "Engineering and medical entrance preparation", iconKey = "science", displayOrder = 1, enabled = true),
        Category(id = "upsc", name = "UPSC & PCS", description = "Civil services & state administrative exams", iconKey = "upsc", displayOrder = 2, enabled = true),
        Category(id = "ssc_banking", name = "SSC & Banking", description = "Government, railway, and banking exams", iconKey = "ssc", displayOrder = 3, enabled = true),
        Category(id = "foundation", name = "Boards & Foundation", description = "Class 6–12 NCERT, Olympiad & foundations", iconKey = "foundation", displayOrder = 4, enabled = true)
    )

    val defaultInstitutions: List<Institution> = listOf(
        Institution(
            id = "physics_wallah",
            name = "Physics Wallah",
            description = "Best Study Material",
            websiteUrl = "https://www.pw.live",
            customTitle = "Physics Wallah Courses",
            logoKey = "pw",
            categoryId = "jee_neet",
            categoryName = "JEE & NEET",
            tagline = "Learn. Prepare. Succeed.",
            highlights = listOf("JEE / NEET / UPSC", "Live Classes", "Recorded Lectures"),
            displayOrder = 1,
            enabled = true,
            featured = true,
            trending = true
        ),
        Institution(
            id = "unacademy",
            name = "Unacademy",
            description = "Crack Exams Easily",
            websiteUrl = "https://unacademy.com",
            customTitle = "Unacademy Live Classes",
            logoKey = "unacademy",
            categoryId = "upsc",
            categoryName = "UPSC & PCS",
            tagline = "Let's Crack It!",
            highlights = listOf("Top Educators", "Interactive Live Classes", "Structured Batches"),
            displayOrder = 2,
            enabled = true,
            featured = true,
            trending = true
        ),
        Institution(
            id = "study_iq",
            name = "Study IQ",
            description = "Smart Study Plan",
            websiteUrl = "https://www.studyiq.com",
            customTitle = "Study IQ Courses",
            logoKey = "studyiq",
            categoryId = "upsc",
            categoryName = "UPSC & PCS",
            tagline = "Smart Preparation for Competitive Exams",
            highlights = listOf("Current Affairs Daily", "UPSC & State PCS", "PDF Notes"),
            displayOrder = 3,
            enabled = true,
            featured = true,
            trending = true
        ),
        Institution(
            id = "drishti_ias",
            name = "Drishti IAS",
            description = "UPSC Preparation",
            websiteUrl = "https://www.drishtiias.com",
            customTitle = "Drishti IAS Portal",
            logoKey = "drishti",
            categoryId = "upsc",
            categoryName = "UPSC & PCS",
            tagline = "Trusted Guidance for Civil Services",
            highlights = listOf("Mains Test Series", "Editorial Analysis", "Hindi & English"),
            displayOrder = 4,
            enabled = true,
            featured = true,
            trending = false
        ),
        Institution(
            id = "careerwill",
            name = "Careerwill",
            description = "SSC & Govt Exams",
            websiteUrl = "https://www.careerwill.com",
            customTitle = "Careerwill Learning",
            logoKey = "careerwill",
            categoryId = "ssc_banking",
            categoryName = "SSC & Banking",
            tagline = "Quality Coaching for Government Jobs",
            highlights = listOf("SSC CGL / CHSL", "Maths & Reasoning", "Mock Tests"),
            displayOrder = 5,
            enabled = true,
            featured = true,
            trending = true
        ),
        Institution(
            id = "khan_global_studies",
            name = "Khan Global Studies",
            description = "GS & Foundation",
            websiteUrl = "https://www.khanglobalstudies.com",
            customTitle = "Khan Global Studies",
            logoKey = "kgs",
            categoryId = "foundation",
            categoryName = "Boards & Foundation",
            tagline = "Accessible & Affordable Quality Education",
            highlights = listOf("General Studies", "NDA / CDS / BPSC", "Concept Clarity"),
            displayOrder = 6,
            enabled = true,
            featured = true,
            trending = false
        )
    )

    val defaultNotifications: List<NotificationItem> = listOf(
        NotificationItem(
            id = "notif_pw_batches",
            title = "New Courses Added!",
            description = "Physics Wallah has added new batches for 2027.",
            type = "course",
            institutionId = "physics_wallah",
            enabled = true
        ),
        NotificationItem(
            id = "notif_exam_updates",
            title = "Exam Updates",
            description = "Check the latest exam dates and syllabus notices.",
            type = "exam",
            institutionId = "drishti_ias",
            enabled = true
        ),
        NotificationItem(
            id = "notif_study_tips",
            title = "Study Tips",
            description = "Top 10 Study Tips and structured revision plans.",
            type = "tip",
            institutionId = "study_iq",
            enabled = true
        )
    )

    val defaultAppSettings = AppSettings(id = "global")

    val defaultWhatsAppPopup = PopupSettings(
        id = "whatsapp",
        enabled = true,
        heading = "Join Our WhatsApp Channel",
        description = "Get Latest Updates, Study Material & Offers!",
        primaryButtonText = "Join WhatsApp Channel",
        secondaryButtonText = "Maybe Later",
        destinationUrl = "https://whatsapp.com/channel/freestudy",
        frequency = "first_launch"
    )

    val defaultTelegramPopup = PopupSettings(
        id = "telegram",
        enabled = true,
        heading = "Join Our Telegram Channel",
        description = "Get important updates and the latest study resources.",
        primaryButtonText = "Join Telegram Channel",
        secondaryButtonText = "Continue to App",
        destinationUrl = "https://t.me/freestudy_official",
        frequency = "always"
    )

    val bannerSlides = listOf(
        BannerSlide("Study Smart", "Achieve More", "Explore", "all"),
        BannerSlide("Top Institutions", "Free Access", "Browse", "jee_neet"),
        BannerSlide("Daily Updates", "Exam Alerts", "View Now", "upsc")
    )
}
