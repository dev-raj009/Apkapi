package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.PrivacyTip
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.DarkCoffee
import com.example.ui.theme.DividerCream
import com.example.ui.theme.GoldenAccent
import com.example.ui.theme.PrimaryCoffee
import com.example.ui.theme.PrimaryText
import com.example.ui.theme.SecondaryText
import com.example.ui.theme.SoftTan
import com.example.ui.theme.WarmCream
import com.example.ui.theme.WhatsAppGreen

@Composable
fun FreeStudyDrawerContent(
    currentRoute: String,
    strings: LocalizedUiStrings,
    onNavigate: (String) -> Unit,
    onJoinTelegram: () -> Unit,
    onJoinWhatsApp: () -> Unit,
    onContactUs: () -> Unit,
    onPrivacyPolicy: () -> Unit
) {
    ModalDrawerSheet(
        modifier = Modifier
            .width(300.dp)
            .fillMaxHeight(),
        drawerContainerColor = WarmCream
    ) {
        // Dark Coffee Header matching Screen 6
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(DarkCoffee)
                .statusBarsPadding()
                .padding(horizontal = 20.dp, vertical = 22.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Image(
                painter = painterResource(R.drawable.logo_free_study),
                contentDescription = "Free Study",
                modifier = Modifier
                    .size(54.dp)
                    .clip(CircleShape)
                    .border(2.dp, GoldenAccent, CircleShape),
                contentScale = ContentScale.Crop
            )
            Column {
                Text(
                    text = "Free Study",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "v1.0.0",
                    style = MaterialTheme.typography.bodySmall,
                    color = GoldenAccent
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(vertical = 10.dp)
        ) {
            DrawerRowItem(
                label = strings.home,
                icon = Icons.Outlined.Home,
                selected = currentRoute == "home",
                onClick = { onNavigate("home") }
            )
            DrawerRowItem(
                label = strings.allInstitutions,
                icon = Icons.Outlined.AccountBalance,
                selected = currentRoute == "all_institutions",
                onClick = { onNavigate("all_institutions") }
            )
            DrawerRowItem(
                label = strings.categories,
                icon = Icons.Outlined.Category,
                selected = currentRoute == "categories",
                onClick = { onNavigate("categories") }
            )
            DrawerRowItem(
                label = strings.favorites,
                icon = Icons.Outlined.FavoriteBorder,
                selected = currentRoute == "favorites",
                onClick = { onNavigate("favorites") }
            )
            DrawerRowItem(
                label = strings.notifications,
                icon = Icons.Outlined.Notifications,
                selected = currentRoute == "updates",
                onClick = { onNavigate("updates") }
            )

            HorizontalDivider(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                color = DividerCream
            )

            DrawerRowItem(
                label = strings.joinTelegram,
                icon = Icons.AutoMirrored.Filled.Send,
                selected = false,
                iconTint = PrimaryCoffee,
                onClick = onJoinTelegram
            )
            DrawerRowItem(
                label = strings.joinWhatsApp,
                icon = Icons.Outlined.Campaign,
                selected = false,
                iconTint = WhatsAppGreen,
                onClick = onJoinWhatsApp
            )
            DrawerRowItem(
                label = strings.contactUs,
                icon = Icons.Outlined.Call,
                selected = false,
                onClick = onContactUs
            )
            DrawerRowItem(
                label = strings.aboutFreeStudy,
                icon = Icons.Outlined.Info,
                selected = currentRoute == "about",
                onClick = { onNavigate("about") }
            )
            DrawerRowItem(
                label = strings.privacyPolicy,
                icon = Icons.Outlined.PrivacyTip,
                selected = false,
                onClick = onPrivacyPolicy
            )
            DrawerRowItem(
                label = strings.settings,
                icon = Icons.Outlined.Settings,
                selected = currentRoute == "settings",
                onClick = { onNavigate("settings") }
            )

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun DrawerRowItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    iconTint: Color = SecondaryText,
    onClick: () -> Unit
) {
    NavigationDrawerItem(
        label = {
            Text(
                text = label,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            )
        },
        icon = {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) PrimaryCoffee else iconTint,
                modifier = Modifier.size(22.dp)
            )
        },
        selected = selected,
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        colors = NavigationDrawerItemDefaults.colors(
            selectedContainerColor = SoftTan,
            unselectedContainerColor = Color.Transparent,
            selectedTextColor = PrimaryCoffee,
            unselectedTextColor = PrimaryText
        ),
        modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp)
    )
}
