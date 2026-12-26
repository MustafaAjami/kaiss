package com.qais.poet

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.Create
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.qais.poet.model.GeneratedPoem
import com.qais.poet.ui.QaisTab
import com.qais.poet.ui.QaisViewModel
import com.qais.poet.ui.screens.ArudScreen
import com.qais.poet.ui.screens.ChatScreen
import com.qais.poet.ui.screens.ComposerScreen
import com.qais.poet.ui.screens.DiwanScreen
import com.qais.poet.ui.theme.QaisColors
import com.qais.poet.ui.theme.QaisTheme
import com.qais.poet.util.PoemReciter
import com.qais.poet.util.PoetryCardExporter

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        setContent {
            QaisTheme {
                QaisRootApp()
            }
        }
    }
}

@Composable
private fun QaisRootApp(
    viewModel: QaisViewModel = viewModel()
) {
    val context = LocalContext.current
    val state by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val reciter = remember(context) { PoemReciter(context) }
    val speakingPoemId by reciter.speakingPoemId.collectAsState()

    DisposableEffect(reciter) {
        onDispose { reciter.shutdown() }
    }

    LaunchedEffect(state.snackbarMessage) {
        val msg = state.snackbarMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(
                message = msg,
                duration = SnackbarDuration.Short
            )
            viewModel.clearMessage()
        }
    }

    val copyTextAction: (String, String) -> Unit = { text, toastMsg ->
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        clipboard?.setPrimaryClip(ClipData.newPlainText("قيس الشاعر", text))
        viewModel.showMessage(toastMsg)
    }

    val copyPoemAction: (GeneratedPoem) -> Unit = { poem ->
        copyTextAction(poem.fullCopyText(), "تم نسخ القصيدة 🤍")
    }

    val sharePoemTextAction: (GeneratedPoem) -> Unit = { poem ->
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, poem.title)
            putExtra(Intent.EXTRA_TEXT, poem.fullCopyText())
        }
        context.startActivity(Intent.createChooser(sendIntent, "مشاركة القصيدة"))
    }

    val sharePoemCardAction: (GeneratedPoem) -> Unit = { poem ->
        val ok = PoetryCardExporter.exportAndShare(context, poem)
        if (!ok) {
            viewModel.showMessage("تعذّر تجهيز البطاقة الشعرية، حاول مجدداً")
        }
    }

    val toggleSpeakAction: (GeneratedPoem) -> Unit = { poem ->
        val err = reciter.toggleSpeak(poem.id, poem.speechText())
        if (err != null) {
            viewModel.showMessage(err)
        }
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .background(QaisColors.MidnightBg),
        containerColor = QaisColors.MidnightBg,
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState) { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = QaisColors.CardElevated,
                    contentColor = QaisColors.GoldChampagne
                )
            }
        },
        bottomBar = {
            NavigationBar(
                containerColor = QaisColors.DeepNight,
                contentColor = QaisColors.GoldChampagne
            ) {
                val items = listOf(
                    QaisTab.COMPOSER to Icons.Rounded.Create,
                    QaisTab.CHAT to Icons.Rounded.ChatBubbleOutline,
                    QaisTab.DIWAN to Icons.Rounded.AutoStories,
                    QaisTab.ARUD to Icons.AutoMirrored.Rounded.MenuBook
                )
                items.forEach { (tab, icon) ->
                    val selected = state.activeTab == tab
                    NavigationBarItem(
                        selected = selected,
                        onClick = { viewModel.selectTab(tab) },
                        icon = {
                            Icon(imageVector = icon, contentDescription = tab.label)
                        },
                        label = {
                            Text(
                                text = tab.label,
                                fontSize = 11.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = QaisColors.DarkOnGold,
                            selectedTextColor = QaisColors.GoldChampagne,
                            indicatorColor = QaisColors.GoldPrimary,
                            unselectedIconColor = QaisColors.MutedLavender,
                            unselectedTextColor = QaisColors.DimText
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (state.activeTab) {
                QaisTab.COMPOSER -> ComposerScreen(
                    state = state,
                    speakingPoemId = speakingPoemId,
                    onWordsChange = viewModel::updateWordsInput,
                    onAddSuggestedWord = viewModel::appendSuggestedWord,
                    onTopicChange = viewModel::updateTopicInput,
                    onSelectStyle = viewModel::selectStyle,
                    onSelectLength = viewModel::selectLength,
                    onStepCount = viewModel::stepVerseCount,
                    onSelectRhyme = viewModel::selectRhyme,
                    onSelectMeter = viewModel::selectMeter,
                    onSelectSchool = viewModel::selectSchool,
                    onToggleTheme = viewModel::toggleTheme,
                    onGenerate = viewModel::generatePoem,
                    onReset = viewModel::resetComposer,
                    onReplaceVerse = viewModel::regenerateSingleVerse,
                    onToggleSave = viewModel::toggleSavePoem,
                    onCopyPoem = copyPoemAction,
                    onSharePoemText = sharePoemTextAction,
                    onSharePoemCard = sharePoemCardAction,
                    onToggleSpeak = toggleSpeakAction
                )

                QaisTab.CHAT -> ChatScreen(
                    state = state,
                    speakingPoemId = speakingPoemId,
                    onInputChange = viewModel::updateChatInput,
                    onSend = viewModel::sendChatMessage,
                    onClearChat = viewModel::clearChat,
                    onToggleSave = viewModel::toggleSavePoem,
                    onCopyPoem = copyPoemAction,
                    onSharePoemText = sharePoemTextAction,
                    onSharePoemCard = sharePoemCardAction,
                    onToggleSpeak = toggleSpeakAction
                )

                QaisTab.DIWAN -> DiwanScreen(
                    state = state,
                    speakingPoemId = speakingPoemId,
                    onSearchChange = viewModel::updateDiwanSearch,
                    onStyleFilterSelect = viewModel::selectDiwanStyleFilter,
                    onGoToComposer = { viewModel.selectTab(QaisTab.COMPOSER) },
                    onToggleSave = viewModel::toggleSavePoem,
                    onRenamePoem = viewModel::renameSavedPoem,
                    onDeletePoem = viewModel::deleteSavedPoem,
                    onCopyPoem = copyPoemAction,
                    onSharePoemText = sharePoemTextAction,
                    onSharePoemCard = sharePoemCardAction,
                    onToggleSpeak = toggleSpeakAction
                )

                QaisTab.ARUD -> ArudScreen(
                    dailyVerse = viewModel.poetryEngine.dailyInspiration(state.dailySeed),
                    onNextDailyVerse = viewModel::nextDailyVerse,
                    onCopyText = { text -> copyTextAction(text, "تم نسخ البيت 🤍") },
                    onComposeWithMeter = viewModel::composeWithMeter,
                    onComposeWithRhyme = viewModel::composeWithRhyme
                )
            }
        }
    }
}
