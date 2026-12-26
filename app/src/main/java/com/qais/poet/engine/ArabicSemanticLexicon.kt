package com.qais.poet.engine

import com.qais.poet.model.PoeticSchool
import com.qais.poet.model.PoetryStyle
import com.qais.poet.model.RhymeFamily

/**
 * Semantic concept clusters representing core motifs of Arabic poetry.
 * Enables Qais to weave user words OR their authentic Arabic synonyms & morphological
 * derivatives naturally across distinct verses — never cramming words side-by-side.
 */
enum class SemanticConcept(
    val id: String,
    val arabicLabel: String,
    val triggers: List<String>,
    val synonymsAndDerivatives: List<String>
) {
    NIGHT(
        "night", "الليل والسهر",
        listOf("ليل", "ليال", "دجى", "دجي", "سهر", "ساهر", "ظلام", "مساء", "عتمه", "غسق", "ليلنا"),
        listOf("الليل", "الدجى", "السهر", "الظلام", "المساء", "الليالي", "السّمار")
    ),
    MOON(
        "moon", "القمر والنجوم",
        listOf("قمر", "بدر", "هلال", "نجم", "نجوم", "سما", "سماء", "فلك", "كوكب", "ضياء", "سنا"),
        listOf("القمر", "البدر", "الهلال", "النجم", "السنا", "الضياء", "الأقمار")
    ),
    LONGING(
        "longing", "الشوق والحنين",
        listOf("حنين", "شوق", "اشواق", "مشتاق", "اشتياق", "وجد", "لهفه", "توق", "حنيت", "وحشتني", "ذكرى", "ذكريات", "طيف"),
        listOf("الحنين", "الشوق", "الوجد", "الاشتياق", "الأشواق", "الطيف", "الذكرى")
    ),
    TRAVEL(
        "travel", "السفر والغربة",
        listOf("سفر", "مسافر", "رحيل", "ترحال", "غربه", "غريب", "مغترب", "درب", "طريق", "مسار", "قافله", "منفى"),
        listOf("السفر", "الرحيل", "الغربة", "الترحال", "الدروب", "القوافل", "المسير")
    ),
    EYES(
        "eyes", "العيون والنظرة",
        listOf("عين", "عيون", "عينك", "عيونك", "عينيك", "نظره", "طرف", "مقل", "رمش", "جفن", "ناظر"),
        listOf("العيون", "النظرة", "المُقَل", "الطَّرف", "الأجفان", "النواظر")
    ),
    HEART(
        "heart", "القلب والفؤاد",
        listOf("قلب", "فؤاد", "صدر", "وتين", "نبض", "خفوق", "ضلوع", "حشا", "جوانح", "روح", "نفسي"),
        listOf("القلب", "الفؤاد", "الوتين", "النبض", "الخافق", "الجوانح", "الروح")
    ),
    COFFEE(
        "coffee", "القهوة والسمر",
        listOf("قهوه", "فنجان", "دله", "هيل", "بن", "شاي", "مقهى", "مقهي", "صباحي", "سمر"),
        listOf("القهوة", "الفنجان", "الدلة", "الهيل", "البن", "السمر")
    ),
    RAIN(
        "rain", "المطر والغيم",
        listOf("مطر", "غيم", "سحاب", "غيث", "ندى", "ندي", "مزن", "شتاء", "رعد", "برق", "قطر"),
        listOf("المطر", "الغيم", "الغيث", "السحاب", "المزن", "الندى", "الهطول")
    ),
    MOTHER(
        "mother", "الأم وحنانها",
        listOf("ام", "امي", "الام", "والدتي", "ماما", "يمه", "امهات", "جنه", "رضاها"),
        listOf("أمي", "الأم", "حنانها", "دعاؤها", "رضاها", "الجنة")
    ),
    HOMELAND(
        "homeland", "الوطن والديار",
        listOf("وطن", "اوطان", "بلاد", "بلدي", "ديار", "دار", "تراب", "ارض", "شام", "دمشق", "قدس", "مصر", "يمن", "عراق", "فلسطين", "رياض", "مكه"),
        listOf("الوطن", "الديار", "البلاد", "التراب", "الأرض", "الربوع")
    ),
    FRIEND(
        "friend", "الصداقة والوفاء",
        listOf("صديق", "صداقه", "رفيق", "اخ", "اخوه", "صاحب", "خوي", "وفاء", "وفي", "عهد", "سند", "صحبه"),
        listOf("الصديق", "الرفيق", "الوفاء", "العهد", "الأخوة", "الصحب")
    ),
    PRIDE_SWORD(
        "pride", "المجد والعز والفروسية",
        listOf("سيف", "حسام", "خيل", "جياد", "فارس", "مجد", "عز", "عزه", "فخر", "شموخ", "كرامه", "شجاع", "همه", "بطل", "نصر"),
        listOf("المجد", "العز", "الحسام", "الخيل", "الشموخ", "الهمة", "الكرامة")
    ),
    FLOWERS(
        "flowers", "الورد والربيع",
        listOf("ورد", "زهر", "ازهار", "ياسمين", "فل", "عطر", "شذا", "ربيع", "نسيم", "بستان", "غصن", "شجر"),
        listOf("الورد", "الياسمين", "الأزهار", "العطر", "الربيع", "النسيم", "الغصون")
    ),
    SEA(
        "sea", "البحر والموج",
        listOf("بحر", "بحار", "موج", "امواج", "شراع", "سفينه", "ميناء", "شاطئ", "شط", "نهر", "ماء", "زلال"),
        listOf("البحر", "الموج", "الشراع", "الميناء", "الشاطئ", "الزلال")
    ),
    FAREWELL(
        "farewell", "الوداع والفراق والدمع",
        listOf("وداع", "فراق", "هجر", "غياب", "غائب", "بعاد", "دمع", "دموع", "بكا", "حزن", "حزين", "جرح", "الم", "عتاب", "رثاء"),
        listOf("الوداع", "الفراق", "الغياب", "الدمع", "العتاب", "البعاد", "الجراح")
    ),
    WISDOM(
        "wisdom", "الحكمة والصبر والزمن",
        listOf("حكمه", "صبر", "دنيا", "دهر", "زمان", "زمن", "عمر", "ايام", "حقيقه", "عقل", "حلم", "تواضع", "قدر"),
        listOf("الحكمة", "الصبر", "الدهر", "الأيام", "العقل", "الوقار", "التجارب")
    ),
    CHASTE_LOVE(
        "love", "الحب العفيف والود",
        listOf("حب", "حبيب", "حبيبي", "غرام", "هيام", "عشق", "ود", "وداد", "محبه", "عفيف", "طهر", "زوجتي", "زوجي", "خطيبتي", "محبوب"),
        listOf("الحب", "الوداد", "المودة", "العفاف", "الطهر", "الغرام النقي")
    ),
    JOY(
        "joy", "الفرح والابتسامة والعيد",
        listOf("فرح", "سعاده", "سرور", "ضحك", "ضحكه", "بسمه", "ابتسامه", "عيد", "زواج", "عرس", "نجاح", "تخرج", "بهجه", "تهنئه"),
        listOf("الفرح", "السرور", "البسمة", "البهجة", "البشائر", "السعادة")
    ),
    DAWN(
        "dawn", "الفجر والشمس والأمل",
        listOf("فجر", "صبح", "صباح", "شمس", "نور", "ضوء", "اشراق", "امل", "تفاؤل", "دعاء", "فرج", "يقين", "سكينه", "طمأنينه"),
        listOf("الفجر", "الصباح", "الشمس", "النور", "الأمل", "اليقين", "السكينة")
    ),
    DESERT(
        "desert", "البادية والأطلال والريح",
        listOf("صحراء", "بيداء", "بيد", "قفار", "اطلال", "طلال", "ناقه", "خيمه", "ريح", "رياح", "جبل", "جبال", "رمل"),
        listOf("البيداء", "الأطلال", "القفار", "الرياح", "الجبال", "الخيام")
    )
}

data class ResolvedWordConcept(
    val originalWord: String,
    val concept: SemanticConcept?
)

object ArabicSemanticLexicon {

    fun resolve(word: String): ResolvedWordConcept {
        val norm = ArabicTextProcessor.normalizeArabic(word)
        if (norm.isBlank()) return ResolvedWordConcept(word, null)
        val bare = if (norm.startsWith("ال") && norm.length > 3) norm.drop(2) else norm

        // Direct or stem match against triggers
        for (concept in SemanticConcept.entries) {
            for (trigger in concept.triggers) {
                val nt = ArabicTextProcessor.normalizeArabic(trigger)
                if (bare == nt || norm == nt || (nt.length >= 3 && (bare.contains(nt) || nt.contains(bare) && bare.length >= 3))) {
                    return ResolvedWordConcept(word, concept)
                }
            }
        }
        return ResolvedWordConcept(word, null)
    }

    /**
     * Checks whether a verse meaningfully expresses the user's word (verbatim OR via its
     * recognized Arabic synonyms / morphological derivatives).
     */
    fun verseReflectsWord(verseText: String, resolved: ResolvedWordConcept): Boolean {
        val normVerse = ArabicTextProcessor.normalizeArabic(verseText)
        val normWord = ArabicTextProcessor.normalizeArabic(resolved.originalWord)
        val bareWord = if (normWord.startsWith("ال") && normWord.length > 3) normWord.drop(2) else normWord
        if (bareWord.length >= 2 && normVerse.contains(bareWord)) return true
        val concept = resolved.concept ?: return false
        return concept.triggers.any { t ->
            val nt = ArabicTextProcessor.normalizeArabic(t)
            nt.length >= 3 && normVerse.contains(nt)
        } || concept.synonymsAndDerivatives.any { s ->
            val ns = ArabicTextProcessor.normalizeArabic(s)
            val bs = if (ns.startsWith("ال") && ns.length > 3) ns.drop(2) else ns
            bs.length >= 3 && normVerse.contains(bs)
        }
    }

    /**
     * Returns curated, high-literary verses specifically crafted around a SemanticConcept,
     * tailored to style, rhyme, and poetic school (Al-Mutanabbi / Nizar / Classical / Dialect).
     */
    fun versesForConcept(
        concept: SemanticConcept,
        style: PoetryStyle,
        rhyme: RhymeFamily,
        school: PoeticSchool
    ): List<VerseTemplate> {
        if (style == PoetryStyle.NATHRI) {
            return nathriConceptVerses(concept)
        }
        if (style == PoetryStyle.SHAMI || style == PoetryStyle.MASRI || style == PoetryStyle.NABATI) {
            return dialectConceptVerses(concept, style, rhyme)
        }

        val classical = classicalConceptVerses(concept, rhyme)
        val nizar = nizarModernConceptVerses(concept, rhyme)

        return when {
            style == PoetryStyle.FASIH && school == PoeticSchool.MUTANABBI ->
                classical.map { flattenToSingleLine(it) } + nizar
            style == PoetryStyle.FASIH ->
                nizar + classical.map { flattenToSingleLine(it) }
            school == PoeticSchool.NIZAR ->
                nizar.map { splitToTwoHemistichs(it) } + classical
            else ->
                classical
        }
    }

    private fun flattenToSingleLine(t: VerseTemplate): VerseTemplate =
        if (t.second.isNullOrBlank()) t else VerseTemplate("${t.first}، ${t.second}")

    private fun splitToTwoHemistichs(t: VerseTemplate): VerseTemplate {
        if (!t.second.isNullOrBlank()) return t
        val parts = t.first.split("، ")
        return if (parts.size >= 2) {
            VerseTemplate(parts[0], parts.drop(1).joinToString("، "))
        } else {
            t
        }
    }

    // ======================== CLASSICAL / MUTANABBI-GRADE CONCEPT VERSES ========================
    private fun classicalConceptVerses(concept: SemanticConcept, rhyme: RhymeFamily): List<VerseTemplate> {
        return when (concept) {
            SemanticConcept.NIGHT -> when (rhyme) {
                RhymeFamily.RA -> listOf(
                    VerseTemplate("أُطَاوِلُ اللَّيْلَ حَتَّى يَسْتَضِيءَ بِهِ", "صَبْرٌ تَلَأْلَأَ قَبْلَ انْبِلَاجِ النَّهَارِ"),
                    VerseTemplate("لِلَّيْلِ صَمْتٌ يُعَرِّي كُلَّ مُصْطَنَعٍ", "وَيَكْشِفُ الصِّدْقَ فِي هَمْسِ الأَسْرَارِ")
                )
                RhymeFamily.MEEM -> listOf(
                    VerseTemplate("وَكَمْ دُجًى بَاتَ يُرْخِي فَوْقَنَا سُدُفاً", "فَشَقَّهُ العَزْمُ شَقَّ البَرْقِ لِلظَّلَامِ"),
                    VerseTemplate("إِذَا سَجَا اللَّيْلُ صَارَتْ كُلُّ قَافِيَةٍ", "نَجْماً يُسَامِرُ طَيْفاً عَابِرَ المَنَامِ")
                )
                RhymeFamily.LAM -> listOf(
                    VerseTemplate("سَهِرْتُ وَاللَّيْلُ بَحْرٌ لَا ضِفَافَ لَهُ", "أُصَافِحُ النَّجْمَ فِي تِيهٍ مِنَ اللَّيَالِي"),
                    VerseTemplate("مَا أَثْقَلَ اللَّيْلَ إِلَّا فِي عُيُونِ فَتًى", "يَحِنُّ لِلصُّبْحِ مَشْغُوفاً بِذِي الجَمَالِ")
                )
                RhymeFamily.NOON -> listOf(
                    VerseTemplate("يُعَلِّمُ اللَّيْلُ مَنْ سَاهَرَ أَنْجُمَهُ", "أَنَّ الخَوَاطِرَ تَصْفُو سَاعَةَ السُّكُونِ"),
                    VerseTemplate("أَطَلَّ جُنْحُ الدُّجَى فَانْسَابَ فِي خَلَدِي", "سِرٌّ تَخَبَّأَ بَيْنَ الصَّمْتِ وَالشُّجُونِ")
                )
                RhymeFamily.DAL -> listOf(
                    VerseTemplate("لَا يَعْرِفُ اللَّيْلَ إِلَّا مَنْ بَرَاهُ جَوىً", "فَصَارَ يَقْرَأُ فِيهِ دَفْتَرَ السُّهَادِ"),
                    VerseTemplate("تَمُرُّ سَاعَاتُ هَذَا اللَّيْلِ مُثْقَلَةً", "وَنَبْضُ ذِكْرَاكَ يُحْيِي مَيِّتَ الرَّمَادِ")
                )
                RhymeFamily.BA -> listOf(
                    VerseTemplate("إِذَا ارْتَدَى اللَّيْلُ ثَوْبَ الصَّمْتِ مُنْفَرِداً", "هَمَسْتُ لِلنَّجْمِ عَنْ شَوْقٍ بِلَا عِتَابِ")
                )
                else -> listOf(
                    VerseTemplate("تَمَدَّدَ اللَّيْلُ فَوْقَ الأُفْقِ مُنْسَكِباً", "فَأَوْقَدَ الشِّعْرُ فِي أَرْجَائِهِ شُعَاعِي")
                )
            }

            SemanticConcept.MOON -> when (rhyme) {
                RhymeFamily.RA -> listOf(
                    VerseTemplate("بَدَا الهِلَالُ كَنَصْلٍ مِنْ سَنَا ذَهَبٍ", "يَقُودُ قَافِلَةَ الأَنْجُمِ فِي المَدَارِ"),
                    VerseTemplate("كَأَنَّمَا البَدْرُ مِرْآةٌ مُعَلَّقَةٌ", "تَرَى بِهَا الرُّوحُ وَجْهَ الطُّهْرِ وَالوَقَارِ")
                )
                RhymeFamily.MEEM -> listOf(
                    VerseTemplate("تَسَلَّلَ البَدْرُ مِنْ خَلْفِ الغُيُومِ كَمَا", "تَسَلَّلَ الأُنْسُ بَعْدَ الوَحْشَةِ الغَمَامِ"),
                    VerseTemplate("نُجُومُ هَذِي السَّمَا تَحْكِي مَحَاسِنَهُ", "إِذَا تَجَلَّى مُنِيراً فِي دُجَى الظَّلَامِ")
                )
                RhymeFamily.LAM -> listOf(
                    VerseTemplate("لَا يَخْسِفُ البَدْرُ إِنْ حَاطَتْ بِهِ سُحُبٌ", "فَالنُّورُ طَبْعٌ وَمَا فِي النُّورِ مِنْ زَوَالِ"),
                    VerseTemplate("أُكَحِّلُ الطَّرْفَ بِالأَقْمَارِ مُلْتَمِساً", "طَيْفاً يُضِيءُ كَإِشْرَاقٍ عَلَى الهِلَالِ")
                )
                RhymeFamily.NOON -> listOf(
                    VerseTemplate("أَرَى القَمَرَ العَذْبَ فِي عَلْيَائِهِ مَلِكاً", "يُوزِّعُ الفِضَّةَ البَيْضَاءَ فِي العُيُونِ")
                )
                RhymeFamily.DAL -> listOf(
                    VerseTemplate("إِذَا أَطَلَّ سَنَا الأَقْمَارِ فِي بَلَدٍ", "هَفَتْ إِلَيْهِ قُلُوبٌ تَعْشَقُ الرَّشَادِ")
                )
                RhymeFamily.BA -> listOf(
                    VerseTemplate("يَسْبَحُ البَدْرُ فِي بَحْرِ الدُّجَى أَلَقاً", "كَأَنَّهُ آيَةٌ شَقَّتْ رِدَا السَّحَابِ")
                )
                else -> listOf(
                    VerseTemplate("يُغَازِلُ البَدْرُ جَفْنَ الأَرْضِ مُبْتَسِماً", "فَيُزْهِرُ الكَوْنُ تَحْتَ الفِضِّيِّ مِنْ شُعَاعِ")
                )
            }

            SemanticConcept.LONGING -> when (rhyme) {
                RhymeFamily.RA -> listOf(
                    VerseTemplate("أُغَالِبُ الشَّوْقَ وَالأَشْوَاقُ غَالِبَةٌ", "وَمَا لِقَلْبٍ تَوَلَّاهُ الهَوَى قَرَارِ"),
                    VerseTemplate("وَكُلَّمَا خِلْتُ أَنَّ البُعْدَ أَخْمَدَهُ", "أَذْكَى الحَنِينُ بِلَيْلِ الصَّمْتِ جَمْرَ نَارِي")
                )
                RhymeFamily.MEEM -> listOf(
                    VerseTemplate("يَا سَارِيَ الشَّوْقِ بَلِّغْ مَنْ أُحِبُّهُمُ", "أَنَّ الحَنِينَ مُقِيمٌ لَا يَرَى انْصِرَامِ"),
                    VerseTemplate("لِلذِّكْرَيَاتِ صَدًى فِي القَلْبِ يُوقِظُهُ", "كَمَا يُحَرِّكُ غُصْنَ البَانَةِ الغَمَامِ")
                )
                RhymeFamily.LAM -> listOf(
                    VerseTemplate("يَمُرُّ طَيْفُكَ فِي بَالِي فَيُشْعِلُنِي", "شَوْقاً تَضِيقُ بِهِ الصَّحْرَاءُ وَالتِّلَالِ"),
                    VerseTemplate("وَلَيْسَ يَبْلَى حَنِينٌ صَاغَهُ شَرَفٌ", "وَإِنْ تَقَادَمَ عَهْدُ البُعْدِ وَاللَّيَالِي")
                )
                RhymeFamily.NOON -> listOf(
                    VerseTemplate("أُخْفِي اشْتِيَاقِي فَتَفْضَحُنِي مَلَامِحُهُ", "وَكَيْفَ يُخْفَى حَنِينٌ يَسْكُنُ الوَتِينِ"),
                    VerseTemplate("يَا لَهْفَةَ الرُّوحِ لَا تَشْكِي لِغَيْرِ عُلَا", "فَالشَّوْقُ زَادُ المُحِبِّينَ عَلَى السِّنِينِ")
                )
                RhymeFamily.DAL -> listOf(
                    VerseTemplate("مَا زَالَ طَيْفُكَ يَطْرُقُ بَابَ ذَاكِرَتِي", "فَيَسْتَفِيقُ الحَنِينُ العَذْبُ فِي الفُؤَادِ")
                )
                RhymeFamily.BA -> listOf(
                    VerseTemplate("لَوْ يُوزَنُ الشَّوْقُ مَا حَمَلَتْهُ قَافِلَةٌ", "وَلَا أَطَاقَتْ ثِقَالَ الوَجْدِ ذِي الرِّحَابِ")
                )
                else -> listOf(
                    VerseTemplate("تَتَزَاحَمُ الذِّكْرَيَاتُ البِيضُ فِي خَلَدِي", "فَيَسْتَحِيلُ الحَنِينُ المُرُّ كَالشُّعَاعِ")
                )
            }

            SemanticConcept.TRAVEL -> when (rhyme) {
                RhymeFamily.RA -> listOf(
                    VerseTemplate("نَطْوِي المَسَافَاتِ وَالآمَالُ تَحْدُونَا", "وَلِلْغَرِيبِ حَنِينٌ دَائِمُ المَسَارِ"),
                    VerseTemplate("لَا يَسْتَرِيحُ مُسَافِرُ الهِمَمِ العُلَا", "حَتَّى يَرَى المَجْدَ مَرْسُوماً عَلَى القِفَارِ")
                )
                RhymeFamily.MEEM -> listOf(
                    VerseTemplate("أَضْرِبُ فِي الأَرْضِ أَطْوِي كُلَّ مُفْتَرَقٍ", "وَعِزُّ نَفْسِي رَفِيقِي فِي خُطَى الأَيَّامِ")
                )
                RhymeFamily.LAM -> listOf(
                    VerseTemplate("كَمْ رِحْلَةٍ عَلَّمَتْنَا أَنَّ مَوْطِنَنَا", "يَسِيرُ فِينَا وَلَا يَبْقَى عَلَى التِّلَالِ")
                )
                RhymeFamily.NOON -> listOf(
                    VerseTemplate("إِنَّ التَّغَرُّبَ يَصْقُلُ مَعْدِنَ النُّجَبَا", "وَيَمْلَأُ الصَّدْرَ حِكْمَاتٍ مَدَى السِّنِينِ")
                )
                RhymeFamily.DAL -> listOf(
                    VerseTemplate("شَدَدْتُ رَحْلِي وَفِي كَفَّيَّ بُوصَلَةٌ", "مِنَ اليَقِينِ تَقُودُ الخَطْوَ فِي البِلَادِ")
                )
                RhymeFamily.BA -> listOf(
                    VerseTemplate("تَمْضِي القَوَافِلُ فِي الأَرْجَاءِ سَائِرَةً", "تَرْجُو الوُصُولَ وَلَا تَخْشَى مِنَ الاغْتِرَابِ")
                )
                else -> listOf(
                    VerseTemplate("نُسَافِرُ اليَوْمَ وَالأَشْوَاقُ أَمْتِعَةٌ", "وَكُلُّ دَرْبٍ نَقِيِّ القَصْدِ ذُو ارْتِفَاعِ")
                )
            }

            SemanticConcept.EYES -> when (rhyme) {
                RhymeFamily.RA -> listOf(
                    VerseTemplate("فِي نَظْرَةِ العَيْنِ أَسْرَارٌ مُعَتَّقَةٌ", "يَعْجِزُ عَنْ وَصْفِهَا شِعْرِي وَكُلُّ حِوَارِ")
                )
                RhymeFamily.MEEM -> listOf(
                    VerseTemplate("لِلْعَيْنِ لُغَةٌ تَفُوقُ البَوْحَ إِنْ نَطَقَتْ", "بِنَظْرَةٍ مِنْ حَيَاءٍ طَاهِرِ السَّلَامِ")
                )
                RhymeFamily.LAM -> listOf(
                    VerseTemplate("عَيْنَاكِ صَفْحَةُ شِعْرٍ لَا نِهَايَةَ لَهُ", "أَقْرَأُ فِيهَا مَعَانِي الطُّهْرِ وَالجَمَالِ")
                )
                RhymeFamily.NOON -> listOf(
                    VerseTemplate("مَا أَبْلَغَ الصَّمْتَ إِنْ بَاحَتْ بِهِ مُقَلٌ", "تَخْتَصِرُ الكَوْنَ فِي إِيمَاءَةِ العُيُونِ")
                )
                RhymeFamily.DAL -> listOf(
                    VerseTemplate("سُبْحَانَ مَنْ أَوْدَعَ الأَلْحَاظَ سِحْرَ تُقىً", "يُحْيِي السَّكِينَةَ وَالإِيمَانَ فِي الفُؤَادِ")
                )
                RhymeFamily.BA -> listOf(
                    VerseTemplate("إِذَا التَقَتْ نَظَرَاتُ الوُدِّ صَادِقَةً", "أَغْنَتْ عَنِ الشَّرْحِ وَالتَّبْرِيرِ وَالجَوَابِ")
                )
                else -> listOf(
                    VerseTemplate("بِرَمْشِ عَيْنٍ حَيِيٍّ يَزْدَهِرُ أَمَلٌ", "كَأَنَّمَا الفَجْرُ أَهْدَاهَا نَقَا شُعَاعِ")
                )
            }

            SemanticConcept.HEART -> when (rhyme) {
                RhymeFamily.RA -> listOf(
                    VerseTemplate("لَا يَسْكُنُ القَلْبُ إِلَّا مَنْ يُبَادِلُهُ", "صِدْقَ الوَفَاءِ وَصَوْنَ العَهْدِ وَالجِوَارِ")
                )
                RhymeFamily.MEEM -> listOf(
                    VerseTemplate("قَلْبِي كَبِيرٌ يَسَعُ الدُّنْيَا بِرَحْمَتِهِ", "لَكِنَّهُ يَأْنَفُ الإِذْلَالَ وَالمَلَامِ")
                )
                RhymeFamily.LAM -> listOf(
                    VerseTemplate("فِي خَافِقِي غُرْفَةٌ بَيْضَاءُ مَا دَخَلَتْ", "إِلَّا القُلُوبُ الَّتِي تَسْمُو بِذِي الخِصَالِ")
                )
                RhymeFamily.NOON -> listOf(
                    VerseTemplate("نَبْضُ الجَوَانِحِ لَا يَكْذِبْ إِذَا صَدَقَتْ", "مَشَاعِرٌ أُودِعَتْ فِي أَعْمَقِ الوَتِينِ")
                )
                RhymeFamily.DAL -> listOf(
                    VerseTemplate("أَحْفَظُ فُؤَادِي نَقِيّاً مِنْ أَذَى حَسَدٍ", "فَالصَّفْوُ أَغْلَى كُنُوزِ المَرْءِ فِي الفُؤَادِ")
                )
                RhymeFamily.BA -> listOf(
                    VerseTemplate("فِي الصَّدْرِ نَبْضٌ إِذَا أَحْبَبْتَ أَيَّدَهُ", "صِدْقُ الطَّوِيَّةِ لَا زَيْفٌ مِنَ السَّرَابِ")
                )
                else -> listOf(
                    VerseTemplate("إِنَّ القُلُوبَ إِذَا صَفَّتْ سَرَائِرُهَا", "صَارَتْ مَنَارَاتِ خَيْرٍ فِي مَدَى البِقَاعِ")
                )
            }

            SemanticConcept.COFFEE -> when (rhyme) {
                RhymeFamily.RA -> listOf(
                    VerseTemplate("تَفُوحُ قَهْوَتُنَا بِالهَيْلِ دَافِئَةً", "فَتَسْتَرِيحُ لَهَا الأَرْوَاحُ فِي السَّمَارِ")
                )
                RhymeFamily.MEEM -> listOf(
                    VerseTemplate("فِنْجَانُ قَهْوَتِنَا سَمْرَاءَ صَافِيَةً", "يَفْتَحُ أَبْوَابَ صِدْقِ البَوْحِ وَالكَلَامِ")
                )
                RhymeFamily.LAM -> listOf(
                    VerseTemplate("فِي رَشْفَةِ البُنِّ تَغْفُو كُلُّ مَتْعَبَةٍ", "وَيَسْتَعِيدُ المَسَاءُ العَذْبُ صَفْوَ بَالِي")
                )
                RhymeFamily.NOON -> listOf(
                    VerseTemplate("عِطْرُ القَهَاوِي بِنِصْفِ اللَّيْلِ يُوقِظُنِي", "عَلَى حِكَايَاتِ أُنْسٍ فِي مَدَى السُّكُونِ")
                )
                RhymeFamily.DAL -> listOf(
                    VerseTemplate("صُبِّي لَنَا مِنْ دِلَالِ الهَيْلِ تَذْكِرَةً", "تُعِيدُ دِفْءَ اللِّقَا وَالصَّفْوِ لِلْفُؤَادِ")
                )
                RhymeFamily.BA -> listOf(
                    VerseTemplate("فِي مَجْلِسِ البُنِّ تَحْلُو كُلُّ قَافِيَةٍ", "وَيَصْدُقُ الأُنْسُ بَيْنَ الأَهْلِ وَالصِّحَابِ")
                )
                else -> listOf(
                    VerseTemplate("فِنْجَانُ قَهْوَتِنَا فِي الصُّبْحِ مُؤْتَنِسٌ", "يُعِيدُ لِلنَّفْسِ صَفْوَ البَالِ وَالمَتَاعِ")
                )
            }

            SemanticConcept.RAIN -> when (rhyme) {
                RhymeFamily.RA -> listOf(
                    VerseTemplate("جَادَ السَّحَابُ بِغَيْثٍ غَاسِلٍ تَعَباً", "فَأَضْحَكَتْ قَطَرَاتُ المُزْنِ ذِي الدِّيَارِ")
                )
                RhymeFamily.MEEM -> listOf(
                    VerseTemplate("إِذَا تَبَسَّمَ بَرْقٌ فِي السَّمَاءِ هَمَى", "عَلَى الحُقُولِ نَدًى مِنْ رَحْمَةِ الغَمَامِ")
                )
                RhymeFamily.LAM -> listOf(
                    VerseTemplate("غَسَلَ المَطَرُ الأَوْرَاقَ فَانْتَعَشَتْ", "وَسَالَ مَاءُ الحَيَاةِ العَذْبُ كَالزُّلَالِ")
                )
                RhymeFamily.NOON -> listOf(
                    VerseTemplate("لِوَقْعِ قَطْرِ المَطَرِ الحَانِي مُوسِيقَىً", "تُرَاقِصُ الزَّهْرَ فَوْقَ الغَضِّ مِنْ غُصُونِ")
                )
                RhymeFamily.DAL -> listOf(
                    VerseTemplate("أَحْيَا الغُيُومُ رُبَىً كَانَتْ مُجَفَّفَةً", "فَخَرَّتِ الأَرْضُ شُكْراً فِي رُبَى البِلَادِ")
                )
                RhymeFamily.BA -> listOf(
                    VerseTemplate("لَا يَبْخَلُ الغَيْثُ عَنْ أَرْضٍ تُرَاقِبُهُ", "فَكُنْ كَرِيماً كَجُودِ القَطْرِ فِي السَّحَابِ")
                )
                else -> listOf(
                    VerseTemplate("تَسَاقَطَ الغَيْثُ لَحْناً فَوْقَ نَافِذَتِي", "فَغَسَلَ الحُزْنَ عَنْ أَرْجَاءِ ذِي البِقَاعِ")
                )
            }

            SemanticConcept.PRIDE_SWORD -> when (rhyme) {
                RhymeFamily.RA -> listOf(
                    VerseTemplate("وَمَا يَخْضَعُ الحُرُّ العَزِيزُ لِعَاصِفٍ", "وَلَا يَنْحَنِي الطَّوْدُ الأَشَمُّ لِإِعْصَارِ"),
                    VerseTemplate("أَرَى المَجْدَ لَا يُعْطَى لِمَنْ يَرْقُبُ المُنَى", "وَلَكِنَّهُ يُؤْتَى لِأَهْلِ الإِصْرَارِ")
                )
                RhymeFamily.MEEM -> listOf(
                    VerseTemplate("إِذَا عَزَمَتْ نَفْسُ الكَرِيمِ عَلَى العُلَا", "فَلَا السَّيْفُ يَثْنِيهَا وَلَا حَدُّ الحُسَامِ"),
                    VerseTemplate("نُعَزُّ بِأَفْعَالٍ تَسِيرُ بِهَا الدُّنَا", "لَا بِالتَّفَاخُرِ فِي مَجَالِسِ الكَلَامِ")
                )
                RhymeFamily.LAM -> listOf(
                    VerseTemplate("عَلَى قَدْرِ أَهْلِ العَزْمِ تَرْتَفِعُ الذُّرَى", "وَيَصْغُرُ فِي عَيْنِ الأَبِيِّ كُلُّ مُحَالِ"),
                    VerseTemplate("صَهِيلُ جِيَادِ الفَخْرِ يَمْلَأُ أُفْقَنَا", "فَمَا خُلِقَ الأَحْرَارُ إِلَّا لِلْمَعَالِي")
                )
                RhymeFamily.NOON -> listOf(
                    VerseTemplate("رَفَعْنَا جِبَاهَ العِزِّ لَا نَعْرِفُ الوَنَى", "فَإِنَّ الشُّمُوخَ الحَقَّ تَاجٌ لِلْجَبِينِ")
                )
                RhymeFamily.DAL -> listOf(
                    VerseTemplate("إِذَا ضَاقَتِ الأَرْضُ الرَّحِيبَةُ بِالفَتَى", "فَهِمَّتُهُ تَبْنِي السَّبِيلَ إِلَى المُرَادِ")
                )
                RhymeFamily.BA -> listOf(
                    VerseTemplate("نَرَى النَّصْرَ عَهْداً لِلَّذِينَ تَسَلَّحُوا", "بِصَبْرٍ جَمِيلٍ وَاتِّبَاعٍ لِلصَّوَابِ")
                )
                else -> listOf(
                    VerseTemplate("إِذَا هَبَّتِ الأَرْيَاحُ عَكْسَ سَفِينِنَا", "ثَبَتْنَا بِعَزْمٍ يَسْتَقِيمُ بِهِ الشِّرَاعِ")
                )
            }

            SemanticConcept.FLOWERS -> when (rhyme) {
                RhymeFamily.RA -> listOf(
                    VerseTemplate("تَضَوَّعَ اليَاسَمِينُ الغَضُّ مُبْتَسِماً", "فَأَلْبَسَ الصُّبْحَ ثَوْباً مِنْ شَذَا الأَزْهَارِ")
                )
                RhymeFamily.MEEM -> listOf(
                    VerseTemplate("يَمُرُّ نَسِيمُ الوَرْدِ بَيْنَ ضُلُوعِنَا", "فَيُهْدِي إِلَى الأَرْوَاحِ أَنْقَى السَّلَامِ")
                )
                RhymeFamily.LAM -> listOf(
                    VerseTemplate("إِنَّ الرَّبِيعَ إِذَا أَطَلَّ بِوَرْدِهِ", "نَشَرَ الجَمَالَ عَلَى السُّهُولِ وَالتِّلَالِ")
                )
                RhymeFamily.NOON -> listOf(
                    VerseTemplate("تَفَتَّحَ زَهْرُ اللَّوْزِ يُلْقِي تَحِيَّةً", "وَيَنْثُرُ عِطْرَ الوُدِّ فَوْقَ الغُصُونِ")
                )
                RhymeFamily.DAL -> listOf(
                    VerseTemplate("لَا يَطْلُبُ الوَرْدُ الشَّذِيُّ جَزَاءَهُ", "يُعْطِي العَبِيرَ بِسَخَاءٍ لِلْعِبَادِ")
                )
                RhymeFamily.BA -> listOf(
                    VerseTemplate("فَاحَ الرَّبِيعُ بِكُلِّ لَوْنٍ مُبْهِجٍ", "يُعِيدُ لِلرُّوحِ البَشَاشَةَ وَالشَّبَابِ")
                )
                else -> listOf(
                    VerseTemplate("يُرَاقِصُ الزَّهْرُ النَّدِيُّ نَسَائِماً", "تَهَبُ الحَيَاةَ بَهَاءَ عِطْرٍ وَاتِّسَاعِ")
                )
            }

            SemanticConcept.SEA -> when (rhyme) {
                RhymeFamily.RA -> listOf(
                    VerseTemplate("سَلِ البَحْرَ كَمْ أَخْفَى اللَّآلِئَ صَامِتاً", "فَخَيْرُ الكُنُوزِ الغَالِيَاتُ فِي البِحَارِ")
                )
                RhymeFamily.MEEM -> listOf(
                    VerseTemplate("تُصَافِحُ أَمْوَاجُ البِحَارِ شَوَاطِئاً", "كَمَا يَلْتَقِي شَوْقُ القُلُوبِ بِالسَّلَامِ")
                )
                RhymeFamily.LAM -> listOf(
                    VerseTemplate("أُبْحِرُ فِي مَوْجِ المَعَانِي بَاحِثاً", "عَنْ دُرَّةٍ تَسْمُو عَلَى كُلِّ الخَيَالِ")
                )
                RhymeFamily.NOON -> listOf(
                    VerseTemplate("هَدِيرُ البِحَارِ العَمِيقَةِ يُخْفِي بِجَوْفِهِ", "سَلَاماً يَغُوصُ إِلَيْهِ أَهْلُ اليَقِينِ")
                )
                RhymeFamily.DAL -> listOf(
                    VerseTemplate("لَا يَخْشَى مَوْجَ البَحْرِ مَنْ شَدَّ عَزْمَهُ", "وَأَحْسَنَ تَوْجِيهَ السَّفِينِ لِلْمُرَادِ")
                )
                RhymeFamily.BA -> listOf(
                    VerseTemplate("يَمْتَدُّ أُفْقُ البَحْرِ حَتَّى يَلْتَقِي", "فِي مَشْهَدٍ يَسْبِي العُقُولَ بِالسَّحَابِ")
                )
                else -> listOf(
                    VerseTemplate("إِذَا عَظُمَ المَوْجُ المُثَارُ بِرِحْلَتِي", "تَوَكَّلْتُ بِاللهِ العَظِيمِ عَلَى الشِّرَاعِ")
                )
            }

            SemanticConcept.DAWN -> when (rhyme) {
                RhymeFamily.RA -> listOf(
                    VerseTemplate("مَا طَالَ لَيْلُ الحَزْنِ إِلَّا انْجَلَى", "عَنْ فَجْرِ خَيْرٍ مُشْرِقٍ عِنْدَ النَّهَارِ")
                )
                RhymeFamily.MEEM -> listOf(
                    VerseTemplate("لَا بُدَّ لِلشَّمْسِ المُضِيئَةِ أَنْ تَرَى", "طَرِيقَ النُّورِ بَعْدَ حُلْكَةِ الظَّلَامِ")
                )
                RhymeFamily.LAM -> listOf(
                    VerseTemplate("أَطَلَّ الصَّبَاحُ يُكَذِّبُ يَأْساً قَدِيماً", "وَيَزْرَعُ أَزْهَارَ الرَّجَاءِ عَلَى التِّلَالِ")
                )
                RhymeFamily.NOON -> listOf(
                    VerseTemplate("إِنَّ التَّفَاؤُلَ فِي الشَّدَائِدِ قُوَّةٌ", "تُضِيءُ لِصَاحِبِهَا مَسَالِكَ اليَقِينِ")
                )
                RhymeFamily.DAL -> listOf(
                    VerseTemplate("دَعَوْتُ الإِلَهَ بِفَجْرٍ يَشِعُّ هِدَايَةً", "فَزَالَ العَنَاءُ وَطَابَ عَيْشِي بِالرَّشَادِ")
                )
                RhymeFamily.BA -> listOf(
                    VerseTemplate("خُيُوطُ الضِّيَاءِ تَشُقُّ صَمْتَ سَمَائِنَا", "فَيَهْرُبُ مِنْ أَمَامِ نُورِهَا الضَّبَابِ")
                )
                else -> listOf(
                    VerseTemplate("تَضْحَكُ شَمْسُ الصُّبْحِ مِلْءَ سَمَائِنَا", "فَتَمْنَحُ كُلَّ المُتْعَبِينَ نَدَى الشُّعَاعِ")
                )
            }

            SemanticConcept.DESERT -> when (rhyme) {
                RhymeFamily.RA -> listOf(
                    VerseTemplate("تُحَدِّثُنِي البَيْدَاءُ عَنْ مَجْدِ أَهْلِهَا", "وَعَنْ كَرَمٍ يُرْوَى بِأَطْرَافِ القِفَارِ")
                )
                RhymeFamily.MEEM -> listOf(
                    VerseTemplate("عَلَى رَمْلِ الصَّحَارَى تَخُطُّ الرِّيحُ سِيرَةً", "لِقَوْمٍ أَقَامُوا المَجْدَ فِي ظِلِّ الخِيَامِ")
                )
                RhymeFamily.LAM -> listOf(
                    VerseTemplate("شَمَخَتْ جِبَالُ الأَرْضِ تَشْهَدُ صَبْرَنَا", "فَمَا هَزَّهَا عَصْفُ الرِّيَاحِ وَلَا اللَّيَالِي")
                )
                RhymeFamily.NOON -> listOf(
                    VerseTemplate("تُعَلِّمُنَا الصَّحْرَاءُ سِعَةَ صُدُورِنَا", "وَأَنَّ صَفَاءَ الرُّوحِ يُولَدُ فِي السُّكُونِ")
                )
                RhymeFamily.DAL -> listOf(
                    VerseTemplate("بِأَطْلَالِ أَيَّامٍ مَضَتْ عَبَقُ الَّذِي", "بَنَاهُ الكِرَامُ السَّابِقُونَ بِكُلِّ وَادِ")
                )
                RhymeFamily.BA -> listOf(
                    VerseTemplate("تَمُرُّ الرِّيَاحُ عَلَى الفَيَافِي حُرَّةً", "تُزِيلُ الغُبَارَ وَتَكْشِفُ وَجْهَ التُّرَابِ")
                )
                else -> listOf(
                    VerseTemplate("لِلْبِيدِ هَيْبَةُ مَنْ تَعَوَّدَ عِزَّةً", "يَجُوبُ المَدَى حُرّاً بِأَرْحَبِ الاتِّسَاعِ")
                )
            }

            // Concepts already richly covered in ClassicalCorpus theme pools
            SemanticConcept.MOTHER -> ClassicalCorpus.classicalThemeVerses(com.qais.poet.model.PoetryTheme.MOTHER, rhyme)
            SemanticConcept.HOMELAND -> ClassicalCorpus.classicalThemeVerses(com.qais.poet.model.PoetryTheme.HOMELAND, rhyme)
            SemanticConcept.FRIEND -> ClassicalCorpus.classicalThemeVerses(com.qais.poet.model.PoetryTheme.FRIENDSHIP, rhyme)
            SemanticConcept.FAREWELL -> ClassicalCorpus.classicalThemeVerses(com.qais.poet.model.PoetryTheme.FAREWELL, rhyme)
            SemanticConcept.WISDOM -> ClassicalCorpus.classicalThemeVerses(com.qais.poet.model.PoetryTheme.WISDOM, rhyme)
            SemanticConcept.CHASTE_LOVE -> ClassicalCorpus.classicalThemeVerses(com.qais.poet.model.PoetryTheme.CHASTE_LOVE, rhyme)
            SemanticConcept.JOY -> ClassicalCorpus.classicalThemeVerses(com.qais.poet.model.PoetryTheme.CELEBRATION, rhyme)
        }
    }

    // ======================== NIZAR-INSPIRED LUMINOUS MODERN CHASTE VERSES ========================
    private fun nizarModernConceptVerses(concept: SemanticConcept, rhyme: RhymeFamily): List<VerseTemplate> {
        val ending = modernRhymeClause(concept, rhyme)
        return listOf(VerseTemplate(ending))
    }

    private fun modernRhymeClause(concept: SemanticConcept, rhyme: RhymeFamily): String {
        val lead = when (concept) {
            SemanticConcept.NIGHT -> "حينَ يغلقُ المساءُ نوافذَ الضجيجِ ويبدأُ الليلُ بالإنصات"
            SemanticConcept.MOON -> "يعلّقُ القمرُ مصباحهُ الفضيَّ على شرفةِ الغيم"
            SemanticConcept.LONGING -> "يتسللُ الحنينُ بخفةِ العطرِ بينَ أوراقِ الذاكرة"
            SemanticConcept.TRAVEL -> "في حقائبِ السفرِ لا نحملُ ثيابنا بل نحملُ وجوهَ من نحب"
            SemanticConcept.EYES -> "في عينيكَ لغةٌ شفافةٌ تقرأُ ما تعجزُ عنهُ المعاجم"
            SemanticConcept.HEART -> "يخفقُ القلبُ كعصفورٍ نقيٍّ يعرفُ طريقَ سمائهِ وحده"
            SemanticConcept.COFFEE -> "في فنجانِ قهوتي الدافئِ تستيقظُ حكاياتُ المساءِ الهادئ"
            SemanticConcept.RAIN -> "يعزفُ المطرُ على زجاجِ النافذةِ قصيدةً بيضاءَ من الشوق"
            SemanticConcept.MOTHER -> "يداكِ يا أمي هما الوطنُ الأولُ الذي لا نغادرهُ مهما كبرنا"
            SemanticConcept.HOMELAND -> "أحملُ خريطةَ وطني في نبضي كقصيدةٍ لا يطويها النسيان"
            SemanticConcept.FRIEND -> "الصديقُ الوفيُّ يشبهُ المظلةَ في شتاءِ الأيامِ القاسية"
            SemanticConcept.PRIDE_SWORD -> "نكتبُ كرامتنا بمدادِ الثباتِ لا بضجيجِ الادعاء"
            SemanticConcept.FLOWERS -> "يتفتحُ الياسمينُ بصمتٍ ليعلمَ المدينةَ كيف يكونُ العطاء"
            SemanticConcept.SEA -> "على شاطئِ البحرِ تتعلمُ الروحُ أنَّ الاتساعَ أجملُ من الضيق"
            SemanticConcept.FAREWELL -> "في لحظةِ الوداعِ نبتسمُ خجلاً من الدمعِ ونخبّئُ العتاب"
            SemanticConcept.WISDOM -> "علّمتنا الأيامُ أنَّ النضجَ هدوءٌ عميقٌ وصبرٌ جميل"
            SemanticConcept.CHASTE_LOVE -> "أحبُّكَ كما تحبُّ القصيدةُ بحرها: طهراً ووفاءً وانسجاماً"
            SemanticConcept.JOY -> "تشرقُ البسمةُ في وجوهِ الأحبةِ كعيدٍ يزورُ البيتَ فجأة"
            SemanticConcept.DAWN -> "مهما تأخّرَ الفجرُ فإنَّ للشمسِ موعداً لا تخلفهُ أبداً"
            SemanticConcept.DESERT -> "في رحابةِ الصحراءِ تصغرُ الهمومُ وتكبرُ في الصدرِ السماء"
        }
        val tail = when (rhyme) {
            RhymeFamily.RA -> "فيضيءُ المعنى كضوءِ الفجرِ في أفقِ الأسحارْ"
            RhymeFamily.MEEM -> "فتستريحُ الروحُ في ظلِّ السكينةِ والسلامْ"
            RhymeFamily.LAM -> "ويكتملُ المشهدُ برقةٍ تفوقُ حدودَ الخيالْ"
            RhymeFamily.NOON -> "فيهدأُ الصدرُ وتقرُّ بهذا الصفاءِ العيونْ"
            RhymeFamily.DAL -> "ليبقى أثرهُ النقيُّ ساكناً في عمقِ الفؤادْ"
            RhymeFamily.BA -> "كما يغسلُ الغيثُ وجهَ المدينةِ من تحتِ السحابْ"
            else -> "فينسابُ النورُ في تفاصيلِ العمرِ كأرقِّ شعاعْ"
        }
        return "$lead، $tail"
    }

    private fun nathriConceptVerses(concept: SemanticConcept): List<VerseTemplate> = when (concept) {
        SemanticConcept.NIGHT -> listOf(
            VerseTemplate("الليلُ ليس عتمةً كما يظنُّ العابرون؛ إنهُ المرآةُ الوحيدةُ التي تصدقُ حين يغفو الضجيج."),
            VerseTemplate("في ساعاتِ السهرِ المتأخرة، تخرجُ الكلماتُ الصادقةُ من مخابئها وتمشي حافيةً على الورق.")
        )
        SemanticConcept.MOON -> listOf(
            VerseTemplate("القمرُ شاهدٌ أنيقٌ على رسائلنا التي لم نرسلها، يعلّقُ ضوءهُ الفضيَّ فوقَ حنينِ المدن.")
        )
        SemanticConcept.LONGING -> listOf(
            VerseTemplate("نشتاقُ بهدوءِ الغيم؛ لا نُحدثُ ضجيجاً، لكننا نتركُ أثراً ندياً على كلِّ ما نلمسه.")
        )
        SemanticConcept.TRAVEL -> listOf(
            VerseTemplate("السفرُ لا يغيّرُ الجغرافيا فحسب؛ إنهُ يعيدُ ترتيبَ القلبِ ويكشفُ لنا من يستحقُّ أن نحملهُ معنا.")
        )
        SemanticConcept.EYES -> listOf(
            VerseTemplate("في نظرةٍ واحدةٍ صادقةٍ ما يغني عن مجلداتِ البلاغة، حين تتكلمُ العيونُ بوقارِ الصمت.")
        )
        SemanticConcept.HEART -> listOf(
            VerseTemplate("القلبُ النقيُّ بوصلةٌ لا تخطئ؛ يتعبُ أحياناً من الطريق، لكنهُ لا يبدّلُ اتجاههُ نحو الصدق.")
        )
        SemanticConcept.COFFEE -> listOf(
            VerseTemplate("فنجانُ القهوةِ هدنةٌ قصيرةٌ مع العالم، نستعيدُ فيها رائحةَ الهيلِ ودفءَ السكينة.")
        )
        SemanticConcept.RAIN -> listOf(
            VerseTemplate("المطرُ رسالةٌ سماويةٌ تكتبها الغيومُ على الزجاج، لتخبرَ القلوبَ أنَّ الجفافَ لا يدوم.")
        )
        SemanticConcept.MOTHER -> listOf(
            VerseTemplate("أمي... يا جغرافيةَ الطمأنينةِ الوحيدة، ويا دعاءً يسبقُ خطواتي قبل أن أخطوها.")
        )
        SemanticConcept.HOMELAND -> listOf(
            VerseTemplate("الوطنُ ليس نقطةً على الخريطة؛ إنهُ رائحةُ الخبزِ في الصباحِ ولهجةُ الأهلِ عند عتبةِ الدار.")
        )
        SemanticConcept.FRIEND -> listOf(
            VerseTemplate("أن تملك صديقاً وفياً يعني أن تملك ميناءً هادئاً لا تتبدلُ مرساتهُ مهما علتِ الأمواج.")
        )
        SemanticConcept.PRIDE_SWORD -> listOf(
            VerseTemplate("الكرامةُ شجرةٌ لا تُسقى إلا بالثبات؛ قد تهزّها الريحُ، لكن جذورها تزدادُ رسوخاً في الأرض.")
        )
        SemanticConcept.FLOWERS -> listOf(
            VerseTemplate("الياسمينُ يعلّمنا درساً بليغاً: انشر عطركَ في العتمةِ دون أن تسألَ من سيمرُّ ليشكرك.")
        )
        SemanticConcept.SEA -> listOf(
            VerseTemplate("أمامَ البحرِ تتعلمُ الروحُ فلسفةَ الاتساع؛ أن تبتلعَ الصغائرَ وتحتفظَ باللؤلؤِ في الأعماق.")
        )
        SemanticConcept.FAREWELL -> listOf(
            VerseTemplate("أقسى ما في الوداعِ ليس المسافة، بل تلكَ التفاصيلُ الصغيرةُ التي تظلُّ تنادي أسماءَ الراحلين.")
        )
        SemanticConcept.WISDOM -> listOf(
            VerseTemplate("الحكمةُ أن تعرفَ متى تصمتُ بوقار، ومتى تمضي بخفةٍ دون أن تحملَ ضغينةَ الأمس.")
        )
        SemanticConcept.CHASTE_LOVE -> listOf(
            VerseTemplate("الحبُّ العفيفُ سماءٌ عاليةٌ لا تطالها الغبار؛ يكبرُ بالاحترامِ ويزهرُ بالدعاءِ في الغيب.")
        )
        SemanticConcept.JOY -> listOf(
            VerseTemplate("الفرحُ الحقيقيُّ ضيفٌ نبيلٌ، يزورُ البيوتَ التي تسكنها المودةُ والرضا.")
        )
        SemanticConcept.DAWN -> listOf(
            VerseTemplate("في كلِّ فجرٍ يولدُ وعدٌ جديدٌ من النور؛ كأنَّ السماءَ تمسحُ عن أعيننا تعبَ الأمس.")
        )
        SemanticConcept.DESERT -> listOf(
            VerseTemplate("الصحراءُ كتابٌ مفتوحٌ للصبرِ والكرم؛ حيثُ يصيرُ النجمُ دليلاً وتصيرُ الخيمةُ وطناً.")
        )
    }

    private fun dialectConceptVerses(
        concept: SemanticConcept,
        style: PoetryStyle,
        rhyme: RhymeFamily
    ): List<VerseTemplate> {
        val tail = when (style) {
            PoetryStyle.NABATI -> when (rhyme) {
                RhymeFamily.RA -> "في وسيع الديار"
                RhymeFamily.MEEM -> "عند أهل المقام"
                RhymeFamily.LAM -> "في سواد الليال"
                RhymeFamily.NOON -> "طول ذيك السنين"
                RhymeFamily.DAL -> "في صميم الفؤاد"
                RhymeFamily.BA -> "مثل غيث السحاب"
                else -> "من طيب الطباع"
            }
            PoetryStyle.SHAMI -> when (rhyme) {
                RhymeFamily.RA -> "يضوّي هالدار"
                RhymeFamily.MEEM -> "يعطينا السلام"
                RhymeFamily.LAM -> "يريّح هالبال"
                RhymeFamily.NOON -> "يفرح العيون"
                RhymeFamily.DAL -> "يدفّي الفؤاد"
                RhymeFamily.BA -> "يا أعز الصحاب"
                else -> "متل الشعاع"
            }
            else -> when (rhyme) {
                RhymeFamily.RA -> "ينوّر الدار"
                RhymeFamily.MEEM -> "يملاها سلام"
                RhymeFamily.LAM -> "يريّح البال"
                RhymeFamily.NOON -> "يسعد العيون"
                RhymeFamily.DAL -> "جوا الفؤاد"
                RhymeFamily.BA -> "يا أغلى الصحاب"
                else -> "زي الشعاع"
            }
        }
        return when (style) {
            PoetryStyle.NABATI -> when (concept) {
                SemanticConcept.NIGHT -> listOf(VerseTemplate("سريت ليلٍ نجمه يضوي الدروب", "والصبر يثبت خطوتي $tail"))
                SemanticConcept.MOON -> listOf(VerseTemplate("يا زين بدرٍ لاح في كبد السما", "يجلي هموم الصدر $tail"))
                SemanticConcept.LONGING -> listOf(VerseTemplate("يا شوق قلبي للغلا والذكريات", "طيفك يمر بخاطري $tail"))
                SemanticConcept.TRAVEL -> listOf(VerseTemplate("طويت درب الغربة وأتعبني المسير", "لكن عزومي ثابتة $tail"))
                SemanticConcept.COFFEE -> listOf(VerseTemplate("شبّيت ناري والدلال مصفّفة", "وريح الهيل يفوح $tail"))
                SemanticConcept.RAIN -> listOf(VerseTemplate("هلّ المطر واسقى فياضٍ ظامية", "وفاح النفل والخزامى $tail"))
                SemanticConcept.PRIDE_SWORD -> listOf(VerseTemplate("حنا هل الطولات والعز الأصيل", "ما ننحني للوقت $tail"))
                else -> listOf(VerseTemplate("للطيب سيرةٍ ترفع الراس وتزين", "وتبقى علامة عز $tail"))
            }
            PoetryStyle.SHAMI -> when (concept) {
                SemanticConcept.NIGHT -> listOf(VerseTemplate("بهالليل الهادي لما تنام الشوارع، بيصحى الحنين بقلبي $tail"))
                SemanticConcept.MOON -> listOf(VerseTemplate("القمر عَ شرفة الشام سهران معنا، وبيضوّي عتمة السهر $tail"))
                SemanticConcept.LONGING -> listOf(VerseTemplate("شو صعب الشوق لما يزورك عَ غفلة، ويذكّرك بأيام حلوة $tail"))
                SemanticConcept.COFFEE -> listOf(VerseTemplate("فنجان قهوة وهيل وضحكة من القلب، هيدا اللي بيدفّي الروح $tail"))
                SemanticConcept.RAIN -> listOf(VerseTemplate("لما تشتي الدني وتفوح ريحة التراب، بتغسل هموم القلب $tail"))
                SemanticConcept.FLOWERS -> listOf(VerseTemplate("الياسمين الدمشقي لما يفرش عطره، بيخلي المساء كله $tail"))
                else -> listOf(VerseTemplate("شو حلو الصدق لما يجمع القلوب، ويخلي المحبة دايماً $tail"))
            }
            else -> when (concept) {
                SemanticConcept.NIGHT -> listOf(VerseTemplate("لما الليل يهدى وتسكت الشوارع، بفتكرك وأبتسم $tail"))
                SemanticConcept.MOON -> listOf(VerseTemplate("القمر طالع يضحك في السما، وكأنه باعتلنا نور $tail"))
                SemanticConcept.LONGING -> listOf(VerseTemplate("وحشتني أوي أيامنا الحلوة ولمّتنا، والشوق بيزيد $tail"))
                SemanticConcept.COFFEE -> listOf(VerseTemplate("فنجان قهوة مظبوط وقعدة صافية، تخلّي الدنيا تروق $tail"))
                SemanticConcept.RAIN -> listOf(VerseTemplate("المطر لما بينزل يغسل الهموم، ويخلي قلوبنا تضحك $tail"))
                SemanticConcept.TRAVEL -> listOf(VerseTemplate("مهما السفر يبعدنا عن حبايبنا، الغالي دايماً قريب $tail"))
                else -> listOf(VerseTemplate("النية الصافية رزق يا صاحبي، وبالمحبة الدنيا بتبقى $tail"))
            }
        }
    }
}
