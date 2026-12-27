package com.qais.poet.data

import com.qais.poet.model.ArabicMeter
import com.qais.poet.model.GeneratedPoem
import com.qais.poet.model.PoemVerse
import com.qais.poet.model.PoeticSchool
import com.qais.poet.model.PoetryStyle
import com.qais.poet.model.PoetryTheme
import com.qais.poet.model.RhymeFamily
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

class DiwanRepository {

    private val dataFile: File by lazy {
        val base = System.getenv("APPDATA")?.takeIf { it.isNotBlank() }
            ?: System.getProperty("user.home")
        val dir = File(base, "KaissPoet").apply { mkdirs() }
        File(dir, "diwan.json")
    }

    fun loadSavedPoems(): List<GeneratedPoem> {
        if (!dataFile.exists()) return emptyList()
        return try {
            val arr = JSONArray(dataFile.readText(Charsets.UTF_8))
            buildList(arr.length()) {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    parsePoem(obj)?.let { add(it) }
                }
            }.sortedByDescending { it.createdAtMillis }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun savePoem(poem: GeneratedPoem): List<GeneratedPoem> {
        val current = loadSavedPoems().filterNot { it.id == poem.id }.toMutableList()
        current.add(0, poem.copy(isSaved = true))
        persist(current)
        return current
    }

    fun deletePoem(poemId: String): List<GeneratedPoem> {
        val updated = loadSavedPoems().filterNot { it.id == poemId }
        persist(updated)
        return updated
    }

    fun renamePoem(poemId: String, newTitle: String): List<GeneratedPoem> {
        val trimmed = newTitle.trim()
        if (trimmed.isEmpty()) return loadSavedPoems()
        val updated = loadSavedPoems().map {
            if (it.id == poemId) it.copy(title = trimmed) else it
        }
        persist(updated)
        return updated
    }

    private fun persist(poems: List<GeneratedPoem>) {
        val arr = JSONArray()
        poems.forEach { arr.put(serializePoem(it)) }
        try {
            dataFile.writeText(arr.toString(), Charsets.UTF_8)
        } catch (_: Exception) {
        }
    }

    private fun serializePoem(poem: GeneratedPoem): JSONObject {
        val obj = JSONObject()
        obj.put("id", poem.id)
        obj.put("title", poem.title)
        obj.put("greeting", poem.greeting)
        obj.put("closingNote", poem.closingNote)
        obj.put("style", poem.style.id)
        obj.put("theme", poem.theme.id)
        obj.put("rhyme", poem.rhyme.id)
        obj.put("meter", poem.meter?.id ?: "")
        obj.put("school", poem.school.id)
        obj.put("topic", poem.topic)
        obj.put("createdAtMillis", poem.createdAtMillis)

        val wordsArr = JSONArray()
        poem.words.forEach { wordsArr.put(it) }
        obj.put("words", wordsArr)

        val versesArr = JSONArray()
        poem.verses.forEach { v ->
            val vObj = JSONObject()
            vObj.put("id", v.id)
            vObj.put("first", v.firstHemistich)
            vObj.put("second", v.secondHemistich ?: "")
            vObj.put("embeddedWord", v.embeddedWord ?: "")
            versesArr.put(vObj)
        }
        obj.put("verses", versesArr)
        return obj
    }

    private fun parsePoem(obj: JSONObject): GeneratedPoem? {
        val id = obj.optString("id").ifBlank { return null }
        val title = obj.optString("title", "قصيدة من قيس")
        val versesArr = obj.optJSONArray("verses") ?: return null
        val verses = buildList(versesArr.length()) {
            for (i in 0 until versesArr.length()) {
                val vObj = versesArr.optJSONObject(i) ?: continue
                val first = vObj.optString("first").ifBlank { continue }
                val second = vObj.optString("second").takeIf { it.isNotBlank() }
                val embedded = vObj.optString("embeddedWord").takeIf { it.isNotBlank() }
                add(
                    PoemVerse(
                        id = vObj.optString("id").ifBlank { "$id-$i" },
                        firstHemistich = first,
                        secondHemistich = second,
                        embeddedWord = embedded
                    )
                )
            }
        }
        if (verses.isEmpty()) return null

        val wordsArr = obj.optJSONArray("words")
        val words = buildList {
            if (wordsArr != null) {
                for (i in 0 until wordsArr.length()) {
                    val w = wordsArr.optString(i)
                    if (w.isNotBlank()) add(w)
                }
            }
        }
        val meterId = obj.optString("meter")
        val meter = if (meterId.isNotBlank()) ArabicMeter.fromId(meterId) else null

        return GeneratedPoem(
            id = id,
            title = title,
            greeting = obj.optString("greeting", ""),
            closingNote = obj.optString("closingNote", ""),
            style = PoetryStyle.fromId(obj.optString("style", "fasih")),
            theme = PoetryTheme.fromId(obj.optString("theme", "longing")),
            rhyme = RhymeFamily.fromId(obj.optString("rhyme", "ra")),
            meter = meter,
            school = PoeticSchool.fromId(obj.optString("school", "auto")),
            verses = verses,
            words = words,
            topic = obj.optString("topic", ""),
            createdAtMillis = obj.optLong("createdAtMillis", System.currentTimeMillis()),
            isSaved = true
        )
    }
}
