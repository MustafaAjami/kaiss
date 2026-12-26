package com.qais.poet.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.qais.poet.R
import com.qais.poet.model.ChatMessage
import com.qais.poet.model.GeneratedPoem
import com.qais.poet.ui.QaisUiState
import com.qais.poet.ui.components.PoemShowcaseCard
import com.qais.poet.ui.theme.QaisColors

private val CHAT_SUGGESTIONS = listOf(
    "مساء الشعر يا قيس",
    "اكتب لي قصيدة عن أمي",
    "قصيدة نبطية عن السفر من 6 أبيات",
    "قصيدة مصرية عن الصداقة",
    "علّمني بحور الشعر",
    "بيت حكمة اليوم",
    "اجعلها أطول"
)

@Composable
fun ChatScreen(
    state: QaisUiState,
    speakingPoemId: String?,
    onInputChange: (String) -> Unit,
    onSend: (String?) -> Unit,
    onClearChat: () -> Unit,
    onToggleSave: (GeneratedPoem) -> Unit,
    onCopyPoem: (GeneratedPoem) -> Unit,
    onSharePoemText: (GeneratedPoem) -> Unit,
    onSharePoemCard: (GeneratedPoem) -> Unit,
    onToggleSpeak: (GeneratedPoem) -> Unit
) {
    val listState = rememberLazyListState()

    LaunchedEffect(state.chatMessages.size) {
        if (state.chatMessages.isNotEmpty()) {
            listState.animateScrollToItem(state.chatMessages.lastIndex)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
    ) {
        // Header bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(QaisColors.CardSurface)
                .border(0.5.dp, QaisColors.GoldBorder)
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(id = R.drawable.poet),
                contentDescription = "قيس",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .border(1.5.dp, QaisColors.GoldPrimary, CircleShape)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "مجلس قيس ✦",
                    color = QaisColors.GoldChampagne,
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
                Text(
                    text = "حاوِر قيس واطلب قصائد وتعديلات مباشرةً دون إنترنت",
                    color = QaisColors.MutedLavender,
                    fontSize = 11.sp
                )
            }
            IconButton(onClick = onClearChat) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = "بدء حوار جديد",
                    tint = QaisColors.GoldChampagne
                )
            }
        }

        // Chat log
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(state.chatMessages, key = { it.id }) { msg ->
                ChatBubbleItem(
                    message = msg,
                    speakingPoemId = speakingPoemId,
                    onToggleSave = onToggleSave,
                    onCopyPoem = onCopyPoem,
                    onSharePoemText = onSharePoemText,
                    onSharePoemCard = onSharePoemCard,
                    onToggleSpeak = onToggleSpeak
                )
            }
        }

        // Quick suggestions row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            CHAT_SUGGESTIONS.forEach { prompt ->
                Surface(
                    onClick = { onSend(prompt) },
                    shape = RoundedCornerShape(50),
                    color = QaisColors.CardSurface,
                    border = BorderStroke(1.dp, QaisColors.GoldBorder)
                ) {
                    Text(
                        text = prompt,
                        color = QaisColors.GoldChampagne,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp)
                    )
                }
            }
        }

        // Input row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(QaisColors.CardSurface)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = state.chatInput,
                onValueChange = onInputChange,
                placeholder = {
                    Text(
                        text = "حاور قيس أو اطلب قصيدة أو تعديلاً...",
                        color = QaisColors.DimText,
                        fontSize = 13.sp
                    )
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = { onSend(null) }),
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = QaisColors.GoldPrimary,
                    unfocusedBorderColor = QaisColors.GoldBorder,
                    focusedContainerColor = QaisColors.InputBg,
                    unfocusedContainerColor = QaisColors.InputBg,
                    focusedTextColor = QaisColors.ParchmentText,
                    unfocusedTextColor = QaisColors.ParchmentText,
                    cursorColor = QaisColors.GoldChampagne
                ),
                modifier = Modifier.weight(1f)
            )
            Surface(
                onClick = { onSend(null) },
                shape = RoundedCornerShape(14.dp),
                color = QaisColors.GoldPrimary,
                modifier = Modifier.size(50.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.Send,
                    contentDescription = "إرسال",
                    tint = QaisColors.DarkOnGold,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }
    }
}

@Composable
private fun ChatBubbleItem(
    message: ChatMessage,
    speakingPoemId: String?,
    onToggleSave: (GeneratedPoem) -> Unit,
    onCopyPoem: (GeneratedPoem) -> Unit,
    onSharePoemText: (GeneratedPoem) -> Unit,
    onSharePoemCard: (GeneratedPoem) -> Unit,
    onToggleSpeak: (GeneratedPoem) -> Unit
) {
    if (!message.isFromQais) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            Surface(
                color = QaisColors.UserBubble,
                shape = RoundedCornerShape(16.dp, 4.dp, 16.dp, 16.dp),
                border = BorderStroke(1.dp, QaisColors.GoldBorder),
                modifier = Modifier.fillMaxWidth(0.84f)
            ) {
                Text(
                    text = message.text,
                    color = QaisColors.ParchmentText,
                    fontSize = 14.sp,
                    lineHeight = 22.sp,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }
        return
    }

    // Qais response
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.poet),
                contentDescription = "قيس",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(26.dp)
                    .clip(CircleShape)
                    .border(1.dp, QaisColors.GoldPrimary, CircleShape)
            )
            Text(
                text = "قيس ✦",
                color = QaisColors.GoldChampagne,
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp
            )
        }

        val poem = message.poem
        if (poem != null) {
            PoemShowcaseCard(
                poem = poem,
                isSpeaking = speakingPoemId == poem.id,
                showGreetingAndClosing = true,
                onToggleSave = { onToggleSave(poem) },
                onCopy = { onCopyPoem(poem) },
                onShareText = { onSharePoemText(poem) },
                onShareCardImage = { onSharePoemCard(poem) },
                onToggleSpeak = { onToggleSpeak(poem) }
            )
        } else {
            Surface(
                color = QaisColors.CardSurface,
                shape = RoundedCornerShape(4.dp, 16.dp, 16.dp, 16.dp),
                border = BorderStroke(1.dp, QaisColors.SubtleBorder),
                modifier = Modifier.fillMaxWidth(0.92f)
            ) {
                Text(
                    text = message.text,
                    color = QaisColors.ParchmentText,
                    fontSize = 14.sp,
                    lineHeight = 23.sp,
                    modifier = Modifier.padding(13.dp)
                )
            }
        }
    }
}
