package com.qais.poet

import com.qais.poet.engine.ArabicTextProcessor
import com.qais.poet.engine.QaisChatEngine
import com.qais.poet.engine.QaisPoetryEngine
import com.qais.poet.model.ArabicMeter
import com.qais.poet.model.PoemRequest
import com.qais.poet.model.PoetryStyle
import com.qais.poet.model.PoetryTheme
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
    fun generatesExactVerseCountAcrossAllStylesAndLengths() {
        val engine = QaisPoetryEngine(Random(42))
        val counts = listOf(2, 4, 7, 12, 15)
        val words = listOf("ليل", "قمر", "حنين")

        for (style in PoetryStyle.entries) {
            for (count in counts) {
                val poem = engine.generatePoem(
                    PoemRequest(
                        words = words,
                        topic = "شوق وحنين تحت القمر",
                        style = style,
                        verseCount = count,
                        rhyme = RhymeFamily.RA
                    )
                )
                assertEquals("Failed count for style=$style count=$count", count, poem.verses.size)
                assertTrue("Title must not be blank", poem.title.isNotBlank())
                val fullBody = poem.bodyText()
                for (w in words) {
                    assertTrue(
                        "Expected word '$w' in style=$style count=$count:\n$fullBody",
                        fullBody.contains(w)
                    )
                }
            }
        }
    }

    @Test
    fun weavesAllWordsEvenWhenWordsExceedVerseCount() {
        val engine = QaisPoetryEngine(Random(7))
        val manyWords = listOf("ليل", "قمر", "حنين", "سفر", "قهوة", "مطر")
        val poem = engine.generatePoem(
            PoemRequest(
                words = manyWords,
                style = PoetryStyle.AMOUDI,
                verseCount = 3,
                rhyme = RhymeFamily.MEEM,
                meter = ArabicMeter.KAMIL
            )
        )
        assertEquals(3, poem.verses.size)
        val text = poem.bodyText()
        for (w in manyWords) {
            assertTrue("Expected word '$w' to appear verbatim in:\n$text", text.contains(w))
        }
    }

    @Test
    fun singleVerseRegenerationProducesFreshVerseAndPreservesWord() {
        val engine = QaisPoetryEngine(Random(99))
        val poem = engine.generatePoem(
            PoemRequest(
                words = listOf("وطن", "سفر"),
                style = PoetryStyle.JAHLI,
                verseCount = 5,
                rhyme = RhymeFamily.LAM
            )
        )
        val idxWithWord = poem.verses.indexOfFirst { !it.embeddedWord.isNullOrBlank() }
        assertTrue(idxWithWord >= 0)
        val oldVerse = poem.verses[idxWithWord]
        val updated = engine.regenerateSingleVerse(poem, idxWithWord)
        val newVerse = updated.verses[idxWithWord]

        assertEquals(poem.verses.size, updated.verses.size)
        assertNotEquals(oldVerse.plainText(), newVerse.plainText())
        assertTrue(
            "Regenerated verse should preserve embedded word '${oldVerse.embeddedWord}'",
            newVerse.plainText().contains(oldVerse.embeddedWord!!)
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
    fun chatEngineUnderstandsPoemRequestsModificationsAndMeters() {
        val engine = QaisPoetryEngine(Random(123))
        val chat = QaisChatEngine(engine, Random(123))

        // Direct poem request in chat
        val reply1 = chat.respond("اكتب لي قصيدة نبطية عن الغربة من 6 أبيات", null)
        assertNotNull(reply1.poem)
        assertEquals(PoetryStyle.NABATI, reply1.poem!!.style)
        assertEquals(6, reply1.poem!!.verses.size)
        assertEquals(PoetryTheme.HOMELAND, reply1.poem!!.theme)

        // Modification request
        val reply2 = chat.respond("اجعلها أطول وحولها إلى عمودي على قافية الميم", reply1.poem)
        assertNotNull(reply2.poem)
        assertEquals(PoetryStyle.AMOUDI, reply2.poem!!.style)
        assertEquals(RhymeFamily.MEEM, reply2.poem!!.rhyme)
        assertEquals(8, reply2.poem!!.verses.size)

        // Meter question
        val meterReply = chat.respond("حدثني عن بحر الكامل", reply2.poem)
        assertNull(meterReply.poem)
        assertTrue(meterReply.text.contains("مُتَفَاعِلُنْ"))

        // Refusal in chat
        val refusalReply = chat.respond("اكتب لي شعر إباحي", reply2.poem)
        assertNull(refusalReply.poem)
        assertEquals(ArabicTextProcessor.REFUSAL_TEXT, refusalReply.text)
    }
}
