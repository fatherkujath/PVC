package com.rork.pinevalleychurch.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.MailOutline
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.rork.pinevalleychurch.data.FormSubmissionService
import com.rork.pinevalleychurch.ui.components.AppCard
import com.rork.pinevalleychurch.ui.components.NavRow
import com.rork.pinevalleychurch.ui.components.openDirections
import com.rork.pinevalleychurch.ui.components.openUrl
import com.rork.pinevalleychurch.ui.theme.ThemeController
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun ContactScreen(navController: NavController) {
    val context = LocalContext.current
    val palette = ThemeController.palette

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        ScreenHeader(title = "Get in Touch", onBack = { navController.popBackStack() })

        Column(
            verticalArrangement = Arrangement.spacedBy(24.dp),
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 40.dp)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.MailOutline,
                    contentDescription = null,
                    tint = palette.pineLight,
                    modifier = Modifier.size(48.dp)
                )
                Text(
                    text = "Contact Us",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "We'd love to hear from you. Reach out anytime!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                modifier = Modifier
                    .padding(horizontal = 20.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(palette.pineLight)
                    .clickable { navController.navigate("contactForm") }
                    .padding(vertical = 14.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Edit,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "Send Us a Message",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White
                )
            }

            AppCard(modifier = Modifier.padding(horizontal = 20.dp).fillMaxWidth()) {
                Column {
                    NavRow(
                        icon = Icons.Filled.Call,
                        title = "Phone",
                        subtitle = "(970) 884-7196",
                        color = Color(0xFF34A853)
                    ) { openUrl(context, "tel:+19708847196") }
                    NavRow(
                        icon = Icons.Filled.Email,
                        title = "Email Us",
                        subtitle = "admin@pvc4sq.org",
                        color = Color(0xFF1E88E5)
                    ) { openUrl(context, "mailto:admin@pvc4sq.org") }
                    NavRow(
                        icon = Icons.Filled.Language,
                        title = "Website",
                        subtitle = "pinevalleychurch.org",
                        color = palette.pineLight
                    ) { openUrl(context, "https://pinevalleychurch.org") }
                    NavRow(
                        icon = Icons.Filled.Place,
                        title = "Address",
                        subtitle = "1328 County Rd 501, Bayfield, CO 81122",
                        color = Color(0xFFE53935)
                    ) { openDirections(context) }
                    NavRow(
                        icon = Icons.Filled.Email,
                        title = "Mailing Address",
                        subtitle = "P.O. Box 740, Bayfield, CO 81122",
                        color = Color(0xFFFF9800)
                    ) { }
                }
            }

            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(horizontal = 20.dp)
            ) {
                Text(
                    text = "Office Hours",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                AppCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CalendarMonth,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Monday – Friday",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Schedule,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Please call for current hours",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ContactFormScreen(navController: NavController) {
    val palette = ThemeController.palette
    val scope = rememberCoroutineScope()

    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var isSubmitting by remember { mutableStateOf(false) }
    var statusMessage by remember { mutableStateOf<String?>(null) }
    var didSucceed by remember { mutableStateOf(false) }

    val canSubmit = name.trim().isNotEmpty() && email.trim().isNotEmpty() &&
        message.trim().isNotEmpty() && !isSubmitting && !didSucceed

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surfaceContainerLow)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp)
        ) {
            TextButton(onClick = { navController.popBackStack() }) { Text("Cancel") }
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = "Contact Us",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.weight(1f))
            if (isSubmitting) {
                CircularProgressIndicator(modifier = Modifier.size(20.dp).padding(end = 8.dp))
            } else {
                TextButton(
                    onClick = {
                        scope.launch {
                            isSubmitting = true
                            statusMessage = null
                            try {
                                FormSubmissionService.submit(
                                    kind = FormSubmissionService.FormKind.CONTACT,
                                    payload = FormSubmissionService.Payload(
                                        name = name.trim(),
                                        email = email.trim(),
                                        phone = phone.trim().ifEmpty { null },
                                        message = message.trim()
                                    )
                                )
                                didSucceed = true
                                statusMessage = "Thanks! Your message has been sent."
                                isSubmitting = false
                                delay(1500)
                                navController.popBackStack()
                            } catch (error: Exception) {
                                isSubmitting = false
                                statusMessage = "Something went wrong. Please try again."
                            }
                        }
                    },
                    enabled = canSubmit
                ) {
                    Text(
                        text = "Send",
                        fontWeight = FontWeight.SemiBold,
                        color = if (canSubmit) palette.pineLight else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                    )
                }
            }
        }

        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp)
                .padding(bottom = 40.dp)
        ) {
            AppCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.padding(16.dp)
                ) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Your Name") },
                        singleLine = true,
                        enabled = !didSucceed,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Email") },
                        singleLine = true,
                        enabled = !didSucceed,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it },
                        label = { Text("Phone (optional)") },
                        singleLine = true,
                        enabled = !didSucceed,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            AppCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "Your Message",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    OutlinedTextField(
                        value = message,
                        onValueChange = { message = it },
                        enabled = !didSucceed,
                        modifier = Modifier.fillMaxWidth().heightIn(min = 140.dp)
                    )
                }
            }

            statusMessage?.let { status ->
                Text(
                    text = status,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (didSucceed) Color(0xFF2E7D32) else Color(0xFFD32F2F)
                )
            }
        }
    }
}
