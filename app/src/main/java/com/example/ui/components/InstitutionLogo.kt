package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.ui.theme.CardCream
import com.example.ui.theme.DividerCream
import com.example.ui.theme.GoldenAccent
import com.example.ui.theme.PrimaryCoffee

@Composable
fun InstitutionLogo(
    name: String,
    logoUrl: String,
    logoKey: String,
    size: Dp,
    circular: Boolean = true,
    modifier: Modifier = Modifier
) {
    val shape = if (circular) CircleShape else RoundedCornerShape(14.dp)

    Surface(
        modifier = modifier.size(size),
        shape = shape,
        color = CardCream,
        border = BorderStroke(1.dp, DividerCream),
        shadowElevation = 2.dp
    ) {
        if (logoUrl.startsWith("https://")) {
            AsyncImage(
                model = logoUrl,
                contentDescription = "$name logo",
                modifier = Modifier
                    .fillMaxSize()
                    .clip(shape),
                contentScale = ContentScale.Crop
            )
        } else {
            val badgeStyle = resolveBadgeStyle(logoKey, name)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(4.dp)
                    .clip(if (circular) CircleShape else RoundedCornerShape(10.dp))
                    .background(badgeStyle.background),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = badgeStyle.monogram,
                        color = badgeStyle.foreground,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = (size.value * 0.30f).sp,
                        lineHeight = (size.value * 0.32f).sp
                    )
                    if (badgeStyle.subLabel.isNotEmpty() && size >= 52.dp) {
                        Text(
                            text = badgeStyle.subLabel,
                            color = badgeStyle.accent,
                            fontWeight = FontWeight.Bold,
                            fontSize = (size.value * 0.13f).sp,
                            lineHeight = (size.value * 0.14f).sp
                        )
                    }
                }
            }
        }
    }
}

private data class BadgeVisual(
    val monogram: String,
    val subLabel: String,
    val background: Brush,
    val foreground: Color,
    val accent: Color
)

private fun resolveBadgeStyle(logoKey: String, name: String): BadgeVisual {
    return when (logoKey.lowercase()) {
        "pw" -> BadgeVisual(
            monogram = "PW",
            subLabel = "",
            background = Brush.linearGradient(listOf(Color(0xFF141414), Color(0xFF2B2B2B))),
            foreground = Color.White,
            accent = GoldenAccent
        )
        "unacademy" -> BadgeVisual(
            monogram = "U",
            subLabel = "LIVE",
            background = Brush.linearGradient(listOf(Color(0xFF0EA5E9), Color(0xFF10B981))),
            foreground = Color.White,
            accent = Color.White
        )
        "studyiq" -> BadgeVisual(
            monogram = "IQ",
            subLabel = "STUDY",
            background = Brush.linearGradient(listOf(Color(0xFF1D4ED8), Color(0xFF3B82F6))),
            foreground = Color.White,
            accent = GoldenAccent
        )
        "drishti" -> BadgeVisual(
            monogram = "d",
            subLabel = "IAS",
            background = Brush.linearGradient(listOf(Color(0xFF18181B), Color(0xFF3F3F46))),
            foreground = Color.White,
            accent = Color(0xFFF87171)
        )
        "careerwill" -> BadgeVisual(
            monogram = "CW",
            subLabel = "APP",
            background = Brush.linearGradient(listOf(Color(0xFF0284C7), Color(0xFF0369A1))),
            foreground = Color.White,
            accent = GoldenAccent
        )
        "kgs" -> BadgeVisual(
            monogram = "KGS",
            subLabel = "",
            background = Brush.linearGradient(listOf(Color(0xFF991B1B), Color(0xFFDC2626))),
            foreground = Color.White,
            accent = GoldenAccent
        )
        else -> {
            val initials = name.split(" ")
                .filter { it.isNotBlank() }
                .take(2)
                .joinToString("") { it.first().uppercaseChar().toString() }
                .ifEmpty { "FS" }
            BadgeVisual(
                monogram = initials,
                subLabel = "",
                background = Brush.linearGradient(listOf(PrimaryCoffee, Color(0xFF7A3E24))),
                foreground = Color.White,
                accent = GoldenAccent
            )
        }
    }
}
