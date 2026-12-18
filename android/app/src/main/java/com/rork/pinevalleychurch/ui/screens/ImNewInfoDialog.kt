package com.rork.pinevalleychurch.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ChildCare
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Podcasts
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.rork.pinevalleychurch.data.PageContentService
import com.rork.pinevalleychurch.data.model.InfoBlock
import com.rork.pinevalleychurch.data.model.ResolvedImNewContent
import com.rork.pinevalleychurch.ui.components.EmbeddedWebView
import com.rork.pinevalleychurch.ui.components.inlineHtmlToAnnotatedString
import com.rork.pinevalleychurch.ui.theme.ThemeController

private const val CONNECTION_FORM_URL = "https://pinevalleychurch.churchcenter.com/people/forms/1131759"

/**
 * Full-screen "I'm New" dialog. Shows CMS-backed welcome content and can flip
 * in-place to an embedded Planning Center connection card without leaving the dialog.
 */
@Composable
fun ImNewInfoDialog(open: Boolean, onOpenChange: (Boolean) -> Unit) {
    if (!open) return

    var showForm by remember { mutableStateOf(false) }
    var content by remember { mutableStateOf(ResolvedImNewContent.fallback) }

    LaunchedEffect(Unit) {
        content = PageContentService.imNewContent()
    }

    fun close() {
        showForm = false
        onOpenChange(false)
    }

    Dialog(
        onDismissRequest = { if (showForm) showForm = false else close() },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            color = MaterialTheme.colorScheme.background,
            modifier = Modifier.fillMaxSize()
        ) {
            AnimatedContent(
                targetState = showForm,
                transitionSpec = {
                    if (targetState) {
                        (slideInHorizontally { it } + fadeIn()) togetherWith
                            (slideOutHorizontally { -it / 4 } + fadeOut())
                    } else {
                        (slideInHorizontally { -it / 4 } + fadeIn()) togetherWith
                            (slideOutHorizontally { it } + fadeOut())
                    }
                },
                label = "imNewDialogContent"
            ) { isForm ->
                if (isForm) {
                    ConnectionCardForm(
                        onBack = { showForm = false },
                        onClose = { close() }
                    )
                } else {
                    ImNewInfoContent(
                        content = content,
                        onClose = { close() },
                        onOpenForm = { showForm = true }
                    )
                }
            }
        }
    }
}

@Composable
private fun ImNewInfoContent(
    content: ResolvedImNewContent,
    onClose: () -> Unit,
    onOpenForm: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 36.dp)
        ) {
            ImNewHeroSection(content)
            ServiceScheduleCard(content.scheduleBody)

            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp)
            ) {
                content.blocks.take(3).forEach { block -> InfoBlockCard(block) }
            }

            ConnectionCardButton(onClick = onOpenForm)
        }

        IconButton(
            onClick = onClose,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 8.dp, end = 12.dp)
                .size(36.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.18f))
        ) {
            Icon(
                imageVector = Icons.Filled.Close,
                contentDescription = "Close",
                tint = Color.White,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun ImNewHeroSection(content: ResolvedImNewContent) {
    val palette = ThemeController.palette

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.linearGradient(listOf(palette.pine, palette.deepTeal))
            )
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .size(220.dp)
                .padding(top = 0.dp)
                .clip(CircleShape)
                .background(palette.gold.copy(alpha = 0.10f))
        )

        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(horizontal = 24.dp).padding(top = 56.dp, bottom = 32.dp)
        ) {
            Text(
                text = "NEW HERE?",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.6.sp,
                color = palette.gold
            )

            Text(
                text = buildAnnotatedString {
                    withStyle(SpanStyle(color = Color.White)) { append(content.headingLead) }
                    append(" ")
                    withStyle(
                        SpanStyle(color = palette.gold, fontStyle = FontStyle.Italic)
                    ) { append(content.headingAccent) }
                },
                style = MaterialTheme.typography.displaySmall,
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                lineHeight = 42.sp
            )

            Text(
                text = content.subheading,
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.82f),
                lineHeight = 21.sp
            )
        }
    }
}

@Composable
private fun ServiceScheduleCard(scheduleBody: String) {
    val palette = ThemeController.palette
    val lines = scheduleBody.split("\n").map { it.trim() }.filter { it.isNotEmpty() }

    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .padding(horizontal = 20.dp)
            .padding(top = 20.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            .padding(16.dp)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(palette.pineLight.copy(alpha = 0.12f))
            ) {
                Icon(
                    imageVector = Icons.Filled.Schedule,
                    contentDescription = null,
                    tint = palette.pineLight,
                    modifier = Modifier.size(20.dp)
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                lines.forEachIndexed { index, line ->
                    Text(
                        text = line,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = if (index <= 1) FontWeight.SemiBold else FontWeight.Normal,
                        color = when (index) {
                            0 -> MaterialTheme.colorScheme.onSurface
                            1 -> palette.pineLight
                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                }
            }
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(palette.gold.copy(alpha = 0.09f))
                .padding(10.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Podcasts,
                contentDescription = null,
                tint = palette.gold,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = "The second service is streamed live, and services last about 1 hour 15 minutes.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun InfoBlockCard(block: InfoBlock) {
    val palette = ThemeController.palette

    Column(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            .padding(16.dp)
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(palette.pineLight.copy(alpha = 0.12f))
            ) {
                Icon(
                    imageVector = iconForBlockTitle(block.title),
                    contentDescription = null,
                    tint = palette.pineLight,
                    modifier = Modifier.size(20.dp)
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                if (block.eyebrow.isNotBlank()) {
                    Text(
                        text = block.eyebrow.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.1.sp,
                        color = palette.gold
                    )
                }
                Text(
                    text = block.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Text(
            text = inlineHtmlToAnnotatedString(block.body),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            lineHeight = 21.sp
        )
    }
}

/** Maps a CMS block title to its icon, with a neutral fallback for new blocks. */
private fun iconForBlockTitle(title: String): ImageVector = when (title.trim().lowercase()) {
    "what to expect" -> Icons.Filled.Group
    "kids during service" -> Icons.Filled.ChildCare
    "everyone is welcome" -> Icons.Filled.Favorite
    else -> Icons.Filled.AutoAwesome
}

@Composable
private fun ConnectionCardButton(onClick: () -> Unit) {
    val palette = ThemeController.palette

    Button(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = palette.pineLight,
            contentColor = Color.White
        ),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(top = 4.dp)
            .height(56.dp)
    ) {
        Text(
            text = "Fill out a connection card",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(modifier = Modifier.width(10.dp))
        Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
            contentDescription = null,
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
private fun ConnectionCardForm(onBack: () -> Unit, onClose: () -> Unit) {
    val palette = ThemeController.palette

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .padding(horizontal = 8.dp, vertical = 6.dp)
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = palette.pineLight
                )
            }
            Text(
                text = "Connection Card",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.weight(1f))
            IconButton(onClick = onClose) {
                Icon(
                    imageVector = Icons.Filled.Close,
                    contentDescription = "Close",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        HorizontalDivider()

        EmbeddedWebView(
            url = CONNECTION_FORM_URL,
            modifier = Modifier.fillMaxSize()
        )
    }
}
