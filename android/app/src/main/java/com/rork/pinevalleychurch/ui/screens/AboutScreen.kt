package com.rork.pinevalleychurch.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.rork.pinevalleychurch.ui.components.AppCard
import com.rork.pinevalleychurch.ui.theme.ThemeController

@Composable
fun AboutScreen(navController: NavController) {
    val palette = ThemeController.palette

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        ScreenHeader(title = "About Us", onBack = { navController.popBackStack() })

        Column(
            verticalArrangement = Arrangement.spacedBy(32.dp),
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(top = 8.dp, bottom = 40.dp)
        ) {
            // Who We Are
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                AboutSectionHeader(icon = Icons.Filled.Add, title = "Who We Are")
                Text(
                    text = "Pine Valley Church is a place where people can meet Jesus, engage in life-giving community, and everyone is welcome. We believe in creating a space where people can have authentic encounters with Christ, discover their gifts, and use them for God's glory.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 24.sp
                )
                Text(
                    text = "We're here to help people Know God, Find Freedom, Discover their Purpose, and Make a Difference.",
                    style = MaterialTheme.typography.bodyLarge,
                    lineHeight = 24.sp
                )
            }

            // Tagline card
            Column(
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                palette.pine.copy(alpha = 0.08f),
                                palette.gold.copy(alpha = 0.10f)
                            )
                        )
                    )
                    .padding(18.dp)
            ) {
                Text(
                    text = "OUR TAGLINE",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 2.sp,
                    color = palette.gold
                )
                Text(
                    text = buildAnnotatedString {
                        withStyle(SpanStyle(fontStyle = FontStyle.Italic)) {
                            append("Passionately Loving God and ")
                        }
                        withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                            append("Genuinely Loving People")
                        }
                    },
                    style = MaterialTheme.typography.titleLarge,
                    lineHeight = 28.sp
                )
            }

            // Vision / Call / Desire
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                AboutSectionHeader(icon = Icons.Filled.AutoAwesome, title = "Vision, Call & Desire")
                VisionCard(
                    icon = Icons.Filled.Visibility,
                    title = "Our Vision",
                    text = "To make room — make room for God and His work and will, and to make room for people regardless of where they find themselves in life."
                )
                VisionCard(
                    icon = Icons.Filled.Campaign,
                    title = "Our Call",
                    text = "To love God and magnify Him in all things. To love others into His kingdom and make disciples of them."
                )
                VisionCard(
                    icon = Icons.Filled.Favorite,
                    title = "Our Desire",
                    text = "To be the kind of church the Bible describes — a church of relevant teaching, intimate worship, loving friendships, and sincere care for those in need."
                )
            }

            // Our Story timeline
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                AboutSectionHeader(icon = Icons.AutoMirrored.Filled.MenuBook, title = "Our Story")
                Text(
                    text = "How God has built Pine Valley Church.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    TimelineRow(
                        label = "1996",
                        title = "Founding",
                        body = "Pine Valley Church was founded by Pastors Bob and Eleanor Kujath along with about 70 people in Pine River Valley's bank lobby. After pastoring for over 18 years in Durango, and being out of ministry for 14 years, God called Bob and Eleanor back to southwest Colorado and they started Pine Valley Church in October of 1996."
                    )
                    TimelineRow(
                        label = "2000",
                        title = "Our Facility",
                        body = "It grew quickly and in 2000, we dedicated our current facility to the Lord."
                    )
                    TimelineRow(
                        label = "2001",
                        title = "Leadership Transition",
                        body = "In 2001 Pastor Scott and Carrie Kujath joined the staff and took over as pastors of the church."
                    )
                    TimelineRow(
                        label = "2005",
                        title = "Growth & Expansion",
                        body = "We added much needed kids' classrooms and a youth room in 2005 and have continued to be amazed at how God is using this church family to impact our community for Jesus Christ."
                    )
                    TimelineRow(
                        label = "Today",
                        title = "Looking Forward — PVHA",
                        body = "Pine Valley Heritage Event Center (PVHA) — God has given us a dream of building an indoor event center to (1) bring people closer to Jesus by experiencing God's presence in a non-traditional way, (2) pass the community's western heritage from generation to generation, (3) bless the community through the creation of a local event center, and (4) help fund different ministry projects around the world through hosting events. Currently in fundraising stage; building debt-free."
                    )
                }
            }

            // What We Believe
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                AboutSectionHeader(icon = Icons.Filled.AutoAwesome, title = "What We Believe")
                Text(
                    text = "Aligned with Foursquare doctrine — Jesus Christ as Savior, Baptizer, Healer, and Soon-Coming King.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 24.sp
                )
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    TenetRow("Jesus Christ is the only Savior — He died for our sins and rose again.")
                    TenetRow("Jesus is the Baptizer in the Holy Spirit, empowering believers for life and ministry.")
                    TenetRow("Jesus is the Healer — physically, emotionally, and spiritually.")
                    TenetRow("Jesus is the Soon-Coming King who will return for His church.")
                    TenetRow("The Bible is the inspired, infallible Word of God and our authority for faith and practice.")
                    TenetRow("Salvation is a free gift, received by grace through faith in Jesus Christ alone.")
                    TenetRow("The Church is the body of Christ, called to make disciples of all nations.")
                }
                AppCard(cornerRadius = 12.dp, modifier = Modifier.fillMaxWidth()) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(14.dp)
                    ) {
                        Text(
                            text = "THE FOURSQUARE CHURCH",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 1.5.sp,
                            color = palette.gold
                        )
                        Text(
                            text = "The Foursquare Church (International Church of the Foursquare Gospel) was founded by Aimee Semple McPherson in 1923 in Los Angeles, California, with its origin landmark at Angelus Temple. Aimee developed an extensive social ministry, feeding more than 1.5 million people during the Great Depression. Today there are tens of thousands of Foursquare Churches and meeting places across the globe.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            lineHeight = 18.sp
                        )
                    }
                }
            }

            // Quick Facts
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                AboutSectionHeader(icon = Icons.Filled.Info, title = "Quick Facts")
                AppCard(cornerRadius = 14.dp, modifier = Modifier.fillMaxWidth()) {
                    Column {
                        FactRow("Denomination", "Foursquare (International Church of the Foursquare Gospel)")
                        HorizontalDivider()
                        FactRow("Founded", "October 1996")
                        HorizontalDivider()
                        FactRow("Founders", "Pastors Bob and Eleanor Kujath, with about 70 people meeting in the Pine River Valley bank lobby")
                        HorizontalDivider()
                        FactRow("Current Facility Dedicated", "2000")
                    }
                }
            }
        }
    }
}

@Composable
private fun AboutSectionHeader(icon: ImageVector, title: String) {
    val palette = ThemeController.palette
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = palette.pineLight,
            modifier = Modifier.size(22.dp)
        )
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun VisionCard(icon: ImageVector, title: String, text: String) {
    val palette = ThemeController.palette
    AppCard(cornerRadius = 14.dp, modifier = Modifier.fillMaxWidth()) {
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = palette.gold,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Text(
                text = text,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                lineHeight = 20.sp
            )
        }
    }
}

@Composable
private fun TimelineRow(label: String, title: String, body: String) {
    val palette = ThemeController.palette
    Row(
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.fillMaxWidth().padding(0.dp).height(IntrinsicSize.Min)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.width(10.dp).fillMaxHeight()
        ) {
            Box(
                modifier = Modifier
                    .padding(top = 6.dp)
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(palette.gold)
            )
            Box(
                modifier = Modifier
                    .padding(top = 4.dp)
                    .width(2.dp)
                    .weight(1f)
                    .background(palette.pineLight.copy(alpha = 0.25f))
            )
        }

        AppCard(cornerRadius = 12.dp, modifier = Modifier.weight(1f)) {
            Column(
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.padding(14.dp)
            ) {
                Text(
                    text = label.uppercase(),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.5.sp,
                    color = palette.pineLight
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = body,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 20.sp
                )
            }
        }
    }
}

@Composable
private fun TenetRow(text: String) {
    val palette = ThemeController.palette
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Icon(
            imageVector = Icons.Filled.Verified,
            contentDescription = null,
            tint = palette.gold,
            modifier = Modifier.padding(top = 2.dp).size(16.dp)
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            lineHeight = 20.sp,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun FactRow(label: String, value: String) {
    val palette = ThemeController.palette
    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.SemiBold,
            color = palette.pineLight,
            modifier = Modifier.width(110.dp)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.weight(1f)
        )
    }
}
