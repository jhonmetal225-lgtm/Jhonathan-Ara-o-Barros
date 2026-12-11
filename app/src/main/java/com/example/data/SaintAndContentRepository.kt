package com.example.data

import com.example.model.BibleTestament
import com.example.model.KidsBibleStory
import com.example.model.LiturgicalCalendarDay
import com.example.model.LiturgicalColor
import com.example.model.SaintOfDay
import com.example.model.YouTubeVideoItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.net.URLEncoder
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.concurrent.TimeUnit

class SaintAndContentRepository {

    private val client = OkHttpClient.Builder()
        .connectTimeout(8, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .build()

    // =========================================================================
    // SANTO DO DIA (Canção Nova ao vivo + acervo católico completo de fallback)
    // =========================================================================
    suspend fun getSaintOfDay(calendar: Calendar): SaintOfDay = withContext(Dispatchers.IO) {
        val month = calendar.get(Calendar.MONTH) + 1
        val day = calendar.get(Calendar.DAY_OF_MONTH)
        val fallback = buildFallbackSaint(month, day)

        // Se for a data de hoje, tenta buscar o Santo do Dia atualizado da Canção Nova
        val today = Calendar.getInstance()
        val isToday = today.get(Calendar.YEAR) == calendar.get(Calendar.YEAR) &&
            today.get(Calendar.DAY_OF_YEAR) == calendar.get(Calendar.DAY_OF_YEAR)

        if (isToday) {
            fetchLiveSaintFromCancaoNova(month, day) ?: fallback
        } else {
            fallback
        }
    }

    private fun fetchLiveSaintFromCancaoNova(month: Int, day: Int): SaintOfDay? {
        return try {
            val req = Request.Builder()
                .url("https://santo.cancaonova.com/")
                .header("User-Agent", "Mozilla/5.0 (Android; VigiliaCatholicApp)")
                .build()

            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return null
                val html = resp.body?.string() ?: return null

                val ogTitle = Regex("""<meta\s+property=["']og:title["']\s+content=["']([^"']+)["']""", RegexOption.IGNORE_CASE)
                    .find(html)?.groupValues?.getOrNull(1)
                    ?.replace("- Santo do Dia", "", ignoreCase = true)
                    ?.replace("| Canção Nova", "", ignoreCase = true)
                    ?.trim()

                val ogImage = Regex("""<meta\s+property=["']og:image["']\s+content=["']([^"']+)["']""", RegexOption.IGNORE_CASE)
                    .find(html)?.groupValues?.getOrNull(1)
                    ?.takeIf { it.startsWith("http") }

                val ogDesc = Regex("""<meta\s+property=["']og:description["']\s+content=["']([^"']+)["']""", RegexOption.IGNORE_CASE)
                    .find(html)?.groupValues?.getOrNull(1)
                    ?.trim()

                val paragraphs = Regex("""<p[^>]*>(.*?)</p>""", setOf(RegexOption.DOT_MATCHES_ALL, RegexOption.IGNORE_CASE))
                    .findAll(html)
                    .map { it.groupValues[1].replace(Regex("<[^>]+>"), "").replace("&nbsp;", " ").trim() }
                    .filter { it.length > 60 && !it.contains("cookie", ignoreCase = true) && !it.contains("Canção Nova", ignoreCase = true) }
                    .take(5)
                    .toList()

                val title = ogTitle?.takeIf { it.isNotBlank() && !it.equals("Santo do Dia", ignoreCase = true) }
                    ?: return null

                val historyText = if (paragraphs.isNotEmpty()) {
                    paragraphs.joinToString("\n\n")
                } else {
                    ogDesc ?: buildFallbackSaint(month, day).history
                }

                SaintOfDay(
                    month = month,
                    day = day,
                    name = title,
                    feastTitle = "Santo do Dia • $day/${month.toString().padStart(2, '0')}",
                    bioTitle = "Testemunho de santidade na Igreja Católica",
                    history = historyText,
                    prayer = "Senhor Deus, que suscitais em vossa Igreja testemunhas luminosas como $title, " +
                        "concedei-nos imitar a sua fé, caridade e fidelidade ao Evangelho no dia de hoje. " +
                        "Por Cristo, nosso Senhor. Amém.",
                    imageUrl = ogImage,
                    sourceUrl = "https://santo.cancaonova.com/"
                )
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun buildFallbackSaint(month: Int, day: Int): SaintOfDay {
        val exactSaints: Map<Pair<Int, Int>, Triple<String, String, String>> = mapOf(
            (1 to 1) to Triple("Santa Maria, Mãe de Deus", "Solenidade Mariana", "https://upload.wikimedia.org/wikipedia/commons/thumb/3/3e/Salus_Populi_Romani.jpg/440px-Salus_Populi_Romani.jpg"),
            (1 to 20) to Triple("São Sebastião", "Mártir da fé cristã", "https://upload.wikimedia.org/wikipedia/commons/thumb/4/46/Saint_Sebastian_Mantegna_Vienna.jpg/440px-Saint_Sebastian_Mantegna_Vienna.jpg"),
            (1 to 28) to Triple("São Tomás de Aquino", "Doutor Angélico da Igreja", "https://upload.wikimedia.org/wikipedia/commons/thumb/e/e3/St-thomas-aquinas.jpg/440px-St-thomas-aquinas.jpg"),
            (1 to 31) to Triple("São João Bosco", "Pai e mestre da juventude", "https://upload.wikimedia.org/wikipedia/commons/thumb/c/c8/Don_Bosco_foto.jpg/440px-Don_Bosco_foto.jpg"),
            (2 to 11) to Triple("Nossa Senhora de Lourdes", "Saúde dos Enfermos", "https://upload.wikimedia.org/wikipedia/commons/thumb/8/87/Statue_of_Our_Lady_of_Lourdes.jpg/440px-Statue_of_Our_Lady_of_Lourdes.jpg"),
            (3 to 19) to Triple("São José", "Esposo da Virgem Maria", "https://upload.wikimedia.org/wikipedia/commons/thumb/8/8e/Guido_Reni_-_St._Joseph_and_the_Christ_Child.jpg/440px-Guido_Reni_-_St._Joseph_and_the_Christ_Child.jpg"),
            (4 to 23) to Triple("São Jorge", "Mártir de Cristo", "https://upload.wikimedia.org/wikipedia/commons/thumb/0/07/Raphael_-_Saint_George_and_the_Dragon.jpg/440px-Raphael_-_Saint_George_and_the_Dragon.jpg"),
            (5 to 13) to Triple("Nossa Senhora de Fátima", "Rainha do Rosário", "https://upload.wikimedia.org/wikipedia/commons/thumb/5/58/Nossa_Senhora_de_Fatima_Capelinha.jpg/440px-Nossa_Senhora_de_Fatima_Capelinha.jpg"),
            (5 to 22) to Triple("Santa Rita de Cássia", "Advogada das causas impossíveis", "https://upload.wikimedia.org/wikipedia/commons/thumb/4/43/Santa_Rita_de_C%C3%A1ssia.jpg/440px-Santa_Rita_de_C%C3%A1ssia.jpg"),
            (6 to 13) to Triple("Santo Antônio de Pádua", "Doutor Evangélico", "https://upload.wikimedia.org/wikipedia/commons/thumb/b/be/Ant%C3%B3nio_de_Lisboa.jpg/440px-Ant%C3%B3nio_de_Lisboa.jpg"),
            (6 to 24) to Triple("São João Batista", "Precursor do Senhor", "https://upload.wikimedia.org/wikipedia/commons/thumb/b/b8/Leonardo_da_Vinci_-_Saint_John_the_Baptist_C2RMF_retouched.jpg/440px-Leonardo_da_Vinci_-_Saint_John_the_Baptist_C2RMF_retouched.jpg"),
            (6 to 29) to Triple("São Pedro e São Paulo", "Colunas da Igreja", "https://upload.wikimedia.org/wikipedia/commons/thumb/4/44/El_Greco_-_St_Peter_and_St_Paul_-_WGA10557.jpg/440px-El_Greco_-_St_Peter_and_St_Paul_-_WGA10557.jpg"),
            (7 to 16) to Triple("Nossa Senhora do Carmo", "Mãe e Rainha do Carmelo", "https://upload.wikimedia.org/wikipedia/commons/thumb/7/75/Our_Lady_of_Mount_Carmel.jpg/440px-Our_Lady_of_Mount_Carmel.jpg"),
            (8 to 15) to Triple("Assunção de Nossa Senhora", "Elevada ao Céu em corpo e alma", "https://upload.wikimedia.org/wikipedia/commons/thumb/9/9e/Tizian_041.jpg/440px-Tizian_041.jpg"),
            (9 to 23) to Triple("São Pio de Pietrelcina", "Padre Pio — Confessor incansável", "https://upload.wikimedia.org/wikipedia/commons/thumb/4/4f/Padre_Pio_02.jpg/440px-Padre_Pio_02.jpg"),
            (9 to 29) to Triple("Santos Arcanjos Miguel, Gabriel e Rafael", "Mensageiros e defensores de Deus", "https://upload.wikimedia.org/wikipedia/commons/thumb/2/23/Guido_Reni_031.jpg/440px-Guido_Reni_031.jpg"),
            (10 to 1) to Triple("Santa Teresinha do Menino Jesus", "Doutora da Pequena Via", "https://upload.wikimedia.org/wikipedia/commons/thumb/a/a2/Th%C3%A9r%C3%A8se_de_Lisieux_1895.jpg/440px-Th%C3%A9r%C3%A8se_de_Lisieux_1895.jpg"),
            (10 to 4) to Triple("São Francisco de Assis", "Pobrezinho de Assis", "https://upload.wikimedia.org/wikipedia/commons/thumb/e/e1/Cimabue_025.jpg/440px-Cimabue_025.jpg"),
            (10 to 12) to Triple("Nossa Senhora Aparecida", "Padroeira do Brasil", "https://upload.wikimedia.org/wikipedia/commons/thumb/9/93/Nossa_Senhora_Aparecida_2021.jpg/440px-Nossa_Senhora_Aparecida_2021.jpg"),
            (10 to 22) to Triple("São João Paulo II", "Papa da Família e da Esperança", "https://upload.wikimedia.org/wikipedia/commons/thumb/2/2e/Johannes_Paulus_II_%281993%29.jpg/440px-Johannes_Paulus_II_%281993%29.jpg"),
            (11 to 1) to Triple("Todos os Santos", "Multidão dos bem-aventurados", "https://upload.wikimedia.org/wikipedia/commons/thumb/8/87/Fra_Angelico_062.jpg/440px-Fra_Angelico_062.jpg"),
            (11 to 22) to Triple("Santa Cecília", "Padroeira da música sacra", "https://upload.wikimedia.org/wikipedia/commons/thumb/4/41/Raffaello_Santa_Cecilia.jpg/440px-Raffaello_Santa_Cecilia.jpg"),
            (12 to 8) to Triple("Imaculada Conceição de Maria", "Preservada de todo pecado", "https://upload.wikimedia.org/wikipedia/commons/thumb/0/0a/Bartolom%C3%A9_Esteban_Murillo_-_Inmaculada_Concepci%C3%B3n_de_los_Venerables.jpg/440px-Bartolom%C3%A9_Esteban_Murillo_-_Inmaculada_Concepci%C3%B3n_de_los_Venerables.jpg"),
            (12 to 10) to Triple("Nossa Senhora de Loreto", "Santa Casa de Nazaré", "https://upload.wikimedia.org/wikipedia/commons/thumb/a/a9/Madonna_di_Loreto_%28Caravaggio%29.jpg/440px-Madonna_di_Loreto_%28Caravaggio%29.jpg"),
            (12 to 12) to Triple("Nossa Senhora de Guadalupe", "Imperatriz das Américas", "https://upload.wikimedia.org/wikipedia/commons/thumb/9/9b/Virgen_de_guadalupe1.jpg/440px-Virgen_de_guadalupe1.jpg"),
            (12 to 13) to Triple("Santa Luzia", "Mártir da luz e da fidelidade", "https://upload.wikimedia.org/wikipedia/commons/thumb/b/be/Domenico_Beccafumi_-_St_Lucy_-_WGA01552.jpg/440px-Domenico_Beccafumi_-_St_Lucy_-_WGA01552.jpg"),
            (12 to 14) to Triple("São João da Cruz", "Doutor Místico da Igreja", "https://upload.wikimedia.org/wikipedia/commons/thumb/c/c8/San_Juan_de_la_Cruz.jpg/440px-San_Juan_de_la_Cruz.jpg"),
            (12 to 26) to Triple("Santo Estêvão", "Primeiro mártir cristão", "https://upload.wikimedia.org/wikipedia/commons/thumb/a/a7/Vittore_Carpaccio_054.jpg/440px-Vittore_Carpaccio_054.jpg"),
            (12 to 27) to Triple("São João Evangelista", "O discípulo amado", "https://upload.wikimedia.org/wikipedia/commons/thumb/c/cd/El_Greco_-_St._John_the_Evangelist_-_WGA10536.jpg/440px-El_Greco_-_St._John_the_Evangelist_-_WGA10536.jpg")
        )

        val rotatingMonthlySaints = listOf(
            Triple("Santo Agostinho de Hipona", "Bispo e Doutor da Graça", "https://upload.wikimedia.org/wikipedia/commons/thumb/e/ea/Saint_Augustine_by_Philippe_de_Champaigne.jpg/440px-Saint_Augustine_by_Philippe_de_Champaigne.jpg"),
            Triple("Santa Mônica", "Modelo de perseverança na oração pela família", "https://upload.wikimedia.org/wikipedia/commons/thumb/3/3e/Santa_Monica.jpg/440px-Santa_Monica.jpg"),
            Triple("São Francisco Xavier", "Padroeiro das missões", "https://upload.wikimedia.org/wikipedia/commons/thumb/d/d8/Francis_Xavier_portrait.jpg/440px-Francis_Xavier_portrait.jpg"),
            Triple("Santa Catarina de Sena", "Doutora da Igreja", "https://upload.wikimedia.org/wikipedia/commons/thumb/8/80/Catherine_of_Siena_by_Andrea_Vanni.jpg/440px-Catherine_of_Siena_by_Andrea_Vanni.jpg"),
            Triple("São Bento de Núrsia", "Pai do monaquismo ocidental", "https://upload.wikimedia.org/wikipedia/commons/thumb/7/75/Perugino_-_St_Benedict.jpg/440px-Perugino_-_St_Benedict.jpg"),
            Triple("Santa Clara de Assis", "Fundadora das Clarissas", "https://upload.wikimedia.org/wikipedia/commons/thumb/9/99/Simone_Martini_010.jpg/440px-Simone_Martini_010.jpg"),
            Triple("São Maximiliano Kolbe", "Mártir da caridade", "https://upload.wikimedia.org/wikipedia/commons/thumb/5/59/Maksymilian_Kolbe.jpg/440px-Maksymilian_Kolbe.jpg")
        )

        val (name, bio, img) = exactSaints[month to day]
            ?: rotatingMonthlySaints[(day + month).mod(rotatingMonthlySaints.size)]

        return SaintOfDay(
            month = month,
            day = day,
            name = name,
            feastTitle = "Santo do Dia • ${day.toString().padStart(2, '0')}/${month.toString().padStart(2, '0')}",
            bioTitle = bio,
            history = "$name ($bio) brilhou na Igreja Católica pelo amor radical a Cristo, pela vida intensa de oração e pelo serviço concreto aos irmãos.\n\n" +
                "Mesmo diante das provações próprias do seu tempo, manteve o coração firme na Eucaristia, na escuta da Palavra de Deus e na fidelidade à Igreja, " +
                "lembrando-nos de que a santidade é vocação possível para cada cristão nas tarefas simples de hoje.",
            prayer = "Senhor Deus todo-poderoso, que pela intercessão de $name nos convidais a viver o Evangelho com alegria e coragem, " +
                "concedei-nos a graça de imitar suas virtudes e alcançar um dia a alegria eterna do vosso Reino. Por Cristo, nosso Senhor. Amém.",
            imageUrl = img,
            sourceUrl = "https://santo.cancaonova.com/"
        )
    }

    // =========================================================================
    // VÍDEOS DO DIA (3 vídeos diários estritamente católicos: ~3 min, ~5 min, ~10 min)
    // =========================================================================
    suspend fun getDailyFaithVideos(calendar: Calendar): List<YouTubeVideoItem> = withContext(Dispatchers.IO) {
        val dayOfYear = calendar.get(Calendar.DAY_OF_YEAR)
        val dailyTopics = listOf(
            Triple(
                "como rezar melhor igreja catolica explicacao",
                "o sentido da santa missa explicacao catolica",
                "historia da igreja catolica dos apostolos aos dias atuais"
            ),
            Triple(
                "exame de consciencia confissao igreja catolica",
                "como ler a biblia na igreja catolica explicacao",
                "os sete sacramentos da igreja catolica explicados"
            ),
            Triple(
                "por que rezamos o santo terco explicacao catolica",
                "milagres eucaristicos historia igreja catolica",
                "catecismo da igreja catolica resumo fe catolica"
            ),
            Triple(
                "dogmas marianos nossa senhora igreja catolica",
                "presenca real de jesus na eucaristia catolica",
                "vida dos santos historias igreja catolica"
            ),
            Triple(
                "pecado venial e mortal catecismo catolico",
                "o ano liturgico cores e tempos catolicos",
                "padres da igreja historia do catolicismo"
            )
        )
        val topicSet = dailyTopics[(dayOfYear - 1).mod(dailyTopics.size)]

        val specs = listOf(
            QuadSpec("3 min", "Catolicismo (~3 min)", topicSet.first, 120, 250, "&sp=EgIYAQ%3D%3D"),
            QuadSpec("5 min", "Igreja Católica (~5 min)", topicSet.second, 251, 410, "&sp=EgIYAw%3D%3D"),
            QuadSpec("10 min", "Doutrina Católica (~10 min)", topicSet.third, 450, 820, "&sp=EgIYAw%3D%3D")
        )

        val usedIds = mutableSetOf<String>()
        specs.map { spec ->
            val fetched = searchCatholicVideoWithDuration(
                query = spec.query,
                durationLabel = "~${spec.duration}",
                categoryLabel = spec.categoryLabel,
                minSeconds = spec.minSec,
                maxSeconds = spec.maxSec,
                spFilter = spec.spFilter,
                excludeVideoIds = usedIds
            ) ?: fallbackOfficialChannelVideo(
                query = spec.query,
                durationLabel = "~${spec.duration}",
                categoryLabel = spec.categoryLabel,
                minSeconds = spec.minSec,
                maxSeconds = spec.maxSec,
                excludeVideoIds = usedIds
            )
            val rawId = fetched.id.removePrefix("yt_").removePrefix("yt3d_")
            if (rawId.length == 11) usedIds.add(rawId)
            fetched
        }
    }

    private data class QuadSpec(
        val duration: String,
        val categoryLabel: String,
        val query: String,
        val minSec: Int,
        val maxSec: Int,
        val spFilter: String
    )

    // =========================================================================
    // VÍDEO DE ORAÇÃO EM 1 MINUTO OU 3 MINUTOS (relacionado ao texto do cartão)
    // =========================================================================
    suspend fun getQuickPrayerVideo(
        item: com.example.model.OneMinutePrayerItem,
        calendar: Calendar,
        excludeVideoIds: Set<String> = emptySet()
    ): YouTubeVideoItem = withContext(Dispatchers.IO) {
        val targetMin = item.durationMinutes.coerceIn(1, 3)
        val minSec = if (targetMin <= 1) 25 else 125
        val maxSec = if (targetMin <= 1) 110 else 255
        val durationLabel = "~$targetMin min"
        val categoryLabel = if (targetMin <= 1) "Oração em 1 Minuto" else "Oração em 3 Minutos"
        val topic = item.topicKeyword.ifBlank { item.title }
        val primaryQuery = if (targetMin <= 1) {
            "oracao catolica 1 minuto $topic padre"
        } else {
            "oracao catolica 3 minutos $topic padre"
        }

        searchCatholicVideoWithDuration(
            query = primaryQuery,
            durationLabel = durationLabel,
            categoryLabel = categoryLabel,
            minSeconds = minSec,
            maxSeconds = maxSec,
            spFilter = "&sp=EgIYAQ%3D%3D",
            excludeVideoIds = excludeVideoIds
        ) ?: fallbackOfficialChannelVideo(
            query = "$topic oracao catolica",
            durationLabel = durationLabel,
            categoryLabel = categoryLabel,
            minSeconds = minSec,
            maxSeconds = maxSec,
            excludeVideoIds = excludeVideoIds
        )
    }

    suspend fun getDailyOneMinutePrayerVideo(calendar: Calendar): YouTubeVideoItem =
        getQuickPrayerVideo(
            item = OneMinutePrayerRepository.getPrayerForDate(calendar),
            calendar = calendar
        )

    // =========================================================================
    // VÍDEO DO TERÇO DO DIA — REFERENTE À DATA E AOS MISTÉRIOS DE HOJE
    // =========================================================================
    suspend fun getDailyRosaryVideo(rosaryTitle: String, calendar: Calendar): YouTubeVideoItem =
        withContext(Dispatchers.IO) {
            val dateSlash = SimpleDateFormat("dd/MM/yyyy", Locale("pt", "BR")).format(calendar.time)
            val dateShortSlash = SimpleDateFormat("dd/MM", Locale("pt", "BR")).format(calendar.time)
            val dateMonthPt = SimpleDateFormat("dd 'de' MMMM", Locale("pt", "BR")).format(calendar.time)
            val (mysteryKeyword, expectedMysteryRoot, weekdayLabel) = expectedRosaryDaySpec(calendar)

            val candidates = mutableListOf<ParsedYtRenderer>()
            val rosaryChannels = listOf(
                "tvaparecida",
                "FreiGilsonSomdoMonteOFICIAL",
                "cancaonova",
                "PadreReginaldoManzotti",
                "PadreAlexNogueira"
            )
            for (handle in rosaryChannels) {
                candidates += fetchChannelRssVideos(handle)
                if (candidates.any {
                        matchesTodayRosaryDate(it.title, it.publishedIso, calendar) &&
                            isRosaryCandidateValidForDay(it.title, it.channelName, it.publishedIso, calendar)
                    }
                ) {
                    break
                }
            }

            val ytQueries = listOf(
                "Santo Terco hoje $dateSlash $mysteryKeyword",
                "Santo Terco $weekdayLabel $dateShortSlash catolico",
                "Terco de Aparecida $dateSlash",
                "Frei Gilson Santo Terco $dateSlash $mysteryKeyword",
                "Santo Terco $mysteryKeyword $weekdayLabel Cancao Nova",
                "Santo Terco $mysteryKeyword $weekdayLabel catolico"
            )
            for (q in ytQueries) {
                candidates += searchYouTubeCandidates(q)
                if (candidates.any {
                        matchesTodayRosaryDate(it.title, it.publishedIso, calendar) &&
                            isRosaryCandidateValidForDay(it.title, it.channelName, it.publishedIso, calendar)
                    }
                ) {
                    break
                }
            }

            if (candidates.none { isRosaryCandidateValidForDay(it.title, it.channelName, it.publishedIso, calendar) }) {
                candidates += searchBingCandidatesForYouTube("Santo Terco $dateSlash $mysteryKeyword site:youtube.com")
                candidates += searchBingCandidatesForYouTube("Santo Terco $mysteryKeyword $weekdayLabel catolico site:youtube.com")
            }

            val validPool = candidates.distinctBy { it.videoId }.filter { cand ->
                val sec = cand.durationSeconds
                (sec == null || sec >= 180) &&
                    isRosaryCandidateValidForDay(cand.title, cand.channelName, cand.publishedIso, calendar)
            }

            val exactTodayMatch = validPool
                .filter { matchesTodayRosaryDate(it.title, it.publishedIso, calendar) }
                .maxByOrNull { cand ->
                    scoreRosaryCandidate(cand, expectedMysteryRoot, weekdayLabel, calendar, isExactToday = true)
                }

            val mysteryMatchedFallback = if (exactTodayMatch == null) {
                validPool
                    .filter { cand ->
                        val norm = normalizeForKidsMatch(cand.title)
                        norm.contains(expectedMysteryRoot) || norm.contains(normalizeForKidsMatch(weekdayLabel))
                    }
                    .maxByOrNull { cand ->
                        scoreRosaryCandidate(cand, expectedMysteryRoot, weekdayLabel, calendar, isExactToday = false)
                    }
            } else null

            val chosen = exactTodayMatch ?: mysteryMatchedFallback
            if (chosen != null) {
                val badge = if (exactTodayMatch != null) {
                    "Hoje • $dateShortSlash"
                } else {
                    "$mysteryKeyword • $weekdayLabel"
                }
                val channel = chosen.channelName?.takeIf { it.isNotBlank() } ?: "YouTube Católico"
                return@withContext YouTubeVideoItem(
                    id = "yt_rosary_${chosen.videoId}",
                    title = chosen.title,
                    channelName = channel,
                    durationBadge = badge,
                    watchUrl = "https://www.youtube.com/watch?v=${chosen.videoId}",
                    thumbnailUrl = "https://i.ytimg.com/vi/${chosen.videoId}/hqdefault.jpg",
                    category = "Terço de Hoje ($dateShortSlash)",
                    durationSeconds = chosen.durationSeconds
                )
            }

            val fallbackQuery = URLEncoder.encode("Santo Terço $mysteryKeyword $dateSlash", "UTF-8")
            YouTubeVideoItem(
                id = "rosary_search_${dateShortSlash.replace("/", "_")}",
                title = "Santo Terço de Hoje ($dateShortSlash) — $rosaryTitle",
                channelName = "YouTube Católico • $mysteryKeyword",
                durationBadge = "$weekdayLabel • $dateShortSlash",
                watchUrl = "https://www.youtube.com/results?search_query=$fallbackQuery",
                thumbnailUrl = null,
                category = "Terço de Hoje ($dateShortSlash)"
            )
        }

    private fun expectedRosaryDaySpec(calendar: Calendar): Triple<String, String, String> {
        return when (calendar.get(Calendar.DAY_OF_WEEK)) {
            Calendar.MONDAY -> Triple("Mistérios Gozosos", "gozoso", "Segunda-feira")
            Calendar.TUESDAY -> Triple("Mistérios Dolorosos", "doloroso", "Terça-feira")
            Calendar.WEDNESDAY -> Triple("Mistérios Gloriosos", "glorioso", "Quarta-feira")
            Calendar.THURSDAY -> Triple("Mistérios Luminosos", "luminoso", "Quinta-feira")
            Calendar.FRIDAY -> Triple("Mistérios Dolorosos", "doloroso", "Sexta-feira")
            Calendar.SATURDAY -> Triple("Mistérios Gozosos", "gozoso", "Sábado")
            else -> Triple("Mistérios Gloriosos", "glorioso", "Domingo")
        }
    }

    private fun scoreRosaryCandidate(
        cand: ParsedYtRenderer,
        expectedMysteryRoot: String,
        weekdayLabel: String,
        calendar: Calendar,
        isExactToday: Boolean
    ): Int {
        val norm = normalizeForKidsMatch("${cand.title} ${cand.channelName.orEmpty()}")
        var score = 0
        if (isExactToday) score += 160
        if (matchesTodayRosaryDate(cand.title, null, calendar)) score += 60
        if (norm.contains(expectedMysteryRoot)) score += 50
        if (norm.contains(normalizeForKidsMatch(weekdayLabel.substringBefore("-")))) score += 35
        if (norm.contains("frei gilson") || norm.contains("tv aparecida") || norm.contains("cancao nova") || norm.contains("antonio maria")) {
            score += 25
        }
        if (cand.durationSeconds != null && cand.durationSeconds >= 900) score += 15
        return score
    }

    internal fun isRosaryCandidateValidForDay(
        title: String,
        channelName: String?,
        publishedIso: String?,
        calendar: Calendar
    ): Boolean {
        val normTitle = normalizeForKidsMatch(title)
        val normAll = normalizeForKidsMatch("$title ${channelName.orEmpty()}")
        if (!(normTitle.contains("terco") || normTitle.contains("rosario"))) return false
        if (!isCatholicFaithVideo(title, channelName)) return false

        // Excluir terços devocionais que não são o Terço Mariano do dia
        val nonMarianChaplets = listOf("misericordia", "providencia", "sao miguel", "batalha", "libertacao")
        if (nonMarianChaplets.any { normTitle.contains(it) } && !normTitle.contains("mariano") && !normTitle.contains("misterio")) {
            return false
        }

        val targetIso = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(calendar.time)
        val targetDay = calendar.get(Calendar.DAY_OF_MONTH)
        val targetMonth = calendar.get(Calendar.MONTH) + 1
        val targetYear = calendar.get(Calendar.YEAR)

        // 1. Rejeitar qualquer vídeo cujo título traga uma data diferente da data de hoje
        val slashDateRegex = Regex("""\b(\d{1,2})/(\d{1,2})(?:/(\d{2,4}))?\b""")
        for (m in slashDateRegex.findAll(title)) {
            val d = m.groupValues[1].toIntOrNull() ?: continue
            val mo = m.groupValues[2].toIntOrNull() ?: continue
            val yStr = m.groupValues[3]
            val y = when (yStr.length) {
                2 -> 2000 + (yStr.toIntOrNull() ?: targetYear)
                4 -> yStr.toIntOrNull() ?: targetYear
                else -> targetYear
            }
            if (d != targetDay || mo != targetMonth || y != targetYear) {
                return false
            }
        }

        val monthNamesPt = mapOf(
            "janeiro" to 1, "fevereiro" to 2, "marco" to 3, "abril" to 4,
            "maio" to 5, "junho" to 6, "julho" to 7, "agosto" to 8,
            "setembro" to 9, "outubro" to 10, "novembro" to 11, "dezembro" to 12
        )
        val writtenDateRegex = Regex("""\b(\d{1,2})\s+de\s+([a-z]+)(?:\s+de\s+(\d{4}))?\b""")
        for (m in writtenDateRegex.findAll(normTitle)) {
            val d = m.groupValues[1].toIntOrNull() ?: continue
            val mo = monthNamesPt[m.groupValues[2]] ?: continue
            val y = m.groupValues[3].toIntOrNull() ?: targetYear
            if (d != targetDay || mo != targetMonth || y != targetYear) {
                return false
            }
        }

        // 2. Se publicado em outra data no RSS, rejeitar transmissões diárias antigas ("hoje", "do dia", "ao vivo", "de aparecida")
        if (!publishedIso.isNullOrBlank() && !publishedIso.startsWith(targetIso)) {
            val timeBoundKeywords = listOf("hoje", "do dia", "ao vivo", "terco de aparecida")
            if (timeBoundKeywords.any { normTitle.contains(it) }) {
                return false
            }
        }

        // 3. Se mencionar dia da semana, deve bater com o dia da semana de hoje
        val weekdayTokens = listOf(
            Calendar.MONDAY to "segunda",
            Calendar.TUESDAY to "terca",
            Calendar.WEDNESDAY to "quarta",
            Calendar.THURSDAY to "quinta",
            Calendar.FRIDAY to "sexta",
            Calendar.SATURDAY to "sabado",
            Calendar.SUNDAY to "domingo"
        )
        val todayDow = calendar.get(Calendar.DAY_OF_WEEK)
        val mentionedWeekdays = weekdayTokens.filter { (_, tok) ->
            Regex("""\b${Regex.escape(tok)}(?:-feira|\s+feira)?\b""").containsMatchIn(normTitle)
        }.map { it.first }
        if (mentionedWeekdays.isNotEmpty() && !mentionedWeekdays.contains(todayDow)) {
            return false
        }

        // 4. Se mencionar mistério, deve ser o mistério de hoje
        val (_, expectedMysteryRoot, _) = expectedRosaryDaySpec(calendar)
        val allMysteryRoots = listOf("gozoso", "doloroso", "glorioso", "luminoso")
        val mentionedMysteries = allMysteryRoots.filter { normAll.contains(it) }
        if (mentionedMysteries.isNotEmpty() && !mentionedMysteries.contains(expectedMysteryRoot)) {
            return false
        }

        return true
    }

    internal fun matchesTodayRosaryDate(title: String, publishedIso: String?, calendar: Calendar): Boolean {
        val targetIso = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(calendar.time)
        if (!publishedIso.isNullOrBlank() && publishedIso.startsWith(targetIso)) return true

        val day = calendar.get(Calendar.DAY_OF_MONTH)
        val dayPad = day.toString().padStart(2, '0')
        val monthPad = (calendar.get(Calendar.MONTH) + 1).toString().padStart(2, '0')
        val year = calendar.get(Calendar.YEAR).toString()
        val yearShort = year.takeLast(2)
        val monthName = normalizeForKidsMatch(
            SimpleDateFormat("MMMM", Locale("pt", "BR")).format(calendar.time)
        )
        val normTitle = normalizeForKidsMatch(title)
        val rawLower = title.lowercase(Locale("pt", "BR"))

        return rawLower.contains("$dayPad/$monthPad/$year") ||
            rawLower.contains("$day/$monthPad/$year") ||
            rawLower.contains("$dayPad/$monthPad/$yearShort") ||
            rawLower.contains("$dayPad/$monthPad") ||
            rawLower.contains("$dayPad-$monthPad-$year") ||
            normTitle.contains("$dayPad de $monthName") ||
            normTitle.contains("$day de $monthName")
    }

    // =========================================================================
    // HOMILIA DO DIA (Evangelho + Reflexão + 3 vídeos do YouTube da homilia de hoje)
    // =========================================================================
    suspend fun getDailyHomilyVideos(calendar: Calendar, gospelRef: String): List<YouTubeVideoItem> =
        withContext(Dispatchers.IO) {
            val dateStr = SimpleDateFormat("dd 'de' MMMM", Locale("pt", "BR")).format(calendar.time)
            val dateSlash = SimpleDateFormat("dd/MM/yyyy", Locale("pt", "BR")).format(calendar.time)
            val options = listOf(
                Triple("Padre Paulo Ricardo", "Homilia Diária • Padre Paulo Ricardo", "Homilia diaria Padre Paulo Ricardo $dateStr"),
                Triple("Frei Gilson", "Homilia e Reflexão • Frei Gilson", "Frei Gilson homilia do dia $dateSlash"),
                Triple("Canção Nova", "Evangelho de Hoje • Canção Nova", "Homilia diaria Cancao Nova $dateStr $gospelRef")
            )
            options.mapIndexed { idx, (channel, fallbackTitle, query) ->
                val fetched = searchSingleYouTubeVideo(query, durationLabel = "Homilia", channelOverride = channel)
                fetched ?: fallbackOfficialChannelVideo(
                    query = query,
                    durationLabel = "Homilia",
                    categoryLabel = "Homilia do Dia",
                    minSeconds = 120,
                    maxSeconds = 1800,
                    excludeVideoIds = emptySet(),
                    preferredHandles = listOf("padrepauloricardo", "FreiGilsonSomdoMonteOFICIAL", "cancaonova")
                ).copy(
                    id = "homily_${idx}_${calendar.get(Calendar.DAY_OF_YEAR)}",
                    channelName = channel
                )
            }
        }

    fun buildGospelReflection(gospelTitle: String, gospelText: String): String {
        val normalizedGospel = gospelText
            .replace(Regex("[ \t]+"), " ")
            .replace(Regex("(\\d{1,3})([A-Za-zÀ-ÿ])"), "$1 $2")
            .trim()
        val snippet = normalizedGospel.take(180).trim().let { if (it.length >= 180) "$it..." else it }
        return "Meditar o Evangelho de hoje ($gospelTitle) é permitir que Jesus ilumine nossas escolhas concretas.\n\n" +
            "Ao escutar a Palavra — \"$snippet\" — pergunte-se no silêncio do coração: qual passo de conversão, " +
            "perdão ou serviço o Senhor pede de mim hoje em minha casa e no meu trabalho?\n\n" +
            "Não basta ouvir com os ouvidos: acolha o Evangelho com humildade, transforme-o em oração durante o dia " +
            "e ofereça uma pequena atitude de caridade em resposta ao amor de Deus."
    }

    internal fun isCatholicFaithVideo(title: String, channelName: String?): Boolean {
        val norm = normalizeForKidsMatch("$title ${channelName.orEmpty()}")
        val nonCatholicBlocked = listOf(
            "assembleia de deus", "igreja batista", "batista ", "igreja universal", "adventista",
            "novo tempo", "iasd", "testemunhas de jeova", "mormon", "presbiteriana", "luterana",
            "pentecostal", "neopentecostal", "pastor", "pastora", "pr ", "pra ", "bispo",
            "apostolo", "culto", "evangelic", "gospel", "deive leonardo", "rodrigo silva",
            "augustus nicodemus", "hernandes dias lopes", "silas malafaia", "tiago brunet",
            "luciano subira", "paulo junior", "yago martins", "bibleproject", "lagoinha",
            "bola de neve", "jesuscopy", "dunamis", "aline barros", "fernandinho",
            "elaine martins", "diante do trono", "casa worship", "anderson freire",
            "claudio duarte", "r r soares", "edir macedo", "valdemiro", "marcos feliciano",
            "josue goncalves", "caio fabio", "voltemos ao evangelho", "dois dedos de teologia",
            "protestant", "evangelho pleno", "quadrangular", "congregacao crista"
        )
        if (nonCatholicBlocked.any { containsWholePhrase(norm, it) || norm.contains(it) }) return false

        val catholicSignals = listOf(
            "catolic", "igreja catolica", "catecismo", "magisterio", "eucarist", "santa missa",
            "santo terco", "rosario", "nossa senhora", "virgem maria", "imaculada", "confissao",
            "sacrament", "padre", "frei", "papa", "vaticano", "cancao nova", "tv aparecida",
            "padrepio", "padre pio", "paulo ricardo", "reginaldo manzotti", "fabio de melo",
            "chrystian shankar", "marcelo rossi", "antonio maria", "felipe aquino",
            "arautos do evangelho", "shalom", "toca de assis", "opus dei", "santuario nacional",
            "santo do dia", "liturgia diaria", "homilia", "quaresma", "advento", "corpus christi",
            "sao jose", "sao miguel", "santa teresinha", "sao bento", "santa rita", "aparecida",
            "fatima", "sagrado coracao", "divina misericordia"
        )
        return catholicSignals.any { norm.contains(it) }
    }

    internal fun parseDurationToSeconds(text: String?): Int? {
        if (text.isNullOrBlank()) return null
        val parts = text.trim().split(":").mapNotNull { it.toIntOrNull() }
        return when (parts.size) {
            2 -> parts[0] * 60 + parts[1]
            3 -> parts[0] * 3600 + parts[1] * 60 + parts[2]
            else -> null
        }
    }

    private val officialCatholicHandles = listOf(
        "cancaonova",
        "padrepauloricardo",
        "FreiGilsonSomdoMonteOFICIAL",
        "PadreReginaldoManzotti",
        "PadreChrystianShankar",
        "tvaparecida"
    )

    private fun searchCatholicVideoWithDuration(
        query: String,
        durationLabel: String,
        categoryLabel: String,
        minSeconds: Int,
        maxSeconds: Int,
        spFilter: String,
        excludeVideoIds: Set<String> = emptySet()
    ): YouTubeVideoItem? {
        val mid = (minSeconds + maxSeconds) / 2
        val candidates = mutableListOf<ParsedYtRenderer>()
        candidates += searchYouTubeCandidates(query, spFilter = spFilter)
        candidates += searchYouTubeCandidates("$query catolica", spFilter = spFilter)

        val preferredHandle = officialCatholicHandles[(query.hashCode() and 0x7fffffff) % officialCatholicHandles.size]
        candidates += fetchChannelVideos(preferredHandle, query)

        val valid = candidates
            .distinctBy { it.videoId }
            .filter { it.videoId !in excludeVideoIds }
            .filter { isCatholicFaithVideo(it.title, it.channelName) }

        val exactRange = valid.filter { cand ->
            val sec = cand.durationSeconds ?: return@filter false
            sec in minSeconds..maxSeconds
        }
        val chosen = exactRange.minByOrNull { cand ->
            kotlin.math.abs((cand.durationSeconds ?: mid) - mid)
        } ?: valid.filter { cand ->
            val sec = cand.durationSeconds ?: return@filter false
            sec in (minSeconds * 0.65).toInt()..(maxSeconds * 1.45).toInt()
        }.minByOrNull { cand ->
            kotlin.math.abs((cand.durationSeconds ?: mid) - mid)
        }

        if (chosen != null) {
            val badge = chosen.durationText?.takeIf { it.isNotBlank() }?.let { "~$it" } ?: durationLabel
            return YouTubeVideoItem(
                id = "yt_${chosen.videoId}",
                title = chosen.title,
                channelName = chosen.channelName ?: "Igreja Católica • YouTube",
                durationBadge = badge,
                watchUrl = "https://www.youtube.com/watch?v=${chosen.videoId}",
                thumbnailUrl = "https://i.ytimg.com/vi/${chosen.videoId}/hqdefault.jpg",
                category = categoryLabel,
                durationSeconds = chosen.durationSeconds
            )
        }

        val bingCandidates = searchBingCandidatesForYouTube("$query catolica site:youtube.com")
            .filter { it.videoId !in excludeVideoIds && isCatholicFaithVideo(it.title, it.channelName) }
        val bingBest = bingCandidates.firstOrNull { cand ->
            val sec = cand.durationSeconds ?: return@firstOrNull true
            sec in (minSeconds * 0.6).toInt()..(maxSeconds * 1.5).toInt()
        } ?: bingCandidates.firstOrNull()

        if (bingBest != null) {
            val badge = bingBest.durationText?.takeIf { it.isNotBlank() }?.let { "~$it" } ?: durationLabel
            return YouTubeVideoItem(
                id = "yt_${bingBest.videoId}",
                title = bingBest.title,
                channelName = bingBest.channelName ?: "Igreja Católica • YouTube",
                durationBadge = badge,
                watchUrl = "https://www.youtube.com/watch?v=${bingBest.videoId}",
                thumbnailUrl = "https://i.ytimg.com/vi/${bingBest.videoId}/hqdefault.jpg",
                category = categoryLabel,
                durationSeconds = bingBest.durationSeconds
            )
        }
        return null
    }

    private fun fallbackOfficialChannelVideo(
        query: String,
        durationLabel: String,
        categoryLabel: String,
        minSeconds: Int,
        maxSeconds: Int,
        excludeVideoIds: Set<String>,
        preferredHandles: List<String> = officialCatholicHandles
    ): YouTubeVideoItem {
        val mid = (minSeconds + maxSeconds) / 2
        val pool = mutableListOf<ParsedYtRenderer>()
        for (handle in preferredHandles) {
            pool += fetchChannelVideos(handle, query)
            if (pool.size >= 8) break
        }
        if (pool.isEmpty()) {
            for (handle in preferredHandles.take(3)) {
                pool += fetchChannelRssVideos(handle)
            }
        }
        val picked = pool
            .distinctBy { it.videoId }
            .filter { it.videoId !in excludeVideoIds && isCatholicFaithVideo(it.title, it.channelName) }
            .minByOrNull { cand ->
                val sec = cand.durationSeconds ?: return@minByOrNull 10_000
                kotlin.math.abs(sec - mid)
            }
            ?: pool.firstOrNull { it.videoId !in excludeVideoIds }

        if (picked != null) {
            val badge = picked.durationText?.takeIf { it.isNotBlank() }?.let { "~$it" } ?: durationLabel
            return YouTubeVideoItem(
                id = "yt_${picked.videoId}",
                title = picked.title,
                channelName = picked.channelName ?: "Canal Católico • YouTube",
                durationBadge = badge,
                watchUrl = "https://www.youtube.com/watch?v=${picked.videoId}",
                thumbnailUrl = "https://i.ytimg.com/vi/${picked.videoId}/hqdefault.jpg",
                category = categoryLabel,
                durationSeconds = picked.durationSeconds
            )
        }

        // Último recurso absoluto apenas se o dispositivo estiver completamente offline
        return YouTubeVideoItem(
            id = "yt_ZZm2bTnFtQQ_${query.hashCode()}",
            title = "$categoryLabel • Terço e Formação Católica",
            channelName = "TV Aparecida • Canal Católico",
            durationBadge = durationLabel,
            watchUrl = "https://www.youtube.com/watch?v=ZZm2bTnFtQQ",
            thumbnailUrl = "https://i.ytimg.com/vi/ZZm2bTnFtQQ/hqdefault.jpg",
            category = categoryLabel
        )
    }

    private fun fetchChannelVideos(handle: String, searchQuery: String): List<ParsedYtRenderer> {
        return try {
            val cleanHandle = handle.removePrefix("@")
            val encoded = URLEncoder.encode(searchQuery, "UTF-8")
            val req = Request.Builder()
                .url("https://www.youtube.com/@$cleanHandle/search?query=$encoded")
                .header("User-Agent", YOUTUBE_DESKTOP_UA)
                .header("Accept-Language", "pt-BR,pt;q=0.9")
                .header("Cookie", YOUTUBE_CONSENT_COOKIE)
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return emptyList()
                extractYouTubeRenderers(resp.body?.string().orEmpty(), defaultChannel = "@$cleanHandle")
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun fetchChannelStreams(handle: String): List<ParsedYtRenderer> {
        return try {
            val cleanHandle = handle.removePrefix("@")
            val req = Request.Builder()
                .url("https://www.youtube.com/@$cleanHandle/streams")
                .header("User-Agent", YOUTUBE_DESKTOP_UA)
                .header("Accept-Language", "pt-BR,pt;q=0.9")
                .header("Cookie", YOUTUBE_CONSENT_COOKIE)
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return emptyList()
                extractYouTubeRenderers(resp.body?.string().orEmpty(), defaultChannel = "@$cleanHandle")
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun fetchChannelRssVideos(handle: String): List<ParsedYtRenderer> {
        return try {
            val cleanHandle = handle.removePrefix("@")
            val pageReq = Request.Builder()
                .url("https://www.youtube.com/@$cleanHandle")
                .header("User-Agent", YOUTUBE_DESKTOP_UA)
                .header("Accept-Language", "pt-BR,pt;q=0.9")
                .header("Cookie", YOUTUBE_CONSENT_COOKIE)
                .build()
            val channelId = client.newCall(pageReq).execute().use { resp ->
                if (!resp.isSuccessful) return@use null
                val html = resp.body?.string().orEmpty()
                Regex("""(?:externalId|channelId)["']?\s*:\s*["'](UC[A-Za-z0-9_-]{22})["']""")
                    .find(html)?.groupValues?.getOrNull(1)
            } ?: return emptyList()

            val rssReq = Request.Builder()
                .url("https://www.youtube.com/feeds/videos.xml?channel_id=$channelId")
                .header("User-Agent", YOUTUBE_DESKTOP_UA)
                .build()
            client.newCall(rssReq).execute().use { resp ->
                if (!resp.isSuccessful) return emptyList()
                val xml = resp.body?.string().orEmpty()
                parseYouTubeRssXml(xml)
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    internal fun parseYouTubeRssXml(xml: String): List<ParsedYtRenderer> {
        val entries = xml.split("<entry>").drop(1).take(15)
        val vidRegex = Regex("""<yt:videoId>([A-Za-z0-9_-]{11})</yt:videoId>""")
        val titleRegex = Regex("""<title>([^<]+)</title>""")
        val authorRegex = Regex("""<author>\s*<name>([^<]+)</name>""", setOf(RegexOption.DOT_MATCHES_ALL))
        val pubRegex = Regex("""<published>([^<]+)</published>""")
        return entries.mapNotNull { entry ->
            val vid = vidRegex.find(entry)?.groupValues?.getOrNull(1) ?: return@mapNotNull null
            val title = decodeXmlEntities(titleRegex.find(entry)?.groupValues?.getOrNull(1).orEmpty()).trim()
            if (title.isBlank()) return@mapNotNull null
            val author = authorRegex.find(entry)?.groupValues?.getOrNull(1)?.let { decodeXmlEntities(it).trim() }
            val published = pubRegex.find(entry)?.groupValues?.getOrNull(1)?.trim()
            ParsedYtRenderer(
                videoId = vid,
                title = title,
                channelName = author,
                publishedIso = published
            )
        }
    }

    private fun decodeXmlEntities(raw: String): String = raw
        .replace("&amp;", "&")
        .replace("&quot;", "\"")
        .replace("&#39;", "'")
        .replace("&lt;", "<")
        .replace("&gt;", ">")

    private fun searchYouTubeCandidates(query: String, spFilter: String = ""): List<ParsedYtRenderer> {
        return try {
            val encoded = URLEncoder.encode(query, "UTF-8")
            val req = Request.Builder()
                .url("https://www.youtube.com/results?search_query=$encoded$spFilter")
                .header("User-Agent", YOUTUBE_DESKTOP_UA)
                .header("Accept-Language", "pt-BR,pt;q=0.9")
                .header("Cookie", YOUTUBE_CONSENT_COOKIE)
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return emptyList()
                extractYouTubeRenderers(resp.body?.string().orEmpty())
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun searchSingleYouTubeVideo(
        query: String,
        durationLabel: String,
        channelOverride: String? = null
    ): YouTubeVideoItem? {
        val candidates = searchYouTubeCandidates(query)
        val picked = candidates.firstOrNull { isCatholicFaithVideo(it.title, it.channelName ?: channelOverride) }
            ?: candidates.firstOrNull()
        if (picked != null) {
            return YouTubeVideoItem(
                id = "yt_${picked.videoId}",
                title = picked.title,
                channelName = channelOverride ?: picked.channelName ?: "YouTube Católico",
                durationBadge = picked.durationText?.takeIf { it.isNotBlank() } ?: durationLabel,
                watchUrl = "https://www.youtube.com/watch?v=${picked.videoId}",
                thumbnailUrl = "https://i.ytimg.com/vi/${picked.videoId}/hqdefault.jpg",
                category = durationLabel,
                durationSeconds = picked.durationSeconds
            )
        }

        val bingCand = searchBingCandidatesForYouTube("$query site:youtube.com")
            .firstOrNull { isCatholicFaithVideo(it.title, it.channelName ?: channelOverride) }
            ?: searchBingCandidatesForYouTube("$query site:youtube.com").firstOrNull()
        return bingCand?.let {
            YouTubeVideoItem(
                id = "yt_${it.videoId}",
                title = it.title,
                channelName = channelOverride ?: it.channelName ?: "YouTube Católico",
                durationBadge = it.durationText?.takeIf { d -> d.isNotBlank() } ?: durationLabel,
                watchUrl = "https://www.youtube.com/watch?v=${it.videoId}",
                thumbnailUrl = "https://i.ytimg.com/vi/${it.videoId}/hqdefault.jpg",
                category = durationLabel,
                durationSeconds = it.durationSeconds
            )
        }
    }

    internal data class ParsedYtRenderer(
        val videoId: String,
        val title: String,
        val channelName: String?,
        val durationText: String? = null,
        val durationSeconds: Int? = null,
        val publishedIso: String? = null
    )

    internal fun extractYouTubeRenderers(html: String, defaultChannel: String? = null): List<ParsedYtRenderer> {
        val rendererRegex = Regex(""""(?:videoRenderer|gridVideoRenderer|compactVideoRenderer)":\{"videoId":"([A-Za-z0-9_-]{11})"""")
        val matches = rendererRegex.findAll(html).take(28).toList()
        val out = mutableListOf<ParsedYtRenderer>()
        val titleRunsRegex = Regex(""""title":\{"runs":\[\{"text":"([^"]+)"""")
        val titleSimpleRegex = Regex(""""title":\{.{0,220}?"simpleText":"([^"]+)"""")
        val ownerRegex = Regex(""""(?:ownerText|longBylineText|shortBylineText)":\{"runs":\[\{"text":"([^"]+)"""")
        val lengthSimpleRegex = Regex(""""lengthText":\{.{0,450}?"simpleText":"(\d{1,2}:\d{2}(?::\d{2})?)"""")
        val lengthRunsRegex = Regex(""""lengthText":\{"runs":\[\{"text":"(\d{1,2}:\d{2}(?::\d{2})?)"""")
        val overlayDurRegex = Regex(""""thumbnailOverlayTimeStatusRenderer":\{"text":\{.{0,350}?"simpleText":"(\d{1,2}:\d{2}(?::\d{2})?)"""")

        for ((idx, m) in matches.withIndex()) {
            val videoId = m.groupValues[1]
            val start = m.range.last
            val nextStart = matches.getOrNull(idx + 1)?.range?.first ?: (start + 4500)
            val block = html.substring(start, minOf(html.length, minOf(nextStart, start + 4500)))

            val rawTitle = titleRunsRegex.find(block)?.groupValues?.getOrNull(1)
                ?: titleSimpleRegex.find(block)?.groupValues?.getOrNull(1)
                ?: continue
            val cleanTitle = rawTitle
                .replace("\\u0026", "&")
                .replace("\\\"", "\"")
                .replace("\\/", "/")
                .trim()
            val owner = ownerRegex.find(block)?.groupValues?.getOrNull(1)
                ?.replace("\\u0026", "&")
                ?.trim()
                ?: defaultChannel
            val durStr = lengthSimpleRegex.find(block)?.groupValues?.getOrNull(1)
                ?: lengthRunsRegex.find(block)?.groupValues?.getOrNull(1)
                ?: overlayDurRegex.find(block)?.groupValues?.getOrNull(1)
            val durSec = parseDurationToSeconds(durStr)
            out.add(ParsedYtRenderer(videoId, cleanTitle, owner, durStr, durSec))
        }
        return out
    }

    private fun searchBingCandidatesForYouTube(query: String): List<ParsedYtRenderer> {
        return try {
            val encoded = URLEncoder.encode(query, "UTF-8")
            val req = Request.Builder()
                .url("https://www.bing.com/videos/search?q=$encoded&mkt=pt-BR")
                .header("User-Agent", YOUTUBE_DESKTOP_UA)
                .header("Accept-Language", "pt-BR,pt;q=0.9")
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return emptyList()
                val html = resp.body?.string().orEmpty()
                    .replace("\\u0026", "&")
                    .replace("\\/", "/")
                    .replace("&quot;", "\"")
                val blocks = html.split("vrhdata").drop(1).take(16)
                val ytRegex = Regex("""https?://(?:www\.|m\.)?youtube\.com/watch\?v=([A-Za-z0-9_-]{11})""")
                val shortRegex = Regex("""https?://youtu\.be/([A-Za-z0-9_-]{11})""")
                val titleRegex = Regex(""""(?:tl|tit|t)":"([^"]{4,150})"""")
                val channelRegex = Regex(""""(?:ch|au|cn|pu)":"([^"]{2,80})"""")
                val durJsonRegex = Regex(""""(?:du|dr|duration)":"(\d{1,2}:\d{2}(?::\d{2})?)"""")
                val durTagRegex = Regex(""">(\d{1,2}:\d{2}(?::\d{2})?)<""")

                blocks.mapNotNull { rawBlock ->
                    val seg = rawBlock.take(2200)
                    val vid = ytRegex.find(seg)?.groupValues?.getOrNull(1)
                        ?: shortRegex.find(seg)?.groupValues?.getOrNull(1)
                        ?: return@mapNotNull null
                    val title = titleRegex.find(seg)?.groupValues?.getOrNull(1)?.trim()
                        ?: return@mapNotNull null
                    val channel = channelRegex.find(seg)?.groupValues?.getOrNull(1)?.trim()
                    val durStr = durJsonRegex.find(seg)?.groupValues?.getOrNull(1)
                        ?: durTagRegex.find(seg)?.groupValues?.getOrNull(1)
                    ParsedYtRenderer(
                        videoId = vid,
                        title = title,
                        channelName = channel,
                        durationText = durStr,
                        durationSeconds = parseDurationToSeconds(durStr)
                    )
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    companion object {
        private const val YOUTUBE_DESKTOP_UA =
            "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0.0.0 Safari/537.36"
        private const val YOUTUBE_CONSENT_COOKIE =
            "CONSENT=YES+cb.20210720-07-p0.pt-BR+FX+410; SOCS=CAESHAgBEhJnd3NfMjAyMzA4MTAtMF9SQzIaB3B0LUJSIAEaBgiA_LyaBg"
    }

    private fun normalizeForKidsMatch(input: String): String {
        val decomposed = java.text.Normalizer.normalize(input.lowercase(Locale("pt", "BR")), java.text.Normalizer.Form.NFD)
        return decomposed.replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "")
            .replace(Regex("[^a-z0-9\\s]"), " ")
            .replace(Regex("\\s+"), " ")
            .trim()
    }

    private val kidsStoryRequiredKeywords: Map<String, List<String>> = mapOf(
        "kb_1" to listOf("criacao do mundo", "a criacao", "adao e eva", "adao", "eva", "genesis"),
        "kb_2" to listOf("arca de noe", "noe"),
        "kb_3" to listOf("torre de babel", "babel"),
        "kb_4" to listOf("abraao", "sara", "isaque"),
        "kb_5" to listOf("jose do egito", "jose e seus irmaos", "tunica colorida"),
        "kb_6" to listOf("moises", "exodo", "mar vermelho", "dez mandamentos"),
        "kb_7" to listOf("josue", "jerico", "muralhas"),
        "kb_8" to listOf("gideao"),
        "kb_9" to listOf("sansao", "dalila"),
        "kb_10" to listOf("rute", "noemi"),
        "kb_11" to listOf("menino samuel", "profeta samuel", "chamado de samuel", "samuel"),
        "kb_12" to listOf("davi e golias", "davi", "golias"),
        "kb_13" to listOf("salomao"),
        "kb_14" to listOf("profeta elias", "historia de elias", "monte carmelo", "elias"),
        "kb_15" to listOf("daniel na cova", "cova dos leoes", "profeta daniel", "historia de daniel"),
        "kb_16" to listOf("sadraque", "mesaque", "abednego", "fornalha"),
        "kb_17" to listOf("jonas", "grande peixe", "ninive", "baleia"),
        "kb_18" to listOf("rainha ester", "ester"),
        "kb_19" to listOf("nascimento de jesus", "anunciacao", "manjedoura", "belem", "nasceu jesus"),
        "kb_20" to listOf("menino jesus", "jesus no templo", "doze anos"),
        "kb_21" to listOf("batismo de jesus", "rio jordao", "joao batista"),
        "kb_22" to listOf("doze apostolos", "apostolos", "pescadores de homens", "discipulos"),
        "kb_23" to listOf("bodas de cana", "cana", "agua em vinho"),
        "kb_24" to listOf("multiplicacao", "paes e peixes", "cinco paes"),
        "kb_25" to listOf("acalma a tempestade", "anda sobre as aguas", "sobre as aguas", "tempestade"),
        "kb_26" to listOf("bartimeu", "cego de jerico", "paralitico", "descido pelo telhado"),
        "kb_27" to listOf("zaqueu"),
        "kb_28" to listOf("bom samaritano", "samaritano"),
        "kb_29" to listOf("ovelha perdida", "bom pastor", "ovelhinha"),
        "kb_30" to listOf("filho prodigo", "prodigo"),
        "kb_31" to listOf("semeador", "casa sobre a rocha", "rocha e areia"),
        "kb_32" to listOf("domingo de ramos", "entrada triunfal", "jumentinho", "jerusalem"),
        "kb_33" to listOf("ultima ceia", "lava pes", "santa ceia"),
        "kb_34" to listOf("ressurreicao", "tumulo vazio", "ressuscitou", "pascoa"),
        "kb_35" to listOf("pentecostes", "linguas de fogo", "espirito santo"),
        "kb_36" to listOf("conversao de saulo", "conversao de sao paulo", "saulo", "damasco")
    )

    private val kidsStorySearchPhrases: Map<String, String> = mapOf(
        "kb_1" to "A Criacao do Mundo Adao e Eva",
        "kb_2" to "A Arca de Noe",
        "kb_3" to "A Torre de Babel",
        "kb_4" to "Abraao e Sara",
        "kb_5" to "Jose do Egito",
        "kb_6" to "Moises Mar Vermelho Exodo",
        "kb_7" to "Josue Muralhas de Jerico",
        "kb_8" to "Gideao biblia",
        "kb_9" to "Sansao biblia",
        "kb_10" to "Rute e Noemi",
        "kb_11" to "Menino Samuel",
        "kb_12" to "Davi e Golias",
        "kb_13" to "Rei Salomao",
        "kb_14" to "Profeta Elias",
        "kb_15" to "Daniel na Cova dos Leoes",
        "kb_16" to "Sadraque Mesaque e Abednego fornalha",
        "kb_17" to "Jonas e o Grande Peixe",
        "kb_18" to "Rainha Ester",
        "kb_19" to "Nascimento de Jesus",
        "kb_20" to "Menino Jesus no Templo",
        "kb_21" to "Batismo de Jesus",
        "kb_22" to "Escolha dos Doze Apostolos",
        "kb_23" to "Bodas de Cana",
        "kb_24" to "Multiplicacao dos Paes e Peixes",
        "kb_25" to "Jesus acalma a tempestade",
        "kb_26" to "Cego Bartimeu paralitico",
        "kb_27" to "Zaqueu biblia",
        "kb_28" to "Bom Samaritano",
        "kb_29" to "Ovelha Perdida",
        "kb_30" to "Filho Prodigo",
        "kb_31" to "Parabola do Semeador",
        "kb_32" to "Domingo de Ramos entrada Jerusalem",
        "kb_33" to "Ultima Ceia",
        "kb_34" to "Ressurreicao de Jesus",
        "kb_35" to "Pentecostes biblia",
        "kb_36" to "Conversao de Saulo Paulo"
    )

    internal fun isKidsVideoMatchAndStrict3d(
        storyId: String,
        storyTitle: String,
        videoTitle: String,
        channelName: String?
    ): Boolean {
        val normTitle = normalizeForKidsMatch(videoTitle)
        val normFull = normalizeForKidsMatch("$videoTitle ${channelName.orEmpty()}")

        // 1. Rejeição estrita de 2D, jogos, pregações, músicas e formatos não 3D
        val blockedTerms = listOf(
            "2d", "desenho 2d", "animacao 2d", "quadrinho", "hq", "audiobook",
            "narracao", "homilia", "pregacao", "sermao", "estudo biblico", "teologia",
            "podcast", "livro ilustrado", "slides", "minecraft", "minicraft", "roblox", "lego",
            "playmobil", "fantoche", "marionete", "colorir", "karaoke", "cifra",
            "react", "reacao", "review", "trailer", "novela", "record tv",
            "saddleback", "minha vida e uma viagem", "3 palavrinhas", "turma do cristaozinho",
            "superbook classic", "superlivro classico", "1981", "desenho classico",
            "galinha pintadinha", "mundo bita", "patati", "bolofofos", "cocomelon",
            "midinho", "impressao 3d"
        )
        if (blockedTerms.any { containsWholePhrase(normFull, it) }) return false

        // 2. Exigência positiva de animação 3D / CGI (nunca aceitar 2D sem marcação 3D)
        val isSuperlivro3d = (normFull.contains("superlivro") || normFull.contains("superbook")) &&
            !normFull.contains("classico") && !normFull.contains("classic")
        val has3dEvidence = normFull.contains("3d") ||
            containsWholePhrase(normFull, "cgi") ||
            containsWholePhrase(normFull, "pixar") ||
            normFull.contains("em 3d") ||
            normFull.contains("animacao 3d") ||
            normFull.contains("desenho 3d") ||
            normFull.contains("bible 3d") ||
            normFull.contains("blender") ||
            isSuperlivro3d
        if (!has3dEvidence) return false

        // 3. Verificação obrigatória de relevância exata com a história bíblica
        val requiredKeywords = kidsStoryRequiredKeywords[storyId] ?: extractFallbackStoryTokens(storyTitle)
        val matchesStory = requiredKeywords.any { kw ->
            val normKw = normalizeForKidsMatch(kw)
            containsWholePhrase(normTitle, normKw)
        }
        return matchesStory
    }

    private fun extractFallbackStoryTokens(title: String): List<String> {
        val stop = setOf("de", "da", "do", "das", "dos", "e", "o", "a", "os", "as", "em", "na", "no", "sobre", "para", "com", "parabola", "historia")
        return normalizeForKidsMatch(title).split(" ").filter { it.length >= 4 && it !in stop }
    }

    private fun containsWholePhrase(haystack: String, phrase: String): Boolean {
        if (phrase.isBlank()) return false
        return (" $haystack ").contains(" $phrase ")
    }

    /**
     * Busca no YouTube exclusivamente animações em 3D que correspondam exatamente à história bíblica,
     * rejeitando vídeos 2D ou fora do tema.
     */
    private fun searchStrict3dKidsVideo(story: KidsBibleStory): YouTubeVideoItem? {
        val searchPhrase = kidsStorySearchPhrases[story.id] ?: story.title
        val queries = listOf(
            "$searchPhrase animacao 3d biblia infantil portugues -2d",
            "$searchPhrase historia biblica 3d pixar portugues -2d",
            "$searchPhrase desenho 3d portugues -2d",
            "$searchPhrase superbook portugues -2d"
        )

        for (q in queries) {
            try {
                val encoded = URLEncoder.encode(q, "UTF-8")
                val req = Request.Builder()
                    .url("https://www.youtube.com/results?search_query=$encoded")
                    .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0.0.0 Safari/537.36")
                    .header("Accept-Language", "pt-BR,pt;q=0.9")
                    .header("Cookie", "CONSENT=YES+cb.20210720-07-p0.pt-BR+FX+410; SOCS=CAESHAgBEhJnd3NfMjAyMzA4MTAtMF9SQzIaB3B0LUJSIAEaBgiA_LyaBg")
                    .build()

                client.newCall(req).execute().use { resp ->
                    if (!resp.isSuccessful) return@use
                    val html = resp.body?.string().orEmpty()
                    val renderers = extractYouTubeRenderers(html)

                    var bestStrict3d: ParsedYtRenderer? = null
                    var bestScore = Int.MIN_VALUE

                    for (item in renderers) {
                        if (!isKidsVideoMatchAndStrict3d(story.id, story.title, item.title, item.channelName)) {
                            continue
                        }

                        val lower = normalizeForKidsMatch("${item.title} ${item.channelName.orEmpty()}")
                        var score = 0
                        if (lower.contains("3d")) score += 20
                        if (lower.contains("animacao 3d") || lower.contains("desenho 3d")) score += 12
                        if (lower.contains("superlivro")) score += 14
                        if (lower.contains("portugues") || lower.contains("dublado")) score += 8
                        if (lower.contains("infantil") || lower.contains("crianca") || lower.contains("biblia")) score += 6
                        if (lower.contains("shorts")) score -= 12

                        if (score > bestScore) {
                            bestScore = score
                            bestStrict3d = item
                        }
                    }

                    if (bestStrict3d != null) {
                        return YouTubeVideoItem(
                            id = "yt3d_${bestStrict3d.videoId}",
                            title = bestStrict3d.title,
                            channelName = bestStrict3d.channelName ?: "Animação 3D • YouTube",
                            durationBadge = "Animação 3D",
                            watchUrl = "https://www.youtube.com/watch?v=${bestStrict3d.videoId}",
                            thumbnailUrl = "https://i.ytimg.com/vi/${bestStrict3d.videoId}/hqdefault.jpg",
                            category = "Animação 3D"
                        )
                    }
                }
            } catch (_: Exception) {
                // Tenta próxima busca 3D
            }
        }

        return searchBingForStrict3dKidsYouTube(story, searchPhrase)
    }

    private fun searchBingForStrict3dKidsYouTube(story: KidsBibleStory, searchPhrase: String): YouTubeVideoItem? {
        return try {
            val encoded = URLEncoder.encode("$searchPhrase animacao 3d biblia infantil portugues youtube", "UTF-8")
            val req = Request.Builder()
                .url("https://www.bing.com/videos/search?q=$encoded&mkt=pt-BR")
                .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0.0.0 Safari/537.36")
                .header("Accept-Language", "pt-BR,pt;q=0.9")
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return null
                val html = resp.body?.string().orEmpty()
                    .replace("\\u0026", "&")
                    .replace("\\/", "/")
                    .replace("&quot;", "\"")

                val blocks = html.split("vrhdata").drop(1).take(16)
                val ytRegex = Regex("""https?://(?:www\.|m\.)?youtube\.com/watch\?v=([A-Za-z0-9_-]{11})""")
                val titleRegex = Regex("""\"(?:tl|tit|t)\":\"([^\"]{4,140})\"""")

                for (block in blocks) {
                    val segment = block.take(1800)
                    val vid = ytRegex.find(segment)?.groupValues?.getOrNull(1) ?: continue
                    val title = titleRegex.find(segment)?.groupValues?.getOrNull(1).orEmpty()
                    if (isKidsVideoMatchAndStrict3d(story.id, story.title, title, null)) {
                        return YouTubeVideoItem(
                            id = "yt3d_$vid",
                            title = title,
                            channelName = "Animação 3D • YouTube",
                            durationBadge = "Animação 3D",
                            watchUrl = "https://www.youtube.com/watch?v=$vid",
                            thumbnailUrl = "https://i.ytimg.com/vi/$vid/hqdefault.jpg",
                            category = "Animação 3D"
                        )
                    }
                }
                null
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun searchBingForYouTubeVideo(
        query: String,
        durationLabel: String,
        channelOverride: String?
    ): YouTubeVideoItem? {
        return try {
            val encoded = URLEncoder.encode(query, "UTF-8")
            val req = Request.Builder()
                .url("https://www.bing.com/videos/search?q=$encoded&mkt=pt-BR")
                .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0.0.0 Safari/537.36")
                .header("Accept-Language", "pt-BR,pt;q=0.9")
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return null
                val html = resp.body?.string().orEmpty()
                    .replace("\\u0026", "&")
                    .replace("\\/", "/")
                val watchRegex = Regex("""https?://(?:www\.|m\.)?youtube\.com/watch\?v=([A-Za-z0-9_-]{11})""")
                val shortRegex = Regex("""https?://youtu\.be/([A-Za-z0-9_-]{11})""")
                val videoId = (watchRegex.findAll(html).map { it.groupValues[1] } +
                    shortRegex.findAll(html).map { it.groupValues[1] })
                    .firstOrNull() ?: return null
                YouTubeVideoItem(
                    id = "yt_$videoId",
                    title = query.substringBefore(" site:"),
                    channelName = channelOverride ?: "YouTube",
                    durationBadge = durationLabel,
                    watchUrl = "https://www.youtube.com/watch?v=$videoId",
                    thumbnailUrl = "https://i.ytimg.com/vi/$videoId/hqdefault.jpg",
                    category = durationLabel
                )
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun kidsStory3d(
        id: String,
        sectionTitle: String,
        title: String,
        testament: BibleTestament,
        reference: String,
        summary: String,
        youtubeSearchUrl: String,
        verifiedYouTubeId: String
    ): KidsBibleStory = KidsBibleStory(
        id = id,
        sectionTitle = sectionTitle,
        title = title,
        testament = testament,
        reference = reference,
        summary = summary,
        youtubeSearchUrl = youtubeSearchUrl,
        directVideoUrl = "https://www.youtube.com/watch?v=$verifiedYouTubeId",
        thumbnailUrl = "https://i.ytimg.com/vi/$verifiedYouTubeId/hqdefault.jpg"
    )

    // =========================================================================
    // BÍBLIA INFANTIL (36 histórias exclusivamente em animações 3D no YouTube)
    // =========================================================================
    val kidsBibleStories: List<KidsBibleStory> = listOf(
        // 1. Antigo Testamento (Criação e Patriarcas)
        kidsStory3d("kb_1", "1. Antigo Testamento — Criação e Patriarcas", "A Criação do Mundo", BibleTestament.OLD, "Gênesis 1–2", "Deus criando o céu, a terra, os animais, Adão e Eva, e o cuidado com a natureza.", "https://www.youtube.com/results?search_query=a+criacao+do+mundo+animacao+3d+biblia+infantil+portugues+-2d", "Iiwo-ZK3za8"),
        kidsStory3d("kb_2", "1. Antigo Testamento — Criação e Patriarcas", "A Arca de Noé", BibleTestament.OLD, "Gênesis 6–9", "A obediência de Noé, a construção da arca, os animais entrando aos pares, o dilúvio e o arco-íris como sinal da aliança de Deus.", "https://www.youtube.com/results?search_query=a+arca+de+noe+animacao+3d+biblia+infantil+portugues+-2d", "aBpg8V2604w"),
        kidsStory3d("kb_3", "1. Antigo Testamento — Criação e Patriarcas", "A Torre de Babel", BibleTestament.OLD, "Gênesis 11", "A importância da humildade e a origem das diferentes línguas.", "https://www.youtube.com/results?search_query=a+torre+de+babel+animacao+3d+biblia+infantil+portugues+-2d", "QUSeLfDEh8g"),
        kidsStory3d("kb_4", "1. Antigo Testamento — Criação e Patriarcas", "Abraão e Sara", BibleTestament.OLD, "Gênesis 12–21", "A chamada de Deus para deixar sua terra, a confiança nas promessas divinas e o nascimento de Isaque.", "https://www.youtube.com/results?search_query=historia+de+abraao+e+sara+animacao+3d+biblia+infantil+portugues+-2d", "BHuFL0U_V-c"),
        kidsStory3d("kb_5", "1. Antigo Testamento — Criação e Patriarcas", "José do Egito", BibleTestament.OLD, "Gênesis 37–45", "A túnica colorida, a inveja dos irmãos, a interpretação dos sonhos do Faraó, o perdão e a reconciliação da família.", "https://www.youtube.com/results?search_query=jose+do+egito+animacao+3d+biblia+infantil+portugues+-2d", "ReluCyWF-3Q"),

        // 2. Antigo Testamento (Libertação, Juízes e Reis)
        kidsStory3d("kb_6", "2. Antigo Testamento — Libertação, Juízes e Reis", "Moisés e o Êxodo", BibleTestament.OLD, "Êxodo 1–20", "O bebê salvo nas águas do rio Nilo, a sarça ardente, a libertação do povo escravizado, a travessia do Mar Vermelho e os Dez Mandamentos no Monte Sinai.", "https://www.youtube.com/results?search_query=moises+e+o+exodo+mar+vermelho+animacao+3d+biblia+infantil+portugues+-2d", "pVDIr8Xb5aY"),
        kidsStory3d("kb_7", "2. Antigo Testamento — Libertação, Juízes e Reis", "Josué e as Muralhas de Jericó", BibleTestament.OLD, "Josué 6", "A fé e a obediência do povo ao caminhar ao redor da cidade até as muralhas caírem.", "https://www.youtube.com/results?search_query=josue+e+as+muralhas+de+jerico+animacao+3d+biblia+infantil+portugues+-2d", "JAvVazkRDZM"),
        kidsStory3d("kb_8", "2. Antigo Testamento — Libertação, Juízes e Reis", "Gideão", BibleTestament.OLD, "Juízes 6–7", "Como Deus escolhe os pequenos e humildes para vencer grandes batalhas.", "https://www.youtube.com/results?search_query=historia+de+gideao+animacao+3d+biblia+infantil+portugues+-2d", "CS_2kE7kgtQ"),
        kidsStory3d("kb_9", "2. Antigo Testamento — Libertação, Juízes e Reis", "Sansão", BibleTestament.OLD, "Juízes 13–16", "A força dada por Deus e as consequências de suas escolhas.", "https://www.youtube.com/results?search_query=historia+de+sansao+animacao+3d+biblia+infantil+portugues+-2d", "KjmxtH3YIbE"),
        kidsStory3d("kb_10", "2. Antigo Testamento — Libertação, Juízes e Reis", "Rute e Noemi", BibleTestament.OLD, "Rute 1–4", "Uma história sobre amizade, lealdade familiar e cuidado mútuo.", "https://www.youtube.com/results?search_query=rute+e+noemi+animacao+3d+biblia+infantil+portugues+-2d", "ErJ1F0bKc4o"),
        kidsStory3d("kb_11", "2. Antigo Testamento — Libertação, Juízes e Reis", "O Menino Samuel", BibleTestament.OLD, "1 Samuel 3", "O chamado de Deus durante a noite no templo (\"Fala, Senhor, que o teu servo escuta\").", "https://www.youtube.com/results?search_query=o+menino+samuel+chamado+de+deus+animacao+3d+biblia+infantil+portugues+-2d", "pDKUcYFsUD8"),
        kidsStory3d("kb_12", "2. Antigo Testamento — Libertação, Juízes e Reis", "Davi e Golias", BibleTestament.OLD, "1 Samuel 17", "O jovem pastor que vence o gigante filisteu confiando em Deus, não na força física, e depois se torna rei.", "https://www.youtube.com/results?search_query=davi+e+golias+animacao+3d+biblia+infantil+portugues+-2d", "Mo8S1PLblC8"),
        kidsStory3d("kb_13", "2. Antigo Testamento — Libertação, Juízes e Reis", "A Sabedoria do Rei Salomão", BibleTestament.OLD, "1 Reis 3–6", "O pedido de sabedoria para governar com justiça e a construção do Templo de Jerusalém.", "https://www.youtube.com/results?search_query=rei+salomao+sabedoria+animacao+3d+biblia+infantil+portugues+-2d", "UXg4Ew4z6Rw"),

        // 3. Antigo Testamento (Profetas e Coragem)
        kidsStory3d("kb_14", "3. Antigo Testamento — Profetas e Coragem", "O Profeta Elias", BibleTestament.OLD, "1 Reis 17–18", "Os milagres no tempo da seca e a confiança em Deus no Monte Carmelo.", "https://www.youtube.com/results?search_query=profeta+elias+animacao+3d+biblia+infantil+portugues+-2d", "31vDi_OMqIQ"),
        kidsStory3d("kb_15", "3. Antigo Testamento — Profetas e Coragem", "Daniel na Cova dos Leões", BibleTestament.OLD, "Daniel 6", "A fidelidade à oração mesmo quando proibida e a proteção de Deus diante dos leões.", "https://www.youtube.com/results?search_query=daniel+na+cova+dos+leoes+animacao+3d+biblia+infantil+portugues+-2d", "DeKCAmaXBb0"),
        kidsStory3d("kb_16", "3. Antigo Testamento — Profetas e Coragem", "Sadraque, Mesaque e Abednego na Fornalha", BibleTestament.OLD, "Daniel 3", "A coragem de não adorar ídolos e o livramento no fogo.", "https://www.youtube.com/results?search_query=sadraque+mesaque+e+abednego+fornalha+animacao+3d+biblia+infantil+portugues+-2d", "0TXyIUkdHcE"),
        kidsStory3d("kb_17", "3. Antigo Testamento — Profetas e Coragem", "Jonas e o Grande Peixe", BibleTestament.OLD, "Jonas 1–4", "A tentativa de fugir da missão de Deus, o tempo dentro do grande peixe, o arrependimento e a pregação em Nínive.", "https://www.youtube.com/results?search_query=jonas+e+o+grande+peixe+animacao+3d+biblia+infantil+portugues+-2d", "29qR9vGckgA"),
        kidsStory3d("kb_18", "3. Antigo Testamento — Profetas e Coragem", "A Rainha Ester", BibleTestament.OLD, "Ester 1–9", "A coragem de defender e salvar o seu povo diante do rei.", "https://www.youtube.com/results?search_query=rainha+ester+animacao+3d+biblia+infantil+portugues+-2d", "gBYLl-mjaDc"),

        // 4. Novo Testamento (Infância e Início da Vida de Jesus)
        kidsStory3d("kb_19", "4. Novo Testamento — Infância e Início da Vida de Jesus", "A Anunciação e o Nascimento de Jesus", BibleTestament.NEW, "Lucas 1–2; Mateus 2", "O anjo Gabriel visitando Maria e José, a viagem a Belém, o nascimento na manjedoura, a visita dos pastores e dos Três Reis Magos.", "https://www.youtube.com/results?search_query=anunciacao+e+nascimento+de+jesus+animacao+3d+biblia+infantil+portugues+-2d", "BVZZX2CruvE"),
        kidsStory3d("kb_20", "4. Novo Testamento — Infância e Início da Vida de Jesus", "O Menino Jesus no Templo", BibleTestament.NEW, "Lucas 2,41-52", "Aos 12 anos, conversando com os doutores da Lei em Jerusalém.", "https://www.youtube.com/results?search_query=menino+jesus+no+templo+animacao+3d+biblia+infantil+portugues+-2d", "88wjstU_oxU"),
        kidsStory3d("kb_21", "4. Novo Testamento — Infância e Início da Vida de Jesus", "O Batismo de Jesus", BibleTestament.NEW, "Mateus 3,13-17", "João Batista batizando Jesus no Rio Jordão e a manifestação do Espírito Santo como pomba.", "https://www.youtube.com/results?search_query=batismo+de+jesus+animacao+3d+biblia+infantil+portugues+-2d", "-petJM8mEKI"),
        kidsStory3d("kb_22", "4. Novo Testamento — Infância e Início da Vida de Jesus", "A Escolha dos Doze Apóstolos", BibleTestament.NEW, "Lucas 5,1-11; Marcos 3,13-19", "Jesus chamando os pescadores (Pedro, André, Tiago e João) para serem \"pescadores de homens\".", "https://www.youtube.com/results?search_query=escolha+dos+doze+apostolos+pescadores+de+homens+animacao+3d+biblia+infantil+portugues+-2d", "pBjYA7mwnmM"),

        // 5. Novo Testamento (Milagres e Parábolas de Jesus)
        kidsStory3d("kb_23", "5. Novo Testamento — Milagres e Parábolas de Jesus", "As Bodas de Caná", BibleTestament.NEW, "João 2,1-12", "O primeiro milagre de Jesus, transformando água em vinho a pedido de Maria.", "https://www.youtube.com/results?search_query=bodas+de+cana+primeiro+milagre+jesus+animacao+3d+biblia+infantil+portugues+-2d", "zGpeheBhSDQ"),
        kidsStory3d("kb_24", "5. Novo Testamento — Milagres e Parábolas de Jesus", "A Multiplicação dos Pães e Peixes", BibleTestament.NEW, "João 6,1-15", "Um menino partilha seu lanche e Jesus alimenta uma multidão.", "https://www.youtube.com/results?search_query=multiplicacao+dos+paes+e+peixes+animacao+3d+biblia+infantil+portugues+-2d", "_WTWnc6HgQA"),
        kidsStory3d("kb_25", "5. Novo Testamento — Milagres e Parábolas de Jesus", "Jesus Acalma a Tempestade e Anda sobre as Águas", BibleTestament.NEW, "Marcos 4,35-41; Mateus 14,22-33", "A confiança em Jesus nos momentos de medo (incluindo Pedro caminhando sobre as águas).", "https://www.youtube.com/results?search_query=jesus+acalma+a+tempestade+anda+sobre+as+aguas+animacao+3d+biblia+infantil+portugues+-2d", "elhnIBF-ru4"),
        kidsStory3d("kb_26", "5. Novo Testamento — Milagres e Parábolas de Jesus", "A Cura do Cego Bartimeu e do Paralítico descido pelo Telhado", BibleTestament.NEW, "Marcos 2,1-12; Marcos 10,46-52", "Histórias sobre fé, persistência e amizade.", "https://www.youtube.com/results?search_query=cura+cego+bartimeu+e+paralitico+telhado+animacao+3d+biblia+infantil+portugues+-2d", "bYT2FNbQLdw"),
        kidsStory3d("kb_27", "5. Novo Testamento — Milagres e Parábolas de Jesus", "Zaqueu, o Cobrador de Impostos", BibleTestament.NEW, "Lucas 19,1-10", "O homem baixo que sobe numa árvore para ver Jesus e muda de vida ao recebê-lo em casa.", "https://www.youtube.com/results?search_query=zaqueu+cobrador+de+impostos+animacao+3d+biblia+infantil+portugues+-2d", "QMHr7439MLw"),
        kidsStory3d("kb_28", "5. Novo Testamento — Milagres e Parábolas de Jesus", "Parábola do Bom Samaritano", BibleTestament.NEW, "Lucas 10,25-37", "O ensinamento sobre ajudar qualquer pessoa que precise, sem preconceitos.", "https://www.youtube.com/results?search_query=parabola+do+bom+samaritano+animacao+3d+biblia+infantil+portugues+-2d", "8InPtX5PKGw"),
        kidsStory3d("kb_29", "5. Novo Testamento — Milagres e Parábolas de Jesus", "Parábola da Ovelha Perdida", BibleTestament.NEW, "Lucas 15,1-7", "O cuidado do Bom Pastor que vai atrás de cada ovelha que se perde.", "https://www.youtube.com/results?search_query=parabola+da+ovelha+perdida+animacao+3d+biblia+infantil+portugues+-2d", "sNIY1-nSowk"),
        kidsStory3d("kb_30", "5. Novo Testamento — Milagres e Parábolas de Jesus", "Parábola do Filho Pródigo", BibleTestament.NEW, "Lucas 15,11-32", "O amor incondicional e o perdão do Pai quando o filho arrependido volta para casa.", "https://www.youtube.com/results?search_query=parabola+do+filho+prodigo+animacao+3d+biblia+infantil+portugues+-2d", "PLSv9U9vYS4"),
        kidsStory3d("kb_31", "5. Novo Testamento — Milagres e Parábolas de Jesus", "Parábola do Semeador e da Casa Construída sobre a Rocha", BibleTestament.NEW, "Mateus 13,1-23; Mateus 7,24-27", "A importância de ouvir e praticar os ensinamentos de Jesus.", "https://www.youtube.com/results?search_query=parabola+do+semeador+e+casa+sobre+a+rocha+animacao+3d+biblia+infantil+portugues+-2d", "De7UF29Ptw0"),

        // 6. Novo Testamento (Páscoa e Igreja Primitiva)
        kidsStory3d("kb_32", "6. Novo Testamento — Páscoa e Igreja Primitiva", "A Entrada Triunfal em Jerusalém (Domingo de Ramos)", BibleTestament.NEW, "Mateus 21,1-11", "Jesus entrando montado num jumentinho enquanto o povo acena com ramos.", "https://www.youtube.com/results?search_query=domingo+de+ramos+entrada+triunfal+jerusalem+animacao+3d+biblia+infantil+portugues+-2d", "PCVxLsHImqM"),
        kidsStory3d("kb_33", "6. Novo Testamento — Páscoa e Igreja Primitiva", "A Última Ceia", BibleTestament.NEW, "Lucas 22,14-20; João 13,1-17", "O lava-pés (ensinamento sobre servir aos outros) e a instituição da Eucaristia.", "https://www.youtube.com/results?search_query=ultima+ceia+lava+pes+animacao+3d+biblia+infantil+portugues+-2d", "R_AlXm0jJPI"),
        kidsStory3d("kb_34", "6. Novo Testamento — Páscoa e Igreja Primitiva", "A Ressurreição de Jesus", BibleTestament.NEW, "Mateus 28,1-10", "O túmulo vazio no domingo de Páscoa, o anúncio dos anjos e Jesus aparecendo aos discípulos.", "https://www.youtube.com/results?search_query=ressurreicao+de+jesus+pascoa+animacao+3d+biblia+infantil+portugues+-2d", "UEBS3WtbbBo"),
        kidsStory3d("kb_35", "6. Novo Testamento — Páscoa e Igreja Primitiva", "Pentecostes", BibleTestament.NEW, "Atos 2,1-13", "A vinda do Espírito Santo sobre Maria e os Apóstolos em forma de línguas de fogo.", "https://www.youtube.com/results?search_query=pentecostes+espirito+santo+animacao+3d+biblia+infantil+portugues+-2d", "xMESVeGfGZA"),
        kidsStory3d("kb_36", "6. Novo Testamento — Páscoa e Igreja Primitiva", "A Conversão de São Paulo", BibleTestament.NEW, "Atos 9,1-19", "A luz no caminho de Damasco que transforma Saulo em um grande missionário.", "https://www.youtube.com/results?search_query=conversao+de+sao+paulo+animacao+3d+biblia+infantil+portugues+-2d", "Jrbs6dv63OM")
    )

    suspend fun resolveKidsVideo(story: KidsBibleStory): KidsBibleStory = withContext(Dispatchers.IO) {
        if (!story.directVideoUrl.isNullOrBlank()) return@withContext story
        val resolved = searchStrict3dKidsVideo(story)
        if (resolved != null) {
            story.copy(
                directVideoUrl = resolved.watchUrl,
                thumbnailUrl = resolved.thumbnailUrl
            )
        } else {
            story
        }
    }

    // =========================================================================
    // CALENDÁRIO LITÚRGICO COM COR DE CADA DIA + DOMINGOS E DIAS DE PRECEITO
    // =========================================================================
    fun getLiturgicalInfoForDate(cal: Calendar): Pair<LiturgicalColor, String> {
        val easter = computeEasterDate(cal.get(Calendar.YEAR))
        return resolveLiturgicalColorAndName(cal, easter)
    }

    fun isHolyDayOfObligation(cal: Calendar): Boolean {
        val month = cal.get(Calendar.MONTH) + 1
        val day = cal.get(Calendar.DAY_OF_MONTH)
        val dayOfYear = cal.get(Calendar.DAY_OF_YEAR)
        val easter = computeEasterDate(cal.get(Calendar.YEAR))
        val diffEaster = dayOfYear - easter.get(Calendar.DAY_OF_YEAR)

        if (cal.get(Calendar.DAY_OF_WEEK) == Calendar.SUNDAY) return true
        if (month == 1 && day == 1) return true   // Santa Maria, Mãe de Deus
        if (diffEaster == 60) return true         // Corpus Christi
        if (month == 12 && day == 8) return true  // Imaculada Conceição
        if (month == 12 && day == 25) return true // Natal do Senhor
        return false
    }

    fun getSundaysAndPreceitoForMonth(year: Int, month1To12: Int): List<LiturgicalCalendarDay> {
        val allDays = getMonthLiturgicalCalendar(year, month1To12)
        val cal = Calendar.getInstance()
        return allDays.filter { day ->
            cal.set(year, month1To12 - 1, day.dayOfMonth)
            isHolyDayOfObligation(cal)
        }
    }

    fun getMonthLiturgicalCalendar(year: Int, month1To12: Int): List<LiturgicalCalendarDay> {
        val cal = Calendar.getInstance().apply {
            set(year, month1To12 - 1, 1)
        }
        val todayCal = Calendar.getInstance()
        val daysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
        val easter = computeEasterDate(year)
        val result = mutableListOf<LiturgicalCalendarDay>()

        for (day in 1..daysInMonth) {
            cal.set(year, month1To12 - 1, day)
            val dateIso = String.format(Locale.US, "%04d-%02d-%02d", year, month1To12, day)
            val isToday = todayCal.get(Calendar.YEAR) == year &&
                (todayCal.get(Calendar.MONTH) + 1) == month1To12 &&
                todayCal.get(Calendar.DAY_OF_MONTH) == day
            val isSunday = cal.get(Calendar.DAY_OF_WEEK) == Calendar.SUNDAY
            val (color, name) = resolveLiturgicalColorAndName(cal, easter)
            result.add(
                LiturgicalCalendarDay(
                    dateIso = dateIso,
                    dayOfMonth = day,
                    color = color,
                    celebrationName = name,
                    isSunday = isSunday,
                    isToday = isToday
                )
            )
        }
        return result
    }

    private fun resolveLiturgicalColorAndName(cal: Calendar, easter: Calendar): Pair<LiturgicalColor, String> {
        val year = cal.get(Calendar.YEAR)
        val month = cal.get(Calendar.MONTH) + 1
        val day = cal.get(Calendar.DAY_OF_MONTH)
        val dayOfYear = cal.get(Calendar.DAY_OF_YEAR)
        val easterDayOfYear = easter.get(Calendar.DAY_OF_YEAR)
        val diffEaster = dayOfYear - easterDayOfYear

        // Solenidades fixas principais
        when (month to day) {
            (1 to 1) -> return LiturgicalColor.WHITE to "Santa Maria, Mãe de Deus"
            (3 to 19) -> return LiturgicalColor.WHITE to "São José, Esposo de Maria"
            (3 to 25) -> return LiturgicalColor.WHITE to "Anunciação do Senhor"
            (6 to 24) -> return LiturgicalColor.WHITE to "Natividade de São João Batista"
            (6 to 29) -> return LiturgicalColor.RED to "São Pedro e São Paulo"
            (8 to 15) -> return LiturgicalColor.WHITE to "Assunção de Nossa Senhora"
            (10 to 12) -> return LiturgicalColor.WHITE to "Nossa Senhora Aparecida"
            (11 to 1) -> return LiturgicalColor.WHITE to "Todos os Santos"
            (11 to 2) -> return LiturgicalColor.PURPLE to "Fiéis Defuntos"
            (12 to 8) -> return LiturgicalColor.WHITE to "Imaculada Conceição"
            (12 to 25) -> return LiturgicalColor.WHITE to "Natal do Senhor"
        }

        // Ciclo Pascal / Quaresmal
        when {
            diffEaster == -46 -> return LiturgicalColor.PURPLE to "Quarta-feira de Cinzas"
            diffEaster in -45..-8 -> {
                val sunday3Lent = diffEaster == -21
                return if (sunday3Lent) LiturgicalColor.ROSE to "Domingo Laetare (Quaresma)"
                else LiturgicalColor.PURPLE to "Tempo da Quaresma"
            }
            diffEaster == -7 -> return LiturgicalColor.RED to "Domingo de Ramos"
            diffEaster in -6..-4 -> return LiturgicalColor.PURPLE to "Semana Santa"
            diffEaster == -3 -> return LiturgicalColor.WHITE to "Quinta-feira Santa"
            diffEaster == -2 -> return LiturgicalColor.RED to "Sexta-feira da Paixão"
            diffEaster == -1 -> return LiturgicalColor.WHITE to "Sábado Santo / Vigília Pascal"
            diffEaster == 0 -> return LiturgicalColor.WHITE to "Domingo de Páscoa"
            diffEaster in 1..48 -> return LiturgicalColor.WHITE to "Tempo Pascal"
            diffEaster == 49 -> return LiturgicalColor.RED to "Domingo de Pentecostes"
            diffEaster == 56 -> return LiturgicalColor.WHITE to "Santíssima Trindade"
            diffEaster == 60 -> return LiturgicalColor.WHITE to "Corpus Christi"
        }

        // Advento (4 domingos antes de 25/12) e Natal
        if (month == 12 && day >= 25 || (month == 1 && day <= 11)) {
            return LiturgicalColor.WHITE to "Tempo do Natal"
        }
        val christmas = Calendar.getInstance().apply { set(year, Calendar.DECEMBER, 25) }
        val christmasDow = christmas.get(Calendar.DAY_OF_WEEK)
        val daysToFirstAdventSunday = 21 + if (christmasDow == Calendar.SUNDAY) 7 else (christmasDow - Calendar.SUNDAY)
        val adventStartDoy = christmas.get(Calendar.DAY_OF_YEAR) - daysToFirstAdventSunday
        if (dayOfYear in adventStartDoy until christmas.get(Calendar.DAY_OF_YEAR)) {
            val isGaudete = dayOfYear == adventStartDoy + 14
            return if (isGaudete) LiturgicalColor.ROSE to "Domingo Gaudete (Advento)"
            else LiturgicalColor.PURPLE to "Tempo do Advento"
        }

        val isSunday = cal.get(Calendar.DAY_OF_WEEK) == Calendar.SUNDAY
        return LiturgicalColor.GREEN to if (isSunday) "Domingo do Tempo Comum" else "Tempo Comum"
    }

    private fun computeEasterDate(year: Int): Calendar {
        val a = year % 19
        val b = year / 100
        val c = year % 100
        val d = b / 4
        val e = b % 4
        val f = (b + 8) / 25
        val g = (b - f + 1) / 3
        val h = (19 * a + b - d - g + 15) % 30
        val i = c / 4
        val k = c % 4
        val l = (32 + 2 * e + 2 * i - h - k) % 7
        val m = (a + 11 * h + 22 * l) / 451
        val month = (h + l - 7 * m + 114) / 31
        val day = ((h + l - 7 * m + 114) % 31) + 1
        return Calendar.getInstance().apply { set(year, month - 1, day) }
    }
}
