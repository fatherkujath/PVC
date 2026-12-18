package com.rork.pinevalleychurch.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.rork.pinevalleychurch.ui.components.EmbeddedWebView
import com.rork.pinevalleychurch.ui.theme.ThemeController

private const val QUICK_GIVE_URL = "https://donate.overflow.co/pinevalleychurch/cash"

/**
 * Full-screen giving sheet opened by the Home "Give" quick action.
 * Loads the Overflow credit/debit/ACH form directly.
 */
@Composable
fun QuickGiveScreen(navController: NavController) {
    var isLoading by remember { mutableStateOf(true) }
    val palette = ThemeController.palette

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = "Give",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.weight(1f))
            TextButton(onClick = { navController.popBackStack() }) {
                Text(text = "Done", color = palette.pineLight, fontWeight = FontWeight.SemiBold)
            }
        }

        Box(modifier = Modifier.fillMaxSize()) {
            EmbeddedWebView(
                url = QUICK_GIVE_URL,
                modifier = Modifier.fillMaxSize(),
                onLoaded = { isLoading = false }
            )
            if (isLoading) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.align(Alignment.Center)
                ) {
                    CircularProgressIndicator()
                    Text(
                        text = "Loading secure giving…",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
