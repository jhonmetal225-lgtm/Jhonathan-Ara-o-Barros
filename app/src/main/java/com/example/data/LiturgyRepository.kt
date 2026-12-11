package com.example.data

import com.example.model.DailyLiturgy
import com.example.model.LiturgicalColor
import com.example.model.LiturgyReading
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.concurrent.TimeUnit

class LiturgyRepository {

    private val client = OkHttpClient.Builder()
        .connectTimeout(8, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .build()

    suspend fun getLiturgyForDate(calendar: Calendar): DailyLiturgy = withContext(Dispatchers.IO) {
        val day = calendar.get(Calendar.DAY_OF_MONTH)
        val month = calendar.get(Calendar.MONTH) + 1
        val year = calendar.get(Calendar.YEAR)

        val dateIso = String.format(Locale.US, "%04d-%02d-%02d", year, month, day)
        val formattedDate = SimpleDateFormat("EEEE, dd 'de' MMMM 'de' yyyy", Locale("pt", "BR"))
            .format(calendar.time)
            .replaceFirstChar { it.uppercase() }

        val online = fetchFromApi(day, month, year, dateIso, formattedDate)
        online ?: buildOfflineLiturgy(calendar, dateIso, formattedDate)
    }

    private fun fetchFromApi(
        day: Int,
        month: Int,
        year: Int,
        dateIso: String,
        formattedDate: String
    ): DailyLiturgy? {
        val url = String.format(Locale.US, "https://liturgia.up.railway.app/v2/?dia=%02d&mes=%02d&ano=%04d", day, month, year)
        return try {
            val request = Request.Builder()
                .url(url)
                .header("Accept", "application/json")
                .header("User-Agent", "VigiliaAndroid/1.34")
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return null
                val body = response.body?.string() ?: return null
                parseLiturgyJson(body, dateIso, formattedDate)
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun parseLiturgyJson(
        jsonRaw: String,
        dateIso: String,
        formattedDate: String
    ): DailyLiturgy? {
        return try {
            val root = JSONObject(jsonRaw)
            val celebration = root.optString("liturgia").ifBlank { "Liturgia Diária" }
            val color = parseColor(root.optString("cor"))

            val oracoes = root.optJSONObject("oracoes")
            val coleta = oracoes?.optString("coleta")?.takeIf { it.isNotBlank() }
                ?: root.optString("dia").takeIf { it.isNotBlank() }
            val antifonas = root.optJSONObject("antifonas")
            val entrada = antifonas?.optString("entrada")?.takeIf { it.isNotBlank() }

            val leiturasObj = root.optJSONObject("leituras")
            val readings = mutableListOf<LiturgyReading>()

            if (leiturasObj != null) {
                extractReading(leiturasObj, "primeiraLeitura", "primeira", "1ª Leitura")?.let(readings::add)
                extractPsalm(leiturasObj)?.let(readings::add)
                extractReading(leiturasObj, "segundaLeitura", "segunda", "2ª Leitura")?.let(readings::add)
                extractReading(leiturasObj, "evangelho", "evangelho", "Evangelho")?.let(readings::add)
            } else {
                // Suporte ao formato v1 na raiz
                extractReading(root, "primeiraLeitura", "primeira", "1ª Leitura")?.let(readings::add)
                extractPsalm(root)?.let(readings::add)
                extractReading(root, "segundaLeitura", "segunda", "2ª Leitura")?.let(readings::add)
                extractReading(root, "evangelho", "evangelho", "Evangelho")?.let(readings::add)
            }

            if (readings.isEmpty()) return null

            DailyLiturgy(
                dateIso = dateIso,
                formattedDate = formattedDate,
                celebrationTitle = celebration,
                liturgicalColor = color,
                entranceAntiphon = entrada,
                collectPrayer = coleta,
                readings = readings,
                isOnlineSource = true
            )
        } catch (_: Exception) {
            null
        }
    }

    private fun extractReading(
        container: JSONObject,
        key: String,
        id: String,
        defaultLabel: String
    ): LiturgyReading? {
        val raw = container.opt(key) ?: return null
        val obj = when (raw) {
            is JSONArray -> if (raw.length() > 0) raw.optJSONObject(0) else null
            is JSONObject -> raw
            else -> null
        } ?: return null

        val texto = cleanText(obj.optString("texto"))
        if (texto.isBlank()) return null

        val ref = cleanText(obj.optString("referencia"))
        val titulo = cleanText(obj.optString("titulo"))

        return LiturgyReading(
            id = id,
            label = defaultLabel,
            reference = ref,
            title = titulo,
            text = texto
        )
    }

    private fun extractPsalm(container: JSONObject): LiturgyReading? {
        val raw = container.opt("salmo") ?: return null
        val obj = when (raw) {
            is JSONArray -> if (raw.length() > 0) raw.optJSONObject(0) else null
            is JSONObject -> raw
            else -> null
        } ?: return null

        val texto = cleanText(obj.optString("texto"))
        if (texto.isBlank()) return null

        val ref = cleanText(obj.optString("referencia"))
        val refrao = cleanText(obj.optString("refrao"))

        return LiturgyReading(
            id = "salmo",
            label = "Salmo Responsorial",
            reference = ref,
            title = "Salmo do Dia",
            text = texto,
            psalmResponse = refrao.takeIf { it.isNotBlank() }
        )
    }

    internal fun cleanText(raw: String): String {
        val unescaped = raw
            .replace("\\r\\n", "\n")
            .replace("\\n", "\n")
            .replace(Regex("<br\\s*/?>", RegexOption.IGNORE_CASE), "\n")
            .replace(Regex("</p>", RegexOption.IGNORE_CASE), "\n\n")
            .replace(Regex("<[^>]*>"), "")
            .replace("&nbsp;", " ")
            .replace("&quot;", "\"")
            .replace("&amp;", "&")

        val spaced = unescaped
            // Corrige números de versículos colados nas palavras (ex: "13Eu" -> "13 Eu")
            .replace(Regex("""(^|[\s\n“"'(])(\d{1,3})([A-Za-zÀ-ÿ])"""), "$1$2 $3")
            .replace(Regex("""([.!?;:])(\d{1,3})\s*([A-Za-zÀ-ÿ])"""), "$1 $2 $3")

        return spaced.lines()
            .joinToString("\n") { line -> line.replace(Regex("[ \t]+"), " ").trim() }
            .replace(Regex("\n{3,}"), "\n\n")
            .trim()
    }

    private fun parseColor(raw: String): LiturgicalColor {
        val lower = raw.lowercase(Locale("pt", "BR"))
        return when {
            lower.contains("branc") -> LiturgicalColor.WHITE
            lower.contains("rox") -> LiturgicalColor.PURPLE
            lower.contains("vermelh") -> LiturgicalColor.RED
            lower.contains("ros") -> LiturgicalColor.ROSE
            else -> LiturgicalColor.GREEN
        }
    }

    private fun buildOfflineLiturgy(
        calendar: Calendar,
        dateIso: String,
        formattedDate: String
    ): DailyLiturgy {
        val month = calendar.get(Calendar.MONTH) + 1
        val dayOfWeek = calendar.get(Calendar.DAY_OF_WEEK)
        val dayOfYear = calendar.get(Calendar.DAY_OF_YEAR)

        val isAdvent = month == 12 && calendar.get(Calendar.DAY_OF_MONTH) < 25
        val isChristmas = month == 12 && calendar.get(Calendar.DAY_OF_MONTH) >= 25 || month == 1 && calendar.get(Calendar.DAY_OF_MONTH) <= 10
        val color = when {
            isChristmas -> LiturgicalColor.WHITE
            isAdvent -> LiturgicalColor.PURPLE
            else -> LiturgicalColor.GREEN
        }

        val cycleSets = listOf(
            Triple(
                LiturgyReading(
                    id = "primeira",
                    label = "1ª Leitura",
                    reference = "Is 40,1-5.9-11",
                    title = "Leitura do Livro do Profeta Isaías",
                    text = "Consolai o meu povo, consolai-o, diz o vosso Deus! Falai ao coração de Jerusalém e dizei-lhe em alta voz que sua servidão acabou e sua culpa está expiada. Uma voz clama no deserto: 'Abri um caminho para o Senhor, endireitai na estepe uma estrada para o nosso Deus! Todo vale seja aterrado, toda montanha e colina sejam rebaixadas; o que é torto fique reto, e os lugares acidentados se tornem planos. Então se revelará a glória do Senhor, e toda criatura a verá, pois a boca do Senhor falou'. Como pastor, ele apascenta o seu rebanho, reúne os cordeirinhos com o braço, leva-os ao colo e conduz com cuidado as ovelhas que amamentam."
                ),
                LiturgyReading(
                    id = "salmo",
                    label = "Salmo Responsorial",
                    reference = "Sl 84(85)",
                    title = "A misericórdia e a verdade se encontram",
                    psalmResponse = "Mostrai-nos, ó Senhor, vossa bondade, e a vossa salvação nos concedei!",
                    text = "Quero ouvir o que o Senhor irá falar: é a paz que ele vai anunciar para o seu povo e para os seus amigos. Está perto a salvação dos que o temem, e a glória habitará em nossa terra. A verdade e o amor se encontrarão, a justiça e a paz se abraçarão; da terra brotará a fidelidade, e a justiça olhará dos altos céus. O Senhor nos dará tudo o que é bom, e a nossa terra nos dará suas colheitas."
                ),
                LiturgyReading(
                    id = "evangelho",
                    label = "Evangelho",
                    reference = "Mt 11,28-30",
                    title = "Proclamação do Evangelho de Jesus Cristo segundo Mateus",
                    text = "Naquele tempo, disse Jesus: 'Vinde a mim todos vós que estais cansados e carregados de fardos, e eu vos darei descanso. Tomai sobre vós o meu jugo e aprendei de mim, porque sou manso e humilde de coração, e vós encontrareis descanso para vossas almas. Pois o meu jugo é suave e o meu fardo é leve'."
                )
            ),
            Triple(
                LiturgyReading(
                    id = "primeira",
                    label = "1ª Leitura",
                    reference = "Rm 8,28-39",
                    title = "Leitura da Carta de São Paulo aos Romanos",
                    text = "Irmãos: Sabemos que tudo contribui para o bem daqueles que amam a Deus, daqueles que são chamados segundo o seu projeto. Que diremos depois disso? Se Deus é por nós, quem será contra nós? Quem nos separará do amor de Cristo? A tribulação, a angústia, a perseguição, a fome, a nudez, o perigo, a espada? Em todas essas coisas, porém, somos mais que vencedores por meio daquele que nos amou. Pois estou convencido de que nem a morte, nem a vida, nem os anjos, nem os principados, nem o presente, nem o futuro, nem força alguma poderá nos separar do amor de Deus que está em Cristo Jesus, nosso Senhor."
                ),
                LiturgyReading(
                    id = "salmo",
                    label = "Salmo Responsorial",
                    reference = "Sl 22(23)",
                    title = "O Senhor é o pastor que me conduz",
                    psalmResponse = "O Senhor é o pastor que me conduz; não me falta coisa alguma!",
                    text = "Pelos prados e campinas verdejantes ele me leva a descansar. Para as águas repousantes me encaminha e restaura as minhas forças. Ele me guia no caminho mais seguro pela honra do seu nome. Mesmo que eu passe pelo vale tenebroso, nenhum mal eu temerei; estais comigo com bastão e com cajado, eles me dão a segurança!"
                ),
                LiturgyReading(
                    id = "evangelho",
                    label = "Evangelho",
                    reference = "Jo 15,9-17",
                    title = "Proclamação do Evangelho de Jesus Cristo segundo João",
                    text = "Naquele tempo, disse Jesus aos seus discípulos: 'Como meu Pai me amou, assim também eu vos amei. Permanecei no meu amor. Se guardardes os meus mandamentos, permanecereis no meu amor, assim como eu guardei os mandamentos do meu Pai e permaneço no seu amor. Eu vos disse isto, para que a minha alegria esteja em vós e a vossa alegria seja plena. Este é o meu mandamento: amai-vos uns aos outros, assim como eu vos amei'."
                )
            ),
            Triple(
                LiturgyReading(
                    id = "primeira",
                    label = "1ª Leitura",
                    reference = "Fl 4,4-9",
                    title = "Leitura da Carta de São Paulo aos Filipenses",
                    text = "Irmãos: Alegrai-vos sempre no Senhor. Repito: alegrai-vos! Seja conhecida de todos os homens a vossa bondade. O Senhor está próximo. Não vos inquieteis com coisa alguma, mas apresentai a Deus todas as vossas necessidades pela oração e pela súplica, acompanhadas de ação de graças. Então a paz de Deus, que excede toda compreensão, guardará os vossos corações e pensamentos em Cristo Jesus. Finalmente, irmãos, tudo o que é verdadeiro, respeitável, justo, puro, amável e honroso, tudo o que é virtude e merece louvor, seja esse o objeto de vossos pensamentos."
                ),
                LiturgyReading(
                    id = "salmo",
                    label = "Salmo Responsorial",
                    reference = "Sl 102(103)",
                    title = "O Senhor é indulgente e favorável",
                    psalmResponse = "Bendize, ó minha alma, ao Senhor, e não te esqueças de nenhum de seus favores!",
                    text = "Bendize, ó minha alma, ao Senhor, e todo o meu ser, seu santo nome! Pois ele perdoa toda culpa e cura toda enfermidade; da sepultura ele salva a tua vida e te cerca de carinho e compaixão. O Senhor é indulgente, é favorável, é paciente, é bondoso e compassivo. Quanto os céus por sobre a terra se elevam, tanto é grande o seu amor aos que o temem."
                ),
                LiturgyReading(
                    id = "evangelho",
                    label = "Evangelho",
                    reference = "Lc 1,39-56",
                    title = "Proclamação do Evangelho de Jesus Cristo segundo Lucas",
                    text = "Naqueles dias, Maria partiu para a região montanhosa, dirigindo-se, apressadamente, a uma cidade da Judeia. Entrou na casa de Zacarias e saudou Isabel. Quando Isabel ouviu a saudação de Maria, a criança pulou no seu ventre e Isabel ficou cheia do Espírito Santo. Com um grande grito, exclamou: 'Bendita és tu entre as mulheres e bendito é o fruto do teu ventre! Bem-aventurada aquela que acreditou, porque será cumprido o que o Senhor lhe prometeu'."
                )
            )
        )

        val chosen = cycleSets[(dayOfYear - 1).mod(cycleSets.size)]
        val readings = buildList {
            add(chosen.first)
            add(chosen.second)
            if (dayOfWeek == Calendar.SUNDAY) {
                add(
                    LiturgyReading(
                        id = "segunda",
                        label = "2ª Leitura",
                        reference = "1Cor 13,4-8",
                        title = "Leitura da Primeira Carta de São Paulo aos Coríntios",
                        text = "Irmãos: O amor é paciente, o amor é prestativo; não é invejoso, não se ostenta, não se incha de orgulho. Nada faz de inconveniente, não procura o seu próprio interesse, não se irrita, não guarda rancor. Não se alegra com a injustiça, mas se regozija com a verdade. Tudo desculpa, tudo crê, tudo espera, tudo suporta. O amor jamais passará."
                    )
                )
            }
            add(chosen.third)
        }

        val titlePrefix = when {
            isChristmas -> "Tempo do Natal"
            isAdvent -> "Tempo do Advento"
            dayOfWeek == Calendar.SUNDAY -> "Domingo do Tempo Comum"
            else -> "Tempo Comum — Acervo Local"
        }

        return DailyLiturgy(
            dateIso = dateIso,
            formattedDate = formattedDate,
            celebrationTitle = titlePrefix,
            liturgicalColor = color,
            entranceAntiphon = "Alegrai-vos sempre no Senhor; novamente vos digo: alegrai-vos! O Senhor está próximo.",
            collectPrayer = "Concedei, ó Deus todo-poderoso, que a constante meditação da vossa Palavra ilumine nossas decisões e fortaleça a nossa fé.",
            readings = readings,
            isOnlineSource = false
        )
    }
}
