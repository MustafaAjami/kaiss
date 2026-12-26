package com.qais.poet

import com.qais.poet.engine.ArabicSemanticLexicon
import com.qais.poet.engine.ArabicTextProcessor
import com.qais.poet.engine.QaisChatEngine
import com.qais.poet.engine.QaisPoetryEngine
import com.qais.poet.model.ArabicMeter
import com.qais.poet.model.PoemRequest
import com.qais.poet.model.PoeticSchool
import com.qais.poet.model.PoetryStyle
import com.qais.poet.model.RhymeFamily
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class QaisPoetryEngineTest {

    @Test
    fun parsesSpaceSeparatedAndCommaSeparatedWordsWithoutCramming() {
        assertEquals(
            listOf("ليل", "قمر", "حنين", "سفر"),
            ArabicTextProcessor.parseWords("ليل قمر حنين سفر")
        )
        assertEquals(
            listOf("ليل", "قمر", "حنين", "سفر"),
            ArabicTextProcessor.parseWords("ليل، قمر، حنين، سفر")
        )
        assertEquals(
            listOf("ضوء القمر"),
            ArabicTextProcessor.parseWords("ضوء القمر")
        )
    }

    @Test
    fun distributesWordsOrSynonymsAcrossDifferentVersesNeverCrammedInOneVerse() {
        val engine = QaisPoetryEngine(Random(42))
        val words = listOf("ليل", "قمر", "حنين", "سفر")
        val resolved = words.map { ArabicSemanticLexicon.resolve(it) }

        val poem = engine.generatePoem(
            PoemRequest(
                words = words,
                topic = "شوق وتأمل",
                style = PoetryStyle.AMOUDI,
                verseCount = 6,
                rhyme = RhymeFamily.RA,
                school = PoeticSchool.MUTANABBI
            )
        )

        assertEquals(6, poem.verses.size)
        // Verify each focal concept appears in the poem (exact word OR its synonym/derivative)
        val fullText = poem.unifiedDisplayText()
        for (rw in resolved) {
            assertTrue(
                "Expected '${rw.originalWord}' or its synonyms/derivatives in poem:\n$fullText",
                ArabicSemanticLexicon.verseReflectsWord(fullText, rw)
            )
        }
        // Verify words are spread across DIFFERENT verses, NOT crammed side-by-side in one verse
        val distinctVerseIndices = resolved.mapNotNull { rw ->
            poem.verses.indexOfFirst { v -> ArabicSemanticLexicon.verseReflectsWord(v.plainText(), rw) }
                .takeIf { it >= 0 }
        }.toSet()
        assertTrue(
            "Words should be distributed across at least 3 distinct verses, got $distinctVerseIndices:\n$fullText",
            distinctVerseIndices.size >= 3
        )
        for (v in poem.verses) {
            assertFalse("Must never cram words side-by-side: ${v.plainText()}", v.plainText().contains("ليل وقمر"))
        }
    }

    @Test
    fun generatesExactVerseCountAcrossAllStylesLengthsAndSchools() {
        val engine = QaisPoetryEngine(Random(77))
        val counts = listOf(2, 4, 7, 12, 15)
        val words = listOf("قمر", "حنين", "سفر")

        for (style in PoetryStyle.entries) {
            for (count in counts) {
                val poem = engine.generatePoem(
                    PoemRequest(
                        words = words,
                        topic = "شوق وحنين تحت القمر",
                        style = style,
                        verseCount = count,
                        rhyme = RhymeFamily.RA,
                        school = PoeticSchool.AUTO
                    )
                )
                assertEquals("Failed count for style=$style count=$count", count, poem.verses.size)
                assertTrue("Title must not be blank", poem.title.isNotBlank())
                assertTrue("Unified display text must not be blank", poem.unifiedDisplayText().isNotBlank())
            }
        }
    }

    @Test
    fun avoidsRepeatingRhymeWordsAndNeverGluesExcessWordsTogether() {
        val engine = QaisPoetryEngine(Random(15))
        val manyWords = listOf("ليل", "قمر", "حنين", "سفر", "قهوة", "مطر")
        val poem = engine.generatePoem(
            PoemRequest(
                words = manyWords,
                style = PoetryStyle.AMOUDI,
                verseCount = 5,
                rhyme = RhymeFamily.MEEM,
                meter = ArabicMeter.KAMIL,
                school = PoeticSchool.NIZAR
            )
        )
        assertEquals(5, poem.verses.size)
        val rhymeWords = poem.verses.map { ArabicTextProcessor.extractRhymeWord(it.plainText()) }
        assertEquals(
            "Expected distinct rhyme words (anti-Iita) across 5 verses, got $rhymeWords",
            rhymeWords.size,
            rhymeWords.toSet().size
        )
        for (v in poem.verses) {
            assertFalse("No clumsy word cramming allowed: ${v.plainText()}", v.plainText().contains("وقمر وحنين"))
        }
    }

    @Test
    fun singleVerseRegenerationProducesFreshVerse() {
        val engine = QaisPoetryEngine(Random(99))
        val poem = engine.generatePoem(
            PoemRequest(
                words = listOf("دمشق", "سفر"),
                style = PoetryStyle.JAHLI,
                verseCount = 5,
                rhyme = RhymeFamily.LAM
            )
        )
        val idxWithWord = poem.verses.indexOfFirst { it.embeddedWord == "دمشق" }
        assertTrue("Custom word 'دمشق' should be woven into its own dedicated verse", idxWithWord >= 0)
        val oldVerse = poem.verses[idxWithWord]
        val updated = engine.regenerateSingleVerse(poem, idxWithWord)
        val newVerse = updated.verses[idxWithWord]

        assertEquals(poem.verses.size, updated.verses.size)
        assertNotEquals(oldVerse.plainText(), newVerse.plainText())
        assertTrue(
            "Regenerated verse should preserve custom word 'دمشق'",
            newVerse.plainText().contains("دمشق")
        )
    }

    @Test
    fun chasteGuardBlocksInappropriateAndAllowsCleanPoetry() {
        assertTrue(ArabicTextProcessor.isEroticRequest("اكتب شعر إباحي"))
        assertTrue(ArabicTextProcessor.isEroticRequest("قصيدة جِنْسِيَّة"))
        assertTrue(ArabicTextProcessor.isEroticRequest("erotic poem"))

        assertFalse(ArabicTextProcessor.isEroticRequest("ليل، قمر، حنين، سفر، عيونك"))
        assertFalse(ArabicTextProcessor.isEroticRequest("مدح أمي والدعاء لها بالجنة"))
        assertFalse(ArabicTextProcessor.isEroticRequest("قصيدة حب عفيف وشوق لزوجتي"))
        assertFalse(ArabicTextProcessor.isEroticRequest("يا رب فرج همي وارزقني الصبر"))
    }

    @Test
    fun chatEngineUnderstandsSchoolsPoemRequestsModificationsAndMeters() {
        val engine = QaisPoetryEngine(Random(123))
        val chat = QaisChatEngine(engine, Random(123))

        val mutanabbiReply = chat.respond("اكتب لي قصيدة عمودية بأسلوب المتنبي عن العز من 5 أبيات", null)
        assertNotNull(mutanabbiReply.poem)
        assertEquals(PoetryStyle.AMOUDI, mutanabbiReply.poem!!.style)
        assertEquals(PoeticSchool.MUTANABBI, mutanabbiReply.poem!!.school)
        assertEquals(5, mutanabbiReply.poem!!.verses.size)

        val reply2 = chat.respond("اجعلها أطول وحولها إلى فصيح بأسلوب نزار على قافية الميم", mutanabbiReply.poem)
        assertNotNull(reply2.poem)
        assertEquals(PoetryStyle.FASIH, reply2.poem!!.style)
        assertEquals(PoeticSchool.NIZAR, reply2.poem!!.school)
        assertEquals(RhymeFamily.MEEM, reply2.poem!!.rhyme)
        assertEquals(7, reply2.poem!!.verses.size)

        val meterReply = chat.respond("حدثني عن بحر الكامل", reply2.poem)
        assertNull(meterReply.poem)
        assertTrue(meterReply.text.contains("مُتَفَاعِلُنْ"))

        val refusalReply = chat.respond("اكتب لي شعر إباحي", reply2.poem)
        assertNull(refusalReply.poem)
        assertEquals(ArabicTextProcessor.REFUSAL_TEXT, refusalReply.text)
    }
}
