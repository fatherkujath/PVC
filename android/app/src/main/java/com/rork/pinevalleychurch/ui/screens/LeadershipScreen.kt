package com.rork.pinevalleychurch.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.rork.pinevalleychurch.ChurchViewModel
import com.rork.pinevalleychurch.data.SampleData
import com.rork.pinevalleychurch.data.model.StaffMember
import com.rork.pinevalleychurch.ui.components.AppCard
import com.rork.pinevalleychurch.ui.theme.ThemeController

@Composable
fun LeadershipScreen(navController: NavController, viewModel: ChurchViewModel) {
    var expandedId by remember { mutableStateOf<String?>("1") }
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // Live rows from the church `leadership_members` table; bundled profiles
    // remain as fallback while the table is empty or unreachable.
    val staff = if (uiState.leadershipMembers.isEmpty()) SampleData.staff else uiState.leadershipMembers

    val sections = remember(staff) {
        val grouped = staff.groupBy { it.section }
        val preferred = listOf("Staff", "Church Council")
        (preferred.filter { grouped.containsKey(it) } + grouped.keys.filter { it !in preferred })
            .mapNotNull { key -> grouped[key]?.let { key to it } }
    }

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        ScreenHeader(title = "Leadership", onBack = { navController.popBackStack() })

        Column(
            verticalArrangement = Arrangement.spacedBy(24.dp),
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 32.dp)
        ) {
            Text(
                text = "Meet Our Team",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.align(Alignment.CenterHorizontally).padding(top = 8.dp)
            )

            sections.forEach { (sectionName, members) ->
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = sectionName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )

                    if (sectionName == "Church Council") {
                        Text(
                            text = "Our church council is composed of eight members of the congregation voted on by the membership to oversee the finances and direct the provision of the facilities needed by the church. They provide counsel to the Senior Pastor regarding the major financial commitments of the church. The church council also serves as Elders.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 20.dp).padding(bottom = 4.dp)
                        )
                    }

                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.padding(horizontal = 20.dp)
                    ) {
                        members.forEach { member ->
                            StaffCard(
                                member = member,
                                isExpanded = expandedId == member.id,
                                onToggle = {
                                    expandedId = if (expandedId == member.id) null else member.id
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StaffCard(member: StaffMember, isExpanded: Boolean, onToggle: () -> Unit) {
    val palette = ThemeController.palette
    val rotation by animateFloatAsState(
        targetValue = if (isExpanded) 180f else 0f,
        animationSpec = spring(),
        label = "chevron-rotation"
    )

    AppCard(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onToggle)
            .animateContentSize(animationSpec = spring())
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = member.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = member.role,
                        style = if (member.id == "1") {
                            MaterialTheme.typography.bodyMedium
                        } else {
                            MaterialTheme.typography.bodySmall
                        },
                        fontWeight = FontWeight.SemiBold,
                        color = palette.pineLight
                    )
                }
                Spacer(modifier = Modifier.size(12.dp))
                Icon(
                    imageVector = Icons.Filled.ExpandMore,
                    contentDescription = if (isExpanded) "Collapse" else "Expand",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp).rotate(rotation)
                )
            }

            AnimatedVisibility(visible = isExpanded) {
                Text(
                    text = member.bio,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 20.sp
                )
            }
        }
    }
}
