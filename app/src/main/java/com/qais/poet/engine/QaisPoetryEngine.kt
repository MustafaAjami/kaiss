package com.qais.poet.engine

import com.qais.poet.model.ArabicMeter
import com.qais.poet.model.GeneratedPoem
import com.qais.poet.model.PoemRequest
import com.qais.poet.model.PoemVerse
import com.qais.poet.model.PoeticSchool
import com.qais.poet.model.PoetryStyle
import com.qais.poet.model.PoetryTheme
import com.qais.poet.model.RhymeFamily
import kotlin.random.Random

/**
 * Multi-stage offline Arabic poetry composer:
 * 1) Resolves user words into semantic concepts (supporting exact words, synonyms, and derivatives).
 * 2) Plans a coherent narrative arc (Opening -> Concept-by-Concept Development -> Master Imagery -> Closing).
 * 3) Enforces ONE focal word/concept per verse (never cramming words side-by-side).
 * 4) Scores candidates with anti-Iita (no repeated rhyme words), opening variety, and Master Poet school fidelity.
 */
class QaisPoetryEngine(
    private val random: Random = Random.Default
) {
    private var lastAutoRhyme: RhymeFamily? = null

    private data class ScoredCandidate(
        val verse: PoemVerse,
        val baseQuality: Int
    )

    fun generatePoem(request: PoemRequest): GeneratedPoem {
        val count = request.verseCount.coerceIn(2, 15)
        val cleanWords = request.words.map { it.trim() }.filter { it.isNotBlank() }
        val resolvedWords = cleanWords.map { ArabicSemanticLexicon.resolve(it) }
        val theme = ArabicTextProcessor.detectTheme(cleanWords, request.topic, request.explicitTheme)
        val rhyme = resolveRhyme(request.rhyme, cleanWords)
        val school = resolveSchool(request.school, request.style, theme, request.topic)
        val meter = resolveMeter(request.style, request.meter, theme, school)

        val usedTexts = HashSet<String>()
        val usedRhymeWords = HashSet<String>()
        val usedOpeningWords = HashSet<String>()
        val verses = ArrayList<PoemVerse>(count)

        fun recordChoice(verse: PoemVerse) {
            verses.add(verse)
            usedTexts.add(ArabicTextProcessor.normalizeArabic(verse.plainText()))
            val rw = ArabicTextProcessor.extractRhymeWord(verse.plainText())
            if (rw.isNotBlank()) usedRhymeWords.add(rw)
            val firstTok = ArabicTextProcessor.normalizeArabic(verse.firstHemistich)
                .split(Regex("\\s+")).firstOrNull().orEmpty()
            if (firstTok.isNotBlank()) usedOpeningWords.add(firstTok)
        }

        fun pickBest(candidates: List<ScoredCandidate>, conceptFilter: ResolvedWordConcept? = null): PoemVerse? {
            var bestVerse: PoemVerse? = null
            var bestScore = Int.MIN_VALUE

            for (item in candidates) {
                val normText = ArabicTextProcessor.normalizeArabic(item.verse.plainText())
                if (normText in usedTexts) continue

                var score = item.baseQuality + random.nextInt(0, 14)

                // Strong anti-Iita penalty: avoid repeating the exact same final rhyme word
                val rw = ArabicTextProcessor.extractRhymeWord(item.verse.plainText())
                if (rw.isNotBlank() && rw in usedRhymeWords) {
                    score -= 120
                }

                // Opening diversity: avoid repeating the same opening word across verses
                val firstTok = ArabicTextProcessor.normalizeArabic(item.verse.firstHemistich)
                    .split(Regex("\\s+")).firstOrNull().orEmpty()
                if (firstTok.isNotBlank() && firstTok in usedOpeningWords) {
                    score -= 22
                }

                // Semantic harmony bonus
                if (conceptFilter != null && ArabicSemanticLexicon.verseReflectsWord(item.verse.plainText(), conceptFilter)) {
                    score += 35
                }

                if (score > bestScore) {
                    bestScore = score
                    bestVerse = item.verse
                }
            }
            return bestVerse
        }

        // Select distinct focal concepts — strictly ONE concept/word per verse (NEVER cram side-by-side!)
        val focalConcepts = selectFocalConcepts(resolvedWords, count)
        val hasSeparateOpening = count >= 3 && count > focalConcepts.size
        val hasSeparateClosing = count >= 3 && count > focalConcepts.size + (if (hasSeparateOpening) 1 else 0)

        // Stage 1: Opening Verse (المطلع)
        if (hasSeparateOpening) {
            val openingPool = getOpenings(request.style, rhyme, theme)
                .map { ScoredCandidate(instantiateTemplate(it, null, null), baseQuality = 60) }
            pickBest(openingPool)?.let { recordChoice(it) }
        }

        // Stage 2: Dedicated, meaningful verses for each focal user word/concept (spread across distinct verses!)
        val targetBeforeClosing = if (hasSeparateClosing) count - 1 else count
        val conceptVerses = ArrayList<PoemVerse>()

        for (resolved in focalConcepts) {
            if (verses.size + conceptVerses.size >= targetBeforeClosing) break
            val candidates = buildCandidatesForWord(resolved, request.style, rhyme, school)
            pickBest(candidates, resolved)?.let { chosen ->
                conceptVerses.add(chosen)
                // Reserve immediately so subsequent concept verses don't duplicate its rhyme word
                usedTexts.add(ArabicTextProcessor.normalizeArabic(chosen.plainText()))
                val rw = ArabicTextProcessor.extractRhymeWord(chosen.plainText())
                if (rw.isNotBlank()) usedRhymeWords.add(rw)
                val firstTok = ArabicTextProcessor.normalizeArabic(chosen.firstHemistich)
                    .split(Regex("\\s+")).firstOrNull().orEmpty()
                if (firstTok.isNotBlank()) usedOpeningWords.add(firstTok)
            }
        }

        // Stage 3: Master-Poet school & theme enrichment verses to build a true poetic arc
        val enrichmentNeeded = (targetBeforeClosing - verses.size - conceptVerses.size).coerceAtLeast(0)
        val enrichmentVerses = ArrayList<PoemVerse>()

        if (enrichmentNeeded > 0) {
            val schoolPool = MasterPoetsCorpus.schoolVerses(school, request.style, rhyme)
                .map { ScoredCandidate(instantiateTemplate(it, null, null), baseQuality = 82) }
            val themePool = getThemePool(request.style, theme, rhyme)
                .map { ScoredCandidate(instantiateTemplate(it, null, null), baseQuality = 72) }
            val extraPool = getExtraStyleVerses(request.style, rhyme)
                .map { ScoredCandidate(instantiateTemplate(it, null, null), baseQuality = 55) }
            val combinedEnrichment = schoolPool + themePool + extraPool

            repeat(enrichmentNeeded) {
                val chosen = pickBest(combinedEnrichment)
                if (chosen != null) {
                    enrichmentVerses.add(chosen)
                    usedTexts.add(ArabicTextProcessor.normalizeArabic(chosen.plainText()))
                    val rw = ArabicTextProcessor.extractRhymeWord(chosen.plainText())
                    if (rw.isNotBlank()) usedRhymeWords.add(rw)
                    val firstTok = ArabicTextProcessor.normalizeArabic(chosen.firstHemistich)
                        .split(Regex("\\s+")).firstOrNull().orEmpty()
                    if (firstTok.isNotBlank()) usedOpeningWords.add(firstTok)
                }
            }
        }

        // Interleave concept verses and master-school enrichment verses for natural rhythm and progression
        val maxArc = maxOf(conceptVerses.size, enrichmentVerses.size)
        for (i in 0 until maxArc) {
            if (i < conceptVerses.size) verses.add(conceptVerses[i])
            if (i < enrichmentVerses.size) verses.add(enrichmentVerses[i])
        }

        // Fill any remaining slots (for long 12–15 verse poems) using adjacent-concept & master verses
        if (verses.size < targetBeforeClosing) {
            val overflowPool = buildOverflowPool(request.style, theme, rhyme, school)
            while (verses.size < targetBeforeClosing) {
                val chosen = pickBest(overflowPool) ?: break
                recordChoice(chosen)
            }
        }

        // Stage 4: Closing Verse (الخاتمة)
        if (verses.size < count) {
            val closingPool = getClosings(request.style, rhyme)
                .map { ScoredCandidate(instantiateTemplate(it, null, null), baseQuality = 78) } +
                MasterPoetsCorpus.schoolVerses(school, request.style, rhyme)
                    .map { ScoredCandidate(instantiateTemplate(it, null, null), baseQuality = 65) }
            pickBest(closingPool)?.let { recordChoice(it) }
        }

        // Safety pad for exact count if poem is very long
        while (verses.size < count) {
            val fallbackConcept = SemanticConcept.entries[verses.size % SemanticConcept.entries.size]
            val pool = ArabicSemanticLexicon.versesForConcept(fallbackConcept, request.style, rhyme, school)
                .map { ScoredCandidate(instantiateTemplate(it, null, fallbackConcept.id), baseQuality = 50) }
            val chosen = pickBest(pool)
            if (chosen != null) {
                recordChoice(chosen)
            } else {
                val tpl = getWordFrames(request.style, rhyme)[verses.size % getWordFrames(request.style, rhyme).size]
                recordChoice(instantiateTemplate(tpl, defaultPoeticWord(theme), null))
            }
        }

        val finalVerses = verses.take(count)

        return GeneratedPoem(
            title = generateTitle(theme, cleanWords, request.style, school),
            greeting = buildGreeting(request.style, theme, school),
            closingNote = buildClosingPrompt(request.style),
            style = request.style,
            theme = theme,
            rhyme = rhyme,
            meter = meter,
            school = school,
            verses = finalVerses,
            words = cleanWords,
            topic = request.topic.trim()
        )
    }

    /**
     * Replaces a single verse while preserving its assigned concept/word, rhyme, school, and avoiding Iita.
     */
    fun regenerateSingleVerse(poem: GeneratedPoem, index: Int): GeneratedPoem {
        if (index !in poem.verses.indices) return poem
        val target = poem.verses[index]
        val existingNorm = poem.verses.map { ArabicTextProcessor.normalizeArabic(it.plainText()) }.toSet()
        val otherRhymeWords = poem.verses.filterIndexed { i, _ -> i != index }
            .map { ArabicTextProcessor.extractRhymeWord(it.plainText()) }
            .toSet()

        val candidates: List<PoemVerse> = when {
            !target.embeddedWord.isNullOrBlank() -> {
                val resolved = ArabicSemanticLexicon.resolve(target.embeddedWord)
                buildCandidatesForWord(resolved, poem.style, poem.rhyme, poem.school)
                    .shuffled(random)
                    .map { it.verse }
            }
            !target.semanticConceptId.isNullOrBlank() -> {
                val concept = SemanticConcept.entries.find { it.id == target.semanticConceptId }
                if (concept != null) {
                    ArabicSemanticLexicon.versesForConcept(concept, poem.style, poem.rhyme, poem.school)
                        .shuffled(random)
                        .map { instantiateTemplate(it, null, concept.id) }
                } else emptyList()
            }
            else -> {
                buildList {
                    if (index == 0) addAll(getOpenings(poem.style, poem.rhyme, poem.theme))
                    if (index == poem.verses.lastIndex) addAll(getClosings(poem.style, poem.rhyme))
                    addAll(MasterPoetsCorpus.schoolVerses(poem.school, poem.style, poem.rhyme))
                    addAll(getThemePool(poem.style, poem.theme, poem.rhyme))
                    addAll(getExtraStyleVerses(poem.style, poem.rhyme))
                }.shuffled(random).map { instantiateTemplate(it, null, null) }
            }
        }

        // Prefer a candidate that is unused AND avoids repeating another verse's rhyme word
        val replacement = candidates.firstOrNull { cand ->
            val norm = ArabicTextProcessor.normalizeArabic(cand.plainText())
            val rw = ArabicTextProcessor.extractRhymeWord(cand.plainText())
            norm !in existingNorm && rw !in otherRhymeWords
        } ?: candidates.firstOrNull { cand ->
            ArabicTextProcessor.normalizeArabic(cand.plainText()) !in existingNorm
        } ?: return poem

        val updated = poem.verses.toMutableList()
        updated[index] = replacement.copy(
            embeddedWord = target.embeddedWord,
            semanticConceptId = target.semanticConceptId
        )
        return poem.copy(verses = updated)
    }

    fun dailyInspiration(daySeed: Long): DailyInspiration {
        val index = ((daySeed % DAILY_VERSES.size) + DAILY_VERSES.size).toInt() % DAILY_VERSES.size
        return DAILY_VERSES[index]
    }

    /**
     * Picks up to `count` focal words — strictly at most ONE per verse so words are NEVER
     * glued side-by-side in one line. Deduplicates redundant synonyms when words > count.
     */
    private fun selectFocalConcepts(words: List<ResolvedWordConcept>, count: Int): List<ResolvedWordConcept> {
        if (words.isEmpty()) return emptyList()
        if (words.size <= count) return words

        // Prefer unique semantic concepts first so the poem covers the broadest meaning cleanly
        val picked = ArrayList<ResolvedWordConcept>(count)
        val seenConcepts = HashSet<SemanticConcept>()
        for (w in words) {
            if (picked.size >= count) break
            if (w.concept == null || seenConcepts.add(w.concept)) {
                picked.add(w)
            }
        }
        // If still room, add remaining words
        if (picked.size < count) {
            for (w in words) {
                if (picked.size >= count) break
                if (w !in picked) picked.add(w)
            }
        }
        return picked
    }

    /**
     * Builds high-literary candidates for a SINGLE user word:
     * 1) If the word matches a known SemanticConcept, prioritizes authentic concept-crafted
     *    verses (using the word or its poetic synonyms/derivatives in genuine imagery!).
     * 2) Also includes eloquent single-word weaving frames for exact-word inclusion,
     *    especially for custom words or names not in the semantic lexicon.
     */
    private fun buildCandidatesForWord(
        resolved: ResolvedWordConcept,
        style: PoetryStyle,
        rhyme: RhymeFamily,
        school: PoeticSchool
    ): List<ScoredCandidate> {
        val list = ArrayList<ScoredCandidate>()

        // 1) Concept-crafted masterpiece verses (highest literary quality, natural synonyms & derivatives!)
        if (resolved.concept != null) {
            val conceptTemplates = ArabicSemanticLexicon.versesForConcept(
                concept = resolved.concept,
                style = style,
                rhyme = rhyme,
                school = school
            )
            for (tpl in conceptTemplates) {
                list.add(
                    ScoredCandidate(
                        verse = instantiateTemplate(tpl, null, resolved.concept.id)
                            .copy(embeddedWord = resolved.originalWord),
                        baseQuality = 95
                    )
                )
            }
        }

        // 2) Eloquent single-word frames (guarantees custom names/words also read naturally)
        val wordFrames = getWordFrames(style, rhyme)
        for (tpl in wordFrames) {
            list.add(
                ScoredCandidate(
                    verse = instantiateTemplate(tpl, resolved.originalWord, resolved.concept?.id),
                    baseQuality = if (resolved.concept == null) 88 else 74
                )
            )
        }
        return list
    }

    private fun buildOverflowPool(
        style: PoetryStyle,
        theme: PoetryTheme,
        rhyme: RhymeFamily,
        school: PoeticSchool
    ): List<ScoredCandidate> {
        val out = ArrayList<ScoredCandidate>()
        for (tpl in MasterPoetsCorpus.schoolVerses(school, style, rhyme)) {
            out.add(ScoredCandidate(instantiateTemplate(tpl, null, null), 78))
        }
        for (concept in SemanticConcept.entries.shuffled(random).take(6)) {
            for (tpl in ArabicSemanticLexicon.versesForConcept(concept, style, rhyme, school)) {
                out.add(ScoredCandidate(instantiateTemplate(tpl, null, concept.id), 72))
            }
        }
        for (otherTheme in PoetryTheme.entries.filter { it != theme }.shuffled(random).take(4)) {
            for (tpl in getThemePool(style, otherTheme, rhyme)) {
                out.add(ScoredCandidate(instantiateTemplate(tpl, null, null), 62))
            }
        }
        return out
    }

    private fun resolveRhyme(requested: RhymeFamily, words: List<String>): RhymeFamily {
        if (requested != RhymeFamily.AUTO) return requested
        val concrete = RhymeFamily.concreteFamilies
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

    private fun resolveSchool(
        requested: PoeticSchool,
        style: PoetryStyle,
        theme: PoetryTheme,
        topic: String
    ): PoeticSchool {
        if (requested != PoeticSchool.AUTO) return requested
        ArabicTextProcessor.detectSchoolFromText(topic)?.let { return it }
        return when {
            style == PoetryStyle.JAHLI -> PoeticSchool.MUALLAQAT
            style == PoetryStyle.FASIH || style == PoetryStyle.NATHRI -> PoeticSchool.NIZAR
            theme == PoetryTheme.PRIDE -> PoeticSchool.MUTANABBI
            theme == PoetryTheme.WISDOM || theme == PoetryTheme.HOPE_PRAYER -> PoeticSchool.WISDOM
            theme == PoetryTheme.CHASTE_LOVE || theme == PoetryTheme.LONGING || theme == PoetryTheme.NATURE -> PoeticSchool.NIZAR
            else -> PoeticSchool.MUTANABBI
        }
    }

    private fun resolveMeter(
        style: PoetryStyle,
        requested: ArabicMeter,
        theme: PoetryTheme,
        school: PoeticSchool
    ): ArabicMeter? {
        if (!style.usesClassicalMeter) return null
        if (requested != ArabicMeter.AUTO) return requested
        return when {
            school == PoeticSchool.MUTANABBI || theme == PoetryTheme.PRIDE ->
                listOf(ArabicMeter.TAWIL, ArabicMeter.BASIT, ArabicMeter.KAMIL).random(random)
            style == PoetryStyle.JAHLI || school == PoeticSchool.MUALLAQAT ->
                listOf(ArabicMeter.TAWIL, ArabicMeter.KAMIL, ArabicMeter.WAFIR).random(random)
            theme == PoetryTheme.WISDOM -> ArabicMeter.BASIT
            theme == PoetryTheme.NIGHT_COFFEE || theme == PoetryTheme.LONGING -> ArabicMeter.RAMAL
            else -> listOf(ArabicMeter.KAMIL, ArabicMeter.BASIT, ArabicMeter.WAFIR, ArabicMeter.MUTAQARIB).random(random)
        }
    }

    private fun instantiateTemplate(template: VerseTemplate, word: String?, conceptId: String?): PoemVerse {
        val clean = word?.trim().orEmpty()
        val f = if (clean.isNotEmpty()) template.first.replace("{w}", clean) else template.first
        val s = template.second?.let { if (clean.isNotEmpty()) it.replace("{w}", clean) else it }
        return PoemVerse(
            firstHemistich = f,
            secondHemistich = s,
            embeddedWord = word,
            semanticConceptId = conceptId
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

    private fun getExtraStyleVerses(style: PoetryStyle, rhyme: RhymeFamily): List<VerseTemplate> {
        return when (style) {
            PoetryStyle.JAHLI, PoetryStyle.AMOUDI -> when (rhyme) {
                RhymeFamily.RA -> listOf(
                    VerseTemplate("تَسِيرُ القَوَافِي فِي سُكُونِ الأَسْحَارِ", "فَتَحْمِلُ نَبْضاً صَادِقاً فِي المَسَارِ"),
                    VerseTemplate("وَكَمْ كَلِمَةٍ تَحْيَا كَعِطْرِ الأَزْهَارِ", "إِذَا نَبَعَتْ مِنْ خَافِقٍ ذِي وَقَارِ")
                )
                RhymeFamily.MEEM -> listOf(
                    VerseTemplate("تَرِقُّ المَعَانِي حِينَ يَصْفُو الكَلَامِ", "وَيَهْمِي نَدَى الإِحْسَاسِ مِثْلَ الغَمَامِ"),
                    VerseTemplate("وَمَا زَالَ شِعْرُ الصِّدْقِ بَيْنَ الأَنَامِ", "مَنَاراً يُضِيءُ الدَّرْبَ وَسْطَ الظَّلَامِ")
                )
                RhymeFamily.LAM -> listOf(
                    VerseTemplate("أُقَلِّبُ طَرْفِي فِي بَهَاءِ الهِلَالِ", "فَتَغْمُرُ قَلْبِي رَاحَةٌ فِي الخَيَالِ"),
                    VerseTemplate("نَسِيرُ عَلَى عَهْدٍ كَرِيمِ المَآلِ", "نَصُونُ بِهِ الأَخْلَاقَ فِي كُلِّ حَالِ")
                )
                RhymeFamily.NOON -> listOf(
                    VerseTemplate("أَصُوغُ القَوَافِي مِنْ صَفَاءِ اليَقِينِ", "فَتَغْدُو لِقَلْبِ الصَّبِّ خَيْرَ المُعِينِ"),
                    VerseTemplate("سَكَبْتُ سُطُورَ الوُدِّ تَحْتَ الغُصُونِ", "لِتَرْوِيَ شَوْقَ الرُّوحِ بَعْدَ السُّكُونِ")
                )
                RhymeFamily.DAL -> listOf(
                    VerseTemplate("إِذَا صَدَقَتْ فِي النَّاسِ رُوحُ الوِدَادِ", "تَفَتَّحَ زَهْرُ الأُنْسِ فِي كُلِّ وَادِ"),
                    VerseTemplate("وَيَبْقَى الأَثَرُ الطَّيِّبُ خَيْرَ عِمَادِ", "يَزِيدُ مَعَ الأَزْمَانِ فِي الازْدِيَادِ")
                )
                RhymeFamily.BA -> listOf(
                    VerseTemplate("تَهَادَتْ حُرُوفُ الشِّعْرِ مِثْلَ السَّحَابِ", "تُرَوِّي قُلُوباً أَتْعَبَتْهَا الصِّعَابِ"),
                    VerseTemplate("تُضِيءُ المَعَانِي الصَّادِقَاتُ الكِتَابِ", "كَمَا يَسْطَعُ النَّجْمُ البَهِيجُ الشِّهَابِ")
                )
                else -> listOf(
                    VerseTemplate("تَرَقْرَقَ صَوْتُ الشِّعْرِ عَذْبَ السَّمَاعِ", "وَأَشْرَقَ فِي الأَرْوَاحِ أَبْهَى شُعَاعِ"),
                    VerseTemplate("وَيَبْقَى جَمَالُ القَوْلِ خَيْرَ المَتَاعِ", "يُؤَلِّفُ بَيْنَ النَّاسِ فِي كُلِّ بِقَاعِ")
                )
            }
            PoetryStyle.FASIH -> getExtraStyleVerses(PoetryStyle.AMOUDI, rhyme).map {
                VerseTemplate("${it.first}، ${it.second.orEmpty()}")
            }
            PoetryStyle.NABATI -> listOf(
                VerseTemplate("نظم القوافي له طراوة وهيبه", "وتبقى المعاني الصادقة ${nabatiTail(rhyme)}"),
                VerseTemplate("والطيب يبقى سيرته ما تغيبه", "وعز النفوس الحرة ${nabatiTail(rhyme)}")
            )
            PoetryStyle.SHAMI -> listOf(
                VerseTemplate("بهالمسا الدافي بتحلى القعدة، وبيصفى القلب ${shamiTail(rhyme)}"),
                VerseTemplate("الورد بيتفتح لما يسمع كلام حلو، والروح بترتاح ${shamiTail(rhyme)}")
            )
            PoetryStyle.MASRI -> listOf(
                VerseTemplate("أصل الكلام الحلو بيداوي الجراح، ${masriTail(rhyme)}"),
                VerseTemplate("والضحكة الصافية بتفرّح القلوب، ${masriTail(rhyme)}")
            )
            PoetryStyle.NATHRI -> listOf(
                VerseTemplate("في الصمتِ أحياناً كلامٌ أصدقُ من ألفِ خطبة، ونظرةٌ تغني عن ديوانٍ كامل."),
                VerseTemplate("تعلَّم أن تتركَ في كلِّ مكانٍ تعبرهُ أثراً دافئاً يشبهُ الضوءَ بعد المطر."),
                VerseTemplate("بعضُ اللحظاتِ قصيرةٌ في عمرِ الساعة، لكنها تمتدُّ كالأبديةِ في ذاكرةِ القلب."),
                VerseTemplate("كم هو جميلٌ أن تبقى نقياً رغم تغيُّرِ الفصول، وفياً رغم ابتعادِ المسافات.")
            )
        }
    }

    private fun nabatiTail(rhyme: RhymeFamily) = when (rhyme) {
        RhymeFamily.RA -> "في كل دار"
        RhymeFamily.MEEM -> "بين الكرام"
        RhymeFamily.LAM -> "طول الليال"
        RhymeFamily.NOON -> "مر السنين"
        RhymeFamily.DAL -> "وسط الفؤاد"
        RhymeFamily.BA -> "مثل السحاب"
        else -> "طيب الطباع"
    }

    private fun shamiTail(rhyme: RhymeFamily) = when (rhyme) {
        RhymeFamily.RA -> "ويضوّي هالدار"
        RhymeFamily.MEEM -> "ويعم السلام"
        RhymeFamily.LAM -> "ويرتاح البال"
        RhymeFamily.NOON -> "وتضحك العيون"
        RhymeFamily.DAL -> "جوا الفؤاد"
        RhymeFamily.BA -> "يا أغلى الصحاب"
        else -> "بأحلى شعاع"
    }

    private fun masriTail(rhyme: RhymeFamily) = when (rhyme) {
        RhymeFamily.RA -> "وتنور الدار ليل ونهار"
        RhymeFamily.MEEM -> "وتملى أيامنا خير وسلام"
        RhymeFamily.LAM -> "وتهدّي في لحظة كل بال"
        RhymeFamily.NOON -> "وتفضل ذكرى حلوة طول السنين"
        RhymeFamily.DAL -> "وتعيش دايماً جوا الفؤاد"
        RhymeFamily.BA -> "وتجمعنا سوا يا أغلى الصحاب"
        else -> "وتضوي سمانا بأحلى شعاع"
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

    private fun generateTitle(
        theme: PoetryTheme,
        words: List<String>,
        style: PoetryStyle,
        school: PoeticSchool
    ): String {
        val firstWord = words.firstOrNull()?.takeIf { it.length <= 18 }
        return when {
            firstWord != null && theme == PoetryTheme.MOTHER -> "في رحابِ أمي و$firstWord"
            firstWord != null && style == PoetryStyle.JAHLI -> "على أطلالِ $firstWord"
            firstWord != null && school == PoeticSchool.MUTANABBI -> "شموخُ $firstWord"
            firstWord != null && school == PoeticSchool.NIZAR -> "مرايا $firstWord"
            firstWord != null && style == PoetryStyle.NABATI -> "طواريق $firstWord"
            firstWord != null -> when (theme) {
                PoetryTheme.FAREWELL -> "على شرفةِ $firstWord والوداع"
                PoetryTheme.PRIDE -> "رايةُ $firstWord"
                PoetryTheme.CELEBRATION -> "بشائرُ $firstWord"
                PoetryTheme.HOMELAND -> "حنينٌ إلى $firstWord"
                PoetryTheme.NIGHT_COFFEE -> "سمرٌ مع $firstWord"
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

    private fun buildGreeting(style: PoetryStyle, theme: PoetryTheme, school: PoeticSchool): String {
        val schoolNote = if (school != PoeticSchool.AUTO) " بـ${school.arabicName}" else ""
        return listOf(
            "أهلاً بك يا ضيف الشعر — إليك ما جادت به القريحة في ${theme.arabicName}$schoolNote:",
            "طبْتَ وطابَ ذوقك يا صديقي، نظمتُ لك هذه الـ${style.fullArabicTitle}$schoolNote:",
            "على الرحب والسعة يا رفيق الحرف، تأمّل ما نسجتُه لك:"
        ).random(random)
    }

    private fun buildClosingPrompt(style: PoetryStyle): String = listOf(
        "ما رأيك يا صديقي؟ يمكنك تعديل أي بيتٍ من زر «تعديل بيت» أو تجربة مدرسةٍ شعريةٍ وقافيةٍ أخرى 🌙",
        "إن شئتَ تبديل قافيةٍ أو زيادة أبياتٍ أو حفظها في ديوانك فأنا رهنُ إشارتك 🤍",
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
            "وطن", "مطر", "وفاء", "سيف", "ياسمين", "أمل"
        )

        val DAILY_VERSES: List<DailyInspiration> = listOf(
            DailyInspiration(
                "وَمَا يَخْضَعُ الحُرُّ العَزِيزُ لِعَاصِفٍ   ✦   وَلَا يَنْحَنِي الطَّوْدُ الأَشَمُّ لِإِعْصَارِ",
                "عزة وشموخ",
                "روح المتنبي • رائية"
            ),
            DailyInspiration(
                "تُعَلِّمُنِي اللَّحَظَاتُ كَيْفَ يَصِيرُ الصَّمْتُ مُوسِيقَى   ✦   وَيُزْهِرُ فِي شُرْفَةِ المَسَاءِ اليَاسَمِينُ وَالأَزْهَارِ",
                "رقة وجمال",
                "روح نزار العفيفة • رائية"
            ),
            DailyInspiration(
                "لِأُمِّي مَقَامٌ يَفُوقُ النُّجُومَ الكِبَارِ   ✦   وَتَحْتَ خُطَاهَا جِنَانُ الرِّضَا وَالوَقَارِ",
                "برّ الأم",
                "عمودي • رائية"
            ),
            DailyInspiration(
                "وَلَيْسَ الغِنَى كَثْرَ المَتَاعِ وَجَمْعِهِ   ✦   وَلَكِنَّهُ نَفْسٌ تَعِفُّ بِإِيثَارِ",
                "حكمة وزهد",
                "روح المتنبي • رائية"
            ),
            DailyInspiration(
                "أُغَالِبُ الشَّوْقَ وَالأَشْوَاقُ غَالِبَةٌ   ✦   وَمَا لِقَلْبٍ تَوَلَّاهُ الهَوَى قَرَارِ",
                "شوق وحنين",
                "عمودي • رائية"
            ),
            DailyInspiration(
                "الليلُ ليس عتمةً كما يظنُّ العابرون؛ إنهُ المرآةُ الوحيدةُ التي تصدقُ حين يغفو الضجيج.",
                "ليل وتأمل",
                "قصيدة نثر"
            ),
            DailyInspiration(
                "عَلَى قَدْرِ عَزْمِ المَرْءِ تَأْتِي عَطَايَاهُ   ✦   وَيَخْضَعُ لِلإِصْرَارِ كُلُّ مُحَالِ",
                "همة وعزيمة",
                "روح المتنبي • لامية"
            )
        )
    }
}
