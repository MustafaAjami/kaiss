package com.qais.poet.engine

import com.qais.poet.model.PoetryStyle
import com.qais.poet.model.PoetryTheme
import com.qais.poet.model.RhymeFamily

object DialectAndProseCorpus {

    // ======================== NABATI (الشعر النبطي البدوي الأصيل) ========================
    val nabatiOpenings: Map<RhymeFamily, List<VerseTemplate>> = mapOf(
        RhymeFamily.RA to listOf(
            VerseTemplate("يا هاجسي هات القوافي والاخبار", "دام السهر يجمع طيوف السماري"),
            VerseTemplate("شبّيت ضوّي وسط ليلٍ ومساري", "وقلبي على طاري المحبين ساري"),
            VerseTemplate("يا زين فنجالٍ به الهيل والبهار", "لا طاب ليلي في وسيع البراري")
        ),
        RhymeFamily.MEEM to listOf(
            VerseTemplate("سريت ليلي والقمر وسط الغمام", "وأرسل لربع الطيب جزيل السلام"),
            VerseTemplate("يا مرحبا باللي لهم قدر ومقام", "أهل الوفا والجود في كل عام"),
            VerseTemplate("هات الدلال الصفر يا نسل الكرام", "خل القوافي تجلي ثقل الظلام")
        ),
        RhymeFamily.LAM to listOf(
            VerseTemplate("يا هاجسي زانت طواريق الليال", "والبرق لاح بمقدم غيوم الشمال"),
            VerseTemplate("على دلال البن وهيلٍ والخيال", "تسري بي الاشواق من فوق الجبال"),
            VerseTemplate("يا طيب عهدٍ ما تغيّره الليال", "يبقى أصيلٍ ثابتٍ مثل الجبال")
        ),
        RhymeFamily.NOON to listOf(
            VerseTemplate("سريت في ليلٍ به الشوق والحنين", "والنجم يضوي فوق هامات السنين"),
            VerseTemplate("يا صاحبي لو فرقتنا ذي السنين", "تبقى بقلبي غاليٍ طول الحين"),
            VerseTemplate("هزّت بي الذكرى وزادت بي الشجون", "يومٍ طرى طيفك على رمش العيون")
        ),
        RhymeFamily.DAL to listOf(
            VerseTemplate("يا طاري الغالين في وسط الفؤاد", "لك في خفوقي صادق الحب والوداد"),
            VerseTemplate("سارت بي الايام من وادٍ لواد", "ولا نسيت العهد لو طال البعاد"),
            VerseTemplate("هبت هبوب الشوق من ذيك البلاد", "وأشعلت في صدري حنينٍ ما يباد")
        ),
        RhymeFamily.BA to listOf(
            VerseTemplate("يا برقٍ يلوح بسما ذيك السحاب", "سلم على اللي طال عن عيني غياب"),
            VerseTemplate("طويت بيد البعد وأتعبت الركاب", "والشوق في صدري كما غيث السحاب"),
            VerseTemplate("يا معشر الطيبين وأغلى الصحاب", "ما ضاع قدر اللي يصونون الجناب")
        ),
        RhymeFamily.AIN to listOf(
            VerseTemplate("يا قلب لا تحزن على وقت الوداع", "دام الوفا يبقى مع طيب الطباع"),
            VerseTemplate("سارت قوافلنا على وسع البقاع", "والعز فينا شامخٍ فوق القلاع"),
            VerseTemplate("هبت نسيم الليل وأضوى الشعاع", "والهاجس الطيب على القاف انصاع")
        )
    )

    val nabatiWordFrames: Map<RhymeFamily, List<VerseTemplate>> = mapOf(
        RhymeFamily.RA to listOf(
            VerseTemplate("لا مرّ طاري {w} في تالي الليل", "أضوى بقلبي مثل برقٍ بالديار"),
            VerseTemplate("يا ما حلا {w} مع دلةٍ وهيل", "ومجلسٍ يجمع هل الطيب الكبار"),
            VerseTemplate("أحفظ بصدري {w} حفظ الأصيل", "وأرعى عهود الصدق في كل دار"),
            VerseTemplate("يسري خيال {w} في وقت المسير", "ويطيب به ليلي الين طلع النهار"),
            VerseTemplate("والله لو طال السفر وأبعد الدير", "يبقى {w} في خفوقي له وقار"),
            VerseTemplate("أكتب عن {w} من صافي الضمير", "أبيات صدقٍ تنتقيها الأخيار")
        ),
        RhymeFamily.MEEM to listOf(
            VerseTemplate("لا جاب طاري {w} نسناس البراد", "فز الخفوق وطاب لي حلو الكلام"),
            VerseTemplate("قدر {w} عالي ولا فيه انتقاد", "مثل السحايب لا تهلّت بالغمام"),
            VerseTemplate("أصون {w} صون حرٍّ للمقام", "وأبعد عن الهفوة وطرق الملام"),
            VerseTemplate("في حضرة {w} يزين الابتسام", "ويصفى الفؤاد وينجلي كل الظلام"),
            VerseTemplate("حطيت {w} في خفوقي له خيام", "غاليٍ عليّ وله محبة واحترام"),
            VerseTemplate("يا الله عسى {w} يطول به الدوام", "ويعيش في خيرٍ وعزٍ وسلام")
        ),
        RhymeFamily.LAM to listOf(
            VerseTemplate("لا لاح {w} في عيوني كالهلال", "زانت ليالي الشوق وارتاح البال"),
            VerseTemplate("أغليت {w} غلا صادقٍ زلال", "ما غيّرته أيام ولا تبدل حال"),
            VerseTemplate("أسري وأنا حامل بقلبي {w}", "مثل الخيول اللي تسابق للكمال"),
            VerseTemplate("في ذكر {w} عزٍّ وفخرٍ للرجال", "وطيبٍ يفوح بسيرةٍ فوق الخيال"),
            VerseTemplate("يا زين {w} لا جمع كل الجمال", "وقربه يهوّن صعبات الليال"),
            VerseTemplate("مهما بعدت ديار وأبعدت التلال", "يبقى {w} عندي أعزّ الوصال")
        ),
        RhymeFamily.NOON to listOf(
            VerseTemplate("لا مر {w} فاض في صدري الحنين", "وتذكرت عيني مواليف السنين"),
            VerseTemplate("أحط {w} وسط قلبي والوتين", "وأرعاه بعيوني بصدقٍ ويقين"),
            VerseTemplate("يا جعل {w} دايمٍ خيرٍ وزين", "ويحفظه ربي من صواديف الزمنين"),
            VerseTemplate("في سيرة {w} راحةٍ للسامعين", "ونورٍ يضوّي عتمة الليل السكون"),
            VerseTemplate("ما أنسى معزة {w} لو مرّت سنين", "عهد الوفا محفوظ ما بين العيون"),
            VerseTemplate("أرسل مع النسناس طاري {w}", "سلام قلبٍ صافيٍ صادقٍ أمين")
        ),
        RhymeFamily.DAL to listOf(
            VerseTemplate("أغلى من الدنيا بقلبي {w}", "له في ضلوعي صادق الحب والوداد"),
            VerseTemplate("لا غاب {w} زاد في عيني السهاد", "وإن عاد صار اليوم عندي عيد واعياد"),
            VerseTemplate("أشيل ذكر {w} في كل البلاد", "وأفخر بطيب العهد وأهل الرشاد"),
            VerseTemplate("في قرب {w} للخفوق أحلى ميعاد", "تصفى الليالي وينجلى همّ البعاد"),
            VerseTemplate("يا عزوتي في {w} طيب ومراد", "وحصن الوفا ما ينهدم بين العباد"),
            VerseTemplate("يزيد قدر {w} في قلبي ازدياد", "مثل المطر لا سال في وسط الواد")
        ),
        RhymeFamily.BA to listOf(
            VerseTemplate("يا زين {w} لا هطل مثل السحاب", "يروي خفوقٍ ذاق لوعات الغياب"),
            VerseTemplate("أكتب عن {w} من أصدق جواب", "وأهديه للغالين وأعز الصحاب"),
            VerseTemplate("ما هو سرابٍ {w} يوم الحساب", "الا يقينٍ ثابتٍ نهج الصواب"),
            VerseTemplate("لا لاح طيف {w} من خلف الضباب", "فزيت له شوقٍ كما فز الشباب"),
            VerseTemplate("أصون عهد {w} وأحفظ له جناب", "في مجلس الأجواد ووسيع الرحاب"),
            VerseTemplate("عسى الليالي تجمع {w} بلا عتاب", "وتطيب أيام العمر بعد الاغتراب")
        ),
        RhymeFamily.AIN to listOf(
            VerseTemplate("يسطع {w} في لياليّ كالشعاع", "ويجمع شتات القلب من بعد الضياع"),
            VerseTemplate("طيب {w} معروف من طيب الطباع", "وعزه يرفرف فوق هامات القلاع"),
            VerseTemplate("أفخر بـ {w} في وسيعات البقاع", "وأحفظ له التقدير من غير انقطاع"),
            VerseTemplate("لا جيت أودع {w} ضاق الاتساع", "وقلبي على طاريه ما يطيق الوداع"),
            VerseTemplate("في ذكر {w} للشعر أحلى استماع", "وقافٍ جزيلٍ ما يشوبه أي خداع"),
            VerseTemplate("نرفع لـ {w} فوق عاليها الشراع", "ويبقى الوفا فينا إلى يوم الاجتماع")
        )
    )

    val nabatiClosings: Map<RhymeFamily, List<VerseTemplate>> = mapOf(
        RhymeFamily.RA to listOf(
            VerseTemplate("وختامها يا الله تحفظ كل دار", "وتديم عز الطيبين الأخيار")
        ),
        RhymeFamily.MEEM to listOf(
            VerseTemplate("وختام قافي لك تحية وسلام", "يبقى الوفا عهد الكرام على الدوام")
        ),
        RhymeFamily.LAM to listOf(
            VerseTemplate("وختامها يا جعل أيامك جمال", "ويسعدك ربي في جميع الأحوال")
        ),
        RhymeFamily.NOON to listOf(
            VerseTemplate("وختامها دعوة من القلب الأمين", "ربي يبارك خطوتك طول السنين")
        ),
        RhymeFamily.DAL to listOf(
            VerseTemplate("وختام قافي لك محبة ووداد", "والله يديم الخير في كل البلاد")
        ),
        RhymeFamily.BA to listOf(
            VerseTemplate("وختامها يا الله عسى طيب المآب", "وتدوم جمعتنا مع أغلى الصحاب")
        ),
        RhymeFamily.AIN to listOf(
            VerseTemplate("وختامها صون الوفا وطيب الطباع", "وأجمل تحية للنشامى بالبقاع")
        )
    )

    // ======================== SHAMI (العامية الشامية الدافئة) ========================
    val shamiOpenings: Map<RhymeFamily, List<VerseTemplate>> = mapOf(
        RhymeFamily.RA to listOf(
            VerseTemplate("شو مشتاق يا عيوني لجمعتنا بهالدار، والقمر سهران معنا يخبّي الأسرار"),
            VerseTemplate("دخيل قلبك يا رفيق الليل والنهار، حبك بقلبي متل عطر الأزهار")
        ),
        RhymeFamily.MEEM to listOf(
            VerseTemplate("يا قلبي شو بحبك وببعتلك سلام، بليلة هادية فيها القمر بين الغمام"),
            VerseTemplate("تعا نحكي سوا بأحلى وأطيب كلام، وننسى التعب والبعد وكل الملام")
        ),
        RhymeFamily.LAM to listOf(
            VerseTemplate("شو هالجمال اللي بيريّح البال، وبيخلي سهرتنا من أحلى الليال"),
            VerseTemplate("دخيلك يا غالي ما تغيب عن البال، حبك بقلبي صافي متل الزلال")
        ),
        RhymeFamily.NOON to listOf(
            VerseTemplate("كتير مشتاقلك يا نور هالعيون، وقلبي على طاريك مليان بالحنين"),
            VerseTemplate("بهالمسا الهادي وكل الدني سكون، بتخطر عَ بالي وبيدفى الشجون")
        ),
        RhymeFamily.DAL to listOf(
            VerseTemplate("يا حبيبي مكانك جوا الفؤاد، مهما بعدت المسافة بين البلاد"),
            VerseTemplate("شو حلوة هالصحبة وصافي الوداد، الله يديمك لقلبي أغلى ميعاد")
        ),
        RhymeFamily.BA to listOf(
            VerseTemplate("دخيلك لا تطوّل علينا هالغياب، شوقي إلك صافي متل غيم السحاب"),
            VerseTemplate("كتير بحبك يا أعزّ الصحاب، وبوجودك بتفتح للفرح ألف باب")
        ),
        RhymeFamily.AIN to listOf(
            VerseTemplate("يا عيوني قلبي ما بيقوى عالوداع، قربك أمان وضوّ متل الشعاع"),
            VerseTemplate("شو حلوة الأيام لما نكون سوا بهالبقاع، ويبقى الوفا بيننا من غير انقطاع")
        )
    )

    val shamiWordFrames: Map<RhymeFamily, List<VerseTemplate>> = mapOf(
        RhymeFamily.RA to listOf(
            VerseTemplate("كل ما يخطر {w} عَ بالي بهالدار، بيفوح بقلبي عطر الياسمين والأزهار"),
            VerseTemplate("شو حلو {w} لما يزيّن هالنهار، ويخلي حياتنا كلها خير ووقار"),
            VerseTemplate("دخيلك يا {w} شو بتحمل أسرار، بتدفّي الروح بليل السهر والسمار"),
            VerseTemplate("كتير غالي عندي {w} وقدره كبار، ومتل القمر بيضوّي عتمة المشوار"),
            VerseTemplate("أنا بكتب عن {w} بأجمل الأشعار، ليبقى بذاكرتي أجمل الأقدار"),
            VerseTemplate("لو دارت الأيام وتغيّرت الديار، بيضل {w} بقلبي أغلى مزار")
        ),
        RhymeFamily.MEEM to listOf(
            VerseTemplate("يا ريت {w} يضل معنا عالدوام، متل الهوا الطيب ومطر الغمام"),
            VerseTemplate("شو بيريّح القلب وجود {w}، بيحلي السهرة وبيعطر الكلام"),
            VerseTemplate("دخيل قلبك، مع {w} بيصفى المقام، وبيمشي الفرح ببيوتنا بالسلام"),
            VerseTemplate("كتير بحب {w} وبحفظله احترام، وببعتله دعوة حلوة قبل المنام"),
            VerseTemplate("لما يطل {w} بيروح كل الظلام، وبتضوي الدني بقلوب الكرام"),
            VerseTemplate("خلي {w} قريب يا عيوني مني، فمعه بتحلى الأيام ويزيد الوئام")
        ),
        RhymeFamily.LAM to listOf(
            VerseTemplate("يا عيوني شو حلو {w} بهالليال، بيضوّي السما متل ضوّ الهلال"),
            VerseTemplate("كتير بيريّحني {w} وبيهدّي البال، وبيعمل من الحلم حقيقة وجمال"),
            VerseTemplate("دخيلك لا تنسى {w} شو ما صار الحال، فهو الوفا الصافي والماي الزلال"),
            VerseTemplate("لما يمر {w} بيرسم أحلى خيال، وبيجاوب قلبي قبل ما أحكي السؤال"),
            VerseTemplate("بقلبي مكان لـ {w} عالي متل الجبال، وحبه نقي ما بيدخله أي محال"),
            VerseTemplate("يسعدلي {w} ويسعدلي هالوصال، اللي بيجمع القلوب بأحلى المقال")
        ),
        RhymeFamily.NOON to listOf(
            VerseTemplate("شو بيحرك {w} بصدري هالحنين، وبيذكرني بأحلى وأغلى السنين"),
            VerseTemplate("دخيلك يا {w} يا قرة هالعيون، بقربك بيهدى القلب وبيغفى الشجون"),
            VerseTemplate("كتير غالي {w} جوا الوتين، والله يحفظه بعينه وبقلبي الأمين"),
            VerseTemplate("لما يطل {w} بهالليل والسكون، بتصير الدني كلها ورد وغصون"),
            VerseTemplate("أنا واثق بـ {w} وعندي ألف يقين، إنه الخير والبركة بكل حين"),
            VerseTemplate("بعتلك مع {w} شوق المحبين، ودعوة صادقة تبقى طول السنين")
        ),
        RhymeFamily.DAL to listOf(
            VerseTemplate("يا قلبي شو غالي {w} جوا الفؤاد، بيزيد محبة وصفا ووداد"),
            VerseTemplate("لو بعدت الدروب وطال البعاد، بيضل {w} قريب متل الميعاد"),
            VerseTemplate("دخيلك يا {w} يا فرحة هالبلاد، معك الأيام بتصير كلها أعياد"),
            VerseTemplate("كتير بشتاق لـ {w} بوقت السهاد، وبدعي لربنا يحققله كل المراد"),
            VerseTemplate("بوجود {w} الدني بتصفى بين العباد، وبيكبر الخير بقلوبنا ازدياد"),
            VerseTemplate("سلملي عَ {w} وأهل الرشاد، اللي ما بيغيرهم وقت ولا عناد")
        ),
        RhymeFamily.BA to listOf(
            VerseTemplate("شو حلو {w} لما يطل متل السحاب، ويروي القلوب التعبانة من الغياب"),
            VerseTemplate("دخيلك يا {w} ما في بيننا عتاب، إنت الفرح والضحكة وأغلى الصحاب"),
            VerseTemplate("كتير اشتقت لـ {w} وفتحلي ألف باب، ورجّع لروحي بهجة أيام الشباب"),
            VerseTemplate("لما يجي {w} بيروح كل الضباب، وبلاقي بعيونه أصدق وأحلى جواب"),
            VerseTemplate("بكتب {w} بقلب صافي وبأغلى كتاب، وبحفظ غلاه فوق هالتراب"),
            VerseTemplate("الله يديم {w} بكل هالرحاب، ويجمعنا دايماً عالخير والثواب")
        ),
        RhymeFamily.AIN to listOf(
            VerseTemplate("شو منوّر {w} متل ضوّ الشعاع، وبيطرد من القلب أي خوف وضياع"),
            VerseTemplate("دخيلك مع {w} ما في كلمة وداع، في محبة صافية وطيبة طباع"),
            VerseTemplate("كتير بيفرح قلبي لما أسمع {w}، كأنه موسيقى حلوة بوقت الاستماع"),
            VerseTemplate("بوجود {w} بتحلو كل البقاع، وبترتفع الهمة لأعلى ارتفاع"),
            VerseTemplate("يا عيوني خلي {w} دايماً بهالاتساع، نور وأمل ووفا من غير انقطاع"),
            VerseTemplate("أنا بحفظ {w} كأغلى متاع، وببعتله سلام من قلبي بكل اندفاع")
        )
    )

    val shamiClosings: Map<RhymeFamily, List<VerseTemplate>> = mapOf(
        RhymeFamily.RA to listOf(VerseTemplate("الله يخليلي ياك يا نور هالدار، وتضل أيامك كلها فرح وأزهار")),
        RhymeFamily.MEEM to listOf(VerseTemplate("ودخيل قلبك تضل بخير وسلام، وتبقى محبتنا صافية عالدوام")),
        RhymeFamily.LAM to listOf(VerseTemplate("يا رب تبقى دايماً مرتاح البال، وتضل أحلى قصة بهالليال")),
        RhymeFamily.NOON to listOf(VerseTemplate("الله يحميك يا غالي يا نور العيون، ويبعد عن قلبك كل هم وشجون")),
        RhymeFamily.DAL to listOf(VerseTemplate("وتبقى دايماً أغلى حدا بهالفؤاد، والله يجمعنا على أحلى ميعاد")),
        RhymeFamily.BA to listOf(VerseTemplate("وبالختام ببعتلك شوق متل السحاب، وتضل دايماً أعزّ وأغلى الصحاب")),
        RhymeFamily.AIN to listOf(VerseTemplate("الله يديم المحبة وطيبة هالطباع، وما يفرقنا زمن ولا يوم وداع"))
    )

    // ======================== MASRI (العامية المصرية الغنائية) ========================
    val masriOpenings: Map<RhymeFamily, List<VerseTemplate>> = mapOf(
        RhymeFamily.RA to listOf(
            VerseTemplate("وحشتني أوي يا حبيبي ويا نور الدار، ده القمر سهران يحكي معانا الأسرار"),
            VerseTemplate("على قد ما ليلنا يطول وييجي النهار، حبك في قلبي منوّر زي الأنوار")
        ),
        RhymeFamily.MEEM to listOf(
            VerseTemplate("يا حبيبي خليك كده دايماً بخير وسلام، ده كلامك حلو أوي بيريّح الأيام"),
            VerseTemplate("على قد ما في الدنيا كلام وكلام، مفيش أغلى من ودٍّ صافي واحترام")
        ),
        RhymeFamily.LAM to listOf(
            VerseTemplate("يا ليل يا عين يا سهران فوق هالليال، وحشتني أوي وصورتك دايماً عالبال"),
            VerseTemplate("ده الحب الصادق رزق وراحة بال، بيخلي الدنيا جميلة وزي الخيال")
        ),
        RhymeFamily.NOON to listOf(
            VerseTemplate("وحشتني أوي يا غالي يا نور العيون، وفي قلبي ليك شوق كبير وحنين"),
            VerseTemplate("لما الليل يهدى وتملى الدنيا سكون، بفتكرك وأبتسم وتروح كل الشجون")
        ),
        RhymeFamily.DAL to listOf(
            VerseTemplate("يا حبيبي مكانك محفوظ جوا الفؤاد، مهما المسافة بعدت بين البلاد"),
            VerseTemplate("على قد الشوق والود والوداد، بدعي ربنا يجمعنا بأحلى ميعاد")
        ),
        RhymeFamily.BA to listOf(
            VerseTemplate("وحشتني أوي يا اللي طوّلت الغياب، ده طيفك في عيني زي مطر السحاب"),
            VerseTemplate("خليك قريب يا حبيبي يا أغلى الصحاب، بضحكتك بتتفتح للفرحة ألف باب")
        ),
        RhymeFamily.AIN to listOf(
            VerseTemplate("يا حبيبي بلاش سيرة البعد والوداع، ده وجودك في حياتي أمل وشعاع"),
            VerseTemplate("إحنا اللي بيننا عشرة وطيبة طباع، ومحبة صافية ما تعرفش الانقطاع")
        )
    )

    val masriWordFrames: Map<RhymeFamily, List<VerseTemplate>> = mapOf(
        RhymeFamily.RA to listOf(
            VerseTemplate("لما بيجي سيرة {w} بتحلوّ الدار، وبيضحك قلبي ويصحى فجر النهار"),
            VerseTemplate("بحب {w} أوي كده من غير أعذار، ده نور صافي بيضوّي طول المشوار"),
            VerseTemplate("يا عيني على {w} لما يجمع الأسرار، ويخلي سهرتنا ورد وفل وأزهار"),
            VerseTemplate("شيلت {w} في قلبي بأجمل وقار، زي ما بيحفظ البحر أغلى المحار"),
            VerseTemplate("ده {w} عندي حاجة كبيرة أوي يا جدعان، أصل القلوب الصافية هي الأخيار"),
            VerseTemplate("لو غاب {w} لحظة بستناه باشتياق وانتظار، وأفرح برجوعه فرحة طفل بالأنوار")
        ),
        RhymeFamily.MEEM to listOf(
            VerseTemplate("بوجود {w} الدنيا بتبقى كلها سلام، وبتطير الهموم فوق عالي الغمام"),
            VerseTemplate("حبيت {w} أوي كده بصدق واحترام، وكتبت عنه في شعري أحلى الكلام"),
            VerseTemplate("ده {w} في قلبي ليه أعلى مقام، بينوّر أيامي ويمسح أي ظلام"),
            VerseTemplate("خليك معايا يا {w} على طول الدوام، ده قربك راحة وبسمة قبل المنام"),
            VerseTemplate("يا سلام على {w} لما يجيب الوئام، ويفرح قلوب الطيبين الكرام"),
            VerseTemplate("مفيش أحلى من {w} ينسّينا الملام، ويخلينا نضحك للدنيا وللأيام")
        ),
        RhymeFamily.LAM to listOf(
            VerseTemplate("يا سلام على {w} لما يطمن البال، ويخلي ليالينا أحلى من الخيال"),
            VerseTemplate("وحشتني أوي أيام {w} وضحك الليال، ده كان صفاء روح ومية عذبة زلال"),
            VerseTemplate("بحكي للقمر عن {w} وعن الجمال، فيبتسم في السما زي الهلال"),
            VerseTemplate("مهما الدنيا تلف ويتغير الحال، بيفضل {w} ثابت زي الجبال"),
            VerseTemplate("ده {w} في حياتي إجابة كل سؤال، وبقربه بيهون الصعب والمحال"),
            VerseTemplate("يا رب يديم {w} ويقرب الوصال، ويجعل أيامنا كلها خير وكمال")
        ),
        RhymeFamily.NOON to listOf(
            VerseTemplate("يا عيني على {w} بيصحي فينا الحنين، وبيفكرني بأحلى ذكريات السنين"),
            VerseTemplate("في قلبي مكان لـ {w} جنب الوتين، بحفظه بدعوة حلوة وقلب أمين"),
            VerseTemplate("لما يطل {w} بتفرح أوي العيون، وبيهدى البال في عز الليل والسكون"),
            VerseTemplate("ده {w} رزق من ربنا وخير ومعين، بينوّر خطوتنا بالخير واليقين"),
            VerseTemplate("بقول لـ {w} خليك دايماً كده زين، يا ورد مفتّح فوق خضر الغصون"),
            VerseTemplate("على قد ما عدت أيام وعدت سنين، بيفضل {w} أغلى حاجة في كل حين")
        ),
        RhymeFamily.DAL to listOf(
            VerseTemplate("يا حبيبي ده {w} ساكن جوا الفؤاد، وماليني رضا وفرحة وصافي وداد"),
            VerseTemplate("لو بعدت بيننا السكك وكل البلاد، بيضل {w} قريب وأحلى ميعاد"),
            VerseTemplate("بوجود {w} بتبقى أيامنا أعياد، وبتمشي خطوتنا في طريق الرشاد"),
            VerseTemplate("سهران أفتكر {w} في ليل السهاد، وأدعي لربنا يحققلنا كل المراد"),
            VerseTemplate("ده {w} في حياتي سند وأقوى عماد، وحبه في قلبي بيزيد أوي ازدياد"),
            VerseTemplate("يا رب بارك في {w} بين العباد، واكتبله دايماً السعادة والوداد")
        ),
        RhymeFamily.BA to listOf(
            VerseTemplate("يا جمال {w} لما ييجي زي السحاب، يغسل هموم القلب ويمسح الغياب"),
            VerseTemplate("بحب {w} أوي كده من غير عتاب، ده فرحة روح بترد لينا الشباب"),
            VerseTemplate("لما أذكر {w} بلاقي أجمل جواب، وبشوف طريق الخير مفتوح بألف باب"),
            VerseTemplate("كتبت اسم {w} في أغلى وأحلى كتاب، عشان يفضل منوّر زي الشهاب"),
            VerseTemplate("مع {w} بيصفى الجو ويروح الضباب، وبنعيش سوا بسعادة بين الصحاب"),
            VerseTemplate("يا رب تكتب لـ {w} أجمل ثواب، وتديم ضحكته في كل الرحاب")
        ),
        RhymeFamily.AIN to listOf(
            VerseTemplate("ده {w} في حياتي أمل وأحلى شعاع، بيلمّ شمل القلب بعد الضياع"),
            VerseTemplate("بلاش يا {w} نغيب ولا نجيب سيرة وداع، ده إحنا قلوبنا صافية وطيبة الطباع"),
            VerseTemplate("مع {w} بتحلو الدنيا وكل البقاع، وبنعلى بالأمل لأعلى ارتفاع"),
            VerseTemplate("أول ما بسمع {w} بيفرح الاستماع، وكأني طاير فوق بحر بشراع"),
            VerseTemplate("حفظت {w} في روحي أغلى متاع، محبة صادقة عايشة من غير انقطاع"),
            VerseTemplate("بعتلك مع {w} سلام بكل اندفاع، وضحكة من القلب تملى الدنيا اتساع")
        )
    )

    val masriClosings: Map<RhymeFamily, List<VerseTemplate>> = mapOf(
        RhymeFamily.RA to listOf(VerseTemplate("خليك بخير دايماً يا نور الدار، ويا رب أيامك كلها فرح وأزهار")),
        RhymeFamily.MEEM to listOf(VerseTemplate("وفي الختام ببعتلك ألف سلام، وتفضل حبيبي وغالي على الدوام")),
        RhymeFamily.LAM to listOf(VerseTemplate("يا رب يديملك الضحكة وراحة البال، وتعيش سعيد دايماً في كل الأحوال")),
        RhymeFamily.NOON to listOf(VerseTemplate("تفضل يا غالي دايماً نور العيون، وربنا يحفظك لينا طول السنين")),
        RhymeFamily.DAL to listOf(VerseTemplate("وهتفضل دايماً أغلى ما في الفؤاد، وربنا يجمعنا على خير ميعاد")),
        RhymeFamily.BA to listOf(VerseTemplate("وتفضل يا حبيبي أغلى الصحاب، وربنا يفتحلك للخير كل باب")),
        RhymeFamily.AIN to listOf(VerseTemplate("ربنا يديم الود وطيبة الطباع، وما يكتبش علينا أبداً يوم وداع"))
    )

    // ======================== NATHRI (قصيدة النثر الحرة المكثفة) ========================
    val nathriOpenings: Map<PoetryTheme, List<VerseTemplate>> = mapOf(
        PoetryTheme.MOTHER to listOf(
            VerseTemplate("أمي... يا أولَ صباحٍ علَّمَ قلبي كيف يطمئنُ للعالم."),
            VerseTemplate("في كفيكِ يا أمي تنامُ الدنيا مطمئنةً، وتزهرُ الدعواتُ قبل أن تُقال.")
        ),
        PoetryTheme.FAREWELL to listOf(
            VerseTemplate("بعضُ الوداعِ لا يُغلقُ الأبواب... بل يتركُ نافذةً مفتوحةً للريحِ والذكرى."),
            VerseTemplate("رحلتَ بهدوءِ الغيم، وبقيَ صوتُكَ عالقاً في زوايا المساء.")
        ),
        PoetryTheme.PRIDE to listOf(
            VerseTemplate("نحنُ لا ننحني للعواصف؛ نحنُ نعلِّمُ الريحَ كيف تحترمُ الجبال."),
            VerseTemplate("في صدورنا عزةٌ لا تشتريها الأيام، ومجدٌ يُكتبُ بالثبات.")
        ),
        PoetryTheme.WISDOM to listOf(
            VerseTemplate("تعلَّمتُ من الأيام أنَّ الهدوءَ أبلغُ من الضجيج، وأنَّ الصبرَ يبني ما يهدمهُ الاستعجال."),
            VerseTemplate("الحياةُ ليست سباقاً... بل نافذةٌ نطلُّ منها بقلبٍ نقيٍّ على معنى الوجود.")
        ),
        PoetryTheme.FRIENDSHIP to listOf(
            VerseTemplate("الصديقُ الحقيقيُّ وطنٌ صغير، تأوي إليهِ روحُكَ حين تضيقُ بكَ المساحات."),
            VerseTemplate("بيننا عهدُ أخوةٍ لا يحتاجُ كثرةَ الكلام؛ يكفي أن نلتقي فتستريحَ القلوب.")
        ),
        PoetryTheme.CELEBRATION to listOf(
            VerseTemplate("اليومَ تبتسمُ السماءُ لفرحكم، وتنثرُ النجومُ ضوءها تهنئةً تليقُ بقلوبكم."),
            VerseTemplate("ما أجملَ الفرحَ حين يزهرُ في بيوتٍ عامرةٍ بالمودةِ والبركة!")
        ),
        PoetryTheme.HOMELAND to listOf(
            VerseTemplate("يا وطني... مهما ابتعدتُ عن ترابكَ، تظلُّ خريطتُكَ مرسومةً في نبضِ صدري."),
            VerseTemplate("في الغربةِ، نحملُ أوطاننا في حقائبِ الذاكرة، ونشتاقُ لرائحةِ الصباحِ هناك.")
        ),
        PoetryTheme.NIGHT_COFFEE to listOf(
            VerseTemplate("في حضرةِ الليلِ وفنجانِ القهوة، تصمتُ المدينةُ وتبدأُ الروحُ بالبوح."),
            VerseTemplate("رشفةٌ دافئة... وقمرٌ ساهرٌ يقرأُ معنا ما لم نكتبهُ بعد.")
        ),
        PoetryTheme.NATURE to listOf(
            VerseTemplate("حين يهطلُ المطرُ على نافذتي، يغسلُ غبارَ التعبِ ويعيدُ للأرضِ لغتَها الأولى."),
            VerseTemplate("الوردُ لا يطلبُ تصفيقاً ليزهر؛ يكفيهِ أن يمنحَ العابرين عطراً وابتسامة.")
        ),
        PoetryTheme.HOPE_PRAYER to listOf(
            VerseTemplate("لا يضيعُ قلبٌ علَّقَ رجاءهُ بالسماء؛ فخلفَ كلِّ عتمةٍ فجرٌ ينتظرُ الإذن."),
            VerseTemplate("يا رب... امنح أرواحنا سكينةً تشبهُ الغيم، وأملاً لا يذبلُ مهما طال الطريق.")
        ),
        PoetryTheme.CHASTE_LOVE to listOf(
            VerseTemplate("أحبُّكَ كما تحبُّ السماءُ نجومَها: عن بُعدٍ نقيٍّ، ووفاءٍ لا يعرفُ الأفول."),
            VerseTemplate("في قلبي لكَ مساحةٌ من الطهرِ والسكينة، لا يطالها غبارُ الأيام.")
        ),
        PoetryTheme.LONGING to listOf(
            VerseTemplate("الحنينُ ليس ضعفاً... إنهُ الدليلُ الأصدق على أنَّ قلوبنا ما زالت تعرفُ الوفاء."),
            VerseTemplate("على مائدةِ المساء، أتركُ مقعداً فارغاً لطيفِكَ، وأبتسمُ للذكرى.")
        )
    )

    val nathriWordFrames: List<VerseTemplate> = listOf(
        VerseTemplate("يمرُّ «{w}» في ذاكرتي كضوءٍ خافتٍ يلمسُ جدرانَ الصمت فيحيلها قصيدة."),
        VerseTemplate("كم خبَّأتُ {w} بين سطوري، كأنني أخبئُ سراً جميلاً عن عيونِ العابرين."),
        VerseTemplate("وفي ملامحِ {w} أرى خريطةً للسكينة، وميناءً تستريحُ عنده سفنُ القلب."),
        VerseTemplate("حين أنطقُ بـ {w}، يتغيَّرُ إيقاعُ المساء، ويصيرُ الهواءُ أرقَّ على الروح."),
        VerseTemplate("كأنَّ {w} لوحةٌ مرسومةٌ بماءِ الذهب على صفحةٍ من غيمٍ نقي."),
        VerseTemplate("حملتُ {w} في صدري طويلاً، فصارَ لي رفيقَ سفرٍ ونجمةً لا تغيب."),
        VerseTemplate("عند حدودِ {w} يهدأُ ضجيجُ العالم، وتستعيدُ الأشياءُ براءتها الأولى."),
        VerseTemplate("تتسللُ رائحةُ {w} إلى أيامي، فتمنحُ الوقتَ طعماً يشبهُ الطمأنينة."),
        VerseTemplate("أرسمُ {w} في هامشِ الأيام، لكي أتذكرَ دائماً أنَّ الجمالَ ما زال ممكناً."),
        VerseTemplate("كلما اقتربَ طيفُ {w}، انفتحتْ في داخلي شرفةٌ جديدةٌ على الفجر.")
    )

    val nathriClosings: List<VerseTemplate> = listOf(
        VerseTemplate("وهكذا... تبقى الكلماتُ الصادقةُ أثرَ نورٍ لا تمحوهُ السنون."),
        VerseTemplate("سلامٌ على كلِّ قلبٍ يحفظُ الودَّ عفيفاً، ويمنحُ العالمَ معنىً أجمل."),
        VerseTemplate("وفي نهايةِ السطر، أتركُ لكَ دعاءً خفياً بأن يظلَّ عمرُكَ ربيعاً لا يغيب."),
        VerseTemplate("تلكَ قصيدتي إليكَ: بضعُ غيماتٍ من الصدق، أمطرتْ على ورقِ الروح.")
    )

    // ======================== THEME EXTRAS FOR DIALECTS & PROSE ========================
    fun dialectOrProseThemeVerses(style: PoetryStyle, theme: PoetryTheme, rhyme: RhymeFamily): List<VerseTemplate> {
        if (style == PoetryStyle.NATHRI) {
            return when (theme) {
                PoetryTheme.MOTHER -> listOf(
                    VerseTemplate("دعاؤكِ يا أمي جسرٌ من نور، أعبرُ عليهِ كلَّ صعبٍ دون أن أخاف."),
                    VerseTemplate("كلُّ كلماتِ اللغاتِ تقفُ خجلى أمامَ سهرِكِ الطويل وحنانِكِ الذي لا ينفد.")
                )
                PoetryTheme.FAREWELL -> listOf(
                    VerseTemplate("نلوِّحُ بأيدينا في لحظةِ الفراق، بينما أرواحُنا تتشبثُ بآخرِ نظرة."),
                    VerseTemplate("العتابُ الحقيقيُّ ليس غضباً؛ إنهُ محاولةٌ أخيرةٌ لإنقاذِ ما نُحب.")
                )
                PoetryTheme.PRIDE -> listOf(
                    VerseTemplate("العزةُ أن تمشي مرفوعَ الرأسِ بنبلك، وأن تتركَ أثرَ الشهامةِ أينما حللت."),
                    VerseTemplate("الهممُ العاليةُ لا تنتظرُ الطرقَ الممهدة، بل تصنعُ أفقَها الخاص.")
                )
                PoetryTheme.WISDOM -> listOf(
                    VerseTemplate("من تصالحَ مع نفسهِ وأحسنَ الظنَّ بربهِ، وجدَ الغنى في أبسطِ التفاصيل."),
                    VerseTemplate("الأيامُ كالبحر؛ لا تمنحُ لؤلؤها إلا لمن أحسنَ الصبرَ والغوص.")
                )
                PoetryTheme.FRIENDSHIP -> listOf(
                    VerseTemplate("الرفقةُ الطيبةُ نعمةٌ نادرة؛ تضحكُ معها الروحُ ويهونُ بوجودها ثقلُ الطريق."),
                    VerseTemplate("شكراً لكلِّ صديقٍ بقيَ على العهد، حين تغيَّرت الفصولُ والوجوه.")
                )
                PoetryTheme.CELEBRATION -> listOf(
                    VerseTemplate("مباركٌ لكم هذا الفرحُ البهي، جعلهُ اللهُ فاتحةَ خيرٍ وبركةٍ لا تنتهي."),
                    VerseTemplate("تتعانقُ التهاني في يومكم هذا كباقةِ وردٍ نديةٍ تبتسمُ للصباح.")
                )
                PoetryTheme.HOMELAND -> listOf(
                    VerseTemplate("للأوطانِ نداءٌ خفيٌّ لا يسمعهُ إلا المغتربون عند هبوطِ المساء."),
                    VerseTemplate("سيأتي يومٌ نعودُ فيهِ إلى شوارعنا القديمة، ونعانقُ ترابَ الدارِ بدموعِ الفرح.")
                )
                PoetryTheme.NIGHT_COFFEE -> listOf(
                    VerseTemplate("رائحةُ القهوةِ في سكونِ الليلِ تشبهُ صديقاً قديماً يعرفُ حكاياتك دون أن تتكلم."),
                    VerseTemplate("القمرُ شاهدٌ صامتٌ على كلِّ الأمنياتِ التي نهمسُ بها للسماء.")
                )
                PoetryTheme.NATURE -> listOf(
                    VerseTemplate("في صوتِ المطرِ موسيقى سماويةٌ تداوي القلوبَ المتعبةِ بصمت."),
                    VerseTemplate("انظر إلى الغيمِ كيف يعبرُ بخفة؛ هكذا ينبغي أن نمرَّ على الحياةِ لطفاءَ كرماء.")
                )
                PoetryTheme.HOPE_PRAYER -> listOf(
                    VerseTemplate("سيستجيبُ اللهُ لدعائكَ في الوقتِ الأجمل، ويبدِّلُ قلقكَ طمأنينةً ورضاً."),
                    VerseTemplate("ما دامتِ الشمسُ تشرقُ كلَّ صباح، ففي الحياةِ متسعٌ جديدٌ للأمل.")
                )
                PoetryTheme.CHASTE_LOVE -> listOf(
                    VerseTemplate("الحبُّ العفيفُ صلاةٌ صامتةٌ في محرابِ الوفاء، لا تشوبها رغبةٌ عابرة."),
                    VerseTemplate("أن أحبَّكَ يعني أن أذكركَ في دعائي أولاً، وأحفظَ غيابكَ كما أحفظُ حضورك.")
                )
                PoetryTheme.LONGING -> listOf(
                    VerseTemplate("نشتاقُ للذين تركوا في أرواحنا عطراً لا يزولُ رغمَ المسافات."),
                    VerseTemplate("في كلِّ لحظةِ صمت، يعبرُ طيفُكَ كنسيمٍ لطيفٍ يردُّ للقلبِ نبضه.")
                )
            }
        }
        // For NABATI, SHAMI, MASRI reuse rhyming theme enrichment adapted to dialect
        return when (style) {
            PoetryStyle.NABATI -> nabatiThemeVerses(theme, rhyme)
            PoetryStyle.SHAMI -> shamiThemeVerses(theme, rhyme)
            PoetryStyle.MASRI -> masriThemeVerses(theme, rhyme)
            else -> ClassicalCorpus.classicalThemeVerses(theme, rhyme)
        }
    }

    private fun nabatiThemeVerses(theme: PoetryTheme, rhyme: RhymeFamily): List<VerseTemplate> {
        val tail = rhymeTailNabati(rhyme)
        return when (theme) {
            PoetryTheme.MOTHER -> listOf(
                VerseTemplate("يمّه رضاك أغلى من الدنيا وما فيها", "ودعاك نورٍ يضوي الدرب $tail")
            )
            PoetryTheme.FAREWELL -> listOf(
                VerseTemplate("وادعتهم والقلب مليانٍ شوق", "وعيني تهلّ الدمع من حر $tail")
            )
            PoetryTheme.PRIDE -> listOf(
                VerseTemplate("حنا هل العلياء وهل طيب الفعايل", "نرقى سنود العز ما نرضى $tail")
            )
            PoetryTheme.WISDOM -> listOf(
                VerseTemplate("الدنيا دروسٍ والزمن يعلّم الناس", "والصبر مفتاح الفرج عند $tail")
            )
            PoetryTheme.FRIENDSHIP -> listOf(
                VerseTemplate("يا زين خوّة راعي الطيب والوفا", "يفزع لخويه لا قست سود $tail")
            )
            PoetryTheme.CELEBRATION -> listOf(
                VerseTemplate("مبروك فرحتكم وعسى دايم السعد", "وتضوي لياليكم بخيرٍ $tail")
            )
            PoetryTheme.HOMELAND -> listOf(
                VerseTemplate("يا دارنا يا غالية فوق الثرى", "مهما تغرّبنا حنينك $tail")
            )
            PoetryTheme.NIGHT_COFFEE -> listOf(
                VerseTemplate("فنجال كيفٍ صبّه الليل بسكون", "يجلي هموم الصدر ويزيد $tail")
            )
            PoetryTheme.NATURE -> listOf(
                VerseTemplate("هلّ المطر واسقى فياض البوادي", "وفاح الخزامى وانتشى كل $tail")
            )
            PoetryTheme.HOPE_PRAYER -> listOf(
                VerseTemplate("يا رب تفرج همّ كل مهموم", "وترزق قلوب الناس نور $tail")
            )
            PoetryTheme.CHASTE_LOVE -> listOf(
                VerseTemplate("حبي عفيفٍ صافيٍ مثل المزن", "ما فيه زلة ولا به إلا $tail")
            )
            PoetryTheme.LONGING -> listOf(
                VerseTemplate("يا شوق قلبي للذي غاب طاريه", "أرسل له أشواقي مع كل $tail")
            )
        }
    }

    private fun shamiThemeVerses(theme: PoetryTheme, rhyme: RhymeFamily): List<VerseTemplate> {
        val tail = rhymeTailDialect(rhyme)
        return when (theme) {
            PoetryTheme.MOTHER -> listOf(VerseTemplate("يا أمي يا جنة عالأرض وحنية كبيرة، دعاك بيحمي خطوتنا $tail"))
            PoetryTheme.FAREWELL -> listOf(VerseTemplate("شو صعب الفراق والعتاب الحلو بين الأحباب، بس الغلا بيضل $tail"))
            PoetryTheme.PRIDE -> listOf(VerseTemplate("إحنا الكرامة وعزة النفس فينا، والراس مرفوع دايماً $tail"))
            PoetryTheme.WISDOM -> listOf(VerseTemplate("هالدني دوّارة وما بيضل غير الأثر الطيب، واللي بيصبر بيلقى $tail"))
            PoetryTheme.FRIENDSHIP -> listOf(VerseTemplate("يا رفيق العمر وسند الأيام، شو حلوة الصحبة لما تكون $tail"))
            PoetryTheme.CELEBRATION -> listOf(VerseTemplate("ألف مبروك هالفرحة الحلوة، الله يتمملكم عخير $tail"))
            PoetryTheme.HOMELAND -> listOf(VerseTemplate("يا بلدي شو مشتاق لترابك وصباحك، وحبك بقلبي دايماً $tail"))
            PoetryTheme.NIGHT_COFFEE -> listOf(VerseTemplate("فنجان قهوة بهالسهرة والقمر فوقنا، بيريّح الروح $tail"))
            PoetryTheme.NATURE -> listOf(VerseTemplate("ريحت المطر والورد بهالربيع، بتغسل الهموم وبتنشر $tail"))
            PoetryTheme.HOPE_PRAYER -> listOf(VerseTemplate("خلي أملك بربنا كبير كتير، بكرا بيشرق الفجر $tail"))
            PoetryTheme.CHASTE_LOVE -> listOf(VerseTemplate("حبك بقلبي نقي وصافي وعفيف، متل النسمة الحلوة $tail"))
            PoetryTheme.LONGING -> listOf(VerseTemplate("كل ما يمر المساء بزيد الحنين، وبشتاق لضحكتك $tail"))
        }
    }

    private fun masriThemeVerses(theme: PoetryTheme, rhyme: RhymeFamily): List<VerseTemplate> {
        val tail = rhymeTailDialect(rhyme)
        return when (theme) {
            PoetryTheme.MOTHER -> listOf(VerseTemplate("يا ست الحبايب يا أمي يا بركة البيت، دعاكي لينا هو السند $tail"))
            PoetryTheme.FAREWELL -> listOf(VerseTemplate("صعب الوداع أوي بس العشم في اللقا، وذكرياتنا الحلوة $tail"))
            PoetryTheme.PRIDE -> listOf(VerseTemplate("جدعان وأولاد أصول وكرامتنا فوق الكل، وعزمنا دايماً $tail"))
            PoetryTheme.WISDOM -> listOf(VerseTemplate("الدنيا مدرسة يا صاحبي، واللي يصبر ويعفو يكسب $tail"))
            PoetryTheme.FRIENDSHIP -> listOf(VerseTemplate("الصاحب الجدع رزق من عند ربنا، يقف جنبك ويملى حياتك $tail"))
            PoetryTheme.CELEBRATION -> listOf(VerseTemplate("ألف مبروك يا حبايب والزغاريد تملى المكان، فرحتكم دي $tail"))
            PoetryTheme.HOMELAND -> listOf(VerseTemplate("يا بلدي يا غالية مهما سافرت وغبت، ترابك ونيلك في قلبي $tail"))
            PoetryTheme.NIGHT_COFFEE -> listOf(VerseTemplate("كوباية القهوة وسهر الليل والقمر، دول أحلى ونس $tail"))
            PoetryTheme.NATURE -> listOf(VerseTemplate("المطر لما بينزل بيغسل الشوارع والقلوب، والورد بيضحك $tail"))
            PoetryTheme.HOPE_PRAYER -> listOf(VerseTemplate("سيبها على الله وافرح ببكرا الجاي، ده ربنا كريم وبيبعت $tail"))
            PoetryTheme.CHASTE_LOVE -> listOf(VerseTemplate("بحبك حب نقي محترم وطاهر أوي، يصون قلبك ويحفظلك $tail"))
            PoetryTheme.LONGING -> listOf(VerseTemplate("وحشتني أوي وببعتلك شوقي مع النسمة، عشان تفضل في قلبي $tail"))
        }
    }

    private fun rhymeTailNabati(rhyme: RhymeFamily): String = when (rhyme) {
        RhymeFamily.RA -> "في كل دار"
        RhymeFamily.MEEM -> "على الدوام"
        RhymeFamily.LAM -> "طول الليال"
        RhymeFamily.NOON -> "مر السنين"
        RhymeFamily.DAL -> "بكل البلاد"
        RhymeFamily.BA -> "مثل السحاب"
        else -> "من غير انقطاع"
    }

    private fun rhymeTailDialect(rhyme: RhymeFamily): String = when (rhyme) {
        RhymeFamily.RA -> "ليل ونهار"
        RhymeFamily.MEEM -> "بخير وسلام"
        RhymeFamily.LAM -> "وراحة بال"
        RhymeFamily.NOON -> "طول السنين"
        RhymeFamily.DAL -> "جوا الفؤاد"
        RhymeFamily.BA -> "أغلى الصحاب"
        else -> "أحلى شعاع"
    }

    fun dualWordFrame(style: PoetryStyle, rhyme: RhymeFamily, w1: String, w2: String): VerseTemplate {
        return when (style) {
            PoetryStyle.NABATI -> when (rhyme) {
                RhymeFamily.RA -> VerseTemplate("اجتمع $w1 و$w2 في وسط الديار", "وأضوى بها ليلي الين طلع النهار")
                RhymeFamily.MEEM -> VerseTemplate("لا تلاقى $w1 مع $w2 بالكرام", "طاب القصد وزان لي حلو الكلام")
                RhymeFamily.LAM -> VerseTemplate("يا زين $w1 لا جمع $w2 بالليال", "مثل القمر لا بان في كبد الهلال")
                RhymeFamily.NOON -> VerseTemplate("حملت $w1 و$w2 في نبض الحنين", "عهدٍ أصيلٍ ما تغيّره السنين")
                RhymeFamily.DAL -> VerseTemplate("جمع خفوقي $w1 و$w2 بالوداد", "واستبشرت بقدومهم كل البلاد")
                RhymeFamily.BA -> VerseTemplate("تلاقى $w1 مع $w2 مثل السحاب", "يروي القلوب الظامية بعد الغياب")
                else -> VerseTemplate("أضوى $w1 و$w2 في ليلي شعاع", "وحفظت قدره ثابتٍ دون انقطاع")
            }
            PoetryStyle.SHAMI -> when (rhyme) {
                RhymeFamily.RA -> VerseTemplate("اجتمع $w1 و$w2 بقلبي بهالدار، وصارت سهرتنا كلها ورد وأزهار")
                RhymeFamily.MEEM -> VerseTemplate("شو حلو لما يتلاقى $w1 و$w2 بالسلام، وتصفى القلوب ويحلو الكلام")
                RhymeFamily.LAM -> VerseTemplate("لما يجتمع $w1 و$w2 بهالليال، بيرتاح قلبي وبيصفى البال")
                RhymeFamily.NOON -> VerseTemplate("يا عيوني $w1 و$w2 بصحّوا الحنين، وبيرجعوا أحلى ذكريات السنين")
                RhymeFamily.DAL -> VerseTemplate("سكنوا $w1 و$w2 سوا جوا الفؤاد، وصاروا لروحي أحلى ميعاد")
                RhymeFamily.BA -> VerseTemplate("تلاقى $w1 و$w2 متل غيم السحاب، وفرحوا قلبي يا أعزّ الصحاب")
                else -> VerseTemplate("نوّروا $w1 و$w2 حياتي متل الشعاع، وحبهم بقلبي عايش بلا انقطاع")
            }
            PoetryStyle.MASRI -> when (rhyme) {
                RhymeFamily.RA -> VerseTemplate("اتجمع $w1 و$w2 سوا في الدار، ومنوّرين حياتي زي الأنوار")
                RhymeFamily.MEEM -> VerseTemplate("يا سلام على $w1 و$w2 في عز السلام، بيخلوا أيامنا فرحة واحترام")
                RhymeFamily.LAM -> VerseTemplate("لما اتلاقى $w1 مع $w2 في الليال، ارتاح قلبي وروق أوي البال")
                RhymeFamily.NOON -> VerseTemplate("ده $w1 و$w2 بيصحّوا أجمل حنين، ويفكروني بأغلى وأحلى السنين")
                RhymeFamily.DAL -> VerseTemplate("شيلت $w1 و$w2 سوا جوا الفؤاد، وربنا يبارك في صافي الوداد")
                RhymeFamily.BA -> VerseTemplate("جمعت بين $w1 و$w2 زي السحاب، وضحكت الدنيا يا أغلى الصحاب")
                else -> VerseTemplate("نوّرتوا حياتي يا $w1 ويا $w2 زي الشعاع، محبة صافية ما تعرفش الوداع")
            }
            else -> VerseTemplate("بينَ $w1 و$w2 تنسجُ الروحُ جسراً من الضوء، حيثُ تصبحُ اللحظةُ قصيدةً لا تنطفئ.")
        }
    }
}
