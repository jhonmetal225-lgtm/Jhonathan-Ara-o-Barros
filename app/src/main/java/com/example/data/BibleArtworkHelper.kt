package com.example.data

import android.content.Context
import androidx.annotation.DrawableRes
import com.example.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

data class BookArtSpec(
    val wikiEnTitle: String,
    val wikiPtTitle: String,
    val commonsQuery: String
)

object BibleArtworkHelper {

    private const val PREFS_NAME = "vigilia_bible_artwork_v2"
    private const val WIKI_UA = "VigiliaCatholicApp/1.7 (https://vigilia.app; contato@vigilia.app)"

    private val client = OkHttpClient.Builder()
        .connectTimeout(8, TimeUnit.SECONDS)
        .readTimeout(12, TimeUnit.SECONDS)
        .build()

    val bookArtSpecs: Map<Int, BookArtSpec> = mapOf(
        1 to BookArtSpec("The Creation of Adam", "A Criação de Adão", "Creation of Adam Michelangelo"),
        2 to BookArtSpec("The Crossing of the Red Sea (Poussin)", "Passagem do Mar Vermelho", "Crossing of the Red Sea painting"),
        3 to BookArtSpec("High Priest of Israel", "Sumo Sacerdote de Israel", "High Priest Israel breastplate"),
        4 to BookArtSpec("Nehushtan", "Serpente de bronze", "Brazen Serpent Moses painting"),
        5 to BookArtSpec("Moses (Michelangelo)", "Moisés (Michelangelo)", "Moses Ten Commandments Rembrandt"),
        6 to BookArtSpec("Fall of Jericho", "Batalha de Jericó", "Fall of Jericho painting"),
        7 to BookArtSpec("Samson and Delilah (Rubens)", "Sansão e Dalila", "Samson Delilah Rubens painting"),
        8 to BookArtSpec("Ruth and Boaz", "Livro de Rute", "Ruth and Boaz gleaning painting"),
        9 to BookArtSpec("David with the Head of Goliath (Caravaggio)", "Davi e Golias", "David and Goliath Caravaggio"),
        10 to BookArtSpec("David (Michelangelo)", "Rei Davi", "King David penitent painting"),
        11 to BookArtSpec("Judgment of Solomon", "Julgamento de Salomão", "Judgment of Solomon Poussin"),
        12 to BookArtSpec("Elijah", "Profeta Elias", "Elijah fiery chariot painting"),
        13 to BookArtSpec("Solomon's Temple", "Templo de Salomão", "Temple of Solomon model"),
        14 to BookArtSpec("Queen of Sheba", "Rainha de Sabá", "Queen of Sheba Solomon Claude Lorrain"),
        15 to BookArtSpec("Ezra", "Esdras", "Ezra scribe illumination"),
        16 to BookArtSpec("Walls of Jerusalem", "Muralhas de Jerusalém", "Walls of Jerusalem old painting"),
        17 to BookArtSpec("Tobias and the Angel (Verrocchio)", "Tobias e o Anjo", "Tobias and the Angel Verrocchio"),
        18 to BookArtSpec("Judith Beheading Holofernes (Caravaggio)", "Judite e Holofernes", "Judith Beheading Holofernes Gentileschi"),
        19 to BookArtSpec("Esther", "Ester (Bíblia)", "Esther before Ahasuerus Tintoretto"),
        20 to BookArtSpec("Judas Maccabeus", "Judas Macabeu", "Judas Maccabeus painting"),
        21 to BookArtSpec("Woman with seven sons", "Martírio dos Macabeus", "Maccabean martyrs icon"),
        22 to BookArtSpec("Job (Bonnat)", "Jó (personagem bíblico)", "Job on the dunghill painting"),
        23 to BookArtSpec("David Playing the Harp", "Livro dos Salmos", "King David playing harp Domenichino"),
        24 to BookArtSpec("King Solomon", "Salomão", "Solomon Sistine Chapel"),
        25 to BookArtSpec("Vanitas", "Eclesiastes", "Vanitas still life Steenwyck"),
        26 to BookArtSpec("Song of Songs", "Cântico dos Cânticos", "Song of Solomon illumination"),
        27 to BookArtSpec("Hagia Sophia", "Basílica de Santa Sofia", "Holy Wisdom Sophia icon"),
        28 to BookArtSpec("Sirach", "Eclesiástico", "Ben Sira Hebrew manuscript"),
        29 to BookArtSpec("Isaiah (Michelangelo)", "Profeta Isaías", "Prophet Isaiah Sistine Chapel"),
        30 to BookArtSpec("Jeremiah Lamenting the Destruction of Jerusalem", "Profeta Jeremias", "Jeremiah Lamenting Rembrandt"),
        31 to BookArtSpec("Jeremiah (Michelangelo)", "Muro das Lamentações", "Prophet Jeremiah Michelangelo"),
        32 to BookArtSpec("Baruch ben Neriah", "Profeta Baruque", "Prophet Baruch sculpture"),
        33 to BookArtSpec("Ezekiel's Vision", "Profeta Ezequiel", "Ezekiel Vision Raphael"),
        34 to BookArtSpec("Daniel's Answer to the King", "Profeta Daniel", "Daniel in the lions den Rubens"),
        35 to BookArtSpec("Hosea", "Profeta Oseias", "Prophet Hosea Duccio"),
        36 to BookArtSpec("Joel (Michelangelo)", "Profeta Joel", "Prophet Joel Sistine Chapel"),
        37 to BookArtSpec("Amos (prophet)", "Profeta Amós", "Prophet Amos Russian icon"),
        38 to BookArtSpec("Obadiah", "Profeta Obadias", "Prophet Obadiah icon"),
        39 to BookArtSpec("Jonah (Michelangelo)", "Profeta Jonas", "Jonah and the whale Pieter Lastman"),
        40 to BookArtSpec("Micah (prophet)", "Profeta Miqueias", "Church of the Nativity Bethlehem"),
        41 to BookArtSpec("Nineveh", "Nínive", "Prophet Nahum icon"),
        42 to BookArtSpec("Habakkuk", "Profeta Habacuque", "Habakkuk and the Angel Bernini"),
        43 to BookArtSpec("Zephaniah", "Profeta Sofonias", "Prophet Zephaniah icon"),
        44 to BookArtSpec("Haggai", "Profeta Ageu", "Prophet Haggai icon"),
        45 to BookArtSpec("Zechariah (Michelangelo)", "Profeta Zacarias", "Prophet Zechariah Sistine Chapel"),
        46 to BookArtSpec("Malachi", "Profeta Malaquias", "Prophet Malachi Duccio"),
        47 to BookArtSpec("The Calling of Saint Matthew", "Vocação de São Mateus", "Calling of Saint Matthew Caravaggio"),
        48 to BookArtSpec("Lion of Saint Mark", "São Marcos Evangelista", "Saint Mark Evangelist painting"),
        49 to BookArtSpec("Adoration of the Shepherds (Caravaggio)", "São Lucas Evangelista", "Saint Luke Painting the Virgin"),
        50 to BookArtSpec("The Wedding at Cana (Veronese)", "São João Evangelista", "Wedding at Cana Veronese"),
        51 to BookArtSpec("Pentecost", "Pentecostes", "Pentecost El Greco"),
        52 to BookArtSpec("The Conversion on the Way to Damascus", "Conversão de São Paulo", "Conversion of Saint Paul Caravaggio"),
        53 to BookArtSpec("Ancient Corinth", "Corinto", "Temple of Apollo Ancient Corinth"),
        54 to BookArtSpec("Paul the Apostle", "São Paulo Apóstolo", "Saint Paul Rembrandt"),
        55 to BookArtSpec("St. Paul Preaching at Athens", "Paulo em Atenas", "Saint Paul preaching Athens Raphael"),
        56 to BookArtSpec("Ephesus", "Éfeso", "Basilica of St. John Ephesus"),
        57 to BookArtSpec("Philippi", "Filipos", "Ancient Philippi basilica"),
        58 to BookArtSpec("Hierapolis", "Hierápolis", "Hierapolis Pamukkale ruins"),
        59 to BookArtSpec("Thessaloniki", "Tessalônica", "Rotunda Thessaloniki mosaic"),
        60 to BookArtSpec("Christ Pantocrator", "Cristo Pantocrator", "Christ Pantocrator Sinai"),
        61 to BookArtSpec("Saint Timothy", "São Timóteo", "Saint Timothy bishop icon"),
        62 to BookArtSpec("Basilica of Saint Paul Outside the Walls", "Basílica de São Paulo Extramuros", "Saint Paul Outside the Walls interior"),
        63 to BookArtSpec("Saint Titus", "São Tito", "Saint Titus Crete icon"),
        64 to BookArtSpec("Laodicea on the Lycus", "Laodiceia", "Saint Onesimus icon"),
        65 to BookArtSpec("Melchizedek", "Melquisedeque", "Abraham and Melchizedek Rubens"),
        66 to BookArtSpec("James the Just", "São Tiago Menor", "Saint James the Less icon"),
        67 to BookArtSpec("Christ Handing the Keys to Saint Peter", "Entrega das Chaves a São Pedro", "Delivery of the Keys Perugino"),
        68 to BookArtSpec("Transfiguration (Raphael)", "Transfiguração (Rafael)", "Transfiguration Raphael"),
        69 to BookArtSpec("The Last Supper (Leonardo da Vinci)", "Última Ceia", "Last Supper Leonardo da Vinci"),
        70 to BookArtSpec("Madonna of the Book", "Madona do Livro", "Madonna of the Book Botticelli"),
        71 to BookArtSpec("Christ Washing the Disciples' Feet", "Lava-pés", "Christ Washing Disciples Feet Tintoretto"),
        72 to BookArtSpec("Jude the Apostle", "São Judas Tadeu", "Saint Jude Thaddeus Van Dyck"),
        73 to BookArtSpec("The Four Horsemen of the Apocalypse (Dürer)", "Quatro Cavaleiros do Apocalipse", "Four Horsemen Apocalypse Durer")
    )

    val bookWikipediaTitles: Map<Int, String> = bookArtSpecs.mapValues { it.value.wikiEnTitle }

    @DrawableRes
    fun fallbackDrawableForBook(bookIndex: Int): Int {
        val pool = when (bookIndex) {
            1 -> listOf(R.drawable.img_bible_creation_genesis_1796995028937)
            in 2..5 -> listOf(
                R.drawable.img_bible_exodus_sinai_1796995029431,
                R.drawable.img_bible_creation_genesis_1796995028937,
                R.drawable.img_bible_prophets_scroll_1796995031589,
                R.drawable.img_liturgy_banner_1796920010214
            )
            in 6..21 -> listOf(
                R.drawable.img_bible_history_kingdom_1796995029683,
                R.drawable.img_bible_exodus_sinai_1796995029431,
                R.drawable.img_card_joseph_sacred_1796928326148,
                R.drawable.img_hero_novena_1796928326692
            )
            in 22..28 -> listOf(
                R.drawable.img_bible_psalms_wisdom_1796995030891,
                R.drawable.img_prayer_banner_1796920010007,
                R.drawable.img_occasion_rest_1796991055026,
                R.drawable.img_liturgy_banner_1796920010214
            )
            in 29..46 -> listOf(
                R.drawable.img_bible_prophets_scroll_1796995031589,
                R.drawable.img_bible_history_kingdom_1796995029683,
                R.drawable.img_hero_confession_1796928327072,
                R.drawable.img_bible_psalms_wisdom_1796995030891
            )
            in 47..50 -> listOf(
                R.drawable.img_bible_gospels_1796991055419,
                R.drawable.img_card_marian_1796928326432,
                R.drawable.img_hero_rosary_1796928325850,
                R.drawable.img_occasion_meals_1796991052748
            )
            51 -> listOf(R.drawable.img_prayer_banner_1796920010007)
            in 52..72 -> listOf(
                R.drawable.img_liturgy_banner_1796920010214,
                R.drawable.img_bible_gospels_1796991055419,
                R.drawable.img_occasion_travel_1796991052343,
                R.drawable.img_confession_guide_1796991054099
            )
            else -> listOf(R.drawable.img_bible_creation_genesis_1796995028937)
        }
        return pool[(bookIndex - 1).coerceAtLeast(0).mod(pool.size)]
    }

    fun getCachedBookImageUrls(context: Context): Map<Int, String> {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val out = mutableMapOf<Int, String>()
        val seenUrls = mutableSetOf<String>()
        for (idx in 1..73) {
            val saved = prefs.getString("book_$idx", null)
            if (!saved.isNullOrBlank() && seenUrls.add(saved)) {
                out[idx] = saved
            }
        }
        return out
    }

    suspend fun fetchMissingBookImageUrls(
        context: Context,
        onProgress: ((Map<Int, String>) -> Unit)? = null
    ): Map<Int, String> = withContext(Dispatchers.IO) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val current = getCachedBookImageUrls(context).toMutableMap()
        val usedUrls = current.values.toMutableSet()
        val missingIds = (1..73).filter { !current.containsKey(it) }
        if (missingIds.isEmpty()) return@withContext current

        val editor = prefs.edit()

        // 1. Wikipedia em Inglês (maior acervo de pinturas e cenas bíblicas únicas)
        for (batchIds in missingIds.chunked(20)) {
            val batchPairs = batchIds.mapNotNull { id ->
                bookArtSpecs[id]?.let { id to it.wikiEnTitle }
            }
            val resolved = fetchWikipediaBatch("en.wikipedia.org", batchPairs)
            for ((bookIdx, thumb) in resolved) {
                if (isValidBookImageUrl(thumb) && usedUrls.add(thumb)) {
                    current[bookIdx] = thumb
                    editor.putString("book_$bookIdx", thumb)
                }
            }
            editor.apply()
            onProgress?.invoke(current.toMap())
        }

        // 2. Wikipedia em Português para os que ainda faltarem
        val afterEnMissing = (1..73).filter { !current.containsKey(it) }
        for (batchIds in afterEnMissing.chunked(20)) {
            val batchPairs = batchIds.mapNotNull { id ->
                bookArtSpecs[id]?.let { id to it.wikiPtTitle }
            }
            val resolved = fetchWikipediaBatch("pt.wikipedia.org", batchPairs)
            for ((bookIdx, thumb) in resolved) {
                if (isValidBookImageUrl(thumb) && usedUrls.add(thumb)) {
                    current[bookIdx] = thumb
                    editor.putString("book_$bookIdx", thumb)
                }
            }
            editor.apply()
            onProgress?.invoke(current.toMap())
        }

        // 3. Wikimedia Commons (busca por arquivos de obras bíblicas distintas para garantir 73 únicos)
        val afterPtMissing = (1..73).filter { !current.containsKey(it) }
        for (bookIdx in afterPtMissing) {
            val spec = bookArtSpecs[bookIdx] ?: continue
            val candidateUrls = searchWikimediaCommonsImages(spec.commonsQuery)
            val unique = candidateUrls.firstOrNull { isValidBookImageUrl(it) && usedUrls.add(it) }
            if (!unique.isNullOrBlank()) {
                current[bookIdx] = unique
                editor.putString("book_$bookIdx", unique)
                editor.apply()
                onProgress?.invoke(current.toMap())
            }
        }

        current
    }

    private fun fetchWikipediaBatch(
        host: String,
        items: List<Pair<Int, String>>
    ): Map<Int, String> {
        if (items.isEmpty()) return emptyMap()
        val out = mutableMapOf<Int, String>()
        try {
            val titlesParam = URLEncoder.encode(items.joinToString("|") { it.second }, "UTF-8")
            val url = "https://$host/w/api.php?action=query&titles=$titlesParam&prop=pageimages&pithumbsize=480&redirects=1&format=json"
            val req = Request.Builder()
                .url(url)
                .header("User-Agent", WIKI_UA)
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return emptyMap()
                val body = resp.body?.string().orEmpty()
                val query = JSONObject(body).optJSONObject("query") ?: return emptyMap()

                val normalizedMap = mutableMapOf<String, String>()
                query.optJSONArray("normalized")?.let { arr ->
                    for (i in 0 until arr.length()) {
                        val obj = arr.optJSONObject(i) ?: continue
                        normalizedMap[obj.optString("from")] = obj.optString("to")
                    }
                }
                val redirectMap = mutableMapOf<String, String>()
                query.optJSONArray("redirects")?.let { arr ->
                    for (i in 0 until arr.length()) {
                        val obj = arr.optJSONObject(i) ?: continue
                        redirectMap[obj.optString("from")] = obj.optString("to")
                    }
                }

                val thumbByTitle = mutableMapOf<String, String>()
                val pages = query.optJSONObject("pages")
                if (pages != null) {
                    val keys = pages.keys()
                    while (keys.hasNext()) {
                        val page = pages.optJSONObject(keys.next()) ?: continue
                        val pageTitle = page.optString("title")
                        val thumb = page.optJSONObject("thumbnail")?.optString("source").orEmpty()
                        if (pageTitle.isNotBlank() && isValidBookImageUrl(thumb)) {
                            thumbByTitle[pageTitle] = thumb
                        }
                    }
                }

                for ((bookIdx, origTitle) in items) {
                    var resolved = normalizedMap[origTitle] ?: origTitle
                    repeat(3) {
                        resolved = redirectMap[resolved] ?: resolved
                    }
                    val thumb = thumbByTitle[resolved] ?: thumbByTitle[origTitle]
                    if (!thumb.isNullOrBlank()) {
                        out[bookIdx] = thumb
                    }
                }
            }
        } catch (_: Exception) {
        }
        return out
    }

    private fun searchWikimediaCommonsImages(queryText: String): List<String> {
        return try {
            val encoded = URLEncoder.encode("$queryText filetype:bitmap", "UTF-8")
            val url = "https://commons.wikimedia.org/w/api.php?action=query&generator=search&gsrnamespace=6&gsrsearch=$encoded&gsrlimit=8&prop=imageinfo&iiprop=url|mime&iiurlwidth=480&format=json"
            val req = Request.Builder()
                .url(url)
                .header("User-Agent", WIKI_UA)
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return emptyList()
                val body = resp.body?.string().orEmpty()
                val pages = JSONObject(body).optJSONObject("query")?.optJSONObject("pages") ?: return emptyList()
                val list = mutableListOf<Pair<Int, String>>()
                val keys = pages.keys()
                while (keys.hasNext()) {
                    val page = pages.optJSONObject(keys.next()) ?: continue
                    val index = page.optInt("index", 99)
                    val title = page.optString("title").lowercase()
                    if (title.contains("map") || title.contains("logo") || title.contains("flag")) continue
                    val info = page.optJSONArray("imageinfo")?.optJSONObject(0) ?: continue
                    val mime = info.optString("mime").lowercase()
                    if (!mime.startsWith("image/jpeg") && !mime.startsWith("image/png")) continue
                    val imgUrl = info.optString("thumburl").ifBlank { info.optString("url") }
                    if (isValidBookImageUrl(imgUrl)) {
                        list.add(index to imgUrl)
                    }
                }
                list.sortedBy { it.first }.map { it.second }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun isValidBookImageUrl(url: String): Boolean {
        if (!url.startsWith("https://")) return false
        val lower = url.lowercase()
        val blocked = listOf(
            ".svg", ".pdf", ".djvu", ".tif", ".tiff", "wikibooks", "commons-logo",
            "question_book", "ambox", "gutenberg_bible", "biblia_sacra",
            "scroll_icon", "open_book", "icon", "placeholder", "flag_of"
        )
        return blocked.none { lower.contains(it) }
    }
}
