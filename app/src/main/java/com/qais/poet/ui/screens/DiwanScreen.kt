package com.qais.poet.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.qais.poet.engine.ArabicTextProcessor
import com.qais.poet.model.GeneratedPoem
import com.qais.poet.model.PoetryStyle
import com.qais.poet.ui.QaisUiState
import com.qais.poet.ui.components.PoemShowcaseCard
import com.qais.poet.ui.theme.QaisColors

@Composable
fun DiwanScreen(
    state: QaisUiState,
    speakingPoemId: String?,
    onSearchChange: (String) -> Unit,
    onStyleFilterSelect: (PoetryStyle?) -> Unit,
    onGoToComposer: () -> Unit,
    onToggleSave: (GeneratedPoem) -> Unit,
    onRenamePoem: (String, String) -> Unit,
    onDeletePoem: (String) -> Unit,
    onCopyPoem: (GeneratedPoem) -> Unit,
    onSharePoemText: (GeneratedPoem) -> Unit,
    onSharePoemCard: (GeneratedPoem) -> Unit,
    onToggleSpeak: (GeneratedPoem) -> Unit
) {
    var poemToRename by remember { mutableStateOf<GeneratedPoem?>(null) }
    var renameDraft by remember { mutableStateOf("") }
    var poemToDelete by remember { mutableStateOf<GeneratedPoem?>(null) }

    val filteredPoems = remember(state.savedPoems, state.diwanSearchQuery, state.diwanStyleFilter) {
        val normQuery = ArabicTextProcessor.normalizeArabic(state.diwanSearchQuery)
        state.savedPoems.filter { poem ->
            val styleOk = state.diwanStyleFilter == null || poem.style == state.diwanStyleFilter
            val queryOk = normQuery.isBlank() ||
                ArabicTextProcessor.normalizeArabic(poem.title).contains(normQuery) ||
                ArabicTextProcessor.normalizeArabic(poem.bodyText()).contains(normQuery) ||
                ArabicTextProcessor.normalizeArabic(poem.words.joinToString(" ")).contains(normQuery)
            styleOk && queryOk
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Title Header
        Column {
            Text(
                text = "ديوانك الشعري ✦",
                color = QaisColors.GoldChampagne,
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                fontSize = 23.sp
            )
            Text(
                text = "قصائدك المحفوظة على جهازك (${state.savedPoems.size})",
                color = QaisColors.MutedLavender,
                fontSize = 12.sp
            )
        }

        if (state.savedPoems.isEmpty()) {
            // Empty state
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(24.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoStories,
                        contentDescription = null,
                        tint = QaisColors.GoldPrimary,
                        modifier = Modifier.size(64.dp)
                    )
                    Text(
                        text = "ديوانك بانتظار أول قصيدة",
                        color = QaisColors.GoldChampagne,
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "انظم قصيدتك الأولى واضغط «حفظ» لتبقى محفوظةً في ديوانك الخاص، متاحةً للقراءة والإلقاء والمشاركة كبطاقة شعرية في أي وقت.",
                        color = QaisColors.MutedLavender,
                        fontSize = 14.sp,
                        lineHeight = 22.sp,
                        textAlign = TextAlign.Center
                    )
                    Button(
                        onClick = onGoToComposer,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = QaisColors.GoldPrimary,
                            contentColor = QaisColors.DarkOnGold
                        )
                    ) {
                        Text(
                            text = "اصنع قصيدتك الأولى ✦",
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        } else {
            // Search bar
            OutlinedTextField(
                value = state.diwanSearchQuery,
                onValueChange = onSearchChange,
                placeholder = {
                    Text(
                        text = "ابحث في العنوان أو الأبيات أو الكلمات...",
                        color = QaisColors.DimText,
                        fontSize = 13.sp
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = QaisColors.GoldPrimary
                    )
                },
                trailingIcon = {
                    if (state.diwanSearchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchChange("") }) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "مسح البحث",
                                tint = QaisColors.MutedLavender
                            )
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = QaisColors.GoldPrimary,
                    unfocusedBorderColor = QaisColors.GoldBorder,
                    focusedContainerColor = QaisColors.CardSurface,
                    unfocusedContainerColor = QaisColors.CardSurface,
                    focusedTextColor = QaisColors.ParchmentText,
                    unfocusedTextColor = QaisColors.ParchmentText
                ),
                modifier = Modifier.fillMaxWidth()
            )

            // Style filters
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FilterChipPill(
                    label = "الكل (${state.savedPoems.size})",
                    selected = state.diwanStyleFilter == null,
                    onClick = { onStyleFilterSelect(null) }
                )
                PoetryStyle.entries.forEach { style ->
                    val count = state.savedPoems.count { it.style == style }
                    if (count > 0) {
                        FilterChipPill(
                            label = "${style.arabicName} ($count)",
                            selected = state.diwanStyleFilter == style,
                            onClick = { onStyleFilterSelect(style) }
                        )
                    }
                }
            }

            if (filteredPoems.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "لا توجد قصائد تطابق بحثك حالياً 🌙",
                        color = QaisColors.MutedLavender,
                        fontSize = 15.sp
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    contentPadding = PaddingValues(bottom = 16.dp)
                ) {
                    items(filteredPoems, key = { it.id }) { poem ->
                        PoemShowcaseCard(
                            poem = poem,
                            isSpeaking = speakingPoemId == poem.id,
                            showGreetingAndClosing = false,
                            onToggleSave = { onToggleSave(poem) },
                            onCopy = { onCopyPoem(poem) },
                            onShareText = { onSharePoemText(poem) },
                            onShareCardImage = { onSharePoemCard(poem) },
                            onToggleSpeak = { onToggleSpeak(poem) },
                            onRename = {
                                poemToRename = poem
                                renameDraft = poem.title
                            },
                            onDelete = { poemToDelete = poem }
                        )
                    }
                }
            }
        }
    }

    // Rename Dialog
    val targetRename = poemToRename
    if (targetRename != null) {
        AlertDialog(
            onDismissRequest = { poemToRename = null },
            containerColor = QaisColors.CardSurface,
            title = {
                Text(
                    text = "تعديل عنوان القصيدة",
                    color = QaisColors.GoldChampagne,
                    fontFamily = FontFamily.Serif
                )
            },
            text = {
                OutlinedTextField(
                    value = renameDraft,
                    onValueChange = { renameDraft = it },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = QaisColors.GoldPrimary,
                        unfocusedBorderColor = QaisColors.GoldBorder,
                        focusedTextColor = QaisColors.ParchmentText,
                        unfocusedTextColor = QaisColors.ParchmentText
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onRenamePoem(targetRename.id, renameDraft)
                        poemToRename = null
                    }
                ) {
                    Text("حفظ", color = QaisColors.GoldChampagne, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { poemToRename = null }) {
                    Text("إلغاء", color = QaisColors.MutedLavender)
                }
            }
        )
    }

    // Delete Confirmation Dialog
    val targetDelete = poemToDelete
    if (targetDelete != null) {
        AlertDialog(
            onDismissRequest = { poemToDelete = null },
            containerColor = QaisColors.CardSurface,
            title = {
                Text(
                    text = "حذف القصيدة من الديوان؟",
                    color = QaisColors.GoldChampagne,
                    fontFamily = FontFamily.Serif
                )
            },
            text = {
                Text(
                    text = "سيتم حذف «${targetDelete.title}» من ديوانك المحفوظ.",
                    color = QaisColors.ParchmentText
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeletePoem(targetDelete.id)
                        poemToDelete = null
                    }
                ) {
                    Text("حذف", color = QaisColors.RefusalBorder, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { poemToDelete = null }) {
                    Text("إلغاء", color = QaisColors.MutedLavender)
                }
            }
        )
    }
}

@Composable
private fun FilterChipPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = if (selected) QaisColors.GoldSoftBg else QaisColors.CardSurface,
        border = BorderStroke(
            1.dp,
            if (selected) QaisColors.GoldPrimary else QaisColors.SubtleBorder
        )
    ) {
        Text(
            text = label,
            color = if (selected) QaisColors.GoldChampagne else QaisColors.MutedLavender,
            fontSize = 12.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        )
    }
}
