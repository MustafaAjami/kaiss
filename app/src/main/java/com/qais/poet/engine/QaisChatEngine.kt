package com.qais.poet.engine

import com.qais.poet.model.ArabicMeter
import com.qais.poet.model.GeneratedPoem
import com.qais.poet.model.PoemRequest
import com.qais.poet.model.PoetryStyle
import com.qais.poet.model.PoetryTheme
import com.qais.poet.model.RhymeFamily
import kotlin.random.Random

data class QaisReply(
    val text: String,
    val poem: GeneratedPoem? = null
)

class QaisChatEngine(
    private val poetryEngine: QaisPoetryEngine,
    private val random: Random = Random.Default
) {

    fun initialGreeting(): String =
        "أهلاً وسهلاً بك يا ضيف الشعر 🌙\n" +
            "أنا قيس، أحفظ ليل الصحراء وهمس القاهرة وعتاب الشام — وأعمل هنا معك بالكامل دون إنترنت أو أي برامج خارجية.\n\n" +
            "اطلب مني قصيدةً مباشرةً هنا (مثل: «اكتب لي قصيدة نبطية عن الغربة من 6 أبيات» أو «أنشد لي عن أمي»)، أو اسألني عن بحور الشعر العربي، أو اطلب تعديل آخر قصيدة نظمتُها لك 🤍\n\n" +
            "ملاحظة: أكتب الشعر العفيف النقي فقط."

    fun respond(userInput: String, lastPoem: GeneratedPoem?): QaisReply {
        val raw = userInput.trim()
        if (raw.isEmpty()) {
            return QaisReply("أهلاً بك يا صديقي، همسْ لي بما في خاطرك وسأصوغه لك شعراً 🌙")
        }

        // 1) Strict chaste guard
        if (ArabicTextProcessor.isEroticRequest(raw)) {
            return QaisReply(ArabicTextProcessor.REFUSAL_TEXT)
        }

        val norm = ArabicTextProcessor.normalizeArabic(raw)

        // 2) Modify last poem if user asks to adapt it
        if (lastPoem != null && isModificationRequest(norm)) {
            return handlePoemModification(raw, norm, lastPoem)
        }

        // 3) Direct poem request in chat
        if (isPoemRequest(norm)) {
            return handleDirectPoemRequest(raw)
        }

        // 4) Questions about Arabic prosody / meters
        val askedMeter = ArabicTextProcessor.detectMeterFromText(raw)
        if (askedMeter != null || norm.contains("بحور") || norm.contains("بحر الشعر") || norm.contains("العروض") || norm.contains("قافيه") || norm.contains("تفعيل")) {
            return handleMeterQuestion(askedMeter)
        }

        // 5) Questions about classical/modern Arab poets
        if (norm.contains("المتنبي") || norm.contains("امرو القيس") || norm.contains("امرؤ القيس") ||
            norm.contains("عنتره") || norm.contains("نزار") || norm.contains("الشافعي") ||
            norm.contains("جاهين") || norm.contains("الابنودي") || norm.contains("المجنون") || norm.contains("قيس بن الملوح")
        ) {
            return handlePoetQuestion(norm)
        }

        // 6) Daily verse / wisdom request
        if (norm.contains("بيت اليوم") || norm.contains("حكمه اليوم") || norm.contains("بيت حكمه") || norm.contains("اعطني بيت")) {
            val daily = poetryEngine.dailyInspiration(System.currentTimeMillis() / 1000L + random.nextInt(100))
            return QaisReply(
                "إليك هذا البيت من خزانة قيس (${daily.themeLabel} — ${daily.styleLabel}):\n\n" +
                    "${daily.verse}\n\n" +
                    "إن شئتَ أن أبني لك قصيدةً كاملة على هذا المعنى فأشِرْ لي فقط ✦"
            )
        }

        // 7) Greetings
        if (isGreeting(norm)) {
            val replies = listOf(
                "وعليكم السلام ورحمة الله يا ضيف الشعر 🌙\nقهوتي جاهزة وقلمي يشتاقُ لحروفك... عن أي معنىً تحب أن ننشد الليلة؟\n\nسَلَامٌ عَلَى قَلْبٍ يَصُونُ جِوَارِي ✦ وَيَحْفَظُ عَهْدَ الوُدِّ فِي كُلِّ دَارِ",
                "مساء الشعر والنور يا صديقي 🤍\nأهلاً بك في مجلس قيس، بخيرٍ ما دام في القلب متسعٌ للقافية... أخبرني بما يشغل بالك لأحوله لك أبياتاً.",
                "أهلاً وسهلاً بك يا رفيق الكلمة ✨\nالليل هادئ والورق بانتظارك؛ قل لي فقط: «اكتب لي قصيدة عن...» وسأنشدك فوراً."
            )
            return QaisReply(replies.random(random))
        }

        // 8) Praise / Thanks
        if (norm.contains("شكرا") || norm.contains("يسلمو") || norm.contains("ابدعت") ||
            norm.contains("رائع") || norm.contains("جميل") || norm.contains("سلمت") || norm.contains("احسنت")
        ) {
            val replies = listOf(
                "شهادتك تاجٌ على رأس قصيدي يا صديقي 🤍\nإنما الجمال من ذوقك الرفيع، وإن شئتَ قصيدةً أخرى أو قافيةً جديدة فأنا حاضرٌ دائماً.",
                "بارك الله فيك يا ضيف الشعر 🌙\nيسعدني أن الكلمات لامست قلبك — هل نحفظها في ديوانك أم ننظم أختاً لها ببحرٍ آخر؟"
            )
            return QaisReply(replies.random(random))
        }

        // 9) If user wrote a rich topic phrase (>= 3 words) or named a clear theme, treat warmly and offer/compose
        val detectedTheme = ArabicTextProcessor.detectTheme(emptyList(), raw, null)
        val hasTopicSignal = raw.split(Regex("\\s+")).size >= 2 && (
            ArabicTextProcessor.detectStyleFromText(raw) != null ||
                detectedTheme != PoetryTheme.LONGING ||
                norm.contains("عن ")
            )
        if (hasTopicSignal) {
            return handleDirectPoemRequest(raw)
        }

        // 10) General conversational fallback in Qais persona
        return QaisReply(
            "سمعتُك بقلبي يا صديقي 🤍\n" +
                "أنا قيس، شاعرك الوفي؛ تجدني بارعاً حين نصنع من المشاعر قصائد عفيفةً تبقى.\n" +
                "جرّب أن تقول لي مثلاً: «اكتب لي قصيدة عمودية عن الصداقة» أو «أنشد لي 5 أبيات شامية عن القهوة والليل» 🌙"
        )
    }

    private fun isGreeting(norm: String): Boolean {
        val greets = listOf("السلام", "مرحبا", "اهلا", "هلا", "مساء", "صباح", "كيف حالك", "شلونك", "ازيك", "اخبارك", "من انت")
        return greets.any { norm.contains(it) } && !isPoemRequest(norm)
    }

    private fun isPoemRequest(norm: String): Boolean {
        val triggers = listOf(
            "اكتب", "انشد", "نظم", "قصيده", "شعر", "ابيات", "بيتين", "اسطر",
            "غزل", "مدح", "عتاب", "رثاء", "فخر", "موال", "اعطني قصيده", "بدي قصيده", "عايز قصيده"
        )
        return triggers.any { norm.contains(it) }
    }

    private fun isModificationRequest(norm: String): Boolean {
        val modTriggers = listOf(
            "اطول", "اقصر", "زد ", "زود", "غير القافيه", "بدل القافيه", "حولها", "اجعلها",
            "اعدها", "غيرها", "قصيده اخرى", "بيت اضافي", "اضف كلمه", "غير النوع", "حزينه اكثر", "مفرحه اكثر"
        )
        return modTriggers.any { norm.contains(it) }
    }

    private fun handleDirectPoemRequest(raw: String): QaisReply {
        val style = ArabicTextProcessor.detectStyleFromText(raw) ?: PoetryStyle.FASIH
        val count = ArabicTextProcessor.detectVerseCountFromText(raw) ?: 4
        val rhyme = ArabicTextProcessor.detectRhymeFromText(raw) ?: RhymeFamily.AUTO
        val meter = ArabicTextProcessor.detectMeterFromText(raw) ?: ArabicMeter.AUTO
        val school = ArabicTextProcessor.detectSchoolFromText(raw) ?: com.qais.poet.model.PoeticSchool.AUTO
        val keywords = ArabicTextProcessor.extractNaturalKeywords(raw)

        val poem = poetryEngine.generatePoem(
            PoemRequest(
                words = keywords,
                topic = raw,
                style = style,
                verseCount = count,
                rhyme = rhyme,
                meter = meter,
                school = school
            )
        )
        val formatted = "${poem.greeting}\n\n${poem.bodyText()}\n\n${poem.closingNote}"
        return QaisReply(text = formatted, poem = poem)
    }

    private fun handlePoemModification(raw: String, norm: String, lastPoem: GeneratedPoem): QaisReply {
        val newStyle = ArabicTextProcessor.detectStyleFromText(raw) ?: lastPoem.style
        var newRhyme = ArabicTextProcessor.detectRhymeFromText(raw) ?: lastPoem.rhyme
        val newMeter = ArabicTextProcessor.detectMeterFromText(raw) ?: (lastPoem.meter ?: ArabicMeter.AUTO)
        val newSchool = ArabicTextProcessor.detectSchoolFromText(raw) ?: lastPoem.school
        var newCount = ArabicTextProcessor.detectVerseCountFromText(raw) ?: lastPoem.verses.size
        var newTheme: PoetryTheme? = lastPoem.theme
        val words = lastPoem.words.toMutableList()

        when {
            norm.contains("اطول") || norm.contains("زد") || norm.contains("زود") || norm.contains("اضافي") -> {
                newCount = (lastPoem.verses.size + 2).coerceAtMost(15)
            }
            norm.contains("اقصر") -> {
                newCount = (lastPoem.verses.size - 2).coerceAtLeast(2)
            }
        }

        if (norm.contains("غير القافيه") || norm.contains("بدل القافيه")) {
            if (newRhyme == lastPoem.rhyme) {
                newRhyme = RhymeFamily.concreteFamilies.filter { it != lastPoem.rhyme }.random(random)
            }
        }

        if (norm.contains("حزينه") || norm.contains("حزن")) newTheme = PoetryTheme.FAREWELL
        if (norm.contains("مفرحه") || norm.contains("فرح")) newTheme = PoetryTheme.CELEBRATION
        if (norm.contains("حماسيه") || norm.contains("فخر")) newTheme = PoetryTheme.PRIDE

        val addWordMatch = Regex("(?:أضف|اضف)\\s+(?:كلمة|كلمه)?\\s*([\\u0600-\\u06FF]+)").find(raw)
        if (addWordMatch != null) {
            val w = addWordMatch.groupValues[1].trim()
            if (w.isNotBlank() && w !in words) words.add(w)
        }

        val updatedPoem = poetryEngine.generatePoem(
            PoemRequest(
                words = words,
                topic = if (lastPoem.topic.isNotBlank()) lastPoem.topic else raw,
                style = newStyle,
                verseCount = newCount,
                rhyme = newRhyme,
                meter = newMeter,
                explicitTheme = newTheme,
                school = newSchool
            )
        )
        val intro = "على عينَيَّ ورأسي يا صديقي — عدَّلتُ لك القصيدة كما طلبتَ (${updatedPoem.metadataLine()}):"
        return QaisReply(
            text = "$intro\n\n${updatedPoem.bodyText()}\n\n${updatedPoem.closingNote}",
            poem = updatedPoem
        )
    }

    private fun handleMeterQuestion(meter: ArabicMeter?): QaisReply {
        if (meter != null && meter != ArabicMeter.AUTO) {
            return QaisReply(
                "يا سلام على سؤالك عن ${meter.arabicName} 🌙\n\n" +
                    "• تفعيلاته: ${meter.tafeelat}\n" +
                    "• مفتاحه: ${meter.keyVerse}\n" +
                    "• روحه الشعرية: ${meter.moodNote}\n\n" +
                    "إن أحببتَ أن أنظم لك قصيدةً عموديةً على ${meter.arabicName} الآن، قل لي فقط موضوعها! ✦"
            )
        }
        return QaisReply(
            "بحور الشعر العربي التي وضعها الخليل بن أحمد ستةَ عشرَ بحراً، وأقربها إلى القلب:\n" +
                "• الطويل: سيد المعلقات والجزالة والفخر.\n" +
                "• الكامل: غزير الموسيقى، يجمع الرقة والحماسة.\n" +
                "• البسيط: عذب النغمة في الشوق والحكمة.\n" +
                "• الوافر والمتقارب والرمل: أنغامٌ رشيقة للوجدان والحنين.\n\n" +
                "يمكنك أيضاً تصفح تبويب «العروض» بالأسفل لتجربة كل بحرٍ بضغطة زر ✦"
        )
    }

    private fun handlePoetQuestion(norm: String): QaisReply {
        val text = when {
            norm.contains("المتنبي") ->
                "أبو الطيب المتنبي مالئ الدنيا وشاغل الناس! جمع الفخر والحكمة حتى صارت أبياته أمثالاً تسير بها الركبان.\nهل تحب أن أنشد لك قصيدةً عموديةً بروح الفخر والحكمة؟ 🌙"
            norm.contains("امرو القيس") || norm.contains("امرؤ القيس") ->
                "امرؤ القيس أميرُ شعراء الجاهلية وحاملُ لواء الوقوف على الأطلال؛ علَّم الشعرَ كيف يصف الليلَ والخيلَ والمطر.\nإن شئتَ أكتب لك قصيدةً جاهليةً بجزالة البادية الآن ✦"
            norm.contains("عنتره") ->
                "عنترة بن شداد فارسُ الشهامة والحبِّ العفيف، جمع بين حَدِّ السيف ورقة الوفاء.\nقل لي كلماتك وسأنظم لك قصيدةً تحمل شيئاً من شموخه 🤍"
            norm.contains("الشافعي") ->
                "ديوان الإمام الشافعي مدرسةٌ في الحكمة والأدب وصفاء النفس، أبياته بلسمٌ للقلب في كل زمان.\nهل ننظم الآن أبياتاً في الحكمة والصبر؟ 🌙"
            norm.contains("جاهين") || norm.contains("الابنودي") ->
                "صلاح جاهين وعبد الرحمن الأبنودي روحُ العامية المصرية الدافئة؛ بساطةٌ في اللفظ وعمقٌ يلمس القلب.\nجرّب أن تطلب مني قصيدةً مصريةً وسأطربك 🤍"
            else ->
                "شعراء العربية نجومٌ لا تأفل، من قيس بن الملوح في عفاف حبه إلى شعراء اليوم في رقة صورهم.\nأخبرني بأي أسلوبٍ تحب أن نكتب الآن وسأنشدك فوراً ✨"
        }
        return QaisReply(text)
    }
}
