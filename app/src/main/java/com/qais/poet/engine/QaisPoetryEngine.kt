package com.qais.poet.engine

import com.qais.poet.model.ArabicMeter
import com.qais.poet.model.GeneratedPoem
import com.qais.poet.model.PoemRequest
import com.qais.poet.model.PoemVerse
import com.qais.poet.model.PoetryStyle
import com.qais.poet.model.PoetryTheme
import com.qais.poet.model.RhymeFamily
import kotlin.random.Random

class QaisPoetryEngine(
    private val random: Random = Random.Default
) {
    private var lastAutoRhyme: RhymeFamily? = null

    fun generatePoem(request: PoemRequest): GeneratedPoem {
        val count = request.verseCount.coerceIn(2, 15)
        val cleanWords = request.words.map { it.trim() }.filter { it.isNotBlank() }
        val theme = ArabicTextProcessor.detectTheme(cleanWords, request.topic, request.explicitTheme)
        val rhyme = resolveRhyme(request.rhyme, cleanWords)
        val meter = resolveMeter(request.style, request.meter, theme)

        val usedTexts = HashSet<String>()
        val verses = ArrayList<PoemVerse>(count)

        val openings = getOpenings(request.style, rhyme, theme).shuffled(random)
        val wordFrames = getWordFrames(request.style, rhyme).shuffled(random)
        val themePool = getThemePool(request.style, theme, rhyme).shuffled(random)
        val fillerPool = getExtraStyleVerses(request.style, rhyme).shuffled(random)
        val closings = getClosings(request.style, rhyme).shuffled(random)

        fun pickUnused(pool: List<VerseTemplate>, word: String? = null): PoemVerse? {
            for (tpl in pool) {
                val v = instantiateTemplate(tpl, word)
                val key = ArabicTextProcessor.normalizeArabic(v.plainText())
                if (usedTexts.add(key)) return v
            }
            return null
        }

        // Distribute user words into slots so 100% of user words appear verbatim
        val wordSlots = buildWordSlots(cleanWords, count)
        val hasSeparateOpening = count > wordSlots.size && count >= 3
        val hasSeparateClosing = count > wordSlots.size + (if (hasSeparateOpening) 1 else 0) && count >= 3

        // 1) Opening verse
        if (hasSeparateOpening) {
            pickUnused(openings)?.let { verses.add(it) }
        }

        // 2) Body verses weaving all user words + theme enrichment
        val targetBeforeClosing = if (hasSeparateClosing) count - 1 else count
        val bodyVerses = ArrayList<PoemVerse>()

        var frameCursor = 0
        for (slot in wordSlots) {
            val verse = if (slot.size == 1) {
                val w = slot[0]
                var chosen: PoemVerse? = null
                for (attempt in wordFrames.indices) {
                    val tpl = wordFrames[(frameCursor + attempt) % wordFrames.size]
                    val candidate = instantiateTemplate(tpl, w)
                    val key = ArabicTextProcessor.normalizeArabic(candidate.plainText())
                    if (usedTexts.add(key)) {
                        frameCursor = (frameCursor + attempt + 1) % wordFrames.size
                        chosen = candidate
                        break
                    }
                }
                chosen ?: instantiateTemplate(wordFrames.first(), w)
            } else {
                val w1 = slot[0]
                val w2 = slot.drop(1).joinToString(" و")
                val tpl = dualWordTemplate(request.style, rhyme, w1, w2)
                val candidate = PoemVerse(
                    firstHemistich = tpl.first,
                    secondHemistich = tpl.second,
                    embeddedWord = slot.joinToString("، ")
                )
                usedTexts.add(ArabicTextProcessor.normalizeArabic(candidate.plainText()))
                candidate
            }
            bodyVerses.add(verse)
        }

        // Add theme-specific verses to enrich topic alignment
        val themeVersesAdded = ArrayList<PoemVerse>()
        for (tpl in themePool) {
            if (verses.size + bodyVerses.size + themeVersesAdded.size >= targetBeforeClosing) break
            val v = instantiateTemplate(tpl, null)
            if (usedTexts.add(ArabicTextProcessor.normalizeArabic(v.plainText()))) {
                themeVersesAdded.add(v)
            }
        }

        // Interleave word verses and theme verses for natural poetic flow
        val interleaved = ArrayList<PoemVerse>()
        val maxLen = maxOf(bodyVerses.size, themeVersesAdded.size)
        for (i in 0 until maxLen) {
            if (i < bodyVerses.size) interleaved.add(bodyVerses[i])
            if (i < themeVersesAdded.size) interleaved.add(themeVersesAdded[i])
        }
        verses.addAll(interleaved)

        // Fill remaining verses before closing with rich style/rhyme pool
        val secondaryPools = listOf(fillerPool, openings.drop(1))
        for (pool in secondaryPools) {
            for (tpl in pool) {
                if (verses.size >= targetBeforeClosing) break
                val v = instantiateTemplate(tpl, null)
                if (usedTexts.add(ArabicTextProcessor.normalizeArabic(v.plainText()))) {
                    verses.add(v)
                }
            }
        }

        // If still short (very long poem), borrow unused theme verses from adjacent themes on same rhyme
        if (verses.size < targetBeforeClosing) {
            val otherThemes = PoetryTheme.entries.filter { it != theme }.shuffled(random)
            for (other in otherThemes) {
                for (tpl in getThemePool(request.style, other, rhyme)) {
                    if (verses.size >= targetBeforeClosing) break
                    val v = instantiateTemplate(tpl, null)
                    if (usedTexts.add(ArabicTextProcessor.normalizeArabic(v.plainText()))) {
                        verses.add(v)
                    }
                }
                if (verses.size >= targetBeforeClosing) break
            }
        }

        // 3) Closing verse
        if (verses.size < count) {
            pickUnused(closings)?.let { verses.add(it) }
        }
        // Final safety pad to guarantee exact requested count
        while (verses.size < count) {
            val fallbackWord = cleanWords.getOrNull(verses.size % cleanWords.size.coerceAtLeast(1))
            val tpl = wordFrames[verses.size % wordFrames.size]
            verses.add(
                instantiateTemplate(
                    tpl,
                    fallbackWord ?: defaultPoeticWord(theme)
                )
            )
        }

        val finalVerses = verses.take(count)

        return GeneratedPoem(
            title = generateTitle(theme, cleanWords, request.style),
            greeting = buildGreeting(request.style, theme),
            closingNote = buildClosingPrompt(request.style),
            style = request.style,
            theme = theme,
            rhyme = rhyme,
            meter = meter,
            verses = finalVerses,
            words = cleanWords,
            topic = request.topic.trim()
        )
    }

    fun regenerateSingleVerse(poem: GeneratedPoem, index: Int): GeneratedPoem {
        if (index !in poem.verses.indices) return poem
        val target = poem.verses[index]
        val existingNorm = poem.verses.map { ArabicTextProcessor.normalizeArabic(it.plainText()) }.toSet()

        val candidates: List<PoemVerse> = if (!target.embeddedWord.isNullOrBlank()) {
            val wordParts = target.embeddedWord.split("، ").map { it.trim() }.filter { it.isNotBlank() }
            if (wordParts.size == 1) {
                getWordFrames(poem.style, poem.rhyme)
                    .shuffled(random)
                    .map { instantiateTemplate(it, wordParts[0]) }
            } else {
                val w1 = wordParts[0]
                val w2 = wordParts.drop(1).joinToString(" و")
                listOf(
                    instantiateTemplate(dualWordTemplate(poem.style, poem.rhyme, w1, w2), null)
                        .copy(embeddedWord = target.embeddedWord),
                    instantiateTemplate(
                        getWordFrames(poem.style, poem.rhyme).random(random),
                        "$w1 و$w2"
                    ).copy(embeddedWord = target.embeddedWord)
                )
            }
        } else {
            val pool = buildList {
                if (index == 0) addAll(getOpenings(poem.style, poem.rhyme, poem.theme))
                if (index == poem.verses.lastIndex) addAll(getClosings(poem.style, poem.rhyme))
                addAll(getThemePool(poem.style, poem.theme, poem.rhyme))
                addAll(getExtraStyleVerses(poem.style, poem.rhyme))
                for (t in PoetryTheme.entries.shuffled(random).take(3)) {
                    addAll(getThemePool(poem.style, t, poem.rhyme))
                }
            }.shuffled(random)
            pool.map { instantiateTemplate(it, null) }
        }

        val replacement = candidates.firstOrNull {
            ArabicTextProcessor.normalizeArabic(it.plainText()) !in existingNorm
        } ?: candidates.firstOrNull() ?: return poem

        val updated = poem.verses.toMutableList()
        updated[index] = replacement.copy(embeddedWord = target.embeddedWord)
        return poem.copy(verses = updated)
    }

    fun dailyInspiration(daySeed: Long): DailyInspiration {
        val index = ((daySeed % DAILY_VERSES.size) + DAILY_VERSES.size).toInt() % DAILY_VERSES.size
        return DAILY_VERSES[index]
    }

    private fun buildWordSlots(words: List<String>, count: Int): List<List<String>> {
        if (words.isEmpty()) return emptyList()
        if (words.size <= count) {
            return words.map { listOf(it) }
        }
        // Distribute extra words across `count` buckets so every word appears verbatim
        val buckets = List(count) { mutableListOf<String>() }
        words.forEachIndexed { idx, w ->
            buckets[idx % count].add(w)
        }
        return buckets
    }

    private fun resolveRhyme(requested: RhymeFamily, words: List<String>): RhymeFamily {
        if (requested != RhymeFamily.AUTO) return requested
        val concrete = RhymeFamily.concreteFamilies
        // 40% chance to harmonize with user word ending if available and different from last auto rhyme
        val suggested = ArabicTextProcessor.suggestedRhymeForWords(words)
        if (suggested != null && suggested != lastAutoRhyme && random.nextInt(10) < 4) {
            lastAutoRhyme = suggested
            return suggested
        }
        val pool = concrete.filter { it != lastAutoRhyme }
        val picked = pool[random.nextInt(pool.size)]
        lastAutoRhyme = picked
        return picked
    }

    private fun resolveMeter(style: PoetryStyle, requested: ArabicMeter, theme: PoetryTheme): ArabicMeter? {
        if (!style.usesClassicalMeter) return null
        if (requested != ArabicMeter.AUTO) return requested
        return when {
            style == PoetryStyle.JAHLI -> listOf(ArabicMeter.TAWIL, ArabicMeter.KAMIL, ArabicMeter.WAFIR).random(random)
            theme == PoetryTheme.PRIDE -> ArabicMeter.TAWIL
            theme == PoetryTheme.WISDOM -> ArabicMeter.BASIT
            theme == PoetryTheme.NIGHT_COFFEE || theme == PoetryTheme.LONGING -> ArabicMeter.RAMAL
            else -> listOf(ArabicMeter.KAMIL, ArabicMeter.BASIT, ArabicMeter.WAFIR, ArabicMeter.MUTAQARIB).random(random)
        }
    }

    private fun instantiateTemplate(template: VerseTemplate, word: String?): PoemVerse {
        val clean = word?.trim().orEmpty()
        val f = if (clean.isNotEmpty()) template.first.replace("{w}", clean) else template.first
        val s = template.second?.let { if (clean.isNotEmpty()) it.replace("{w}", clean) else it }
        return PoemVerse(
            firstHemistich = f,
            secondHemistich = s,
            embeddedWord = word
        )
    }

    private fun getOpenings(style: PoetryStyle, rhyme: RhymeFamily, theme: PoetryTheme): List<VerseTemplate> =
        when (style) {
            PoetryStyle.JAHLI -> ClassicalCorpus.jahliOpenings[rhyme].orEmpty()
            PoetryStyle.AMOUDI -> ClassicalCorpus.amoudiOpenings[rhyme].orEmpty()
            PoetryStyle.FASIH -> ClassicalCorpus.fasihOpenings[rhyme].orEmpty()
            PoetryStyle.NABATI -> DialectAndProseCorpus.nabatiOpenings[rhyme].orEmpty()
            PoetryStyle.SHAMI -> DialectAndProseCorpus.shamiOpenings[rhyme].orEmpty()
            PoetryStyle.MASRI -> DialectAndProseCorpus.masriOpenings[rhyme].orEmpty()
            PoetryStyle.NATHRI -> DialectAndProseCorpus.nathriOpenings[theme].orEmpty()
        }

    private fun getWordFrames(style: PoetryStyle, rhyme: RhymeFamily): List<VerseTemplate> =
        when (style) {
            PoetryStyle.JAHLI -> ClassicalCorpus.jahliWordFrames[rhyme].orEmpty()
            PoetryStyle.AMOUDI -> ClassicalCorpus.amoudiWordFrames[rhyme].orEmpty()
            PoetryStyle.FASIH -> ClassicalCorpus.fasihWordFrames[rhyme].orEmpty()
            PoetryStyle.NABATI -> DialectAndProseCorpus.nabatiWordFrames[rhyme].orEmpty()
            PoetryStyle.SHAMI -> DialectAndProseCorpus.shamiWordFrames[rhyme].orEmpty()
            PoetryStyle.MASRI -> DialectAndProseCorpus.masriWordFrames[rhyme].orEmpty()
            PoetryStyle.NATHRI -> DialectAndProseCorpus.nathriWordFrames
        }

    private fun getThemePool(style: PoetryStyle, theme: PoetryTheme, rhyme: RhymeFamily): List<VerseTemplate> =
        when (style) {
            PoetryStyle.JAHLI, PoetryStyle.AMOUDI -> ClassicalCorpus.classicalThemeVerses(theme, rhyme)
            PoetryStyle.FASIH -> ClassicalCorpus.classicalThemeVerses(theme, rhyme).map {
                if (it.second != null) VerseTemplate("${it.first}، ${it.second}") else it
            }
            PoetryStyle.NABATI, PoetryStyle.SHAMI, PoetryStyle.MASRI, PoetryStyle.NATHRI ->
                DialectAndProseCorpus.dialectOrProseThemeVerses(style, theme, rhyme)
        }

    private fun getClosings(style: PoetryStyle, rhyme: RhymeFamily): List<VerseTemplate> =
        when (style) {
            PoetryStyle.JAHLI, PoetryStyle.AMOUDI -> ClassicalCorpus.classicalClosings[rhyme].orEmpty()
            PoetryStyle.FASIH -> ClassicalCorpus.fasihClosings[rhyme].orEmpty()
            PoetryStyle.NABATI -> DialectAndProseCorpus.nabatiClosings[rhyme].orEmpty()
            PoetryStyle.SHAMI -> DialectAndProseCorpus.shamiClosings[rhyme].orEmpty()
            PoetryStyle.MASRI -> DialectAndProseCorpus.masriClosings[rhyme].orEmpty()
            PoetryStyle.NATHRI -> DialectAndProseCorpus.nathriClosings
        }

    private fun dualWordTemplate(style: PoetryStyle, rhyme: RhymeFamily, w1: String, w2: String): VerseTemplate =
        when (style) {
            PoetryStyle.JAHLI, PoetryStyle.AMOUDI, PoetryStyle.FASIH ->
                ClassicalCorpus.dualWordFrame(style, rhyme, w1, w2)
            else -> DialectAndProseCorpus.dualWordFrame(style, rhyme, w1, w2)
        }

    private fun getExtraStyleVerses(style: PoetryStyle, rhyme: RhymeFamily): List<VerseTemplate> {
        // Extra poetic verses so even 15-verse poems stay deeply eloquent and unique
        return when (style) {
            PoetryStyle.JAHLI, PoetryStyle.AMOUDI -> when (rhyme) {
                RhymeFamily.RA -> listOf(
                    VerseTemplate("تَسِيرُ القَوَافِي فِي سُكُونِ الأَسْحَارِ", "فَتَحْمِلُ نَبْضاً صَادِقاً فِي المَسَارِ"),
                    VerseTemplate("لَنَا فِي سَمَاءِ الوُدِّ أَطْهَرُ مَدَارِ", "يُضِيءُ بِطُهْرِ القَلْبِ دُونَ انْحِسَارِ"),
                    VerseTemplate("سَهِرْنَا نَعُدُّ النَّجْمَ بَيْنَ الدِّيَارِ", "وَنَحْفَظُ عَهْدَ الصِّدْقِ خَيْرَ اخْتِيَارِ"),
                    VerseTemplate("وَكَمْ كَلِمَةٍ تَحْيَا كَعِطْرِ الأَزْهَارِ", "إِذَا نَبَعَتْ مِنْ خَافِقٍ ذِي وَقَارِ")
                )
                RhymeFamily.MEEM -> listOf(
                    VerseTemplate("تَرِقُّ المَعَانِي حِينَ يَصْفُو الكَلَامِ", "وَيَهْمِي نَدَى الإِحْسَاسِ مِثْلَ الغَمَامِ"),
                    VerseTemplate("لِكُلِّ جَمِيلٍ فِي الضُّلُوعِ مَقَامِ", "يَدُومُ عَلَى الأَيَّامِ حُسْنَ الدَّوَامِ"),
                    VerseTemplate("إِذَا جَمَعَتْنَا نَفْحَةٌ مِنْ سَلَامِ", "تَلاشَتْ هُمُومُ النَّفْسِ قَبْلَ المَنَامِ"),
                    VerseTemplate("وَمَا زَالَ شِعْرُ الصِّدْقِ بَيْنَ الأَنَامِ", "مَنَاراً يُضِيءُ الدَّرْبَ وَسْطَ الظَّلَامِ")
                )
                RhymeFamily.LAM -> listOf(
                    VerseTemplate("أُقَلِّبُ طَرْفِي فِي بَهَاءِ الهِلَالِ", "فَتَغْمُرُ قَلْبِي رَاحَةٌ فِي الخَيَالِ"),
                    VerseTemplate("وَمَا قِيمَةُ الأَشْعَارِ دُونَ الجَمَالِ", "إِذَا لَمْ تَكُنْ نَبْعاً نَقِيّاً زُلَالِ"),
                    VerseTemplate("نَسِيرُ عَلَى عَهْدٍ كَرِيمِ المَآلِ", "نَصُونُ بِهِ الأَخْلَاقَ فِي كُلِّ حَالِ"),
                    VerseTemplate("تَبَسَّمَتِ الأَبْيَاتُ عِنْدَ الوِصَالِ", "وَفَاحَتْ كَعِطْرِ الطَّلِّ فَوْقَ التِّلَالِ")
                )
                RhymeFamily.NOON -> listOf(
                    VerseTemplate("أَصُوغُ القَوَافِي مِنْ صَفَاءِ اليَقِينِ", "فَتَغْدُو لِقَلْبِ الصَّبِّ خَيْرَ المُعِينِ"),
                    VerseTemplate("تَتَابَعُ أَيَّامُ الحَيَاةِ السِّنِينِ", "وَيَبْقَى جَمَالُ الصِّدْقِ حُلْوَ الرَّنِينِ"),
                    VerseTemplate("وَمَا خَابَ مَنْ أَحْيَا فُؤَاداً أَمِينِ", "بِلُطْفِ حَدِيثٍ يُبْهِجُ السَّامِعِينِ"),
                    VerseTemplate("سَكَبْتُ سُطُورَ الوُدِّ تَحْتَ الغُصُونِ", "لِتَرْوِيَ شَوْقَ الرُّوحِ بَعْدَ السُّكُونِ")
                )
                RhymeFamily.DAL -> listOf(
                    VerseTemplate("أُعَلِّقُ آمَالِي بِنُورِ الرَّشَادِ", "وَأَمْضِي بِنَفْسٍ حُرَّةٍ فِي البِلَادِ"),
                    VerseTemplate("إِذَا صَدَقَتْ فِي النَّاسِ رُوحُ الوِدَادِ", "تَفَتَّحَ زَهْرُ الأُنْسِ فِي كُلِّ وَادِ"),
                    VerseTemplate("نُسَطِّرُ لِلأَيَّامِ أَحْلَى المِيعَادِ", "وَنَحْفَظُ نَبْضَ الخَيْرِ وَسْطَ الفُؤَادِ"),
                    VerseTemplate("وَيَبْقَى الأَثَرُ الطَّيِّبُ خَيْرَ عِمَادِ", "يَزِيدُ مَعَ الأَزْمَانِ فِي الازْدِيَادِ")
                )
                RhymeFamily.BA -> listOf(
                    VerseTemplate("تَهَادَتْ حُرُوفُ الشِّعْرِ مِثْلَ السَّحَابِ", "تُرَوِّي قُلُوباً أَتْعَبَتْهَا الصِّعَابِ"),
                    VerseTemplate("وَمَا أَجْمَلَ الإِخْلَاصَ بَيْنَ الصِّحَابِ", "إِذَا قِيلَ قَوْلُ الحَقِّ دُونَ ارْتِيَابِ"),
                    VerseTemplate("لَنَا فِي دُرُوبِ الخَيْرِ أَرْحَبُ بَابِ", "وَعَزْمٌ نَقِيٌّ لَا يَخَافُ الضَّبَابِ"),
                    VerseTemplate("تُضِيءُ المَعَانِي الصَّادِقَاتُ الكِتَابِ", "كَمَا يَسْطَعُ النَّجْمُ البَهِيجُ الشِّهَابِ")
                )
                else -> listOf(
                    VerseTemplate("تَرَقْرَقَ صَوْتُ الشِّعْرِ عَذْبَ السَّمَاعِ", "وَأَشْرَقَ فِي الأَرْوَاحِ أَبْهَى شُعَاعِ"),
                    VerseTemplate("نُرَتِّبُ أَحْلَامَ المُنَى بِاتِّسَاعِ", "وَنَرْفَعُ لِلآمَالِ أَعْلَى شِرَاعِ"),
                    VerseTemplate("فَلَا تَخْشَ تِيهَ الدَّرْبِ أَوْ مِنْ ضَيَاعِ", "مَعَ الصِّدْقِ تَسْمُو النَّفْسُ نَحْوَ ارْتِفَاعِ"),
                    VerseTemplate("وَيَبْقَى جَمَالُ القَوْلِ خَيْرَ المَتَاعِ", "يُؤَلِّفُ بَيْنَ النَّاسِ فِي كُلِّ بِقَاعِ")
                )
            }
            PoetryStyle.FASIH -> getExtraStyleVerses(PoetryStyle.AMOUDI, rhyme).map {
                VerseTemplate("${it.first}، ${it.second.orEmpty()}")
            }
            PoetryStyle.NABATI -> listOf(
                VerseTemplate("نظم القوافي له طراوة وهيبه", "لا صغتها من قلب صافي ومختار"),
                VerseTemplate("والطيب يبقى سيرته ما تغيبه", "لو طالت الايام ودارت الاقدار"),
                VerseTemplate("وعز النفوس الحرة اللي تجيبه", "صدق النوايا وابتسامة الأخيار")
            ).map {
                // Ensure exact rhyme matching by pairing with rhyme tail
                val tail = when (rhyme) {
                    RhymeFamily.RA -> "في كل دار"
                    RhymeFamily.MEEM -> "بين الكرام"
                    RhymeFamily.LAM -> "طول الليال"
                    RhymeFamily.NOON -> "مر السنين"
                    RhymeFamily.DAL -> "وسط الفؤاد"
                    RhymeFamily.BA -> "مثل السحاب"
                    else -> "طيب الطباع"
                }
                VerseTemplate(it.first, "وتبقى المعاني الصادقة $tail")
            }
            PoetryStyle.SHAMI -> listOf(
                VerseTemplate("بهالمسا الدافي بتحلى القعدة والغنية، وبيصفى القلب من كل هم وبلا"),
                VerseTemplate("الورد بيتفتح لما يسمع كلام حلو، والروح بتطير بسما الفرح والهنا"),
                VerseTemplate("يا ما أحلى الصدق لما يجمع القلوب، ويخلي المحبة دايماً عنا")
            ).map {
                val tail = when (rhyme) {
                    RhymeFamily.RA -> "ويضوّي هالدار"
                    RhymeFamily.MEEM -> "ويعم السلام"
                    RhymeFamily.LAM -> "ويرتاح البال"
                    RhymeFamily.NOON -> "وتضحك العيون"
                    RhymeFamily.DAL -> "جوا الفؤاد"
                    RhymeFamily.BA -> "يا أغلى الصحاب"
                    else -> "بأحلى شعاع"
                }
                VerseTemplate("${it.first.substringBefore("،")}، $tail")
            }
            PoetryStyle.MASRI -> listOf(
                VerseTemplate("أصل الكلام الحلو بيداوي الجراح"),
                VerseTemplate("والضحكة الصافية بتفرّح القلوب"),
                VerseTemplate("والنية الطيبة بتجيب الخير دايماً")
            ).map {
                val tail = when (rhyme) {
                    RhymeFamily.RA -> "وتنور الدار ليل ونهار"
                    RhymeFamily.MEEM -> "وتملى أيامنا خير وسلام"
                    RhymeFamily.LAM -> "وتهدّي في لحظة كل بال"
                    RhymeFamily.NOON -> "وتفضل ذكرى حلوة طول السنين"
                    RhymeFamily.DAL -> "وتعيش دايماً جوا الفؤاد"
                    RhymeFamily.BA -> "وتجمعنا سوا يا أغلى الصحاب"
                    else -> "وتضوي سمانا بأحلى شعاع"
                }
                VerseTemplate("${it.first}، $tail")
            }
            PoetryStyle.NATHRI -> listOf(
                VerseTemplate("في الصمتِ أحياناً كلامٌ أصدقُ من ألفِ خطبة، ونظرةٌ تغني عن ديوانٍ كامل."),
                VerseTemplate("تعلَّم أن تتركَ في كلِّ مكانٍ تعبرهُ أثراً دافئاً يشبهُ الضوءَ بعد المطر."),
                VerseTemplate("بعضُ اللحظاتِ قصيرةٌ في عمرِ الساعة، لكنها تمتدُّ كالأبديةِ في ذاكرةِ القلب."),
                VerseTemplate("نكتبُ الشعرَ لأنَّ الأرواحَ تحتاجُ نافذةً تتنفسُ منها حين يضيقُ بها الضجيج."),
                VerseTemplate("كم هو جميلٌ أن تبقى نقياً رغم تغيُّرِ الفصول، وفياً رغم ابتعادِ المسافات."),
                VerseTemplate("تبتسمُ الحياةُ للذين يحملونَ في صدورهم ربيعاً لا ينتظرُ إذنَ التقويم.")
            )
        }
    }

    private fun defaultPoeticWord(theme: PoetryTheme): String = when (theme) {
        PoetryTheme.MOTHER -> "دعاءُ أمي"
        PoetryTheme.FAREWELL -> "طيفُ الوداع"
        PoetryTheme.PRIDE -> "عزُّ النفس"
        PoetryTheme.WISDOM -> "نورُ الحكمة"
        PoetryTheme.FRIENDSHIP -> "عهدُ الصداقة"
        PoetryTheme.CELEBRATION -> "فرحةُ القلب"
        PoetryTheme.HOMELAND -> "ترابُ الوطن"
        PoetryTheme.NIGHT_COFFEE -> "قمرُ الليل"
        PoetryTheme.NATURE -> "عطرُ المطر"
        PoetryTheme.HOPE_PRAYER -> "نورُ الأمل"
        PoetryTheme.CHASTE_LOVE -> "نقاءُ الوفاء"
        PoetryTheme.LONGING -> "نبضُ الحنين"
    }

    private fun generateTitle(theme: PoetryTheme, words: List<String>, style: PoetryStyle): String {
        val firstWord = words.firstOrNull()?.takeIf { it.length <= 18 }
        return when {
            firstWord != null && theme == PoetryTheme.MOTHER -> "في رحابِ أمي و$firstWord"
            firstWord != null && style == PoetryStyle.JAHLI -> "على أطلالِ $firstWord"
            firstWord != null && style == PoetryStyle.NABATI -> "طواريق $firstWord"
            firstWord != null && style == PoetryStyle.NATHRI -> "همسُ $firstWord"
            firstWord != null -> when (theme) {
                PoetryTheme.FAREWELL -> "رسالةُ وداعٍ إلى $firstWord"
                PoetryTheme.PRIDE -> "شموخُ $firstWord"
                PoetryTheme.CELEBRATION -> "بشائرُ الفرح و$firstWord"
                PoetryTheme.HOMELAND -> "حنينٌ إلى $firstWord"
                PoetryTheme.NIGHT_COFFEE -> "سمرٌ على ضوءِ $firstWord"
                PoetryTheme.HOPE_PRAYER -> "فجرُ $firstWord"
                else -> "قصيدةُ $firstWord"
            }
            else -> when (theme) {
                PoetryTheme.MOTHER -> "جنةٌ تحتَ خطاكِ يا أمي"
                PoetryTheme.FAREWELL -> "على شرفةِ الوداع"
                PoetryTheme.PRIDE -> "رايةُ العزِّ والشموخ"
                PoetryTheme.WISDOM -> "همساتُ الحكمةِ والسكينة"
                PoetryTheme.FRIENDSHIP -> "ميثاقُ الأخوةِ والوفاء"
                PoetryTheme.CELEBRATION -> "ليلةُ البشائرِ والسرور"
                PoetryTheme.HOMELAND -> "نشيدُ الحنينِ إلى الوطن"
                PoetryTheme.NIGHT_COFFEE -> "ليلٌ وقمرٌ وفنجانُ قهوة"
                PoetryTheme.NATURE -> "ترنيمةُ المطرِ والربيع"
                PoetryTheme.HOPE_PRAYER -> "نافذةٌ على الفجر"
                PoetryTheme.CHASTE_LOVE -> "عهدُ الحبِّ العفيف"
                PoetryTheme.LONGING -> "قمرُ الشوقِ والحنين"
            }
        }
    }

    private fun buildGreeting(style: PoetryStyle, theme: PoetryTheme): String = listOf(
        "أهلاً بك يا ضيف الشعر — إليك ما جادت به القريحة في ${theme.arabicName}:",
        "طبْتَ وطابَ ذوقك يا صديقي، خُذ هذه الـ${style.fullArabicTitle} من قلبِ قيس:",
        "على الرحب والسعة يا رفيق الحرف، أنصتْ لما نظمتُه لك:"
    ).random(random)

    private fun buildClosingPrompt(style: PoetryStyle): String = listOf(
        "ما رأيك يا صديقي؟ يمكنك النقر على أي بيتٍ لتبديله فوراً، أو اطلب قافيةً وطولاً آخر 🌙",
        "إن شئتَ تعديل قافيةٍ أو زيادة أبياتٍ أو حفظها في ديوانك فأنا رهنُ إشارتك 🤍",
        "هل راقت لك هذه الـ${style.fullArabicTitle}؟ أخبرني إن أردتَ نفساً أطول أو لوحةً أخرى ✦"
    ).random(random)

    data class DailyInspiration(
        val verse: String,
        val themeLabel: String,
        val styleLabel: String
    )

    companion object {
        val SUGGESTED_WORDS: List<String> = listOf(
            "ليل", "قمر", "حنين", "قهوة", "سفر", "أمي",
            "وطن", "مطر", "وفاء", "غيم", "ورد", "أمل"
        )

        val DAILY_VERSES: List<DailyInspiration> = listOf(
            DailyInspiration(
                "وَرَاءَ ظَلَامِ اللَّيَالِي بَشِيرُ النَّهَارِ   ✦   وَرَحْمَةُ رَبِّي تُبَدِّدُ كُلَّ انْكِسَارِ",
                "أمل ودعاء",
                "عمودي • رائية"
            ),
            DailyInspiration(
                "لِأُمِّي مَقَامٌ يَفُوقُ النُّجُومَ الكِبَارِ   ✦   وَتَحْتَ خُطَاهَا جِنَانُ الرِّضَا وَالوَقَارِ",
                "برّ الأم",
                "عمودي • رائية"
            ),
            DailyInspiration(
                "تُعَلِّمُنَا الأَيَّامُ فِي كُلِّ حَالِ   ✦   بِأَنَّ السَّعَادَةَ تَسْكُنُ صَفْوَ البَالِ",
                "حكمة وتأمل",
                "عمودي • لامية"
            ),
            DailyInspiration(
                "الحنينُ ليس ضعفاً... إنهُ الدليلُ الأصدق على أنَّ قلوبنا ما زالت تعرفُ الوفاء.",
                "شوق وحنين",
                "قصيدة نثر"
            ),
            DailyInspiration(
                "سريت ليلي والقمر وسط الغمام   ✦   وأرسل لربع الطيب جزيل السلام",
                "أصالة ووفاء",
                "نبطي • ميمية"
            ),
            DailyInspiration(
                "عَفَافُ المَحَبَّةِ نُورٌ وَأَبْهَى شُعَاعِ   ✦   يُزَكِّي القُلُوبَ وَيَسْمُو بِكُلِّ الطِّبَاعِ",
                "حب عفيف",
                "عمودي • عينية"
            ),
            DailyInspiration(
                "إِذَا أُغْلِقَتْ دُونَنَا كُلُّ تِلْكَ الأَبْوَابِ   ✦   فَبَابُ السَّمَاءِ فَسِيحٌ قَرِيبُ الجَوَابِ",
                "يقين وطمأنينة",
                "عمودي • بائية"
            )
        )
    }
}
