package com.example.model

enum class LiturgicalColor(val labelPt: String, val meaningPt: String) {
    GREEN(
        "Verde",
        "Simboliza esperança, vida e perseverança na caminhada cristã cotidiana. Usado no Tempo Comum."
    ),
    WHITE(
        "Branco",
        "Simboliza pureza, alegria e a glória da Ressurreição. Usado no Natal, Páscoa, festas do Senhor, de Nossa Senhora e santos não mártires."
    ),
    PURPLE(
        "Roxo",
        "Simboliza penitência, conversão e vigilância interior. Usado no Advento, na Quaresma e nas missas pelos defuntos."
    ),
    RED(
        "Vermelho",
        "Simboliza o fogo do Espírito Santo e o sangue do martírio. Usado no Domingo de Ramos, Sexta-feira Santa, Pentecostes e festas de mártires."
    ),
    ROSE(
        "Rosa",
        "Simboliza alegria serena em meio à espera penitencial. Usado apenas no 3º Domingo do Advento (Gaudete) e no 4º Domingo da Quaresma (Laetare)."
    )
}

data class DailyPrayer(
    val dayOfYear: Int,
    val dateLabel: String,
    val title: String,
    val liturgicalTheme: String,
    val openingSignOfCross: String,
    val prayerOfTheDay: String,
    val ourFather: String,
    val hailMary: String,
    val closingSignOfCross: String,
    val intention: String
)

data class LiturgyReading(
    val id: String,
    val label: String,
    val reference: String,
    val title: String,
    val text: String,
    val psalmResponse: String? = null
) {
    fun buildSpeechText(): String {
        return buildString {
            append(label)
            if (reference.isNotBlank()) {
                append(". ")
                append(reference)
            }
            if (title.isNotBlank()) {
                append(". ")
                append(title)
            }
            if (!psalmResponse.isNullOrBlank()) {
                append(". Refrão: ")
                append(psalmResponse)
            }
            append(". ")
            append(text)
        }
    }
}

data class DailyLiturgy(
    val dateIso: String,
    val formattedDate: String,
    val celebrationTitle: String,
    val liturgicalColor: LiturgicalColor,
    val entranceAntiphon: String?,
    val collectPrayer: String?,
    val readings: List<LiturgyReading>,
    val isOnlineSource: Boolean
)

enum class ChurchCategory(val labelPt: String) {
    PARISH("Paróquia"),
    SANCTUARY("Santuário"),
    CATHEDRAL("Catedral"),
    CHAPEL("Capela"),
    CHURCH("Igreja")
}

data class ChurchPlace(
    val id: String,
    val name: String,
    val address: String,
    val neighborhood: String,
    val city: String,
    val latitude: Double,
    val longitude: Double,
    val distanceKm: Double,
    val category: ChurchCategory,
    val isFromLocalCatalog: Boolean,
    val note: String? = null,
    val photoUrl: String? = null,
    val massScheduleText: String = "Ter a Sáb 19h • Dom 08h, 10h e 19h",
    val phone: String? = null,
    val website: String? = null,
    val isScheduleVerified: Boolean = false
)

enum class ConscienceVerdict(val labelPt: String) {
    VENIAL("Sugere pecado venial"),
    MORTAL("Sugere pecado mortal"),
    NEEDS_DETAIL("Falta um detalhe decisivo"),
    NO_GRAVE_FAULT("Sem culpa grave identificada")
}

data class ConscienceAnalysis(
    val verdict: ConscienceVerdict,
    val headline: String,
    val explanation: String,
    val matterDetail: String,
    val knowledgeDetail: String,
    val consentDetail: String,
    val missingDetailPrompt: String?,
    val pastoralGuidance: String
)

enum class BibleTestament(val labelPt: String) {
    OLD("Antigo Testamento"),
    NEW("Novo Testamento")
}

data class BibleBookInfo(
    val index: Int,
    val name: String,
    val abbr: String,
    val testament: BibleTestament,
    val chapterCount: Int
)

data class CatholicPrayerItem(
    val id: String,
    val title: String,
    val category: String,
    val subtitle: String,
    val text: String
)

data class RosaryStep(
    val index: Int,
    val title: String,
    val sectionLabel: String,
    val prayerText: String,
    val targetBeads: Int = 1
)

data class CatholicRosary(
    val id: String,
    val title: String,
    val subtitle: String,
    val daysLabel: String,
    val description: String,
    val steps: List<RosaryStep>
)

data class NovenaDay(
    val dayNumber: Int,
    val theme: String,
    val scriptureQuote: String,
    val reflection: String,
    val prayer: String
)

data class CatholicNovena(
    val id: String,
    val title: String,
    val monthNumber: Int,
    val monthLabel: String,
    val subtitle: String,
    val openingPrayer: String,
    val closingPrayer: String,
    val days: List<NovenaDay>
)

data class SaintOfDay(
    val month: Int,
    val day: Int,
    val name: String,
    val feastTitle: String,
    val bioTitle: String,
    val history: String,
    val prayer: String,
    val imageUrl: String?,
    val sourceUrl: String
)

data class YouTubeVideoItem(
    val id: String,
    val title: String,
    val channelName: String,
    val durationBadge: String,
    val watchUrl: String,
    val thumbnailUrl: String?,
    val category: String,
    val durationSeconds: Int? = null
)

data class KidsBibleStory(
    val id: String,
    val sectionTitle: String,
    val title: String,
    val testament: BibleTestament,
    val reference: String,
    val summary: String,
    val youtubeSearchUrl: String,
    val directVideoUrl: String? = null,
    val thumbnailUrl: String? = null
)

data class MassLeafletItem(
    val title: String,
    val subtitle: String,
    val pdfUrl: String,
    val sourcePageUrl: String,
    val dateShortLabel: String = title,
    val dateIso: String? = null
)

data class LiturgicalCalendarDay(
    val dateIso: String,
    val dayOfMonth: Int,
    val color: LiturgicalColor,
    val celebrationName: String,
    val isSunday: Boolean,
    val isToday: Boolean
)

enum class OccasionCategory(val labelPt: String, val subtitlePt: String) {
    TRAVEL("Viagens", "Proteção na estrada e nos deslocamentos"),
    MEALS("Refeições", "Ação de graças antes e depois das refeições"),
    REST("Descanso", "Entrega do dia e paz para o sono"),
    EXAMS("Provas", "Serenidade, memória e sabedoria nos estudos"),
    WORRY("Preocupação", "Confiança em Deus nos momentos de aflição")
}

data class OccasionPrayerItem(
    val id: String,
    val category: OccasionCategory,
    val title: String,
    val momentHint: String,
    val text: String
)

data class OneMinutePrayerItem(
    val dayOfYear: Int,
    val title: String,
    val verseReference: String,
    val verseText: String,
    val prayerText: String,
    val durationMinutes: Int = 1,
    val slotIndex: Int = 0,
    val topicKeyword: String = ""
)

data class ConfessionStepItem(
    val stepNumber: Int,
    val title: String,
    val subtitle: String,
    val body: String,
    val highlightFormula: String? = null
)

