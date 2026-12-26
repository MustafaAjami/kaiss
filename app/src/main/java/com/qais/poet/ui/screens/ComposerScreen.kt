package com.qais.poet.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.OfflineBolt
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.qais.poet.R
import com.qais.poet.engine.QaisPoetryEngine
import com.qais.poet.model.ArabicMeter
import com.qais.poet.model.GeneratedPoem
import com.qais.poet.model.PoemLength
import com.qais.poet.model.PoeticSchool
import com.qais.poet.model.PoetryStyle
import com.qais.poet.model.PoetryTheme
import com.qais.poet.model.RhymeFamily
import com.qais.poet.ui.QaisUiState
import com.qais.poet.ui.components.PoemShowcaseCard
import com.qais.poet.ui.theme.QaisColors

@Composable
fun ComposerScreen(
    state: QaisUiState,
    speakingPoemId: String?,
    onWordsChange: (String) -> Unit,
    onAddSuggestedWord: (String) -> Unit,
    onTopicChange: (String) -> Unit,
    onSelectStyle: (PoetryStyle) -> Unit,
    onSelectLength: (PoemLength) -> Unit,
    onStepCount: (Int) -> Unit,
    onSelectRhyme: (RhymeFamily) -> Unit,
    onSelectMeter: (ArabicMeter) -> Unit,
    onSelectSchool: (PoeticSchool) -> Unit,
    onToggleTheme: (PoetryTheme) -> Unit,
    onGenerate: () -> Unit,
    onReset: () -> Unit,
    onReplaceVerse: (Int) -> Unit,
    onToggleSave: (GeneratedPoem) -> Unit,
    onCopyPoem: (GeneratedPoem) -> Unit,
    onSharePoemText: (GeneratedPoem) -> Unit,
    onSharePoemCard: (GeneratedPoem) -> Unit,
    onToggleSpeak: (GeneratedPoem) -> Unit
) {
    val scrollState = rememberScrollState()
    var showAdvancedOptions by remember { mutableStateOf(false) }

    // Scroll gently to result whenever a fresh poem is generated
    LaunchedEffect(state.currentPoem?.id, state.refusalMessage) {
        if (state.currentPoem != null || state.refusalMessage != null) {
            scrollState.animateScrollTo(scrollState.maxValue)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Hero Header
        QaisHeroHeader(
            savedCount = state.savedPoems.size,
            onReset = onReset
        )

        // Main Composer Panel
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(QaisColors.CardSurface)
                .border(1.dp, QaisColors.GoldBorder, RoundedCornerShape(20.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "✒️ اصنع قصيدتك",
                color = QaisColors.GoldChampagne,
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp
            )

            // Words input + suggestions
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                FieldLabel("كلمات القصيدة", "يُوظِّف قيس كلماتك أو مرادفاتها ومشتقاتها عبر الأبيات بما يخدم المعنى")
                QaisTextField(
                    value = state.wordsInput,
                    onValueChange = onWordsChange,
                    placeholder = "مثال: ليل، قمر، حنين، سفر، عيونك",
                    minLines = 2
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    QaisPoetryEngine.SUGGESTED_WORDS.forEach { word ->
                        Surface(
                            onClick = { onAddSuggestedWord(word) },
                            shape = RoundedCornerShape(50),
                            color = QaisColors.InputBg,
                            border = BorderStroke(1.dp, QaisColors.GoldBorder)
                        ) {
                            Text(
                                text = "+ $word",
                                color = QaisColors.GoldChampagne,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
            }

            // Topic & Quick Themes
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                FieldLabel("موضوع القصيدة والجو العام", "اختياري — اختر وسماً أو اكتب بحرية")
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    PoetryTheme.entries.forEach { theme ->
                        val active = state.selectedTheme == theme
                        Surface(
                            onClick = { onToggleTheme(theme) },
                            shape = RoundedCornerShape(50),
                            color = if (active) QaisColors.GoldSoftBg else QaisColors.InputBg,
                            border = BorderStroke(
                                1.dp,
                                if (active) QaisColors.GoldPrimary else QaisColors.SubtleBorder
                            )
                        ) {
                            Text(
                                text = theme.arabicName,
                                color = if (active) QaisColors.GoldChampagne else QaisColors.MutedLavender,
                                fontSize = 12.sp,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
                QaisTextField(
                    value = state.topicInput,
                    onValueChange = onTopicChange,
                    placeholder = "عن ماذا القصيدة؟ (مثال: مدح أمي، وداع صديق، تهنئة زواج، شوق وحنين...)",
                    minLines = 2
                )
            }

            // 7 Poetry Styles Grid
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                FieldLabel("نوع القصيدة", "7 أنماط شعرية عربية أصيلة")
                val styles = PoetryStyle.entries
                for (rowIdx in styles.indices step 2) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        StyleChoiceCard(
                            style = styles[rowIdx],
                            selected = state.selectedStyle == styles[rowIdx],
                            onClick = { onSelectStyle(styles[rowIdx]) },
                            modifier = Modifier.weight(1f)
                        )
                        if (rowIdx + 1 < styles.size) {
                            StyleChoiceCard(
                                style = styles[rowIdx + 1],
                                selected = state.selectedStyle == styles[rowIdx + 1],
                                onClick = { onSelectStyle(styles[rowIdx + 1]) },
                                modifier = Modifier.weight(1f)
                            )
                        } else {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }

            // Poetic School / Master Poets Inspiration Selector
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                FieldLabel("روح الإلهام والمدرسة الشعرية", state.selectedSchool.subtitle)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    PoeticSchool.entries.forEach { school ->
                        val active = state.selectedSchool == school
                        Surface(
                            onClick = { onSelectSchool(school) },
                            shape = RoundedCornerShape(12.dp),
                            color = if (active) QaisColors.GoldSoftBg else QaisColors.InputBg,
                            border = BorderStroke(
                                1.dp,
                                if (active) QaisColors.GoldPrimary else QaisColors.SubtleBorder
                            )
                        ) {
                            Text(
                                text = school.arabicName,
                                color = if (active) QaisColors.GoldChampagne else QaisColors.ParchmentText,
                                fontSize = 12.sp,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp)
                            )
                        }
                    }
                }
            }

            // Length & Verse Count Stepper
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                FieldLabel("طول القصيدة", state.selectedLength.hint)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PoemLength.entries.forEach { len ->
                        val active = state.selectedLength == len
                        Surface(
                            onClick = { onSelectLength(len) },
                            shape = RoundedCornerShape(12.dp),
                            color = if (active) QaisColors.GoldSoftBg else QaisColors.InputBg,
                            border = BorderStroke(
                                1.dp,
                                if (active) QaisColors.GoldPrimary else QaisColors.SubtleBorder
                            ),
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = len.arabicName,
                                    color = if (active) QaisColors.GoldChampagne else QaisColors.ParchmentText,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                                Text(
                                    text = len.rangeLabel,
                                    color = QaisColors.MutedLavender,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                }

                // Stepper row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(QaisColors.InputBg)
                        .border(1.dp, QaisColors.SubtleBorder, RoundedCornerShape(12.dp))
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (state.selectedStyle == PoetryStyle.NATHRI) "عدد الأسطر الشعرية:" else "عدد الأبيات:",
                        color = QaisColors.ParchmentText,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { onStepCount(-1) },
                            enabled = state.verseCount > state.selectedLength.minVerses
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Remove,
                                contentDescription = "إنقاص",
                                tint = QaisColors.GoldChampagne
                            )
                        }
                        Text(
                            text = state.verseCount.toString(),
                            color = QaisColors.GoldChampagne,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            modifier = Modifier.width(34.dp),
                            textAlign = TextAlign.Center
                        )
                        IconButton(
                            onClick = { onStepCount(1) },
                            enabled = state.verseCount < state.selectedLength.maxVerses
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = "زيادة",
                                tint = QaisColors.GoldChampagne
                            )
                        }
                    }
                }
            }

            // Collapsible Rhyme & Meter Controls
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(QaisColors.InputBg)
                        .clickable { showAdvancedOptions = !showAdvancedOptions }
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "القافية والبحر الشعري (${state.selectedRhyme.arabicName}" +
                            if (state.selectedStyle.usesClassicalMeter) " • ${state.selectedMeter.arabicName})" else ")",
                        color = QaisColors.GoldChampagne,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Icon(
                        imageVector = if (showAdvancedOptions) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                        contentDescription = null,
                        tint = QaisColors.GoldPrimary
                    )
                }

                AnimatedVisibility(visible = showAdvancedOptions) {
                    Column(
                        modifier = Modifier.padding(top = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (state.selectedStyle != PoetryStyle.NATHRI) {
                            Text(
                                text = "حرف الروي (القافية):",
                                color = QaisColors.MutedLavender,
                                fontSize = 12.sp
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                RhymeFamily.entries.forEach { rf ->
                                    val active = state.selectedRhyme == rf
                                    Surface(
                                        onClick = { onSelectRhyme(rf) },
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (active) QaisColors.GoldSoftBg else QaisColors.InputBg,
                                        border = BorderStroke(
                                            1.dp,
                                            if (active) QaisColors.GoldPrimary else QaisColors.SubtleBorder
                                        )
                                    ) {
                                        Text(
                                            text = "${rf.letter} ${rf.arabicName}",
                                            color = if (active) QaisColors.GoldChampagne else QaisColors.ParchmentText,
                                            fontSize = 12.sp,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                            }
                        }

                        if (state.selectedStyle.usesClassicalMeter) {
                            Text(
                                text = "البحر الخليلي:",
                                color = QaisColors.MutedLavender,
                                fontSize = 12.sp
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                ArabicMeter.entries.forEach { m ->
                                    val active = state.selectedMeter == m
                                    Surface(
                                        onClick = { onSelectMeter(m) },
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (active) QaisColors.GoldSoftBg else QaisColors.InputBg,
                                        border = BorderStroke(
                                            1.dp,
                                            if (active) QaisColors.GoldPrimary else QaisColors.SubtleBorder
                                        )
                                    ) {
                                        Text(
                                            text = m.arabicName,
                                            color = if (active) QaisColors.GoldChampagne else QaisColors.ParchmentText,
                                            fontSize = 12.sp,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Primary Golden Generate CTA
            Button(
                onClick = onGenerate,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp),
                contentPadding = PaddingValues(0.dp),
                colors = ButtonDefaults.buttonColors(containerColor = QaisColors.GoldPrimary)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                listOf(QaisColors.GoldChampagne, QaisColors.GoldPrimary)
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = QaisColors.DarkOnGold
                        )
                        Text(
                            text = "أنشِد يا قيس ✦",
                            color = QaisColors.DarkOnGold,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 17.sp
                        )
                    }
                }
            }

            Text(
                text = "🤍 قيس يكتب الشعر العفيف النقي فقط — يعمل دون إنترنت بالكامل",
                color = QaisColors.DimText,
                fontSize = 11.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }

        // Refusal Message (if triggered)
        if (state.refusalMessage != null) {
            Surface(
                color = QaisColors.RefusalBg,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, QaisColors.RefusalBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = state.refusalMessage,
                    color = QaisColors.ParchmentText,
                    fontSize = 14.sp,
                    lineHeight = 22.sp,
                    modifier = Modifier.padding(16.dp)
                )
            }
        }

        // Generated Poem Result Showcase
        val poem = state.currentPoem
        if (poem != null) {
            PoemShowcaseCard(
                poem = poem,
                isSpeaking = speakingPoemId == poem.id,
                showGreetingAndClosing = true,
                onVerseTapToReplace = onReplaceVerse,
                onToggleSave = { onToggleSave(poem) },
                onCopy = { onCopyPoem(poem) },
                onShareText = { onSharePoemText(poem) },
                onShareCardImage = { onSharePoemCard(poem) },
                onToggleSpeak = { onToggleSpeak(poem) },
                onRegenerateAll = onGenerate
            )
        }

        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
private fun QaisHeroHeader(
    savedCount: Int,
    onReset: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(QaisColors.HeroStart, QaisColors.HeroEnd)
                )
            )
            .border(1.dp, QaisColors.GoldBorder, RoundedCornerShape(20.dp))
            .padding(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box {
                Image(
                    painter = painterResource(id = R.drawable.poet),
                    contentDescription = "قيس الشاعر",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(68.dp)
                        .clip(CircleShape)
                        .border(2.5.dp, QaisColors.GoldPrimary, CircleShape)
                )
                Box(
                    modifier = Modifier
                        .size(13.dp)
                        .align(Alignment.BottomStart)
                        .clip(CircleShape)
                        .background(QaisColors.EmeraldOnline)
                        .border(2.dp, QaisColors.MidnightBg, CircleShape)
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "قيس ✦",
                    color = QaisColors.GoldChampagne,
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    fontSize = 24.sp
                )
                Text(
                    text = "شاعرك — أعطني كلماتك، أُعطِك قصيدة",
                    color = QaisColors.ParchmentText,
                    fontSize = 13.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.OfflineBolt,
                        contentDescription = null,
                        tint = QaisColors.EmeraldSoft,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "محرك شعري مدمج بلا إنترنت • ديوانك: $savedCount",
                        color = QaisColors.EmeraldSoft,
                        fontSize = 11.sp
                    )
                }
            }

            IconButton(onClick = onReset) {
                Icon(
                    imageVector = Icons.Rounded.DeleteSweep,
                    contentDescription = "مسح الحقول",
                    tint = QaisColors.GoldChampagne
                )
            }
        }
    }
}

@Composable
private fun StyleChoiceCard(
    style: PoetryStyle,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = if (selected) QaisColors.GoldSoftBg else QaisColors.InputBg,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) QaisColors.GoldPrimary else QaisColors.SubtleBorder
        ),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp)) {
            Text(
                text = style.arabicName,
                color = if (selected) QaisColors.GoldChampagne else QaisColors.ParchmentText,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )
            Text(
                text = style.subtitle,
                color = QaisColors.MutedLavender,
                fontSize = 11.sp
            )
        }
    }
}

@Composable
private fun FieldLabel(title: String, hint: String) {
    Column {
        Text(
            text = title,
            color = QaisColors.GoldChampagne,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp
        )
        Text(
            text = hint,
            color = QaisColors.DimText,
            fontSize = 11.sp
        )
    }
}

@Composable
private fun QaisTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    minLines: Int = 1
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = {
            Text(
                text = placeholder,
                color = QaisColors.DimText,
                fontSize = 13.sp
            )
        },
        minLines = minLines,
        maxLines = 4,
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = QaisColors.GoldPrimary,
            unfocusedBorderColor = QaisColors.GoldBorder,
            focusedContainerColor = QaisColors.InputBg,
            unfocusedContainerColor = QaisColors.InputBg,
            focusedTextColor = QaisColors.ParchmentText,
            unfocusedTextColor = QaisColors.ParchmentText,
            cursorColor = QaisColors.GoldChampagne
        ),
        modifier = Modifier.fillMaxWidth()
    )
}
