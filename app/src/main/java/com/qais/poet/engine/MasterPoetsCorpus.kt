package com.qais.poet.engine

import com.qais.poet.model.PoeticSchool
import com.qais.poet.model.PoetryStyle
import com.qais.poet.model.RhymeFamily

/**
 * Elevated poetic verses inspired by the rhetorical grandeur of Al-Mutanabbi (المتنبي),
 * the delicate modern lyrical imagery of Nizar Qabbani (نزار قباني — العفيف),
 * the desert nobility of the Mu'allaqat, and the moral depth of Al-Shafi'i.
 */
object MasterPoetsCorpus {

    fun schoolVerses(school: PoeticSchool, style: PoetryStyle, rhyme: RhymeFamily): List<VerseTemplate> {
        val raw = when (school) {
            PoeticSchool.MUTANABBI -> mutanabbiInspired(rhyme)
            PoeticSchool.NIZAR -> nizarInspired(rhyme)
            PoeticSchool.MUALLAQAT -> muallaqatInspired(rhyme)
            PoeticSchool.WISDOM -> shafiiWisdomInspired(rhyme)
            PoeticSchool.AUTO -> when (style) {
                PoetryStyle.JAHLI -> muallaqatInspired(rhyme) + mutanabbiInspired(rhyme).take(1)
                PoetryStyle.AMOUDI -> mutanabbiInspired(rhyme) + shafiiWisdomInspired(rhyme).take(1)
                PoetryStyle.FASIH, PoetryStyle.NATHRI -> nizarInspired(rhyme)
                else -> emptyList()
            }
        }

        return when (style) {
            PoetryStyle.FASIH -> raw.map {
                if (it.second.isNullOrBlank()) it else VerseTemplate("${it.first}، ${it.second}")
            }
            PoetryStyle.NATHRI -> nathriMasterLines(school)
            PoetryStyle.JAHLI, PoetryStyle.AMOUDI -> raw
            else -> emptyList()
        }
    }

    private fun mutanabbiInspired(rhyme: RhymeFamily): List<VerseTemplate> = when (rhyme) {
        RhymeFamily.RA -> listOf(
            VerseTemplate("وَمَا نَالَ العُلَا مَنْ بَاتَ يَخْشَى", "وَلَا أَدْرَكَ المَعَالِي ذُو انْكِسَارِ"),
            VerseTemplate("تَصْغُرُ الأَهْوَالُ فِي عَيْنِ الكَبِيرِ", "وَتَكْبُرُ الصَّغَائِرُ عِنْدَ الصِّغَارِ"),
            VerseTemplate("وَلَيْسَ الغِنَى كَثْرَ المَتَاعِ وَجَمْعِهِ", "وَلَكِنَّهُ نَفْسٌ تَعِفُّ بِإِيثَارِ")
        )
        RhymeFamily.MEEM -> listOf(
            VerseTemplate("إِذَا عَظُمَتْ نَفْسُ الفَتَى صَغُرَ الأَذَى", "وَمَرَّ عَلَى صَغَائِرِ النَّاسِ بِالسَّلَامِ"),
            VerseTemplate("وَمَا قِيمَةُ الإِنْسَانِ إِلَّا بِهِمَّةٍ", "تُجَاوِزُ أَسْوَارَ المَدَى وَالغَمَامِ"),
            VerseTemplate("أُعِزُّ مَقَامِي أَنْ يَمِيلَ لِزَائِفٍ", "فَمَا السَّيْفُ إِلَّا فِي يَمِينِ الكِرَامِ")
        )
        RhymeFamily.LAM -> listOf(
            VerseTemplate("عَلَى قَدْرِ عَزْمِ المَرْءِ تَأْتِي عَطَايَاهُ", "وَيَخْضَعُ لِلإِصْرَارِ كُلُّ مُحَالِ"),
            VerseTemplate("وَمَنْ تَعَوَّدَ أَنْ يَرَى القِمَمَ العُلَا", "فَلَنْ يَرْتَضِي عَيْشاً بِسَفْحِ الجِبَالِ"),
            VerseTemplate("لَا يَجْمَعُ السَّيْفُ الحَدِيدُ وَذُلَّةً", "فَالعِزُّ طَبْعُ النَّابِهِينَ الرِّجَالِ")
        )
        RhymeFamily.NOON -> listOf(
            VerseTemplate("وَمَا كُلُّ مَنْ قَالَ القَصِيدَ بِشَاعِرٍ", "فَبَعْضُ الكَلَامِ نَبْضُ حَقٍّ وَيَقِينِ"),
            VerseTemplate("تُقَاسُ المَعَالِي بِالثَّبَاتِ إِذَا قَسَتْ", "صُرُوفُ اللَّيَالِي وَاسْتَدَارَتْ سِنِينِ"),
            VerseTemplate("إِذَا لَمْ تَكُنْ نَفْسُ الكَرِيمِ عَزِيزَةً", "فَلَا خَيْرَ فِي مَجْدٍ يَعِيشُ بِهَوَانِ")
        )
        RhymeFamily.DAL -> listOf(
            VerseTemplate("أَرَى الدَّهْرَ يَخْتَبِرُ الرِّجَالَ بِصَبْرِهِمْ", "فَيَبْقَى الأَصِيلُ ثَابِتاً كَالطَّوْدِ وَالعِمَادِ"),
            VerseTemplate("وَمَنْ طَلَبَ العَلْيَاءَ دُونَ مَشَقَّةٍ", "أَضَاعَ العُمْرَ فِي وَهْمٍ بِلَا حَصَادِ")
        )
        RhymeFamily.BA -> listOf(
            VerseTemplate("إِذَا قَلَّتِ الأَعْذَارُ بَانَتْ مَعَادِنٌ", "وَعُرِفَ الصَّدِيقُ الحَقُّ وَقْتَ الصِّعَابِ"),
            VerseTemplate("فَلَا تَطْلُبِ المَجْدَ المُؤَثَّلَ نَائِماً", "فَمَا ظَفِرَتْ بِالشَّهْدِ كَفٌّ بِلَا تَعَابِ")
        )
        else -> listOf(
            VerseTemplate("يَسِيرُ الكَبِيرُ وَحْدَهُ نَحْوَ غَايَةٍ", "إِذَا تَاهَتِ الأَقْدَامُ دُونَ ارْتِفَاعِ"),
            VerseTemplate("وَمَا قَطَعَ البَحْرَ المُهَابَ مُتَرَدِّدٌ", "يَخَافُ الرِّيَاحَ قَبْلَ رَفْعِ الشِّرَاعِ")
        )
    }

    private fun nizarInspired(rhyme: RhymeFamily): List<VerseTemplate> = when (rhyme) {
        RhymeFamily.RA -> listOf(
            VerseTemplate("تُعَلِّمُنِي اللَّحَظَاتُ كَيْفَ يَصِيرُ الصَّمْتُ مُوسِيقَى", "وَيُزْهِرُ فِي شُرْفَةِ المَسَاءِ اليَاسَمِينُ وَالأَزْهَارِ"),
            VerseTemplate("أُخَبِّئُ اسْمَكَ فِي دَفْتَرِ الشِّعْرِ سِرّاً", "فَيَفْضَحُنِي عِطْرُ الحُرُوفِ وَأَنْفَاسُ الأَسْحَارِ")
        )
        RhymeFamily.MEEM -> listOf(
            VerseTemplate("حِينَ تَمُرُّ بِخَاطِرِي تَغْتَسِلُ المَدِينَةُ بِالضَّوْءِ", "وَيَهْبِطُ فَوْقَ أَسْطُحِهَا سِرْبٌ مِنَ الحَمَامِ"),
            VerseTemplate("لَا تَحْتَاجُ المَحَبَّةُ العَفِيفَةُ صَخَباً", "يَكْفِي نَظْرَةُ صِدْقٍ تُذِيبُ صَمْتَ الكَلَامِ")
        )
        RhymeFamily.LAM -> listOf(
            VerseTemplate("أَرْسُمُ مَلَامِحَ الوَفَاءِ بِرِيشَةٍ مِنْ ضِيَاءٍ", "فَتَسْقُطُ النُّجُومُ فَرَحاً عَلَى شُرْفَةِ الخَيَالِ"),
            VerseTemplate("كَأَنَّ حُضُورَكَ قَصِيدَةٌ لَمْ تُكْتَبْ بَعْدُ", "تُعِيدُ لِهَذَا العَالَمِ المُتْعَبِ مَعْنَى الجَمَالِ")
        )
        RhymeFamily.NOON -> listOf(
            VerseTemplate("أُعَلِّقُ أُمْنِيَاتِي البَيْضَاءَ عَلَى مِشْجَبِ القَمَرِ", "وَأَقْرَأُ فِي عَيْنَيْكَ خَرِيطَةَ السُّكُونِ"),
            VerseTemplate("تَمُرُّ الفُصُولُ وَتَتَغَيَّرُ مَلَامِحُ الشَّوَارِعِ", "وَيَبْقَى صَدَى صَوْتِكَ النَّقِيِّ يُؤْنِسُ السِّنِينِ")
        )
        RhymeFamily.DAL -> listOf(
            VerseTemplate("بَعْضُ الأَرْوَاحِ تَدْخُلُ حَيَاتَنَا كَالمَطَرِ الصَّيْفِيِّ", "تَغْسِلُ غُبَارَ التَّعَبِ وَتُزْهِرُ فِي الفُؤَادِ")
        )
        RhymeFamily.BA -> listOf(
            VerseTemplate("أَكْتُبُكَ عَلَى زُجَاجِ النَّافِذَةِ وَالمَطَرُ يَهْطِلُ", "فَتَبْتَسِمُ الشَّوَارِعُ وَيَنْقَشِعُ الضَّبَابِ")
        )
        else -> listOf(
            VerseTemplate("أَنْتَ المَسَافَةُ البَيْضَاءُ بَيْنَ الحُلْمِ وَاليَقَظَةِ", "وَالضَّوْءُ الَّذِي يُلَمْلِمُ قَلْبِي مِنَ الضَّيَاعِ")
        )
    }

    private fun muallaqatInspired(rhyme: RhymeFamily): List<VerseTemplate> = when (rhyme) {
        RhymeFamily.RA -> listOf(
            VerseTemplate("وَكَمْ مَفَازَةٍ قَطَعْتُ دُجَاهَا مُسْرِجاً", "عَزْماً يُضِيءُ كَالشِّهَابِ فِي القِفَارِ"),
            VerseTemplate("نُقْرِي الضُّيُوفَ إِذَا أَلَمَّتْ شَتْوَةٌ", "وَنَصُونُ عَهْدَ الجَارِ فِي لَيْلِ الدِّيَارِ")
        )
        RhymeFamily.MEEM -> listOf(
            VerseTemplate("نَحْمِي الذِّمَارَ إِذَا دَعَا دَاعِي العُلَا", "وَنَغُضُّ طَرْفاً عَنْ مَقَالَةِ اللِّئَامِ")
        )
        RhymeFamily.LAM -> listOf(
            VerseTemplate("وَنَاقَتِي تَطْوِي الفَلَاةَ كَأَنَّهَا", "سَحَابَةٌ مَرَّتْ عَلَى رُؤُوسِ التِّلَالِ")
        )
        RhymeFamily.NOON -> listOf(
            VerseTemplate("نُصَافِحُ البَيْدَاءَ لَا نَخْشَى الرَّدَى", "وَعَهْدُنَا فِي الصِّدْقِ أَرْسَخُ مِنْ يَقِينِ")
        )
        RhymeFamily.DAL -> listOf(
            VerseTemplate("سَلِ الرِّمَالَ كَمْ شَهِدَتْ مَآثِراً", "لِأَهْلِ جُودٍ أَوْقَدُوا نَارَ الرَّشَادِ")
        )
        RhymeFamily.BA -> listOf(
            VerseTemplate("إِذَا عَسْكَرَ اللَّيْلُ الطَّوِيلُ بِأَرْضِنَا", "هَدَتْنَا النُّجُومُ الغُرُّ مِنْ فَوْقِ السَّحَابِ")
        )
        else -> listOf(
            VerseTemplate("نَحْنُ الكِرَامُ إِذَا تَضَايَقَ مَوْقِفٌ", "بَسَطْنَا لِضَيْفِ الدَّارِ أَرْحَبَ الاتِّسَاعِ")
        )
    }

    private fun shafiiWisdomInspired(rhyme: RhymeFamily): List<VerseTemplate> = when (rhyme) {
        RhymeFamily.RA -> listOf(
            VerseTemplate("دَعِ الأَيَّامَ تَجْرِي فِي مَجَارِيهَا", "وَطِبْ نَفْساً بِمَا حَكَمَتْ بِهِ الأَقْدَارِ"),
            VerseTemplate("وَمَنْ رَضِيَ القَسْمَ الجَمِيلَ تَنَعَّمَتْ", "حَيَاتُهُ بِالأَمْنِ العَمِيقِ وَالوَقَارِ")
        )
        RhymeFamily.MEEM -> listOf(
            VerseTemplate("إِذَا نَطَقَ السَّفِيهُ فَلَا تُجِبْهُ", "فَخَيْرٌ مِنْ إِجَابَتِهِ صَمْتُ السَّلَامِ"),
            VerseTemplate("تُقَاسُ رَزَانَةُ الأَلْبَابِ حِلْماً", "وَلُطْفاً حِينَ يَشْتَدُّ الخِصَامِ")
        )
        RhymeFamily.LAM -> listOf(
            VerseTemplate("تَعَلَّمْ فَلَيْسَ المَرْءُ يُولَدُ عَالِماً", "وَبِالعِلْمِ يَسْمُو القَدْرُ فِي كُلِّ حَالِ")
        )
        RhymeFamily.NOON -> listOf(
            VerseTemplate("لَا تَحْزَنَنَّ عَلَى مَا فَاتَ مِنْ عُمْرٍ", "فَاللهُ يَجْبُرُ كَسْرَ القَلْبِ بِاليَقِينِ")
        )
        RhymeFamily.DAL -> listOf(
            VerseTemplate("صُنِ اللِّسَانَ عَنِ الأَذَى تَحْيَا بِهِ", "عَزِيزَ مَقَامٍ فِي قُلُوبِ العِبَادِ")
        )
        RhymeFamily.BA -> listOf(
            VerseTemplate("إِذَا ضَاقَتْ بِكَ الدُّنْيَا فَاصْبِرْ لَهَا", "فَإِنَّ بَعْدَ العُسْرِ يُسْراً وَانْفِرَاجَ بَابِ")
        )
        else -> listOf(
            VerseTemplate("تَوَاضَعْ لِخَلْقِ اللهِ تَرْفَعْ مَكَانَةً", "فَمَا خَابَ مَنْ أَحْسَنَ السَّجَايَا وَالطِّبَاعِ")
        )
    }

    private fun nathriMasterLines(school: PoeticSchool): List<VerseTemplate> = when (school) {
        PoeticSchool.MUTANABBI -> listOf(
            VerseTemplate("الكبارُ لا يفاوضونَ العاصفة؛ بل يرفعونَ أشرعتهم حتى تستحي الريحُ من ثباتهم."),
            VerseTemplate("المجدُ ليس تاجاً يُورث، بل أثرٌ تتركهُ الخطواتُ الواثقةُ فوقَ صخرِ الأيام.")
        )
        PoeticSchool.WISDOM -> listOf(
            VerseTemplate("من امتلكَ هدوءَ نفسه عند الغضب، وصفاءَ قلبه عند الفقد، فقد امتلكَ أندرَ كنوزِ الأرض."),
            VerseTemplate("لا تأسفْ على خيرٍ زرعتهُ ولم ترَ ثمرهُ بعد؛ فالسماءُ لا تضيعُ بذرةً سُقيت بالصدق.")
        )
        else -> listOf(
            VerseTemplate("ثمةُ أسماءٍ حين نهمسُ بها، تفتحُ في الجدارِ المغلقِ شرفةً تطلُّ على الياسمينِ والصباح."),
            VerseTemplate("الجمالُ الحقيقيُّ لا يصرخُ ليلفتَ الانتباه؛ إنهُ يمرُّ كنسيمِ الفجرِ فيغيرُ مزاجَ المدينةِ كلها.")
        )
    }
}
