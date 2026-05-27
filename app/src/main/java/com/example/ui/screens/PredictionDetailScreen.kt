package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AiVerdict
import com.example.data.model.HeadToHead
import com.example.data.model.MatchPrediction
import com.example.data.model.SourcePrediction
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PredictionDetailScreen(
    match: MatchPrediction,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val headToHead = remember(match) { match.getHeadToHead() }
    val sources = remember(match) { match.getSources() }
    val aiVerdict = remember(match) { match.getAiVerdict() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("เจาะลึกวิเคราะห์ผล", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("detail_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "กลับ",
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = StadiumDeepNavy,
                    titleContentColor = Color.White
                ),
                modifier = Modifier.shadow(4.dp)
            )
        },
        containerColor = StadiumDeepNavy,
        modifier = modifier
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Teams Header Card
            item {
                MatchHeaderCard(
                    homeTeam = match.homeTeam,
                    awayTeam = match.awayTeam,
                    league = match.league,
                    verdict = aiVerdict
                )
            }

            // 2. Probabilities Meter
            if (aiVerdict != null) {
                item {
                    ChanceMeterCard(verdict = aiVerdict)
                }
            }

            // 3. AI Smart Verdict Card (Thai Language Summary)
            if (aiVerdict != null) {
                item {
                    AiVerdictSummaryCard(verdict = aiVerdict)
                }
            }

            // 4. H2H statistics
            if (headToHead != null) {
                item {
                    HeadToHeadCard(
                        h2h = headToHead,
                        homeTeam = match.homeTeam,
                        awayTeam = match.awayTeam
                    )
                }
            }

            // 5. Title for outer Sentiment source lists
            if (sources.isNotEmpty()) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ShareLocation,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "ทัศนะจากสำนักพรีเมียร์ฟุตบอลต่างประเทศ",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }

                // Render each Sentiment Source beautifully
                items(sources) { source ->
                    SourceSentimentCard(source = source)
                }
            }
        }
    }
}

@Composable
fun MatchHeaderCard(
    homeTeam: String,
    awayTeam: String,
    league: String,
    verdict: AiVerdict?
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(
                1.dp,
                Color.LightGray.copy(alpha = 0.15f),
                RoundedCornerShape(24.dp)
            ),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceNavy)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Tournament Badge
            Box(
                modifier = Modifier
                    .background(PrimaryGreen.copy(alpha = 0.15f), RoundedCornerShape(12.dp))
                    .border(1.dp, PrimaryGreen.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                    .padding(horizontal = 14.dp, vertical = 6.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.EmojiEvents,
                        contentDescription = league,
                        tint = AccentGold,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = league,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Massive VS Team Showcase
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                // Home Team Info
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .background(ColorHomeTeam.copy(alpha = 0.15f), CircleShape)
                            .border(2.dp, ColorHomeTeam, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = homeTeam.take(2).uppercase(),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.White
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = homeTeam,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        minLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "เหย้า",
                        fontSize = 10.sp,
                        color = ColorHomeTeam,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                // VS Middle Anchor
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .background(SurfaceNavyLight, CircleShape)
                        .border(1.dp, Color.Gray.copy(alpha = 0.3f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "VS",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Black,
                        color = AccentGold
                    )
                }

                // Away Team Info
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .background(ColorAwayTeam.copy(alpha = 0.15f), CircleShape)
                            .border(2.dp, ColorAwayTeam, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = awayTeam.take(2).uppercase(),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.White
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = awayTeam,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        minLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "เยือน",
                        fontSize = 10.sp,
                        color = ColorAwayTeam,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            if (verdict != null) {
                Spacer(modifier = Modifier.height(16.dp))
                HorizontalDivider(color = Color.Gray.copy(alpha = 0.15f))
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Star,
                        contentDescription = "Verdict",
                        tint = AccentGold,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "ผลทำนายชนะหลัก: ${verdict.dominantPrediction}",
                        fontSize = 14.sp,
                        color = PrimaryGreenLight,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun ChanceMeterCard(verdict: AiVerdict) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(
                1.dp,
                Color.LightGray.copy(alpha = 0.15f),
                RoundedCornerShape(24.dp)
            ),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceNavy)
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.QueryStats,
                        contentDescription = "Stats",
                        tint = SecondaryBlue
                    )
                    Text(
                        text = "เปอร์เซ็นต์ชนะโดยเฉลี่ยจาก AI",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
                Box(
                    modifier = Modifier
                        .background(
                            color = when (verdict.confidenceRating) {
                                "High" -> ColorHighConfidence.copy(alpha = 0.15f)
                                "Medium" -> ColorMediumConfidence.copy(alpha = 0.15f)
                                else -> ColorLowConfidence.copy(alpha = 0.15f)
                            },
                            shape = RoundedCornerShape(10.dp)
                        )
                        .border(
                            width = 1.dp,
                            color = when (verdict.confidenceRating) {
                                "High" -> ColorHighConfidence
                                "Medium" -> ColorMediumConfidence
                                else -> ColorLowConfidence
                            },
                            shape = RoundedCornerShape(10.dp)
                        )
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "ความมั่นใจ: ${verdict.confidenceRating}",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Black,
                        color = when (verdict.confidenceRating) {
                            "High" -> ColorHighConfidence
                            "Medium" -> ColorMediumConfidence
                            else -> ColorLowConfidence
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 3-Segment Custom Proportional Bar Chart
            val total = (verdict.overallChanceHomePercent + verdict.overallChanceDrawPercent + verdict.overallChanceAwayPercent).coerceAtLeast(1)
            val homeWeight = verdict.overallChanceHomePercent.toFloat() / total
            val drawWeight = verdict.overallChanceDrawPercent.toFloat() / total
            val awayWeight = verdict.overallChanceAwayPercent.toFloat() / total

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(24.dp)
                    .clip(CircleShape)
                    .background(Color.DarkGray)
            ) {
                if (homeWeight > 0f) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .weight(homeWeight)
                            .background(ColorHomeTeam),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "${verdict.overallChanceHomePercent}%",
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                }
                if (drawWeight > 0f) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .weight(drawWeight)
                            .background(ColorDraw),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "${verdict.overallChanceDrawPercent}%",
                            color = Color.DarkGray,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                }
                if (awayWeight > 0f) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .weight(awayWeight)
                            .background(ColorAwayTeam),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "${verdict.overallChanceAwayPercent}%",
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Probability Legend Labels
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(modifier = Modifier.size(10.dp).background(ColorHomeTeam, CircleShape))
                    Text("เจ้าบ้านชนะ (${verdict.overallChanceHomePercent}%)", fontSize = 11.sp, color = Color.White)
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(modifier = Modifier.size(10.dp).background(ColorDraw, CircleShape))
                    Text("เสมอ (${verdict.overallChanceDrawPercent}%)", fontSize = 11.sp, color = Color.White)
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(modifier = Modifier.size(10.dp).background(ColorAwayTeam, CircleShape))
                    Text("ทีมเยือนชนะ (${verdict.overallChanceAwayPercent}%)", fontSize = 11.sp, color = Color.White)
                }
            }
        }
    }
}

@Composable
fun AiVerdictSummaryCard(verdict: AiVerdict) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(
                1.dp,
                PrimaryGreen.copy(alpha = 0.25f),
                RoundedCornerShape(24.dp)
            ),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceNavy)
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .background(PrimaryGreen.copy(alpha = 0.15f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.AutoAwesome,
                        contentDescription = "AI Action",
                        tint = PrimaryGreenLight,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Text(
                    text = "บทวิเคราะห์รวมเชิงลึกจาก AI",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryGreenLight
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Score recommendation callout
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SurfaceNavyLight, RoundedCornerShape(12.dp))
                    .padding(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Score,
                        contentDescription = "Score",
                        tint = AccentGold
                    )
                    Column {
                        Text(
                            text = "สกอร์ที่พบบ่อยในการทัศนะ:",
                            fontSize = 11.sp,
                            color = Color.LightGray
                        )
                        Text(
                            text = verdict.scoreRecommendation,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Black,
                            color = AccentGold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Deep text and quotes
            Row(
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Filled.FormatQuote,
                    contentDescription = null,
                    tint = PrimaryGreen.copy(alpha = 0.3f),
                    modifier = Modifier.size(32.dp).align(Alignment.Top)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = verdict.keyReason_th,
                    fontSize = 13.sp,
                    color = Color.White,
                    lineHeight = 22.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
fun HeadToHeadCard(
    h2h: HeadToHead,
    homeTeam: String,
    awayTeam: String
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(
                1.dp,
                Color.Gray.copy(alpha = 0.12f),
                RoundedCornerShape(24.dp)
            ),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceNavy)
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Grid3x3,
                    contentDescription = "H2H",
                    tint = AccentGold
                )
                Text(
                    text = "สถิติการเจอกันย้อนหลัง (Head-to-Head)",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Mini bar charts wins comparison
            val totalH2H = (h2h.homeWins + h2h.draws + h2h.awayWins).coerceAtLeast(1)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "เหย้าชนะ: ${h2h.homeWins}",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = ColorHomeTeam,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    "เสมอ: ${h2h.draws}",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = ColorDraw,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    "เยือนชนะ: ${h2h.awayWins}",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = ColorAwayTeam,
                    textAlign = TextAlign.End,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Comparative Linear Line
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(CircleShape)
                    .background(Color.DarkGray)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .weight(h2h.homeWins.toFloat() / totalH2H)
                        .background(ColorHomeTeam)
                )
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .weight(h2h.draws.toFloat() / totalH2H)
                        .background(ColorDraw)
                )
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .weight(h2h.awayWins.toFloat() / totalH2H)
                        .background(ColorAwayTeam)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Form Streak Chips
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "ฟอร์ม 5 นัดหลังสุด:",
                    fontSize = 12.sp,
                    color = Color.LightGray
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    h2h.lastFiveMeetings.split(" ").forEach { result ->
                        val (bg, text) = when (result.trim()) {
                            "W" -> ColorPerfectGreen.copy(alpha = 0.2f) to ColorPerfectGreen
                            "L" -> ColorLowConfidence.copy(alpha = 0.2f) to ColorLowConfidence
                            else -> ColorDraw.copy(alpha = 0.2f) to ColorDraw
                        }
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .background(bg, CircleShape)
                                .border(1.dp, text, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = result,
                                color = text,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SourceSentimentCard(source: SourcePrediction) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(
                1.dp,
                Color.Gray.copy(alpha = 0.12f),
                RoundedCornerShape(20.dp)
            ),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceNavy)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            // Header for Source Site
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .background(SecondaryBlue.copy(alpha = 0.15f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = source.siteName.take(2).uppercase(),
                            color = SecondaryBlue,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                    Text(
                        text = source.siteName,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        fontSize = 14.sp
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "แม่นยำ:",
                        fontSize = 11.sp,
                        color = Color.LightGray
                    )
                    Text(
                        text = "${source.confidencePercent}%",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Score prediction values
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Prediction Badge Info
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .background(SurfaceNavyLight, RoundedCornerShape(12.dp))
                        .padding(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("ทำนายคู่ผล", fontSize = 10.sp, color = Color.LightGray)
                    Text(
                        text = when (source.prediction) {
                            "Home Win" -> "เจ้าบ้านชนะ"
                            "Away Win" -> "ทีมเยือนชนะ"
                            "Draw" -> "เสมอ"
                            else -> source.prediction
                        },
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = when (source.prediction) {
                            "Home Win" -> ColorHomeTeam
                            "Away Win" -> ColorAwayTeam
                            else -> ColorDraw
                        }
                    )
                }

                // Recommended score rating
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .background(SurfaceNavyLight, RoundedCornerShape(12.dp))
                        .padding(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("คาดสกอร์", fontSize = 10.sp, color = Color.LightGray)
                    Text(
                        text = source.scorePrediction,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Black,
                        color = AccentGold
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Key Factor Text
            Text(
                text = "จุดชี้ซะตาเกมนัดนี้:",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = source.keyFactor,
                fontSize = 12.sp,
                color = Color.LightGray,
                lineHeight = 18.sp
            )
        }
    }
}
