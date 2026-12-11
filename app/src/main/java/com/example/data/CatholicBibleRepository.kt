package com.example.data

import android.content.Context
import com.example.model.BibleBookInfo
import com.example.model.BibleTestament
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.text.Normalizer
import java.util.Locale
import java.util.concurrent.TimeUnit

data class BibleVerse(
    val number: Int,
    val text: String
)

class CatholicBibleRepository(private val context: Context) {

    private val client = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(25, TimeUnit.SECONDS)
        .build()

    private val cacheFile: File
        get() = File(context.filesDir, "biblia_ave_maria.json")

    @Volatile
    private var cachedBooksJson: List<JSONObject>? = null

    val allCatholicBooks: List<BibleBookInfo> = listOf(
        // Antigo Testamento (46 livros do cânon católico)
        BibleBookInfo(1, "Gênesis", "gn", BibleTestament.OLD, 50),
        BibleBookInfo(2, "Êxodo", "ex", BibleTestament.OLD, 40),
        BibleBookInfo(3, "Levítico", "lv", BibleTestament.OLD, 27),
        BibleBookInfo(4, "Números", "nm", BibleTestament.OLD, 36),
        BibleBookInfo(5, "Deuteronômio", "dt", BibleTestament.OLD, 34),
        BibleBookInfo(6, "Josué", "js", BibleTestament.OLD, 24),
        BibleBookInfo(7, "Juízes", "jz", BibleTestament.OLD, 21),
        BibleBookInfo(8, "Rute", "rt", BibleTestament.OLD, 4),
        BibleBookInfo(9, "1 Samuel", "1sm", BibleTestament.OLD, 31),
        BibleBookInfo(10, "2 Samuel", "2sm", BibleTestament.OLD, 24),
        BibleBookInfo(11, "1 Reis", "1rs", BibleTestament.OLD, 22),
        BibleBookInfo(12, "2 Reis", "2rs", BibleTestament.OLD, 25),
        BibleBookInfo(13, "1 Crônicas", "1cr", BibleTestament.OLD, 29),
        BibleBookInfo(14, "2 Crônicas", "2cr", BibleTestament.OLD, 36),
        BibleBookInfo(15, "Esdras", "esd", BibleTestament.OLD, 10),
        BibleBookInfo(16, "Neemias", "ne", BibleTestament.OLD, 13),
        BibleBookInfo(17, "Tobias", "tb", BibleTestament.OLD, 14),
        BibleBookInfo(18, "Judite", "jt", BibleTestament.OLD, 16),
        BibleBookInfo(19, "Ester", "est", BibleTestament.OLD, 16),
        BibleBookInfo(20, "1 Macabeus", "1mc", BibleTestament.OLD, 16),
        BibleBookInfo(21, "2 Macabeus", "2mc", BibleTestament.OLD, 15),
        BibleBookInfo(22, "Jó", "jo_at", BibleTestament.OLD, 42),
        BibleBookInfo(23, "Salmos", "sl", BibleTestament.OLD, 150),
        BibleBookInfo(24, "Provérbios", "pr", BibleTestament.OLD, 31),
        BibleBookInfo(25, "Eclesiastes", "ec", BibleTestament.OLD, 12),
        BibleBookInfo(26, "Cântico dos Cânticos", "ct", BibleTestament.OLD, 8),
        BibleBookInfo(27, "Sabedoria", "sb", BibleTestament.OLD, 19),
        BibleBookInfo(28, "Eclesiástico", "eclo", BibleTestament.OLD, 51),
        BibleBookInfo(29, "Isaías", "is", BibleTestament.OLD, 66),
        BibleBookInfo(30, "Jeremias", "jr", BibleTestament.OLD, 52),
        BibleBookInfo(31, "Lamentações", "lm", BibleTestament.OLD, 5),
        BibleBookInfo(32, "Baruc", "br", BibleTestament.OLD, 6),
        BibleBookInfo(33, "Ezequiel", "ez", BibleTestament.OLD, 48),
        BibleBookInfo(34, "Daniel", "dn", BibleTestament.OLD, 14),
        BibleBookInfo(35, "Oséias", "os", BibleTestament.OLD, 14),
        BibleBookInfo(36, "Joel", "jl", BibleTestament.OLD, 4),
        BibleBookInfo(37, "Amós", "am", BibleTestament.OLD, 9),
        BibleBookInfo(38, "Abdias", "ab", BibleTestament.OLD, 1),
        BibleBookInfo(39, "Jonas", "jn", BibleTestament.OLD, 4),
        BibleBookInfo(40, "Miquéias", "mq", BibleTestament.OLD, 7),
        BibleBookInfo(41, "Naum", "na", BibleTestament.OLD, 3),
        BibleBookInfo(42, "Habacuc", "hc", BibleTestament.OLD, 3),
        BibleBookInfo(43, "Sofonias", "sf", BibleTestament.OLD, 3),
        BibleBookInfo(44, "Ageu", "ag", BibleTestament.OLD, 2),
        BibleBookInfo(45, "Zacarias", "zc", BibleTestament.OLD, 14),
        BibleBookInfo(46, "Malaquias", "ml", BibleTestament.OLD, 4),

        // Novo Testamento (27 livros)
        BibleBookInfo(47, "Mateus", "mt", BibleTestament.NEW, 28),
        BibleBookInfo(48, "Marcos", "mc", BibleTestament.NEW, 16),
        BibleBookInfo(49, "Lucas", "lc", BibleTestament.NEW, 24),
        BibleBookInfo(50, "João", "jo", BibleTestament.NEW, 21),
        BibleBookInfo(51, "Atos dos Apóstolos", "at", BibleTestament.NEW, 28),
        BibleBookInfo(52, "Romanos", "rm", BibleTestament.NEW, 16),
        BibleBookInfo(53, "1 Coríntios", "1cor", BibleTestament.NEW, 16),
        BibleBookInfo(54, "2 Coríntios", "2cor", BibleTestament.NEW, 13),
        BibleBookInfo(55, "Gálatas", "gl", BibleTestament.NEW, 6),
        BibleBookInfo(56, "Efésios", "ef", BibleTestament.NEW, 6),
        BibleBookInfo(57, "Filipenses", "fp", BibleTestament.NEW, 4),
        BibleBookInfo(58, "Colossenses", "cl", BibleTestament.NEW, 4),
        BibleBookInfo(59, "1 Tessalonicenses", "1ts", BibleTestament.NEW, 5),
        BibleBookInfo(60, "2 Tessalonicenses", "2ts", BibleTestament.NEW, 3),
        BibleBookInfo(61, "1 Timóteo", "1tm", BibleTestament.NEW, 6),
        BibleBookInfo(62, "2 Timóteo", "2tm", BibleTestament.NEW, 4),
        BibleBookInfo(63, "Tito", "tt", BibleTestament.NEW, 3),
        BibleBookInfo(64, "Filemon", "fm", BibleTestament.NEW, 1),
        BibleBookInfo(65, "Hebreus", "hb", BibleTestament.NEW, 13),
        BibleBookInfo(66, "Tiago", "tg", BibleTestament.NEW, 5),
        BibleBookInfo(67, "1 Pedro", "1pd", BibleTestament.NEW, 5),
        BibleBookInfo(68, "2 Pedro", "2pd", BibleTestament.NEW, 3),
        BibleBookInfo(69, "1 João", "1jo", BibleTestament.NEW, 5),
        BibleBookInfo(70, "2 João", "2jo", BibleTestament.NEW, 1),
        BibleBookInfo(71, "3 João", "3jo", BibleTestament.NEW, 1),
        BibleBookInfo(72, "Judas", "jd", BibleTestament.NEW, 1),
        BibleBookInfo(73, "Apocalipse", "ap", BibleTestament.NEW, 22)
    )

    suspend fun loadChapterVerses(book: BibleBookInfo, chapterNumber: Int): Result<List<BibleVerse>> =
        withContext(Dispatchers.IO) {
            try {
                val books = ensureBibleLoaded()
                    ?: return@withContext Result.failure(IllegalStateException("Sem conexão para baixar a Bíblia Católica pela primeira vez."))

                val matchedBook = findBookObject(books, book)
                    ?: return@withContext Result.failure(IllegalStateException("Livro ${book.name} não encontrado no acervo."))

                val verses = extractVersesFromBook(matchedBook, chapterNumber)
                if (verses.isEmpty()) {
                    Result.failure(IllegalStateException("Capítulo $chapterNumber não encontrado em ${book.name}."))
                } else {
                    Result.success(verses)
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    private fun ensureBibleLoaded(): List<JSONObject>? {
        cachedBooksJson?.let { return it }

        if (!cacheFile.exists() || cacheFile.length() < 100_000L) {
            val downloaded = downloadBibleJson()
            if (downloaded != null) {
                cacheFile.writeText(downloaded)
            }
        }

        if (!cacheFile.exists()) return null

        val raw = cacheFile.readText()
        val parsed = parseAllBookObjects(raw)
        if (parsed.isNotEmpty()) {
            cachedBooksJson = parsed
        }
        return parsed.takeIf { it.isNotEmpty() }
    }

    private fun downloadBibleJson(): String? {
        val urls = listOf(
            "https://raw.githubusercontent.com/fidalgobr/bibliaAveMariaJSON/main/bibliaAveMaria.json",
            "https://raw.githubusercontent.com/fidalgobr/bibliaAveMariaJSON/master/bibliaAveMaria.json"
        )
        for (url in urls) {
            try {
                val request = Request.Builder()
                    .url(url)
                    .header("User-Agent", "VigiliaCatholicApp/1.0")
                    .build()
                client.newCall(request).execute().use { response ->
                    if (response.isSuccessful) {
                        val body = response.body?.string()
                        if (!body.isNullOrBlank() && body.length > 100_000) {
                            return body
                        }
                    }
                }
            } catch (_: Exception) {
                // Tenta alternativa
            }
        }
        return null
    }

    private fun parseAllBookObjects(raw: String): List<JSONObject> {
        val trimmed = raw.trim()
        val list = mutableListOf<JSONObject>()
        if (trimmed.startsWith("[")) {
            val arr = JSONArray(trimmed)
            for (i in 0 until arr.length()) {
                arr.optJSONObject(i)?.let(list::add)
            }
        } else if (trimmed.startsWith("{")) {
            val obj = JSONObject(trimmed)
            listOf("antigoTestamento", "novoTestamento", "livros", "books").forEach { key ->
                val arr = obj.optJSONArray(key)
                if (arr != null) {
                    for (i in 0 until arr.length()) {
                        arr.optJSONObject(i)?.let(list::add)
                    }
                }
            }
        }
        return list
    }

    private fun findBookObject(books: List<JSONObject>, target: BibleBookInfo): JSONObject? {
        val targetNorm = normalize(target.name)
        val byName = books.firstOrNull { obj ->
            val candidateName = obj.optString("nome").ifBlank {
                obj.optString("livro").ifBlank { obj.optString("name") }
            }
            val candNorm = normalize(candidateName)
            candNorm == targetNorm ||
                candNorm.replace(" ", "") == targetNorm.replace(" ", "")
        }
        if (byName != null) return byName

        if (books.size == 73 && target.index in 1..73) {
            return books[target.index - 1]
        }
        return null
    }

    private fun extractVersesFromBook(bookObj: JSONObject, chapterNumber: Int): List<BibleVerse> {
        val caps = bookObj.optJSONArray("capitulos") ?: return emptyList()
        if (chapterNumber < 1 || chapterNumber > caps.length()) return emptyList()

        val capElement = caps.opt(chapterNumber - 1) ?: return emptyList()
        val verses = mutableListOf<BibleVerse>()

        when (capElement) {
            is JSONArray -> {
                for (i in 0 until capElement.length()) {
                    val item = capElement.opt(i)
                    when (item) {
                        is String -> {
                            val clean = cleanVerseText(item)
                            if (clean.isNotBlank()) verses.add(BibleVerse(i + 1, clean))
                        }
                        is JSONObject -> {
                            val num = item.optInt("versiculo", i + 1)
                            val txt = cleanVerseText(item.optString("texto").ifBlank { item.optString("text") })
                            if (txt.isNotBlank()) verses.add(BibleVerse(num, txt))
                        }
                    }
                }
            }
            is JSONObject -> {
                val versiculosArr = capElement.optJSONArray("versiculos")
                    ?: capElement.optJSONArray("verses")
                    ?: return emptyList()
                for (i in 0 until versiculosArr.length()) {
                    val item = versiculosArr.opt(i)
                    when (item) {
                        is String -> {
                            val clean = cleanVerseText(item)
                            if (clean.isNotBlank()) verses.add(BibleVerse(i + 1, clean))
                        }
                        is JSONObject -> {
                            val num = item.optInt("versiculo", item.optInt("verse", i + 1))
                            val txt = cleanVerseText(item.optString("texto").ifBlank { item.optString("text") })
                            if (txt.isNotBlank()) verses.add(BibleVerse(num, txt))
                        }
                    }
                }
            }
        }
        return verses
    }

    private fun cleanVerseText(raw: String): String {
        return raw.replace(Regex("\\s+"), " ").trim()
    }

    private fun normalize(input: String): String {
        val decomposed = Normalizer.normalize(input.lowercase(Locale("pt", "BR")), Normalizer.Form.NFD)
        return decomposed.replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "")
            .replace("ª", "")
            .replace("º", "")
            .replace(Regex("\\s+"), " ")
            .trim()
    }
}
