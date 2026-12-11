package com.example.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import com.example.model.MassLeafletItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.util.Calendar
import java.util.concurrent.TimeUnit

class MassLeafletRepository(private val context: Context) {

    companion object {
        const val ARQUIDIOCESE_FOLHETO_URL =
            "https://arquidiocesedegoiania.org.br/liturgias/subsidios-liturgicos/folheto-comunhao-e-participacao/"

        private val monthMap = mapOf(
            "jan" to 1, "janeiro" to 1,
            "fev" to 2, "fevereiro" to 2,
            "mar" to 3, "marco" to 3, "março" to 3,
            "abr" to 4, "abril" to 4,
            "mai" to 5, "maio" to 5,
            "jun" to 6, "junho" to 6,
            "jul" to 7, "julho" to 7,
            "ago" to 8, "agosto" to 8,
            "set" to 9, "setembro" to 9,
            "out" to 10, "outubro" to 10,
            "nov" to 11, "novembro" to 11,
            "dez" to 12, "dezembro" to 12
        )

        private val ptMonthsShort = arrayOf(
            "jan", "fev", "mar", "abr", "mai", "jun",
            "jul", "ago", "set", "out", "nov", "dez"
        )

        fun extractDateFromLeaflet(rawLabel: String, pdfUrl: String): Pair<String, String?> {
            val cleanedLabel = decodeHtmlEntities(rawLabel)
            val fileSlug = decodeHtmlEntities(pdfUrl.substringAfterLast("/").substringBefore("?"))
            val candidates = listOf(cleanedLabel, fileSlug)

            val namedMonthWithYearRegex = Regex(
                """(?:^|[^0-9])(0?[1-9]|[12]\d|3[01])[\s._\-/]*(?:de\s+)?(janeiro|fevereiro|mar[cç]o|abril|maio|junho|julho|agosto|setembro|outubro|novembro|dezembro|jan|fev|mar|abr|mai|jun|jul|ago|set|out|nov|dez)\.?(?:[\s._\-/]+(?:de\s+)?)(\d{2,4})(?=\D|$)""",
                RegexOption.IGNORE_CASE
            )
            val numericDmyRegex = Regex("""(?:^|[^0-9])(0?[1-9]|[12]\d|3[01])[/\-_.](\d{1,2})[/\-_.](\d{2,4})(?=\D|$)""")
            val isoRegex = Regex("""(?:^|[^0-9])(20\d{2})[/\-_.](\d{1,2})[/\-_.](0?[1-9]|[12]\d|3[01])(?=\D|$)""")
            val namedMonthNoYearRegex = Regex(
                """(?:^|[^0-9])(0?[1-9]|[12]\d|3[01])[\s._\-/]+(?:de\s+)?(janeiro|fevereiro|mar[cç]o|abril|maio|junho|julho|agosto|setembro|outubro|novembro|dezembro|jan|fev|mar|abr|mai|jun|jul|ago|set|out|nov|dez)\.?(?=\s|$|[^a-záàãâéêíóôõúç])""",
                RegexOption.IGNORE_CASE
            )
            val numericDmNoYearRegex = Regex("""(?:^|[^0-9])(0?[1-9]|[12]\d|3[01])[/\-](\d{1,2})(?=\D|$)""")

            val currentYear = Calendar.getInstance().get(Calendar.YEAR)

            for (source in candidates) {
                namedMonthWithYearRegex.findAll(source).lastOrNull()?.let { m ->
                    val day = m.groupValues[1].toIntOrNull()
                    val monthKey = m.groupValues[2].lowercase()
                    val month = monthMap[monthKey]
                    val rawYear = m.groupValues[3].toIntOrNull()
                    if (day != null && month != null && rawYear != null && day in 1..31 && month in 1..12) {
                        val fullYear = if (rawYear < 100) 2000 + rawYear else rawYear
                        val shortYear = (fullYear % 100).toString().padStart(2, '0')
                        val shortLabel = "${day.toString().padStart(2, '0')} ${ptMonthsShort[month - 1]} $shortYear"
                        val iso = String.format("%04d-%02d-%02d", fullYear, month, day)
                        return shortLabel to iso
                    }
                }

                numericDmyRegex.findAll(source).lastOrNull()?.let { m ->
                    val day = m.groupValues[1].toIntOrNull()
                    val month = m.groupValues[2].toIntOrNull()
                    val rawYear = m.groupValues[3].toIntOrNull()
                    if (day != null && month != null && rawYear != null && day in 1..31 && month in 1..12) {
                        val fullYear = if (rawYear < 100) 2000 + rawYear else rawYear
                        val shortYear = (fullYear % 100).toString().padStart(2, '0')
                        val shortLabel = "${day.toString().padStart(2, '0')} ${ptMonthsShort[month - 1]} $shortYear"
                        val iso = String.format("%04d-%02d-%02d", fullYear, month, day)
                        return shortLabel to iso
                    }
                }

                isoRegex.findAll(source).lastOrNull()?.let { m ->
                    val fullYear = m.groupValues[1].toIntOrNull()
                    val month = m.groupValues[2].toIntOrNull()
                    val day = m.groupValues[3].toIntOrNull()
                    if (day != null && month != null && fullYear != null && day in 1..31 && month in 1..12) {
                        val shortYear = (fullYear % 100).toString().padStart(2, '0')
                        val shortLabel = "${day.toString().padStart(2, '0')} ${ptMonthsShort[month - 1]} $shortYear"
                        val iso = String.format("%04d-%02d-%02d", fullYear, month, day)
                        return shortLabel to iso
                    }
                }

                namedMonthNoYearRegex.findAll(source).lastOrNull()?.let { m ->
                    val day = m.groupValues[1].toIntOrNull()
                    val month = monthMap[m.groupValues[2].lowercase()]
                    if (day != null && month != null && day in 1..31 && month in 1..12) {
                        val shortYear = (currentYear % 100).toString().padStart(2, '0')
                        val shortLabel = "${day.toString().padStart(2, '0')} ${ptMonthsShort[month - 1]} $shortYear"
                        val iso = String.format("%04d-%02d-%02d", currentYear, month, day)
                        return shortLabel to iso
                    }
                }

                numericDmNoYearRegex.findAll(source).lastOrNull()?.let { m ->
                    val day = m.groupValues[1].toIntOrNull()
                    val month = m.groupValues[2].toIntOrNull()
                    if (day != null && month != null && day in 1..31 && month in 1..12) {
                        val shortYear = (currentYear % 100).toString().padStart(2, '0')
                        val shortLabel = "${day.toString().padStart(2, '0')} ${ptMonthsShort[month - 1]} $shortYear"
                        val iso = String.format("%04d-%02d-%02d", currentYear, month, day)
                        return shortLabel to iso
                    }
                }
            }

            // Se ainda não houver data reconhecida, remove prefixos longos como "02 2ºD. ADVENTO ANO B n. 2488"
            val stripped = cleanedLabel
                .replace(Regex("""^.*\bn[º°.]?\s*\d+\s*[-–]?\s*""", RegexOption.IGNORE_CASE), "")
                .trim()
                .ifBlank { fileSlug.removeSuffix(".pdf").replace("-", " ").replace("_", " ").trim() }
                .ifBlank { "Folheto" }
            return stripped to null
        }

        private fun decodeHtmlEntities(input: String): String {
            return input
                .replace("&nbsp;", " ")
                .replace("&#160;", " ")
                .replace("&ordm;", "º")
                .replace("&ordf;", "ª")
                .replace("&ndash;", "-")
                .replace("&mdash;", "-")
                .replace("&#8211;", "-")
                .replace("&#8212;", "-")
                .replace("\u00A0", " ")
                .replace(Regex("\\s+"), " ")
                .trim()
        }
    }

    private val client = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .followRedirects(true)
        .build()

    suspend fun fetchAvailableLeaflets(): Result<List<MassLeafletItem>> = withContext(Dispatchers.IO) {
        try {
            val request = Request.Builder()
                .url(ARQUIDIOCESE_FOLHETO_URL)
                .header("User-Agent", "Mozilla/5.0 (Android; VigiliaCatholicApp)")
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    return@withContext Result.failure(IllegalStateException("Portal retornou código ${response.code}"))
                }
                val html = response.body?.string() ?: ""
                val extracted = extractPdfLinks(html)
                Result.success(extracted)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Renderiza o folheto em páginas verticais inteiras em alta definição.
     * Se o PDF for um livreto A4 em paisagem (2 páginas lado a lado, como o Comunhão e Participação),
     * divide automaticamente em páginas verticais individuais na ordem correta da Missa.
     */
    suspend fun downloadAndRenderPdfPages(pdfUrl: String): Result<List<Bitmap>> = withContext(Dispatchers.IO) {
        try {
            val pdfFile = File(context.cacheDir, "folheto_missa_atual.pdf")
            val request = Request.Builder()
                .url(pdfUrl)
                .header("User-Agent", "Mozilla/5.0 (Android; VigiliaCatholicApp)")
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    return@withContext Result.failure(IllegalStateException("Erro ao baixar folheto (${response.code})"))
                }
                val bytes = response.body?.bytes()
                    ?: return@withContext Result.failure(IllegalStateException("Arquivo PDF vazio"))
                pdfFile.writeBytes(bytes)
            }

            data class SheetSlice(val isLandscapeSplit: Boolean, val pages: List<Bitmap>)

            val sheets = mutableListOf<SheetSlice>()
            ParcelFileDescriptor.open(pdfFile, ParcelFileDescriptor.MODE_READ_ONLY).use { pfd ->
                PdfRenderer(pfd).use { renderer ->
                    val pageCount = renderer.pageCount.coerceAtMost(12)
                    for (i in 0 until pageCount) {
                        renderer.openPage(i).use { page ->
                            val isLandscapeTwoUp = page.width > page.height * 1.15f
                            val renderWidth = if (isLandscapeTwoUp) 2400 else 1600
                            val renderHeight = (renderWidth * page.height.toFloat() / page.width.toFloat())
                                .toInt()
                                .coerceAtLeast(400)

                            val fullBmp = Bitmap.createBitmap(renderWidth, renderHeight, Bitmap.Config.ARGB_8888)
                            fullBmp.eraseColor(android.graphics.Color.WHITE)
                            page.render(fullBmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)

                            if (isLandscapeTwoUp) {
                                val halfW = fullBmp.width / 2
                                val leftHalf = Bitmap.createBitmap(fullBmp, 0, 0, halfW, fullBmp.height)
                                val rightHalf = Bitmap.createBitmap(fullBmp, halfW, 0, fullBmp.width - halfW, fullBmp.height)
                                fullBmp.recycle()
                                sheets.add(SheetSlice(true, listOf(leftHalf, rightHalf)))
                            } else {
                                sheets.add(SheetSlice(false, listOf(fullBmp)))
                            }
                        }
                    }
                }
            }

            // Reordena folheto clássico A4 frente/verso de 2 folhas (4 painéis) na ordem litúrgica da Missa:
            // Página 1 = Folha 0 Direita (Capa / Ritos Iniciais / 1ª Leitura / Salmo)
            // Página 2 = Folha 1 Esquerda (2ª Leitura / Evangelho / Homilia / Creio)
            // Página 3 = Folha 1 Direita (Ofertório / Oração Eucarística / Comunhão)
            // Página 4 = Folha 0 Esquerda (Oração final / Avisos / Bênção)
            val orderedPages = if (sheets.size == 2 && sheets[0].isLandscapeSplit && sheets[1].isLandscapeSplit) {
                listOf(
                    sheets[0].pages[1],
                    sheets[1].pages[0],
                    sheets[1].pages[1],
                    sheets[0].pages[0]
                )
            } else {
                sheets.flatMap { it.pages }
            }

            if (orderedPages.isEmpty()) {
                Result.failure(IllegalStateException("Nenhuma página encontrada no folheto."))
            } else {
                Result.success(orderedPages)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun extractPdfLinks(html: String): List<MassLeafletItem> {
        val anchorRegex = Regex(
            """<a\s+[^>]*href=["']([^"']+\.pdf[^"']*)["'][^>]*>(.*?)</a>""",
            setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)
        )
        val seen = mutableSetOf<String>()
        val items = mutableListOf<MassLeafletItem>()
        val now = Calendar.getInstance()
        val currentYear = now.get(Calendar.YEAR).toString()
        val shortYear = currentYear.takeLast(2)

        anchorRegex.findAll(html).forEach { match ->
            var href = match.groupValues[1].trim()
            if (href.startsWith("/")) {
                href = "https://arquidiocesedegoiania.org.br$href"
            }
            if (!href.startsWith("http")) return@forEach
            if (!seen.add(href)) return@forEach

            val rawLabel = match.groupValues[2]
                .replace(Regex("<[^>]+>"), " ")
                .replace("&nbsp;", " ")
                .replace(Regex("\\s+"), " ")
                .trim()

            val fileNameTitle = href.substringAfterLast("/").substringBefore("?").removeSuffix(".pdf")
                .replace("-", " ")
                .replace("_", " ")
                .trim()

            val title = if (rawLabel.length >= 4 && !rawLabel.equals("baixar", true) && !rawLabel.equals("download", true)) {
                rawLabel
            } else {
                fileNameTitle.replaceFirstChar { it.uppercase() }.ifBlank { "Folheto Comunhão e Participação" }
            }

            val (dateShortLabel, dateIso) = extractDateFromLeaflet(rawLabel, href)

            items.add(
                MassLeafletItem(
                    title = title,
                    subtitle = "Folheto Dominical • Página vertical completa",
                    pdfUrl = href,
                    sourcePageUrl = ARQUIDIOCESE_FOLHETO_URL,
                    dateShortLabel = dateShortLabel,
                    dateIso = dateIso
                )
            )
        }

        return items.sortedWith(
            compareByDescending<MassLeafletItem> { item ->
                val lower = (item.title + " " + item.pdfUrl).lowercase()
                var score = 0
                if (item.dateIso != null) score += 10
                if (lower.contains(currentYear) || lower.contains(" $shortYear") || lower.contains("-$shortYear")) score += 5
                if (lower.contains("folheto") || lower.contains("comunhao")) score += 3
                if (lower.contains("domingo") || lower.contains("advento") || lower.contains("natal") || lower.contains("quaresma") || lower.contains("pascoa")) score += 2
                score
            }.thenByDescending { it.dateIso ?: "" }
        )
    }
}

data class NextMassInfo(
    val timeLabel: String,
    val countdownLabel: String,
    val fullLabel: String
)

object NextMassCalculator {

    private val timeRegex = Regex("""\b([01]?\d|2[0-3])[h:]([0-5]\d)?\b""", RegexOption.IGNORE_CASE)

    fun getNextMassLabel(scheduleText: String, now: Calendar = Calendar.getInstance()): String {
        val dayOfWeek = now.get(Calendar.DAY_OF_WEEK)
        val currentMinutes = now.get(Calendar.HOUR_OF_DAY) * 60 + now.get(Calendar.MINUTE)

        val sundayTimes = getParsedTimesForWeekday(scheduleText, Calendar.SUNDAY)
        val weekdayTimes = getParsedTimesForWeekday(scheduleText, dayOfWeek)
        val saturdayTimes = getParsedTimesForWeekday(scheduleText, Calendar.SATURDAY)

        return when (dayOfWeek) {
            Calendar.SUNDAY -> {
                val nextToday = sundayTimes.firstOrNull { it.first > currentMinutes }
                if (nextToday != null) {
                    "Hoje às ${nextToday.second}"
                } else {
                    val monTimes = getParsedTimesForWeekday(scheduleText, Calendar.MONDAY)
                    "Amanhã (Segunda) às ${monTimes.first().second}"
                }
            }
            Calendar.SATURDAY -> {
                val nextToday = saturdayTimes.firstOrNull { it.first > currentMinutes }
                if (nextToday != null) {
                    "Hoje às ${nextToday.second}"
                } else {
                    "Amanhã (Domingo) às ${sundayTimes.first().second}"
                }
            }
            else -> {
                val nextToday = weekdayTimes.firstOrNull { it.first > currentMinutes }
                if (nextToday != null) {
                    "Hoje às ${nextToday.second}"
                } else if (dayOfWeek == Calendar.FRIDAY && saturdayTimes.isNotEmpty()) {
                    "Amanhã (Sábado) às ${saturdayTimes.first().second}"
                } else {
                    val tomorrowDow = if (dayOfWeek == Calendar.SATURDAY) Calendar.SUNDAY else dayOfWeek + 1
                    val tomorrowTimes = getParsedTimesForWeekday(scheduleText, tomorrowDow)
                    "Amanhã às ${tomorrowTimes.first().second}"
                }
            }
        }
    }

    fun getNextMassInfo(scheduleText: String, now: Calendar = Calendar.getInstance()): NextMassInfo {
        val dayOfWeek = now.get(Calendar.DAY_OF_WEEK)
        val currentMinutes = now.get(Calendar.HOUR_OF_DAY) * 60 + now.get(Calendar.MINUTE)
        val todayTimes = getParsedTimesForWeekday(scheduleText, dayOfWeek)
        val nextToday = todayTimes.firstOrNull { it.first > currentMinutes }
        if (nextToday != null) {
            val diffMin = (nextToday.first - currentMinutes).coerceAtLeast(1)
            val countdown = when {
                diffMin < 120 -> "em $diffMin min"
                else -> {
                    val h = diffMin / 60
                    val m = diffMin % 60
                    if (m == 0) "em ${h}h" else "em ${h}h ${m}min"
                }
            }
            return NextMassInfo(
                timeLabel = nextToday.second,
                countdownLabel = countdown,
                fullLabel = "${nextToday.second} • $countdown"
            )
        }
        val tomorrowDow = if (dayOfWeek == Calendar.SATURDAY) Calendar.SUNDAY else dayOfWeek + 1
        val tomorrowFirst = getParsedTimesForWeekday(scheduleText, tomorrowDow).first()
        val label = getNextMassLabel(scheduleText, now)
        return NextMassInfo(
            timeLabel = tomorrowFirst.second,
            countdownLabel = "Amanhã",
            fullLabel = label
        )
    }

    fun getTimesForWeekday(scheduleText: String, dayOfWeek: Int): List<String> {
        return getParsedTimesForWeekday(scheduleText, dayOfWeek).map { it.second }
    }

    private fun getParsedTimesForWeekday(scheduleText: String, dayOfWeek: Int): List<Pair<Int, String>> {
        val specificKeys = when (dayOfWeek) {
            Calendar.SUNDAY -> listOf("dom")
            Calendar.MONDAY -> listOf("seg", "todos", "diar")
            Calendar.TUESDAY -> listOf("ter", "todos", "diar")
            Calendar.WEDNESDAY -> listOf("qua", "todos", "diar")
            Calendar.THURSDAY -> listOf("qui", "todos", "diar")
            Calendar.FRIDAY -> listOf("sex", "todos", "diar")
            Calendar.SATURDAY -> listOf("sáb", "sab", "todos", "diar")
            else -> listOf("seg")
        }
        val rangeMatched = extractTimesForDayRange(scheduleText, dayOfWeek)
        val directMatched = extractTimesForSection(scheduleText, specificKeys)
        val combined = (directMatched + rangeMatched).distinctBy { it.first }.sortedBy { it.first }
        if (combined.isNotEmpty()) return combined

        return when (dayOfWeek) {
            Calendar.SUNDAY -> listOf(8 * 60 to "08:00", 10 * 60 to "10:00", 19 * 60 to "19:00")
            else -> {
                val generalWeekday = extractTimesForSection(scheduleText, listOf("seg", "ter", "qua", "qui", "sex", "diar", "todos"))
                generalWeekday.ifEmpty { listOf(19 * 60 to "19:00") }
            }
        }
    }

    private fun extractTimesForDayRange(scheduleText: String, dayOfWeek: Int): List<Pair<Int, String>> {
        // Map Calendar weekday index (1=Mon..7=Sun) to Portuguese segments like "Ter a Sáb", "Seg a Sex"
        val dayIndex = when (dayOfWeek) {
            Calendar.MONDAY -> 1
            Calendar.TUESDAY -> 2
            Calendar.WEDNESDAY -> 3
            Calendar.THURSDAY -> 4
            Calendar.FRIDAY -> 5
            Calendar.SATURDAY -> 6
            Calendar.SUNDAY -> 7
            else -> 1
        }
        val tokenToIdx = listOf(
            "seg" to 1, "ter" to 2, "qua" to 3, "qui" to 4, "sex" to 5, "sáb" to 6, "sab" to 6, "dom" to 7
        )
        val segments = scheduleText.split("•", ";", "\n")
        val results = mutableListOf<Pair<Int, String>>()
        for (seg in segments) {
            val lower = seg.lowercase()
            val rangeMatch = Regex("""(seg|ter|qua|qui|sex|s[áa]b|dom)\s*(?:a|até|-)\s*(seg|ter|qua|qui|sex|s[áa]b|dom)""")
                .find(lower) ?: continue
            val startIdx = tokenToIdx.firstOrNull { it.first == rangeMatch.groupValues[1] }?.second ?: continue
            val endIdx = tokenToIdx.firstOrNull { it.first == rangeMatch.groupValues[2] }?.second ?: continue
            val inRange = if (startIdx <= endIdx) {
                dayIndex in startIdx..endIdx
            } else {
                dayIndex >= startIdx || dayIndex <= endIdx
            }
            if (inRange) {
                results += extractTimesFromSegment(seg)
            }
        }
        return results
    }

    private fun extractTimesForSection(scheduleText: String, sectionKeys: List<String>): List<Pair<Int, String>> {
        val segments = scheduleText.split("•", ";", "\n")
        val matched = segments.filter { seg ->
            val lower = seg.lowercase()
            sectionKeys.any { key -> lower.contains(key) }
        }
        if (matched.isEmpty()) return emptyList()
        return matched.flatMap { extractTimesFromSegment(it) }
            .distinctBy { it.first }
            .sortedBy { it.first }
    }

    private fun extractTimesFromSegment(segment: String): List<Pair<Int, String>> {
        return timeRegex.findAll(segment)
            .mapNotNull { m ->
                val hour = m.groupValues[1].toIntOrNull() ?: return@mapNotNull null
                val minute = m.groupValues[2].toIntOrNull() ?: 0
                if (hour in 0..23 && minute in 0..59) {
                    val total = hour * 60 + minute
                    val formatted = String.format("%02d:%02d", hour, minute)
                    total to formatted
                } else null
            }
            .distinctBy { it.first }
            .sortedBy { it.first }
            .toList()
    }
}
