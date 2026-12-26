package com.qais.poet.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.qais.poet.engine.QaisPoetryEngine
import com.qais.poet.model.ArabicMeter
import com.qais.poet.model.RhymeFamily
import com.qais.poet.ui.theme.QaisColors

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ArudScreen(
    dailyVerse: QaisPoetryEngine.DailyInspiration,
    onNextDailyVerse: () -> Unit,
    onCopyText: (String) -> Unit,
    onComposeWithMeter: (ArabicMeter) -> Unit,
    onComposeWithRhyme: (RhymeFamily) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Daily Verse Inspiration Card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(
                    Brush.linearGradient(
                        listOf(QaisColors.HeroStart, QaisColors.CardElevated)
                    )
                )
                .border(1.2.dp, QaisColors.GoldPrimary.copy(alpha = 0.6f), RoundedCornerShape(20.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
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
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = QaisColors.GoldChampagne,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "وحي اليوم من خزانة قيس",
                        color = QaisColors.GoldChampagne,
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp
                    )
                }
                Row {
                    IconButton(onClick = { onCopyText(dailyVerse.verse) }) {
                        Icon(
                            imageVector = Icons.Rounded.ContentCopy,
                            contentDescription = "نسخ البيت",
                            tint = QaisColors.GoldChampagne,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(onClick = onNextDailyVerse) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "بيت آخر",
                            tint = QaisColors.GoldChampagne,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Text(
                text = dailyVerse.verse,
                color = QaisColors.ParchmentText,
                fontFamily = FontFamily.Serif,
                fontSize = 17.sp,
                lineHeight = 28.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            Text(
                text = "${dailyVerse.themeLabel} • ${dailyVerse.styleLabel}",
                color = QaisColors.MutedLavender,
                fontSize = 12.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }

        // Rhyme Library Quick Picker
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(QaisColors.CardSurface)
                .border(1.dp, QaisColors.GoldBorder, RoundedCornerShape(18.dp))
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "مكتبة القوافي (اختر حرف الروي للبدء)",
                color = QaisColors.GoldChampagne,
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                RhymeFamily.concreteFamilies.forEach { rhyme ->
                    Surface(
                        onClick = { onComposeWithRhyme(rhyme) },
                        shape = RoundedCornerShape(12.dp),
                        color = QaisColors.InputBg,
                        border = BorderStroke(1.dp, QaisColors.GoldBorder)
                    ) {
                        Text(
                            text = "${rhyme.letter} • ${rhyme.qafiyaTitle}",
                            color = QaisColors.ParchmentText,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }
            }
        }

        // Classical Arabic Meters Catalog
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = "دليل بحور الشعر العربي (العروض)",
                color = QaisColors.GoldChampagne,
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp
            )
            Text(
                text = "تعرَّف على أشهر بحور الخليل بن أحمد وجرِّب النظم على أي بحر بضغطة زر:",
                color = QaisColors.MutedLavender,
                fontSize = 13.sp
            )

            ArabicMeter.concreteMeters.forEach { meter ->
                MeterCard(
                    meter = meter,
                    onCompose = { onComposeWithMeter(meter) }
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
private fun MeterCard(
    meter: ArabicMeter,
    onCompose: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(QaisColors.CardSurface)
            .border(1.dp, QaisColors.SubtleBorder, RoundedCornerShape(16.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "✦ ${meter.arabicName}",
            color = QaisColors.GoldChampagne,
            fontFamily = FontFamily.Serif,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp
        )
        Text(
            text = meter.tafeelat,
            color = QaisColors.GoldPrimary,
            fontFamily = FontFamily.Serif,
            fontSize = 14.sp
        )
        if (meter.keyVerse.isNotBlank()) {
            Surface(
                color = QaisColors.InputBg,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = meter.keyVerse,
                    color = QaisColors.ParchmentText,
                    fontFamily = FontFamily.Serif,
                    fontSize = 14.sp,
                    lineHeight = 22.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(10.dp)
                )
            }
        }
        Text(
            text = meter.moodNote,
            color = QaisColors.MutedLavender,
            fontSize = 13.sp,
            lineHeight = 20.sp
        )
        HorizontalDivider(color = QaisColors.SubtleBorder)
        Button(
            onClick = onCompose,
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = QaisColors.GoldSoftBg,
                contentColor = QaisColors.GoldChampagne
            ),
            border = BorderStroke(1.dp, QaisColors.GoldBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "أنشِد قصيدةً على ${meter.arabicName} ✦",
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp
            )
        }
    }
}
