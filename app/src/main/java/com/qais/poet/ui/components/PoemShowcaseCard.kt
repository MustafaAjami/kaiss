package com.qais.poet.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.StopCircle
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.qais.poet.model.GeneratedPoem
import com.qais.poet.ui.theme.QaisColors

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PoemShowcaseCard(
    poem: GeneratedPoem,
    isSpeaking: Boolean,
    modifier: Modifier = Modifier,
    showGreetingAndClosing: Boolean = true,
    onVerseTapToReplace: ((Int) -> Unit)? = null,
    onToggleSave: () -> Unit,
    onCopy: () -> Unit,
    onShareText: () -> Unit,
    onShareCardImage: () -> Unit,
    onToggleSpeak: () -> Unit,
    onRegenerateAll: (() -> Unit)? = null,
    onRename: (() -> Unit)? = null,
    onDelete: (() -> Unit)? = null
) {
    var showReplaceVerseDialog by remember { mutableStateOf(false) }

    val cardGradient = Brush.verticalGradient(
        colors = listOf(
            ColorTokens.PoemCardTop,
            ColorTokens.PoemCardBottom
        )
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(cardGradient)
            .border(1.2.dp, QaisColors.GoldPrimary.copy(alpha = 0.55f), RoundedCornerShape(20.dp))
            .padding(16.dp)
    ) {
        // Header: Title + Metadata Pill
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "✦  ${poem.title}  ✦",
                color = QaisColors.GoldChampagne,
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            Surface(
                color = QaisColors.GoldSoftBg,
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.dp, QaisColors.GoldBorder)
            ) {
                Text(
                    text = poem.metadataLine(),
                    color = QaisColors.GoldChampagne,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                    textAlign = TextAlign.Center
                )
            }
        }

        if (showGreetingAndClosing && poem.greeting.isNotBlank()) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = poem.greeting,
                color = QaisColors.MutedLavender,
                fontSize = 13.sp,
                lineHeight = 20.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // ONE Unified, Continuous, Selectable Poetry Text Box (مربع واحد للقصيدة كاملة)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(QaisColors.MidnightBg.copy(alpha = 0.55f))
                .border(1.dp, QaisColors.GoldPrimary.copy(alpha = 0.30f), RoundedCornerShape(16.dp))
                .padding(horizontal = 16.dp, vertical = 18.dp)
        ) {
            SelectionContainer {
                Text(
                    text = poem.unifiedDisplayText(),
                    color = QaisColors.ParchmentText,
                    fontFamily = FontFamily.Serif,
                    fontSize = 17.sp,
                    lineHeight = 30.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        if (showGreetingAndClosing && poem.closingNote.isNotBlank()) {
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = poem.closingNote,
                color = QaisColors.MutedLavender,
                fontSize = 12.sp,
                lineHeight = 19.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(modifier = Modifier.height(14.dp))
        HorizontalDivider(color = QaisColors.GoldPrimary.copy(alpha = 0.22f))
        Spacer(modifier = Modifier.height(12.dp))

        // Action Bar
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ActionPill(
                icon = if (poem.isSaved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                label = if (poem.isSaved) "في الديوان" else "حفظ",
                highlighted = poem.isSaved,
                onClick = onToggleSave
            )
            ActionPill(
                icon = Icons.Rounded.Image,
                label = "بطاقة صورة",
                highlighted = true,
                onClick = onShareCardImage
            )
            ActionPill(
                icon = if (isSpeaking) Icons.Rounded.StopCircle else Icons.AutoMirrored.Rounded.VolumeUp,
                label = if (isSpeaking) "إيقاف" else "إلقاء",
                highlighted = isSpeaking,
                onClick = onToggleSpeak
            )
            ActionPill(
                icon = Icons.Rounded.ContentCopy,
                label = "نسخ",
                onClick = onCopy
            )
            ActionPill(
                icon = Icons.Rounded.Share,
                label = "مشاركة",
                onClick = onShareText
            )
            if (onVerseTapToReplace != null) {
                ActionPill(
                    icon = Icons.Rounded.AutoFixHigh,
                    label = "تعديل بيت",
                    onClick = { showReplaceVerseDialog = true }
                )
            }
            if (onRegenerateAll != null) {
                ActionPill(
                    icon = Icons.Rounded.Refresh,
                    label = "قصيدة أخرى",
                    onClick = onRegenerateAll
                )
            }
            if (onRename != null) {
                ActionPill(
                    icon = Icons.Rounded.Edit,
                    label = "تعديل العنوان",
                    onClick = onRename
                )
            }
            if (onDelete != null) {
                ActionPill(
                    icon = Icons.Rounded.DeleteOutline,
                    label = "حذف",
                    onClick = onDelete
                )
            }
        }
    }

    // Optional Single-Verse Replacement Picker Dialog (keeps the main poem in ONE clean unified box)
    if (showReplaceVerseDialog && onVerseTapToReplace != null) {
        AlertDialog(
            onDismissRequest = { showReplaceVerseDialog = false },
            containerColor = QaisColors.CardSurface,
            title = {
                Text(
                    text = "اختر البيت الذي تريد تبديله",
                    color = QaisColors.GoldChampagne,
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 360.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    poem.verses.forEachIndexed { idx, verse ->
                        Surface(
                            color = QaisColors.InputBg,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, QaisColors.GoldBorder),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onVerseTapToReplace(idx)
                                    showReplaceVerseDialog = false
                                }
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(
                                    text = "البيت ${idx + 1}",
                                    color = QaisColors.GoldPrimary,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = verse.formattedLine(),
                                    color = QaisColors.ParchmentText,
                                    fontFamily = FontFamily.Serif,
                                    fontSize = 13.sp,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showReplaceVerseDialog = false }) {
                    Text("إغلاق", color = QaisColors.GoldChampagne)
                }
            }
        )
    }
}

@Composable
private fun ActionPill(
    icon: ImageVector,
    label: String,
    highlighted: Boolean = false,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = if (highlighted) QaisColors.GoldSoftBg else QaisColors.InputBg,
        border = BorderStroke(
            width = 1.dp,
            color = if (highlighted) QaisColors.GoldPrimary else QaisColors.SubtleBorder
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (highlighted) QaisColors.GoldChampagne else QaisColors.MutedLavender,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = label,
                color = if (highlighted) QaisColors.GoldChampagne else QaisColors.ParchmentText,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

private object ColorTokens {
    val PoemCardTop = Color(0xFF211A3D)
    val PoemCardBottom = Color(0xFF14112B)
}
