package com.rork.pinevalleychurch.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckBox
import androidx.compose.material.icons.filled.CheckBoxOutlineBlank
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.rork.pinevalleychurch.data.FormSubmissionService
import com.rork.pinevalleychurch.ui.components.AppCard
import com.rork.pinevalleychurch.ui.theme.ThemeController
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** Wording for one variant of the Prayer & Praise form. */
data class PrayerFormCopy(
    val chooserTitle: String,
    val chooserSubtitle: String,
    val eyebrow: String,
    val title: String,
    val subtitle: String,
    val shareQuestion: String,
    val messageLabel: String,
    val placeholder: String,
    val submitTitle: String,
    val successTitle: String,
    val successMessage: String,
    val errorTitle: String,
    val errorMessage: String,
    val icon: ImageVector
)

/**
 * The two variants of the Prayer & Praise form. Both render the same form;
 * every string difference lives in [copy].
 */
enum class PrayerFormKind(val value: String) {
    PRAYER_REQUEST("prayer_request"),
    PRAISE_REPORT("praise_report");

    val copy: PrayerFormCopy
        get() = when (this) {
            PRAYER_REQUEST -> PrayerFormCopy(
                chooserTitle = "Prayer Request",
                chooserSubtitle = "Share what's on your heart",
                eyebrow = "WE'RE HERE FOR YOU",
                title = "Prayer Request",
                subtitle = "Share what's on your heart — we'd be honored to pray with you.",
                shareQuestion = "Who would you like us to share your prayer request with?",
                messageLabel = "How can we be praying for you?",
                placeholder = "Share your prayer request...",
                submitTitle = "Submit Prayer Request",
                successTitle = "Prayer request received",
                successMessage = "Our team is praying for you.",
                errorTitle = "Couldn't send your request",
                errorMessage = "Please try again in a moment.",
                icon = Icons.Filled.VolunteerActivism
            )
            PRAISE_REPORT -> PrayerFormCopy(
                chooserTitle = "Praise Report",
                chooserSubtitle = "Share what God has done",
                eyebrow = "WE CELEBRATE WITH YOU",
                title = "Praise Report",
                subtitle = "Share what God has done — we'd be honored to celebrate with you.",
                shareQuestion = "Who would you like us to share your praise report with?",
                messageLabel = "What would you like to praise God for?",
                placeholder = "Share your praise report...",
                submitTitle = "Submit Praise Report",
                successTitle = "Praise report received",
                successMessage = "Thank you for sharing — we're rejoicing with you.",
                errorTitle = "Couldn't send your praise report",
                errorMessage = "Please try again in a moment.",
                icon = Icons.Filled.AutoAwesome
            )
        }

    companion object {
        fun fromValue(value: String?): PrayerFormKind =
            entries.firstOrNull { it.value == value } ?: PRAYER_REQUEST
    }
}

private enum class PrayerShareOption(val value: String, val label: String) {
    STAFF("staff", "Staff only"),
    PRAYER_TEAM("prayer_team", "Prayer team")
}

private val emailPattern = Regex("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")
private const val MAX_NAME = 80
private const val MAX_EMAIL = 255
private const val MAX_REQUEST = 4000

/** Chooser sheet shown by the "Prayer & Praise" entry point. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrayerPraiseChooserSheet(
    onDismiss: () -> Unit,
    onSelect: (PrayerFormKind) -> Unit
) {
    val sheetState = rememberModalBottomSheetState()

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp),
            modifier = Modifier.fillMaxWidth().padding(bottom = 32.dp)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.padding(horizontal = 24.dp)
            ) {
                Text(
                    text = "How can we come alongside you?",
                    style = MaterialTheme.typography.titleLarge,
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "Choose what you'd like to share",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp)
            ) {
                PrayerFormKind.entries.forEach { kind ->
                    ChooserRow(kind = kind, onClick = { onSelect(kind) })
                }
            }
        }
    }
}

@Composable
private fun ChooserRow(kind: PrayerFormKind, onClick: () -> Unit) {
    val palette = ThemeController.palette
    val copy = kind.copy

    AppCard(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).clickable(onClick = onClick), cornerRadius = 18.dp) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.fillMaxWidth().padding(16.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(palette.pineLight.copy(alpha = 0.12f))
            ) {
                Icon(
                    imageVector = copy.icon,
                    contentDescription = null,
                    tint = palette.pineLight,
                    modifier = Modifier.size(22.dp)
                )
            }
            Column(
                verticalArrangement = Arrangement.spacedBy(3.dp),
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = copy.chooserTitle,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = copy.chooserSubtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
            )
        }
    }
}

/** One reusable form used by both the prayer request and praise report flows. */
@Composable
fun PrayerPraiseFormScreen(navController: NavController, kind: PrayerFormKind) {
    val palette = ThemeController.palette
    val scope = rememberCoroutineScope()
    val copy = kind.copy

    var firstName by remember { mutableStateOf("") }
    var lastName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var selectedShare by remember { mutableStateOf(setOf<PrayerShareOption>()) }
    var isSubmitting by remember { mutableStateOf(false) }
    var showValidation by remember { mutableStateOf(false) }
    var toast by remember { mutableStateOf<FormToast?>(null) }

    val isEmailValid = emailPattern.matches(email.trim())
    val isValid = firstName.trim().isNotEmpty() && lastName.trim().isNotEmpty() &&
        isEmailValid && selectedShare.isNotEmpty() && message.trim().isNotEmpty()

    fun submit() {
        if (isSubmitting) return
        if (!isValid) {
            showValidation = true
            return
        }
        showValidation = false
        scope.launch {
            isSubmitting = true
            toast = null
            try {
                FormSubmissionService.submitPrayer(
                    FormSubmissionService.PrayerPayload(
                        firstName = firstName.trim(),
                        lastName = lastName.trim(),
                        email = email.trim(),
                        shareWith = PrayerShareOption.entries
                            .filter { selectedShare.contains(it) }
                            .map { it.value },
                        request = message.trim(),
                        kind = kind.value
                    )
                )
                isSubmitting = false
                toast = FormToast(copy.successTitle, copy.successMessage, isSuccess = true)
                firstName = ""
                lastName = ""
                email = ""
                message = ""
                selectedShare = emptySet()
                delay(1600)
                navController.popBackStack()
            } catch (error: Exception) {
                isSubmitting = false
                toast = FormToast(copy.errorTitle, copy.errorMessage, isSuccess = false)
            }
        }
    }

    LaunchedEffect(toast) {
        val current = toast
        if (current != null && !current.isSuccess) {
            delay(3500)
            if (toast === current) toast = null
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surfaceContainerLow)) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp)
            ) {
                TextButton(onClick = { navController.popBackStack() }) { Text("Cancel") }
                Spacer(modifier = Modifier.weight(1f))
            }

            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 40.dp)
            ) {
                FormHeader(copy = copy)

                AppCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 18.dp) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.padding(16.dp)
                    ) {
                        OutlinedTextField(
                            value = firstName,
                            onValueChange = { if (it.length <= MAX_NAME) firstName = it },
                            label = { Text("First name") },
                            singleLine = true,
                            isError = showValidation && firstName.trim().isEmpty(),
                            supportingText = if (showValidation && firstName.trim().isEmpty()) {
                                { Text("Required") }
                            } else null,
                            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = lastName,
                            onValueChange = { if (it.length <= MAX_NAME) lastName = it },
                            label = { Text("Last name") },
                            singleLine = true,
                            isError = showValidation && lastName.trim().isEmpty(),
                            supportingText = if (showValidation && lastName.trim().isEmpty()) {
                                { Text("Required") }
                            } else null,
                            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = email,
                            onValueChange = { if (it.length <= MAX_EMAIL) email = it },
                            label = { Text("Email") },
                            singleLine = true,
                            isError = showValidation && !isEmailValid,
                            supportingText = if (showValidation && !isEmailValid) {
                                { Text(if (email.trim().isEmpty()) "Required" else "Enter a valid email") }
                            } else null,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                AppCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 18.dp) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(
                            text = copy.shareQuestion,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        PrayerShareOption.entries.forEach { option ->
                            val checked = selectedShare.contains(option)
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        selectedShare = if (checked) {
                                            selectedShare - option
                                        } else {
                                            selectedShare + option
                                        }
                                    }
                                    .padding(vertical = 4.dp)
                            ) {
                                Icon(
                                    imageVector = if (checked) Icons.Filled.CheckBox else Icons.Filled.CheckBoxOutlineBlank,
                                    contentDescription = null,
                                    tint = if (checked) palette.pineLight else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(text = option.label, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                        if (showValidation && selectedShare.isEmpty()) {
                            Text(
                                text = "Please choose at least one.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }

                AppCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 18.dp) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(
                            text = copy.messageLabel,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        OutlinedTextField(
                            value = message,
                            onValueChange = { if (it.length <= MAX_REQUEST) message = it },
                            placeholder = { Text(copy.placeholder) },
                            isError = showValidation && message.trim().isEmpty(),
                            modifier = Modifier.fillMaxWidth().heightIn(min = 170.dp)
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (showValidation && message.trim().isEmpty()) {
                                Text(
                                    text = "Required",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                            Spacer(modifier = Modifier.weight(1f))
                            Text(
                                text = "${message.length}/$MAX_REQUEST",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                            )
                        }
                    }
                }

                Button(
                    onClick = { submit() },
                    enabled = !isSubmitting,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.pineLight,
                        contentColor = Color.White
                    ),
                    modifier = Modifier.fillMaxWidth().heightIn(min = 54.dp)
                ) {
                    if (isSubmitting) {
                        CircularProgressIndicator(
                            color = Color.White,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.size(10.dp))
                    }
                    Text(
                        text = if (isSubmitting) "Sending…" else copy.submitTitle,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        AnimatedVisibility(
            visible = toast != null,
            enter = slideInVertically { -it } + fadeIn(),
            exit = slideOutVertically { -it } + fadeOut(),
            modifier = Modifier.align(Alignment.TopCenter).padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            toast?.let { ToastBanner(it) }
        }
    }
}

@Composable
private fun FormHeader(copy: PrayerFormCopy) {
    val palette = ThemeController.palette
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(58.dp)
                .clip(CircleShape)
                .background(palette.pineLight.copy(alpha = 0.12f))
        ) {
            Icon(
                imageVector = copy.icon,
                contentDescription = null,
                tint = palette.pineLight,
                modifier = Modifier.size(26.dp)
            )
        }
        Text(
            text = copy.eyebrow,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.6.sp,
            color = palette.pineLight
        )
        Text(
            text = copy.title,
            style = MaterialTheme.typography.headlineSmall,
            fontFamily = FontFamily.Serif,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        Text(
            text = copy.subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

/** Title + message pair shown in the in-screen toast banner. */
data class FormToast(
    val title: String,
    val message: String,
    val isSuccess: Boolean
)

@Composable
private fun ToastBanner(toast: FormToast) {
    val palette = ThemeController.palette
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 3.dp,
        shadowElevation = 8.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(14.dp)
        ) {
            Icon(
                imageVector = if (toast.isSuccess) Icons.Filled.CheckCircle else Icons.Filled.WarningAmber,
                contentDescription = null,
                tint = if (toast.isSuccess) palette.pineLight else MaterialTheme.colorScheme.error,
                modifier = Modifier.size(22.dp)
            )
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = toast.title,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = toast.message,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
