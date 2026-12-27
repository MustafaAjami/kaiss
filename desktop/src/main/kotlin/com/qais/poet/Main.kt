package com.qais.poet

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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.graphics.toComposeImageBitmap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowPosition
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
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
import org.jetbrains.skia.Image
import java.awt.Toolkit
import java.awt.datatransfer.StringSelection

fun main() = application {
    val windowIcon = remember {
        try {
            val bytes = Thread.currentThread().contextClassLoader
                .getResourceAsStream("icon.png")?.readBytes()
            if (bytes != null) BitmapPainter(Image.makeFromEncoded(bytes).toComposeImageBitmap()) else null
        } catch (_: Exception) {
            null
        }
    }

    val state = rememberWindowState(
        size = DpSize(540.dp, 860.dp),
        position = WindowPosition.Aligned(Alignment.Center)
    )

    Window(
        onCloseRequest = ::exitApplication,
        title = "قيس الشاعر — توليد الشعر العربي",
        state = state,
        icon = windowIcon
    ) {
        QaisTheme {
            QaisDesktopApp()
        }
    }
}

@Composable
private fun QaisDesktopApp() {
    val viewModel = remember { QaisViewModel() }
    val state by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val reciter = remember { PoemReciter() }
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
        try {
            Toolkit.getDefaultToolkit().systemClipboard.setContents(StringSelection(text), null)
            viewModel.showMessage(toastMsg)
        } catch (_: Exception) {
            viewModel.showMessage("تعذّر النسخ إلى الحافظة")
        }
    }

    val copyPoemAction: (GeneratedPoem) -> Unit = { poem ->
        copyTextAction(poem.fullCopyText(), "تم نسخ القصيدة 🤍")
    }

    val sharePoemTextAction: (GeneratedPoem) -> Unit = { poem ->
        copyTextAction(poem.fullCopyText(), "تم نسخ القصيدة للمشاركة 🤍")
    }

    val sharePoemCardAction: (GeneratedPoem) -> Unit = { poem ->
        val file = PoetryCardExporter.exportAndOpen(poem)
        if (file != null) {
            viewModel.showMessage("حُفظت البطاقة الشعرية في: ${file.parentFile.name}/${file.name}")
        } else {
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
                        icon = { Icon(imageVector = icon, contentDescription = tab.label) },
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
