package com.qais.poet.engine

import com.qais.poet.model.ArabicMeter
import com.qais.poet.model.PoeticSchool
import com.qais.poet.model.PoetryStyle
import com.qais.poet.model.PoetryTheme
import com.qais.poet.model.RhymeFamily

object ArabicTextProcessor {

    private val DIACRITICS_REGEX = Regex("[\u064B-\u065F\u0670\u0640]")
    private val EXPLICIT_DELIM_REGEX = Regex("[،,;\\n|/]+")

    const val REFUSAL_TEXT: String =
        "اعذرني يا صديقي 🤍\n" +
            "أنا قيس، لا أكتب الشعر الإباحي ولا أصف أعضاء المرأة أو الرجل، وأقصى ما أكتبه في الحب هو حبٌّ نقي عفيف لا جنس فيه.\n\n" +
            "يسعدني أن أكتب لك قصيدة عفيفة جميلة عن الشوق والوفاء والحنين — أعطني كلمات طيبة وموضوعاً كريماً وسأبهرك 🌙"

    private val EXACT_BAD_TOKENS: Set<String> = setOf(
        "زب", "كس", "عري", "سكس", "xxx", "طيز", "عهر"
    )

    private val EROTIC_WORDS: List<String> = listOf(
        "اباح", "جنس", "شهو", "شبق", "قضيب", "مهبل",
        "مؤخر", "ارداف", "نهود", "ثدي", "صدر عار", "حلمات",
        "جماع", "مضاجع", "نكاح", "سحاق", "لواط", "استمناء",
        "دعاره", "دعارة", "بورنو", "porn", "erotic",
        "تعري", "ملابس داخلي", "ليله حمراء", "ليلة حمراء", "نشوه",
        "نشوة", "رعشه", "رعشة", "لذه الجسد", "لذة الجسد", "جسد عار",
        "اغراء جنسي", "إغراء جنسي", "غرفه النوم", "غرفة النوم",
        "قبلة ساخنة", "قبله ساخنه", "فاحش", "عاهر"
    )

    private val THEME_KEYWORDS: Map<PoetryTheme, List<String>> = mapOf(
        PoetryTheme.MOTHER to listOf(
            "ام", "امي", "الام", "والدتي", "ماما", "يمه", "امهات", "جنه", "رضاها", "حنان الام", "ست الحبايب"
        ),
        PoetryTheme.FAREWELL to listOf(
            "وداع", "فراق", "رحيل", "بعد", "هجر", "غياب", "عتاب", "دموع", "حزين", "حزن", "الم", "جرح", "ودعت", "فقد", "رثاء"
        ),
        PoetryTheme.PRIDE to listOf(
            "فخر", "حماس", "حماسي", "شجاع", "سيف", "خيل", "عز", "عزه", "مجد", "كرامه", "شهامه", "نصر", "قوه", "ابطال", "فارس", "همه", "شموخ", "متنبي"
        ),
        PoetryTheme.WISDOM to listOf(
            "حكمه", "حكم", "صبر", "دنيا", "زمان", "عمر", "تامل", "تجربه", "عقل", "نصيحه", "حقيقه", "ايام", "قدر", "حياه", "تواضع", "شافعي"
        ),
        PoetryTheme.FRIENDSHIP to listOf(
            "صديق", "صداقه", "رفيق", "اخ", "اخوه", "خوي", "صاحب", "وفاء", "صحبه", "عشره", "سند", "رفقه", "زميل"
        ),
        PoetryTheme.CELEBRATION to listOf(
            "زواج", "عرس", "فرح", "تهنئه", "مبروك", "عيد", "نجاح", "تخرج", "سعاده", "بهجه", "عريس", "عروس", "حفل", "افراح", "مولود"
        ),
        PoetryTheme.HOMELAND to listOf(
            "وطن", "غربه", "سفر", "بلاد", "ارض", "دار", "ديار", "تراب", "منفي", "مغترب", "مسافر", "شام", "دمشق", "مصر", "يمن", "عراق", "فلسطين", "قدس", "سعوديه", "اردن", "مغرب", "تونس", "جزائر"
        ),
        PoetryTheme.NIGHT_COFFEE to listOf(
            "قهوه", "فنجان", "دله", "هيل", "ليل", "سهر", "قمر", "نجوم", "نجم", "صباح", "فجر", "هدوء", "شاي", "مقهي"
        ),
        PoetryTheme.NATURE to listOf(
            "مطر", "غيم", "سحاب", "بحر", "موج", "ورد", "زهر", "ربيع", "شمس", "نسيم", "ريح", "نهر", "جبل", "شجر", "عصفور", "طبيعه", "ياسمين"
        ),
        PoetryTheme.HOPE_PRAYER to listOf(
            "امل", "دعاء", "الله", "رب", "تفاؤل", "فرج", "طمانينه", "نور", "فجر", "توبة", "سكينه", "يقين", "شكر", "بركه", "رحمه"
        ),
        PoetryTheme.CHASTE_LOVE to listOf(
            "حب", "حبيب", "حبيبي", "زوجتي", "زوجي", "غزل", "عشق", "قلب", "قلبي", "عيونك", "عينيك", "نظره", "غرام", "هيام", "محبوب", "ود", "عفيف", "خطيبتي", "نزار"
        ),
        PoetryTheme.LONGING to listOf(
            "شوق", "حنين", "انتظار", "ذكرى", "ذكريات", "طيف", "غياب", "اشتياق", "وحشتني", "مشتاق", "لهفه", "بالي", "رساله"
        )
    )

    fun normalizeArabic(input: String?): String {
        if (input.isNullOrBlank()) return ""
        return input.lowercase()
            .replace(DIACRITICS_REGEX, "")
            .replace('أ', 'ا')
            .replace('إ', 'ا')
            .replace('آ', 'ا')
            .replace('ة', 'ه')
            .replace('ى', 'ي')
            .trim()
    }

    fun isEroticRequest(text: String): Boolean {
        val norm = normalizeArabic(text)
        if (norm.isBlank()) return false
        val tokens = norm.split(Regex("[\\s،,;:.!؟?()«»\"']+")).filter { it.isNotBlank() }
        if (tokens.any { t -> EXACT_BAD_TOKENS.any { bad -> t == bad || t == "ال$bad" } }) {
            return true
        }
        return EROTIC_WORDS.any { bad -> norm.contains(normalizeArabic(bad)) }
    }

    /**
     * Parses user words intelligently:
     * - Splits on Arabic/Latin commas, semicolons, newlines, slashes, pipes.
     * - If the user typed space-separated words WITHOUT commas (e.g. "ليل قمر حنين سفر"),
     *   splits them into individual words so they are NEVER crammed into a single verse!
     */
    fun parseWords(raw: String): List<String> {
        if (raw.isBlank()) return emptyList()
        val hasExplicitDelimiters = EXPLICIT_DELIM_REGEX.containsMatchIn(raw)
        val rawChunks = if (hasExplicitDelimiters) {
            raw.split(EXPLICIT_DELIM_REGEX)
        } else {
            val wsTokens = raw.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
            if (wsTokens.size == 2 && wsTokens[1].startsWith("ال") && !wsTokens[0].startsWith("ال")) {
                // Keep 2-word Arabic construct phrases like "ضوء القمر" or "حب الوطن" together
                listOf(wsTokens.joinToString(" "))
            } else {
                wsTokens
            }
        }

        val seen = LinkedHashSet<String>()
        val ignoredConnectors = setOf("و", "او", "أو", "ثم", "مع", "في", "من", "عن", "على", "الى", "إلى")

        for (chunk in rawChunks) {
            val cleaned = chunk.trim().trim('"', '\'', '«', '»', '.', '!', '؟', '-')
            if (cleaned.isBlank()) continue
            val subParts = cleaned.split(Regex("\\s+")).filter { it.isNotBlank() }
            if (subParts.size >= 4) {
                // Even inside a comma-separated chunk, break long unseparated lists
                subParts.forEach { token ->
                    val t = token.trim()
                    if (t.length >= 2 && normalizeArabic(t) !in ignoredConnectors) {
                        seen.add(t)
                    }
                }
            } else if (normalizeArabic(cleaned) !in ignoredConnectors) {
                seen.add(cleaned)
            }
        }
        return seen.toList()
    }

    /**
     * Extracts the normalized final word of a verse to prevent Iita' (repeating the exact same rhyme word).
     */
    fun extractRhymeWord(verseText: String): String {
        val cleaned = normalizeArabic(verseText)
            .replace(Regex("[^\\u0621-\\u064Aa-z0-9\\s]"), " ")
            .trim()
        val last = cleaned.split(Regex("\\s+")).lastOrNull().orEmpty()
        return if (last.startsWith("ال") && last.length > 3) last.drop(2) else last
    }

    fun detectTheme(words: List<String>, topic: String, explicitTheme: PoetryTheme? = null): PoetryTheme {
        if (explicitTheme != null) return explicitTheme
        val normTopic = normalizeArabic(topic)
        val normWords = normalizeArabic(words.joinToString(" "))
        var bestTheme = PoetryTheme.LONGING
        var bestScore = 0

        for ((theme, keywords) in THEME_KEYWORDS) {
            var score = 0
            for (kw in keywords) {
                val nkw = normalizeArabic(kw)
                if (normTopic.contains(nkw)) score += 3
                if (normWords.contains(nkw)) score += 2
            }
            if (score > bestScore) {
                bestScore = score
                bestTheme = theme
            }
        }
        return bestTheme
    }

    fun detectStyleFromText(text: String): PoetryStyle? {
        val norm = normalizeArabic(text)
        return when {
            norm.contains("جاهلي") || norm.contains("معلقه") || norm.contains("اطلال") -> PoetryStyle.JAHLI
            norm.contains("عمودي") || norm.contains("خليلي") || norm.contains("شطرين") -> PoetryStyle.AMOUDI
            norm.contains("نثري") || norm.contains("نثر") || norm.contains("شعر حر") -> PoetryStyle.NATHRI
            norm.contains("شامي") || norm.contains("سوري") || norm.contains("لبناني") -> PoetryStyle.SHAMI
            norm.contains("نبطي") || norm.contains("بدوي") || norm.contains("خليجي") -> PoetryStyle.NABATI
            norm.contains("مصري") || norm.contains("مصرية") || norm.contains("عاميه مصريه") -> PoetryStyle.MASRI
            norm.contains("فصيح") || norm.contains("فصحى") || norm.contains("حديث") -> PoetryStyle.FASIH
            else -> null
        }
    }

    fun detectSchoolFromText(text: String): PoeticSchool? {
        val norm = normalizeArabic(text)
        return when {
            norm.contains("المتنبي") || norm.contains("متنبي") -> PoeticSchool.MUTANABBI
            norm.contains("نزار") || norm.contains("قباني") -> PoeticSchool.NIZAR
            norm.contains("امرو القيس") || norm.contains("امرؤ القيس") || norm.contains("عنتر") || norm.contains("معلقات") -> PoeticSchool.MUALLAQAT
            norm.contains("الشافعي") || norm.contains("المعري") || norm.contains("حكمه") -> PoeticSchool.WISDOM
            else -> null
        }
    }

    fun detectRhymeFromText(text: String): RhymeFamily? {
        val norm = normalizeArabic(text)
        return when {
            norm.contains("رائي") || norm.contains("قافيه الراء") || norm.contains("حرف الراء") -> RhymeFamily.RA
            norm.contains("ميمي") || norm.contains("قافيه الميم") || norm.contains("حرف الميم") -> RhymeFamily.MEEM
            norm.contains("لامي") || norm.contains("قافيه اللام") || norm.contains("حرف اللام") -> RhymeFamily.LAM
            norm.contains("نوني") || norm.contains("قافيه النون") || norm.contains("حرف النون") -> RhymeFamily.NOON
            norm.contains("دالي") || norm.contains("قافيه الدال") || norm.contains("حرف الدال") -> RhymeFamily.DAL
            norm.contains("بائي") || norm.contains("قافيه الباء") || norm.contains("حرف الباء") -> RhymeFamily.BA
            norm.contains("عيني") || norm.contains("قافيه العين") || norm.contains("حرف العين") -> RhymeFamily.AIN
            else -> null
        }
    }

    fun detectMeterFromText(text: String): ArabicMeter? {
        val norm = normalizeArabic(text)
        return when {
            norm.contains("الكامل") || norm.contains("كامل") -> ArabicMeter.KAMIL
            norm.contains("الطويل") || norm.contains("طويل") -> ArabicMeter.TAWIL
            norm.contains("البسيط") || norm.contains("بسيط") -> ArabicMeter.BASIT
            norm.contains("الوافر") || norm.contains("وافر") -> ArabicMeter.WAFIR
            norm.contains("المتقارب") || norm.contains("متقارب") -> ArabicMeter.MUTAQARIB
            norm.contains("الرمل") || norm.contains("رمل") -> ArabicMeter.RAMAL
            norm.contains("الخفيف") || norm.contains("خفيف") -> ArabicMeter.KHAFIF
            norm.contains("الهزج") || norm.contains("هزج") -> ArabicMeter.HAZAJ
            else -> null
        }
    }

    fun detectVerseCountFromText(text: String): Int? {
        val norm = normalizeArabic(text)
        val digitMatch = Regex("(\\d{1,2})").find(
            norm.replace('٠', '0').replace('١', '1').replace('٢', '2').replace('٣', '3')
                .replace('٤', '4').replace('٥', '5').replace('٦', '6').replace('٧', '7')
                .replace('٨', '8').replace('٩', '9')
        )
        if (digitMatch != null) {
            val n = digitMatch.groupValues[1].toIntOrNull()
            if (n != null && n in 2..15) return n
        }
        return when {
            norm.contains("بيتين") || norm.contains("سطرين") -> 2
            norm.contains("ثلاث") -> 3
            norm.contains("اربع") -> 4
            norm.contains("خمس") -> 5
            norm.contains("ست") && (norm.contains("ابيات") || norm.contains("اسطر")) -> 6
            norm.contains("سبع") -> 7
            norm.contains("ثمان") -> 8
            norm.contains("تسع") -> 9
            norm.contains("عشر") -> 10
            norm.contains("طويله") -> 12
            norm.contains("متوسطه") -> 7
            norm.contains("قصيره") -> 4
            else -> null
        }
    }

    fun extractNaturalKeywords(text: String): List<String> {
        val stopWords = setOf(
            "اكتب", "لي", "قصيده", "شعر", "شعرا", "ابيات", "ابياتا", "انشد", "نظم", "اريد", "بدي",
            "عايز", "ممكن", "من", "عن", "في", "على", "الي", "الى", "مع", "هو", "هي", "ان", "يا",
            "قيس", "الشاعر", "جاهليه", "جاهلي", "فصيحه", "فصيح", "عموديه", "عمودي", "نثريه", "نثري",
            "شاميه", "شامي", "نبطيه", "نبطي", "مصريه", "مصري", "قصيره", "متوسطه", "طويله", "بيت",
            "بيتين", "سطر", "اسطر", "قافيه", "بحر", "تضم", "تحتوي", "كلمات", "كلمه", "موضوع", "لو",
            "سمحت", "فضلك", "جميله", "رائعه", "جديده", "اعطني", "هات", "قل", "تكون", "باسلوب",
            "اسلوب", "مثل", "المتنبي", "نزار", "قباني", "الشافعي", "عنتره", "مدرسه"
        )
        val rawTokens = text
            .replace(Regex("[،,;:.!؟?()«»\"']"), " ")
            .split(Regex("\\s+"))
            .map { it.trim() }
            .filter { it.length >= 2 }

        val result = LinkedHashSet<String>()
        for (token in rawTokens) {
            val norm = normalizeArabic(token)
            if (norm.length >= 2 && norm !in stopWords && !norm.all { it.isDigit() }) {
                result.add(token)
                if (result.size >= 5) break
            }
        }
        return result.toList()
    }

    fun suggestedRhymeForWords(words: List<String>): RhymeFamily? {
        for (w in words) {
            val clean = normalizeArabic(w)
            if (clean.length < 2) continue
            when (clean.last()) {
                'ر' -> return RhymeFamily.RA
                'م' -> return RhymeFamily.MEEM
                'ل' -> return RhymeFamily.LAM
                'ن' -> return RhymeFamily.NOON
                'د' -> return RhymeFamily.DAL
                'ب' -> return RhymeFamily.BA
                'ع' -> return RhymeFamily.AIN
            }
        }
        return null
    }
}
