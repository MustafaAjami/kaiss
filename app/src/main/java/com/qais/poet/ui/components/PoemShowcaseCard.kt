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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.StopCircle
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.qais.poet.model.GeneratedPoem
import com.qais.poet.model.PoemVerse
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
        HorizontalDivider(color = QaisColors.GoldPrimary.copy(alpha = 0.25f))
        Spacer(modifier = Modifier.height(10.dp))

        // Verses List
        poem.verses.forEachIndexed { index, verse ->
            VerseRow(
                index = index,
                verse = verse,
                canReplace = onVerseTapToReplace != null,
                onClick = { onVerseTapToReplace?.invoke(index) }
            )
            if (index < poem.verses.lastIndex) {
                Spacer(modifier = Modifier.height(10.dp))
            }
        }

        if (onVerseTapToReplace != null) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "💡 انقر على أي بيت لتبديله فوراً ببيتٍ آخر على نفس القافية",
                color = QaisColors.DimText,
                fontSize = 11.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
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
}

@Composable
private fun VerseRow(
    index: Int,
    verse: PoemVerse,
    canReplace: Boolean,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(12.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(QaisColors.MidnightBg.copy(alpha = 0.42f))
            .then(
                if (canReplace) {
                    Modifier.clickable(onClick = onClick)
                } else {
                    Modifier
                }
            )
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (!verse.secondHemistich.isNullOrBlank()) {
                Text(
                    text = verse.firstHemistich,
                    color = QaisColors.ParchmentText,
                    fontFamily = FontFamily.Serif,
                    fontSize = 17.sp,
                    lineHeight = 27.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = "✦",
                    color = QaisColors.GoldPrimary.copy(alpha = 0.8f),
                    fontSize = 11.sp,
                    modifier = Modifier.padding(vertical = 2.dp)
                )
                Text(
                    text = verse.secondHemistich,
                    color = QaisColors.ParchmentText,
                    fontFamily = FontFamily.Serif,
                    fontSize = 17.sp,
                    lineHeight = 27.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                Text(
                    text = verse.firstHemistich,
                    color = QaisColors.ParchmentText,
                    fontFamily = FontFamily.Serif,
                    fontSize = 17.sp,
                    lineHeight = 28.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            if (canReplace) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = "تبديل البيت",
                        tint = QaisColors.GoldPrimary.copy(alpha = 0.65f),
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = "بيت ${index + 1} • تبديل",
                        color = QaisColors.DimText,
                        fontSize = 10.sp
                    )
                }
            }
        }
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
    val PoemCardTop = androidx.compose.ui.graphics.Color(0xFF211A3D)
    val PoemCardBottom = androidx.compose.ui.graphics.Color(0xFF14112B)
}
