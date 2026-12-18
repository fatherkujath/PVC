package com.rork.pinevalleychurch.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Brightness6
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Diversity3
import androidx.compose.material.icons.filled.Domain
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Public
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.rork.pinevalleychurch.ui.components.AppCard
import com.rork.pinevalleychurch.ui.components.HeroImage
import com.rork.pinevalleychurch.ui.components.IconBadge
import com.rork.pinevalleychurch.ui.components.NavRow
import com.rork.pinevalleychurch.ui.components.openDirections
import com.rork.pinevalleychurch.ui.theme.AppearanceMode
import com.rork.pinevalleychurch.ui.theme.ThemeController
import com.rork.pinevalleychurch.ui.theme.ThemePalette

@Composable
fun MoreScreen(navController: NavController) {
    val context = LocalContext.current
    val palette = ThemeController.palette

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surfaceContainerLow)) {
        Text(
            text = "More",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)
        )

        Column(
            verticalArrangement = Arrangement.spacedBy(24.dp),
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 32.dp)
        ) {
            // Church info hero
            HeroImage(
                url = "https://images.unsplash.com/photo-1506905925346-21bda4d32df4?w=800&h=400&fit=crop",
                shape = RoundedCornerShape(16.dp),
                backgroundColor = Color(0xFF1F1F1F),
                showGradient = true,
                modifier = Modifier
                    .padding(horizontal = 20.dp)
                    .fillMaxWidth()
                    .height(160.dp)
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.align(Alignment.BottomStart).padding(16.dp)
                ) {
                    Text(
                        text = "Pine Valley Church",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "Bayfield, Colorado · Est. 1996",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                }
            }

            // First group
            AppCard(modifier = Modifier.padding(horizontal = 20.dp).fillMaxWidth()) {
                Column {
                    NavRow(
                        icon = Icons.Filled.Info,
                        title = "About Us",
                        subtitle = "Our story, vision, and beliefs",
                        color = palette.pineLight
                    ) { navController.navigate("about") }
                    NavRow(
                        icon = Icons.Filled.Groups,
                        title = "Leadership",
                        subtitle = "Meet our pastors and staff",
                        color = Color(0xFF34A853)
                    ) { navController.navigate("leadership") }
                    NavRow(
                        icon = Icons.Filled.Public,
                        title = "Missions",
                        subtitle = "Missionaries we support around the world",
                        color = Color(0xFF00897B)
                    ) { navController.navigate("missions") }
                    NavRow(
                        icon = Icons.Filled.Domain,
                        title = "PVHA",
                        subtitle = "Pine Valley Heritage Arena project",
                        color = palette.earthBrown
                    ) { navController.navigate("pvha") }
                }
            }

            // Second group
            AppCard(modifier = Modifier.padding(horizontal = 20.dp).fillMaxWidth()) {
                Column {
                    NavRow(
                        icon = Icons.Filled.Forum,
                        title = "Get in Touch",
                        subtitle = "Ways to reach us",
                        color = Color(0xFF009688)
                    ) { navController.navigate("contact") }
                    NavRow(
                        icon = Icons.Filled.Map,
                        title = "Directions",
                        subtitle = "1328 County Rd 501, Bayfield, CO 81122",
                        color = Color(0xFFE53935)
                    ) { openDirections(context) }
                    NavRow(
                        icon = Icons.Filled.Diversity3,
                        title = "Follow us on Socials",
                        subtitle = "Facebook, Instagram, and X",
                        color = Color(0xFF1E88E5)
                    ) { navController.navigate("socials") }
                }
            }

            AppearanceCard()

            // Footer
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp)
            ) {
                Text(
                    text = "Pine Valley Church",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "International Church of the Foursquare Gospel",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "Know God. Find Freedom. Discover your Purpose. Make a Difference.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AppearanceCard() {
    val context = LocalContext.current
    val currentPalette = ThemeController.palette
    val currentMode = ThemeController.appearanceMode

    AppCard(modifier = Modifier.padding(horizontal = 20.dp).fillMaxWidth()) {
        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                IconBadge(icon = Icons.Filled.Brightness6, tint = Color(0xFF757575), solid = true)
                Text(
                    text = "Appearance",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium
                )
            }

            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                AppearanceMode.entries.forEachIndexed { index, mode ->
                    SegmentedButton(
                        selected = currentMode == mode,
                        onClick = { ThemeController.setAppearanceMode(context, mode) },
                        shape = SegmentedButtonDefaults.itemShape(
                            index = index,
                            count = AppearanceMode.entries.size
                        )
                    ) { Text(mode.label) }
                }
            }

            HorizontalDivider()

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Theme Color",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = currentPalette.label,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    ThemePalette.entries.forEach { paletteOption ->
                        PaletteSwatch(
                            palette = paletteOption,
                            isSelected = currentPalette == paletteOption,
                            onClick = { ThemeController.setPalette(context, paletteOption) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PaletteSwatch(
    palette: ThemePalette,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(36.dp)
            .clip(CircleShape)
            .background(palette.pineLight)
            .then(
                if (isSelected) {
                    Modifier.border(2.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.9f), CircleShape)
                } else Modifier
            )
            .clickable(onClick = onClick)
    ) {
        if (isSelected) {
            Icon(
                imageVector = Icons.Filled.Check,
                contentDescription = palette.label,
                tint = Color.White,
                modifier = Modifier.size(16.dp)
            )
        }
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .size(12.dp)
                .clip(CircleShape)
                .background(palette.gold)
                .border(1.5.dp, MaterialTheme.colorScheme.surfaceVariant, CircleShape)
        )
    }
}
