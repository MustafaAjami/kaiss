package com.qais.poet.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.qais.poet.data.DiwanRepository
import com.qais.poet.engine.ArabicTextProcessor
import com.qais.poet.engine.QaisChatEngine
import com.qais.poet.engine.QaisPoetryEngine
import com.qais.poet.model.ArabicMeter
import com.qais.poet.model.ChatMessage
import com.qais.poet.model.GeneratedPoem
import com.qais.poet.model.PoemLength
import com.qais.poet.model.PoemRequest
import com.qais.poet.model.PoeticSchool
import com.qais.poet.model.PoetryStyle
import com.qais.poet.model.PoetryTheme
import com.qais.poet.model.RhymeFamily
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

enum class QaisTab(val label: String) {
    COMPOSER("أنشِد"),
    CHAT("مجلس قيس"),
    DIWAN("الديوان"),
    ARUD("العروض")
}

data class QaisUiState(
    val activeTab: QaisTab = QaisTab.COMPOSER,
    // Composer fields
    val wordsInput: String = "",
    val topicInput: String = "",
    val selectedStyle: PoetryStyle = PoetryStyle.JAHLI,
    val selectedLength: PoemLength = PoemLength.SHORT,
    val verseCount: Int = PoemLength.SHORT.defaultVerses,
    val selectedRhyme: RhymeFamily = RhymeFamily.AUTO,
    val selectedMeter: ArabicMeter = ArabicMeter.AUTO,
    val selectedSchool: PoeticSchool = PoeticSchool.AUTO,
    val selectedTheme: PoetryTheme? = null,
    val currentPoem: GeneratedPoem? = null,
    val refusalMessage: String? = null,
    // Chat
    val chatMessages: List<ChatMessage> = emptyList(),
    val chatInput: String = "",
    // Diwan
    val savedPoems: List<GeneratedPoem> = emptyList(),
    val diwanSearchQuery: String = "",
    val diwanStyleFilter: PoetryStyle? = null,
    // Arud & Daily Verse
    val dailySeed: Long = System.currentTimeMillis() / (1000L * 60L * 60L * 24L),
    // Transient feedback
    val snackbarMessage: String? = null
)

class QaisViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = DiwanRepository(application)
    val poetryEngine = QaisPoetryEngine()
    private val chatEngine = QaisChatEngine(poetryEngine)

    private val _uiState = MutableStateFlow(QaisUiState())
    val uiState: StateFlow<QaisUiState> = _uiState.asStateFlow()

    init {
        val saved = repository.loadSavedPoems()
        _uiState.value = QaisUiState(
            savedPoems = saved,
            chatMessages = listOf(
                ChatMessage(
                    isFromQais = true,
                    text = chatEngine.initialGreeting()
                )
            )
        )
    }

    fun selectTab(tab: QaisTab) {
        _uiState.update { it.copy(activeTab = tab) }
    }

    fun updateWordsInput(value: String) {
        _uiState.update { it.copy(wordsInput = value, refusalMessage = null) }
    }

    fun appendSuggestedWord(word: String) {
        _uiState.update { state ->
            val current = ArabicTextProcessor.parseWords(state.wordsInput)
            if (current.contains(word)) {
                state
            } else {
                val updated = if (state.wordsInput.isBlank()) word else "${state.wordsInput.trim().trimEnd('،', ',')}، $word"
                state.copy(wordsInput = updated, refusalMessage = null)
            }
        }
    }

    fun updateTopicInput(value: String) {
        _uiState.update { it.copy(topicInput = value, refusalMessage = null) }
    }

    fun selectStyle(style: PoetryStyle) {
        _uiState.update { it.copy(selectedStyle = style) }
    }

    fun selectLength(length: PoemLength) {
        _uiState.update {
            it.copy(
                selectedLength = length,
                verseCount = length.defaultVerses
            )
        }
    }

    fun stepVerseCount(delta: Int) {
        _uiState.update { state ->
            val next = (state.verseCount + delta).coerceIn(
                state.selectedLength.minVerses,
                state.selectedLength.maxVerses
            )
            state.copy(verseCount = next)
        }
    }

    fun selectRhyme(rhyme: RhymeFamily) {
        _uiState.update { it.copy(selectedRhyme = rhyme) }
    }

    fun selectMeter(meter: ArabicMeter) {
        _uiState.update { it.copy(selectedMeter = meter) }
    }

    fun selectSchool(school: PoeticSchool) {
        _uiState.update { it.copy(selectedSchool = school) }
    }

    fun toggleTheme(theme: PoetryTheme) {
        _uiState.update { state ->
            val next = if (state.selectedTheme == theme) null else theme
            state.copy(selectedTheme = next)
        }
    }

    fun generatePoem() {
        val state = _uiState.value
        val words = ArabicTextProcessor.parseWords(state.wordsInput)
        if (words.isEmpty() && state.topicInput.isBlank() && state.selectedTheme == null) {
            showMessage("اكتب كلمةً واحدةً على الأقل أو اختر موضوعاً لينشد لك قيس ✨")
            return
        }

        val combined = "${state.wordsInput} ${state.topicInput}"
        if (ArabicTextProcessor.isEroticRequest(combined)) {
            _uiState.update {
                it.copy(
                    refusalMessage = ArabicTextProcessor.REFUSAL_TEXT,
                    snackbarMessage = "قيس يكتب الشعر العفيف فقط 🤍"
                )
            }
            return
        }

        val poem = poetryEngine.generatePoem(
            PoemRequest(
                words = words,
                topic = state.topicInput,
                style = state.selectedStyle,
                verseCount = state.verseCount,
                rhyme = state.selectedRhyme,
                meter = state.selectedMeter,
                explicitTheme = state.selectedTheme,
                school = state.selectedSchool
            )
        )
        _uiState.update {
            it.copy(
                currentPoem = poem,
                refusalMessage = null
            )
        }
    }

    fun regenerateSingleVerse(verseIndex: Int) {
        val current = _uiState.value.currentPoem ?: return
        val updated = poetryEngine.regenerateSingleVerse(current, verseIndex)
        _uiState.update { state ->
            val updatedSaved = if (updated.isSaved) repository.savePoem(updated) else state.savedPoems
            state.copy(
                currentPoem = updated,
                savedPoems = updatedSaved,
                snackbarMessage = "تم تبديل البيت #${verseIndex + 1} بنسخةٍ جديدة ✦"
            )
        }
    }

    fun resetComposer() {
        _uiState.update {
            it.copy(
                wordsInput = "",
                topicInput = "",
                selectedStyle = PoetryStyle.JAHLI,
                selectedLength = PoemLength.SHORT,
                verseCount = PoemLength.SHORT.defaultVerses,
                selectedRhyme = RhymeFamily.AUTO,
                selectedMeter = ArabicMeter.AUTO,
                selectedSchool = PoeticSchool.AUTO,
                selectedTheme = null,
                currentPoem = null,
                refusalMessage = null,
                snackbarMessage = "صفحةٌ جديدة بانتظار قريحتك 🤍"
            )
        }
    }

    // ======================== CHAT ========================
    fun updateChatInput(value: String) {
        _uiState.update { it.copy(chatInput = value) }
    }

    fun sendChatMessage(overrideText: String? = null) {
        val raw = (overrideText ?: _uiState.value.chatInput).trim()
        if (raw.isEmpty()) return

        val lastPoem = _uiState.value.chatMessages.lastOrNull { it.poem != null }?.poem
            ?: _uiState.value.currentPoem

        val userMsg = ChatMessage(isFromQais = false, text = raw)
        val reply = chatEngine.respond(raw, lastPoem)
        val qaisMsg = ChatMessage(
            isFromQais = true,
            text = reply.text,
            poem = reply.poem
        )

        _uiState.update { state ->
            state.copy(
                chatInput = if (overrideText == null) "" else state.chatInput,
                chatMessages = state.chatMessages + userMsg + qaisMsg,
                currentPoem = reply.poem ?: state.currentPoem
            )
        }
    }

    fun clearChat() {
        _uiState.update {
            it.copy(
                chatMessages = listOf(
                    ChatMessage(isFromQais = true, text = chatEngine.initialGreeting())
                ),
                chatInput = "",
                snackbarMessage = "بدأتُ معك مجلساً جديداً 🌙"
            )
        }
    }

    // ======================== DIWAN ========================
    fun toggleSavePoem(poem: GeneratedPoem) {
        val alreadySaved = _uiState.value.savedPoems.any { it.id == poem.id }
        val updatedList = if (alreadySaved) {
            repository.deletePoem(poem.id)
        } else {
            repository.savePoem(poem)
        }
        val nowSaved = !alreadySaved
        _uiState.update { state ->
            state.copy(
                savedPoems = updatedList,
                currentPoem = if (state.currentPoem?.id == poem.id) {
                    state.currentPoem.copy(isSaved = nowSaved)
                } else {
                    state.currentPoem
                },
                chatMessages = state.chatMessages.map { msg ->
                    if (msg.poem?.id == poem.id) {
                        msg.copy(poem = msg.poem.copy(isSaved = nowSaved))
                    } else {
                        msg
                    }
                },
                snackbarMessage = if (nowSaved) "حُفظت القصيدة في ديوانك 🤍" else "أُزيلت القصيدة من الديوان"
            )
        }
    }

    fun deleteSavedPoem(poemId: String) {
        val updatedList = repository.deletePoem(poemId)
        _uiState.update { state ->
            state.copy(
                savedPoems = updatedList,
                currentPoem = if (state.currentPoem?.id == poemId) {
                    state.currentPoem.copy(isSaved = false)
                } else {
                    state.currentPoem
                },
                snackbarMessage = "تم حذف القصيدة من الديوان"
            )
        }
    }

    fun renameSavedPoem(poemId: String, newTitle: String) {
        val updatedList = repository.renamePoem(poemId, newTitle)
        _uiState.update { state ->
            state.copy(
                savedPoems = updatedList,
                currentPoem = if (state.currentPoem?.id == poemId) {
                    state.currentPoem.copy(title = newTitle.trim())
                } else {
                    state.currentPoem
                },
                snackbarMessage = "تم تحديث عنوان القصيدة ✦"
            )
        }
    }

    fun updateDiwanSearch(query: String) {
        _uiState.update { it.copy(diwanSearchQuery = query) }
    }

    fun selectDiwanStyleFilter(style: PoetryStyle?) {
        _uiState.update { it.copy(diwanStyleFilter = style) }
    }

    // ======================== ARUD GUIDE ========================
    fun composeWithMeter(meter: ArabicMeter) {
        _uiState.update {
            it.copy(
                activeTab = QaisTab.COMPOSER,
                selectedStyle = PoetryStyle.AMOUDI,
                selectedMeter = meter,
                snackbarMessage = "تم اختيار ${meter.arabicName} — اكتب كلماتك وأنشد ✦"
            )
        }
    }

    fun composeWithRhyme(rhyme: RhymeFamily) {
        _uiState.update {
            it.copy(
                activeTab = QaisTab.COMPOSER,
                selectedRhyme = rhyme,
                snackbarMessage = "تم اختيار ${rhyme.qafiyaTitle} ✦"
            )
        }
    }

    fun nextDailyVerse() {
        _uiState.update { it.copy(dailySeed = it.dailySeed + 1L) }
    }

    fun showMessage(msg: String) {
        _uiState.update { it.copy(snackbarMessage = msg) }
    }

    fun clearMessage() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }
}
