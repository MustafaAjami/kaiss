package com.qais.poet.model

import java.util.UUID

enum class PoetryStyle(
    val id: String,
    val arabicName: String,
    val fullArabicTitle: String,
    val subtitle: String,
    val twoHemistichs: Boolean,
    val usesClassicalMeter: Boolean
) {
    JAHLI(
        id = "jahli",
        arabicName = "جاهلي",
        fullArabicTitle = "قصيدة جاهلية",
        subtitle = "جزالة البادية",
        twoHemistichs = true,
        usesClassicalMeter = true
    ),
    FASIH(
        id = "fasih",
        arabicName = "فصيح",
        fullArabicTitle = "قصيدة فصيحة حديثة",
        subtitle = "راقٍ حديث",
        twoHemistichs = false,
        usesClassicalMeter = false
    ),
    AMOUDI(
        id = "amoudi",
        arabicName = "عمودي",
        fullArabicTitle = "قصيدة عمودية",
        subtitle = "شطران وقافية",
        twoHemistichs = true,
        usesClassicalMeter = true
    ),
    NATHRI(
        id = "nathri",
        arabicName = "نثري",
        fullArabicTitle = "قصيدة نثر",
        subtitle = "حر بلا وزن",
        twoHemistichs = false,
        usesClassicalMeter = false
    ),
    SHAMI(
        id = "shami",
        arabicName = "شامي",
        fullArabicTitle = "قصيدة شامية",
        subtitle = "شو وكتير",
        twoHemistichs = false,
        usesClassicalMeter = false
    ),
    NABATI(
        id = "nabati",
        arabicName = "نبطي",
        fullArabicTitle = "قصيدة نبطية",
        subtitle = "روح البادية",
        twoHemistichs = true,
        usesClassicalMeter = false
    ),
    MASRI(
        id = "masri",
        arabicName = "مصري",
        fullArabicTitle = "قصيدة مصرية",
        subtitle = "وحشتني أوي",
        twoHemistichs = false,
        usesClassicalMeter = false
    );

    companion object {
        fun fromId(id: String): PoetryStyle = entries.find { it.id == id } ?: FASIH
    }
}

enum class PoeticSchool(
    val id: String,
    val arabicName: String,
    val subtitle: String
) {
    AUTO("auto", "تلقائي (متوازن)", "يمزج قيس بين الجزالة والرقة حسب قصيدتك"),
    MUTANABBI("mutanabbi", "رُوح المتنبي", "حكمة بليغة، طباق، فخامة وعلوّ همة"),
    NIZAR("nizar", "رُوح نزار العفيفة", "صور حديثة شفافة، رقة عذبة وموسيقى شجية"),
    MUALLAQAT("muallaqat", "فحول الجاهلية", "جزالة امرئ القيس وشموخ عنترة والبادية"),
    WISDOM("wisdom", "حكمة الشافعي", "تأمل عميق، سموّ أخلاقي وصفاء نفس");

    companion object {
        fun fromId(id: String): PoeticSchool = entries.find { it.id == id } ?: AUTO
    }
}

enum class PoemLength(
    val id: String,
    val arabicName: String,
    val rangeLabel: String,
    val minVerses: Int,
    val maxVerses: Int,
    val defaultVerses: Int,
    val hint: String
) {
    SHORT(
        id = "short",
        arabicName = "قصيرة",
        rangeLabel = "2 – 5 أبيات",
        minVerses = 2,
        maxVerses = 5,
        defaultVerses = 4,
        hint = "القصيرة: ومضة سريعة من 2 إلى 5 أبيات."
    ),
    MEDIUM(
        id = "medium",
        arabicName = "متوسطة",
        rangeLabel = "6 – 10 أبيات",
        minVerses = 6,
        maxVerses = 10,
        defaultVerses = 7,
        hint = "المتوسطة: حكاية كاملة من 6 إلى 10 أبيات."
    ),
    LONG(
        id = "long",
        arabicName = "طويلة",
        rangeLabel = "11 – 15 بيتاً",
        minVerses = 11,
        maxVerses = 15,
        defaultVerses = 12,
        hint = "الطويلة: ملحمة صغيرة من 11 إلى 15 بيتاً — تأخذ نفساً عميقاً!"
    )
}

enum class RhymeFamily(
    val id: String,
    val letter: String,
    val arabicName: String,
    val qafiyaTitle: String
) {
    AUTO("auto", "✦", "تلقائي", "قافية مختارة"),
    RA("ra", "ر", "الراء", "قافية الراء (رائية)"),
    MEEM("meem", "م", "الميم", "قافية الميم (ميمية)"),
    LAM("lam", "ل", "اللام", "قافية اللام (لامية)"),
    NOON("noon", "ن", "النون", "قافية النون (نونية)"),
    DAL("dal", "د", "الدال", "قافية الدال (دالية)"),
    BA("ba", "ب", "الباء", "قافية الباء (بائية)"),
    AIN("ain", "ع", "العين", "قافية العين (عينية)");

    companion object {
        val concreteFamilies: List<RhymeFamily> = listOf(RA, MEEM, LAM, NOON, DAL, BA, AIN)
        fun fromId(id: String): RhymeFamily = entries.find { it.id == id } ?: RA
    }
}

enum class ArabicMeter(
    val id: String,
    val arabicName: String,
    val tafeelat: String,
    val keyVerse: String,
    val moodNote: String
) {
    AUTO(
        id = "auto",
        arabicName = "تلقائي",
        tafeelat = "يختاره قيس حسب الموضوع",
        keyVerse = "",
        moodNote = "يختار قيس البحر الأنسب لجوّ قصيدتك"
    ),
    KAMIL(
        id = "kamil",
        arabicName = "بحر الكامل",
        tafeelat = "مُتَفَاعِلُنْ مُتَفَاعِلُنْ مُتَفَاعِلُنْ",
        keyVerse = "كَمُلَ الجَمَالُ مِنَ البُحُورِ الكَامِلُ ✦ مُتَفَاعِلُنْ مُتَفَاعِلُنْ مُتَفَاعِلُ",
        moodNote = "أكثر البحور شيوعاً، يجمع الجزالة والرقة والفخر والشوق"
    ),
    TAWIL(
        id = "tawil",
        arabicName = "بحر الطويل",
        tafeelat = "فَعُولُنْ مَفَاعِيلُنْ فَعُولُنْ مَفَاعِيلُنْ",
        keyVerse = "طَوِيلٌ لَهُ دُونَ البُحُورِ فَضَائِلُ ✦ فَعُولُنْ مَفَاعِيلُنْ فَعُولُنْ مَفَاعِلُ",
        moodNote = "سيد البحور في المعلقات والجاهلي، فخم الجرس واسع النفس"
    ),
    BASIT(
        id = "basit",
        arabicName = "بحر البسيط",
        tafeelat = "مُسْتَفْعِلُنْ فَاعِلُنْ مُسْتَفْعِلُنْ فَعِلُنْ",
        keyVerse = "إِنَّ البَسِيطَ لَدَيْهِ يُبْسَطُ الأَمَلُ ✦ مُسْتَفْعِلُنْ فَاعِلُنْ مُسْتَفْعِلُنْ فَعِلُ",
        moodNote = "عذب الإيقاع، يتألق في الشوق والعتاب والحكمة والمدح"
    ),
    WAFIR(
        id = "wafir",
        arabicName = "بحر الوافر",
        tafeelat = "مُفَاعَلَتُنْ مُفَاعَلَتُنْ فَعُولُنْ",
        keyVerse = "بُحُورُ الشِّعْرِ وَافِرُهَا جَمِيلُ ✦ مُفَاعَلَتُنْ مُفَاعَلَتُنْ فَعُولُ",
        moodNote = "رشيق النغمة، يلائم الفخر والحماسة والغزل العفيف"
    ),
    MUTAQARIB(
        id = "mutaqarib",
        arabicName = "بحر المتقارب",
        tafeelat = "فَعُولُنْ فَعُولُنْ فَعُولُنْ فَعُولُنْ",
        keyVerse = "عَنِ المُتَقَارِبِ قَالَ الخَلِيلُ ✦ فَعُولُنْ فَعُولُنْ فَعُولُنْ فَعُولُ",
        moodNote = "هادئ متدفق كخطى القافلة، جميل في التأمل والذكريات"
    ),
    RAMAL(
        id = "ramal",
        arabicName = "بحر الرمل",
        tafeelat = "فَاعِلَاتُنْ فَاعِلَاتُنْ فَاعِلَاتُنْ",
        keyVerse = "رَمَلُ الأَبْحُرِ تَرْوِيهِ الثِّقَاتُ ✦ فَاعِلَاتُنْ فَاعِلَاتُنْ فَاعِلَاتُ",
        moodNote = "غنائي شجيّ، يليق بالحنين والليل والمطر والوجد"
    ),
    KHAFIF(
        id = "khafif",
        arabicName = "بحر الخفيف",
        tafeelat = "فَاعِلَاتُنْ مُسْتَفْعِلُنْ فَاعِلَاتُنْ",
        keyVerse = "يَا خَفِيفاً خَفَّتْ بِهِ الحَرَكَاتُ ✦ فَاعِلَاتُنْ مُسْتَفْعِلُنْ فَاعِلَاتُ",
        moodNote = "أنيق سلس، يجمع بين الرقة الوجدانية والرصانة"
    ),
    HAZAJ(
        id = "hazaj",
        arabicName = "بحر الهزج",
        tafeelat = "مَفَاعِيلُنْ مَفَاعِيلُنْ",
        keyVerse = "عَلَى الأَهْزَاجِ تَسْهِيلُ ✦ مَفَاعِيلُنْ مَفَاعِيلُ",
        moodNote = "مطرب خفيف الوزن، شائع في المقطوعات الغنائية القصيرة"
    );

    companion object {
        val concreteMeters: List<ArabicMeter> = entries.filter { it != AUTO }
        fun fromId(id: String): ArabicMeter = entries.find { it.id == id } ?: KAMIL
    }
}

enum class PoetryTheme(
    val id: String,
    val arabicName: String,
    val shortPrompt: String
) {
    LONGING("longing", "شوق وحنين", "شوق وحنين للغائبين"),
    CHASTE_LOVE("chaste_love", "حب عفيف", "حب نقي عفيف ووفاء صادق"),
    MOTHER("mother", "مدح الأم", "بر الأم ومدحها والدعاء لها"),
    FAREWELL("farewell", "وداع وعتاب", "وداع حزين وعتاب رقيق"),
    PRIDE("pride", "فخر وحماسة", "فخر وعزة نفس وحماسة"),
    WISDOM("wisdom", "حكمة وتأمل", "حكمة وتأمل في الحياة والصبر"),
    FRIENDSHIP("friendship", "صداقة ووفاء", "أخوة صادقة وصداقة وفية"),
    CELEBRATION("celebration", "تهنئة وفرح", "فرح وتهنئة بمناسبة سعيدة وزواج"),
    HOMELAND("homeland", "وطن وغربة", "حب الوطن وحنين الغربة والسفر"),
    NIGHT_COFFEE("night_coffee", "ليل وقهوة", "سهر الليل والقمر وفنجان القهوة"),
    NATURE("nature", "مطر وطبيعة", "جمال المطر والغيم والورد والبحر"),
    HOPE_PRAYER("hope_prayer", "أمل ودعاء", "أمل وتفاؤل وطمأنينة ودعاء");

    companion object {
        fun fromId(id: String): PoetryTheme = entries.find { it.id == id } ?: LONGING
    }
}

data class PoemVerse(
    val id: String = UUID.randomUUID().toString(),
    val firstHemistich: String,
    val secondHemistich: String? = null,
    val embeddedWord: String? = null,
    val semanticConceptId: String? = null
) {
    fun formattedLine(): String = if (secondHemistich.isNullOrBlank()) {
        firstHemistich
    } else {
        "$firstHemistich   ✦   $secondHemistich"
    }

    fun plainText(): String = if (secondHemistich.isNullOrBlank()) {
        firstHemistich
    } else {
        "$firstHemistich  *  $secondHemistich"
    }
}

data class PoemRequest(
    val words: List<String>,
    val topic: String = "",
    val style: PoetryStyle = PoetryStyle.JAHLI,
    val verseCount: Int = 4,
    val rhyme: RhymeFamily = RhymeFamily.AUTO,
    val meter: ArabicMeter = ArabicMeter.AUTO,
    val explicitTheme: PoetryTheme? = null,
    val school: PoeticSchool = PoeticSchool.AUTO
)

data class GeneratedPoem(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val greeting: String,
    val closingNote: String,
    val style: PoetryStyle,
    val theme: PoetryTheme,
    val rhyme: RhymeFamily,
    val meter: ArabicMeter?,
    val school: PoeticSchool = PoeticSchool.AUTO,
    val verses: List<PoemVerse>,
    val words: List<String>,
    val topic: String,
    val createdAtMillis: Long = System.currentTimeMillis(),
    val isSaved: Boolean = false
) {
    fun metadataLine(): String = buildString {
        append(style.fullArabicTitle)
        if (school != PoeticSchool.AUTO) {
            append(" • ")
            append(school.arabicName)
        }
        if (meter != null && meter != ArabicMeter.AUTO) {
            append(" • ")
            append(meter.arabicName)
        }
        if (style != PoetryStyle.NATHRI) {
            append(" • ")
            append(rhyme.qafiyaTitle)
        }
    }

    fun bodyText(): String = verses.joinToString("\n") { it.formattedLine() }

    /**
     * Unified formatted text suitable for a single continuous poetry box.
     */
    fun unifiedDisplayText(): String = verses.joinToString("\n\n") { v ->
        if (!v.secondHemistich.isNullOrBlank()) {
            "${v.firstHemistich}\n✦   ${v.secondHemistich}"
        } else {
            v.firstHemistich
        }
    }

    fun speechText(): String = buildString {
        append(title)
        append(".\n")
        verses.forEach { v ->
            append(v.firstHemistich)
            if (!v.secondHemistich.isNullOrBlank()) {
                append("، ")
                append(v.secondHemistich)
            }
            append(".\n")
        }
    }

    fun fullCopyText(): String = buildString {
        append(title)
        append("\n")
        append(metadataLine())
        append("\n\n")
        append(bodyText())
        append("\n\n— قيس الشاعر ✦")
    }
}

data class ChatMessage(
    val id: String = UUID.randomUUID().toString(),
    val isFromQais: Boolean,
    val text: String,
    val poem: GeneratedPoem? = null,
    val timestamp: Long = System.currentTimeMillis()
)
