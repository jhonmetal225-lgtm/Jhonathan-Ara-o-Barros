package com.example.data

import com.example.model.ChurchCategory
import com.example.model.ChurchPlace
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.net.URLEncoder
import java.text.Normalizer
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

data class GeocodedArea(
    val displayName: String,
    val latitude: Double,
    val longitude: Double
)

data class ChurchSearchResult(
    val churches: List<ChurchPlace>,
    val localCatalogCount: Int,
    val osmCount: Int,
    val usedOfflineCatalogOnly: Boolean
)

class ChurchRepository {

    private data class EnrichedChurchMeta(
        val photoUrl: String?,
        val massScheduleText: String?,
        val phone: String?,
        val website: String?,
        val verifiedOnline: Boolean
    )

    private val enrichmentCache = ConcurrentHashMap<String, EnrichedChurchMeta>()

    private val client = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(22, TimeUnit.SECONDS)
        .followRedirects(true)
        .build()

    private val fastClient = OkHttpClient.Builder()
        .connectTimeout(6, TimeUnit.SECONDS)
        .readTimeout(8, TimeUnit.SECONDS)
        .followRedirects(true)
        .build()

    private data class LocalParish(
        val id: String,
        val name: String,
        val address: String,
        val neighborhood: String,
        val city: String,
        val lat: Double,
        val lng: Double,
        val category: ChurchCategory,
        val massScheduleText: String = "Ter a Sáb 19h • Dom 08h, 10h e 19h",
        val phone: String? = null
    )

    private val localCatalog = listOf(
        // Goiânia e Região Metropolitana
        LocalParish("loc_gyn_1", "Catedral Metropolitana Nossa Senhora Auxiliadora", "Praça Dom Emanuel, s/n", "Setor Central", "Goiânia - GO", -16.6799, -49.2547, ChurchCategory.CATHEDRAL, "Seg a Sex 07h30 e 18h • Sáb 18h • Dom 08h, 10h e 19h", "(62) 3223-4581"),
        LocalParish("loc_gyn_2", "Paróquia Nossa Senhora Rosa Mística", "Av. T-10, 1250", "Setor Bueno", "Goiânia - GO", -16.7014, -49.2719, ChurchCategory.PARISH, "Ter a Sex 19h • Sáb 18h • Dom 08h, 10h30, 17h30 e 19h30", "(62) 3285-2340"),
        LocalParish("loc_gyn_3", "Paróquia Sagrada Família", "Rua C-149, s/n", "Vila Nova Canaã", "Goiânia - GO", -16.6908, -49.2981, ChurchCategory.PARISH, "Seg a Sáb 07h e 19h • Dom 07h, 09h, 11h, 17h e 19h", "(62) 3287-4200"),
        LocalParish("loc_gyn_4", "Paróquia São Judas Tadeu", "Rua 242, s/n", "Setor Coimbra", "Goiânia - GO", -16.6788, -49.2827, ChurchCategory.PARISH, "Ter a Sáb 19h • Dom 08h, 10h e 19h", "(62) 3291-1255"),
        LocalParish("loc_gyn_5", "Santuário Basílica Nossa Senhora do Perpétuo Socorro", "Praça Matriz, s/n", "Campinas", "Goiânia - GO", -16.6656, -49.2925, ChurchCategory.SANCTUARY, "Ter a Sáb 07h, 12h e 19h • Dom 07h, 09h, 11h, 17h e 19h", "(62) 3233-1991"),
        LocalParish("loc_gyn_6", "Paróquia Nossa Senhora de Fátima", "Rua 8, s/n", "Setor Aeroporto", "Goiânia - GO", -16.6736, -49.2662, ChurchCategory.PARISH, "Ter a Sáb 18h30 • Dom 08h, 10h e 19h"),
        LocalParish("loc_gyn_7", "Paróquia São Paulo Apóstolo", "Av. T-7, s/n", "Setor Oeste", "Goiânia - GO", -16.6889, -49.2689, ChurchCategory.PARISH, "Ter a Sáb 19h • Dom 08h, 10h e 19h30"),
        LocalParish("loc_gyn_8", "Paróquia Imaculada Conceição", "Rua 10, s/n", "Vila Nova", "Goiânia - GO", -16.6681, -49.2422, ChurchCategory.PARISH, "Ter a Sáb 19h • Dom 07h30, 09h30 e 19h"),
        LocalParish("loc_gyn_9", "Paróquia Nossa Senhora da Assunção", "Av. R-11, s/n", "Vila Itatiaia", "Goiânia - GO", -16.6095, -49.2611, ChurchCategory.PARISH, "Ter a Sáb 19h30 • Dom 08h, 10h e 19h"),
        LocalParish("loc_gyn_10", "Paróquia Cristo Rei", "Av. Jamel Cecílio", "Jardim Goiás", "Goiânia - GO", -16.7069, -49.2397, ChurchCategory.PARISH, "Ter a Sex 19h • Sáb 18h • Dom 08h, 10h e 19h"),
        LocalParish("loc_gyn_11", "Paróquia São José", "Praça da Igreja, s/n", "Setor Sul", "Goiânia - GO", -16.6924, -49.2564, ChurchCategory.PARISH, "Seg a Sáb 18h30 • Dom 08h, 10h e 19h"),
        LocalParish("loc_gyn_12", "Paróquia Nossa Senhora das Graças", "Rua 1020, s/n", "Setor Pedro Ludovico", "Goiânia - GO", -16.7091, -49.2569, ChurchCategory.PARISH, "Ter a Sáb 19h • Dom 07h30, 09h30 e 19h"),
        LocalParish("loc_gyn_13", "Paróquia São João Evangelista", "Av. T-15", "Setor Nova Suíça", "Goiânia - GO", -16.7155, -49.2772, ChurchCategory.PARISH, "Ter a Sáb 19h • Dom 08h, 10h e 19h"),
        LocalParish("loc_gyn_14", "Paróquia Santa Cruz", "Rua C-197", "Jardim América", "Goiânia - GO", -16.7147, -49.2896, ChurchCategory.PARISH, "Ter a Sáb 19h • Dom 07h, 09h30 e 19h"),
        LocalParish("loc_gyn_15", "Santuário Sagrada Família", "Rua C-14", "Vila Nova Canaã", "Goiânia - GO", -16.6885, -49.3012, ChurchCategory.SANCTUARY, "Todos os dias 07h, 12h e 19h • Dom 07h, 09h, 11h, 17h e 19h"),
        LocalParish("loc_gyn_16", "Paróquia Nossa Senhora Aparecida", "Praça Matriz", "Centro", "Aparecida de Goiânia - GO", -16.8233, -49.2439, ChurchCategory.PARISH, "Ter a Sáb 19h • Dom 07h, 09h e 19h"),
        LocalParish("loc_gyn_17", "Santuário Basílica do Divino Pai Eterno", "Praça do Santuário, 1", "Centro", "Trindade - GO", -16.6494, -49.4936, ChurchCategory.SANCTUARY, "Seg a Sáb 07h, 10h, 15h e 19h30 • Dom 06h, 08h, 10h, 12h, 15h e 17h30", "(62) 3506-9000"),
        LocalParish("loc_gyn_18", "Paróquia São Francisco de Assis", "Av. 85, s/n", "Setor Marista", "Goiânia - GO", -16.6978, -49.2612, ChurchCategory.PARISH, "Ter a Sáb 19h • Dom 08h, 10h30 e 19h"),
        LocalParish("loc_gyn_19", "Paróquia Santa Terezinha do Menino Jesus", "Rua 261", "Setor Leste Universitário", "Goiânia - GO", -16.6781, -49.2403, ChurchCategory.PARISH, "Ter a Sáb 19h • Dom 08h, 10h e 19h"),
        LocalParish("loc_gyn_20", "Paróquia Nossa Senhora da Conceição", "Praça Matriz", "Centro", "Senador Canedo - GO", -16.7076, -49.0938, ChurchCategory.PARISH, "Ter a Sáb 19h • Dom 08h e 19h"),

        // Brasília - DF
        LocalParish("loc_bsb_1", "Catedral Metropolitana Nossa Senhora Aparecida", "Esplanada dos Ministérios", "Zona Cívico-Administrativa", "Brasília - DF", -15.7983, -47.8756, ChurchCategory.CATHEDRAL, "Ter a Sex 12h15 e 18h15 • Sáb 17h • Dom 08h30, 10h30 e 18h"),
        LocalParish("loc_bsb_2", "Santuário Dom Bosco", "SEPS 702", "Asa Sul", "Brasília - DF", -15.8027, -47.8936, ChurchCategory.SANCTUARY, "Seg a Sáb 07h e 18h • Dom 08h, 11h, 18h e 19h30"),
        LocalParish("loc_bsb_3", "Paróquia Nossa Senhora de Fátima (Igrejinha)", "EQS 307/308", "Asa Sul", "Brasília - DF", -15.8147, -47.9052, ChurchCategory.PARISH, "Ter a Sáb 18h • Dom 09h, 11h e 18h"),
        LocalParish("loc_bsb_4", "Paróquia Nossa Senhora da Esperança", "EQN 307/308", "Asa Norte", "Brasília - DF", -15.7591, -47.8925, ChurchCategory.PARISH, "Ter a Sáb 19h • Dom 08h, 10h e 19h"),
        LocalParish("loc_bsb_5", "Paróquia São Pedro de Alcântara", "SHIS QI 7", "Lago Sul", "Brasília - DF", -15.8407, -47.8742, ChurchCategory.PARISH, "Ter a Sáb 19h • Dom 08h30, 11h e 19h"),

        // São Paulo e Aparecida - SP
        LocalParish("loc_sp_1", "Catedral Metropolitana da Sé", "Praça da Sé, s/n", "Sé", "São Paulo - SP", -23.5513, -46.6344, ChurchCategory.CATHEDRAL, "Seg a Sáb 09h, 12h e 17h • Dom 09h, 11h e 17h"),
        LocalParish("loc_sp_2", "Mosteiro de São Bento", "Largo de São Bento, s/n", "Centro", "São Paulo - SP", -23.5441, -46.6337, ChurchCategory.CHURCH, "Seg a Sáb 07h • Dom 10h (Canto Gregoriano)"),
        LocalParish("loc_sp_3", "Paróquia Nossa Senhora do Brasil", "Praça Nossa Senhora do Brasil, 1", "Jardim América", "São Paulo - SP", -23.5681, -46.6708, ChurchCategory.PARISH, "Seg a Sex 07h30 e 18h • Sáb 17h30 • Dom 08h, 10h, 12h e 18h30"),
        LocalParish("loc_sp_4", "Santuário Nossa Senhora do Rosário de Fátima", "Av. Dr. Arnaldo, 1831", "Sumaré", "São Paulo - SP", -23.5528, -46.6766, ChurchCategory.SANCTUARY, "Ter a Sáb 08h e 18h • Dom 08h, 10h, 12h e 18h"),
        LocalParish("loc_sp_5", "Paróquia São Luís Gonzaga", "Av. Paulista, 2378", "Consolação", "São Paulo - SP", -23.5564, -46.6615, ChurchCategory.PARISH, "Seg a Sex 12h e 18h • Sáb 16h e 18h • Dom 09h, 11h e 18h"),
        LocalParish("loc_sp_6", "Paróquia Santa Ifigênia", "Rua Santa Ifigênia, 30", "Santa Ifigênia", "São Paulo - SP", -23.5416, -46.6368, ChurchCategory.PARISH, "Seg a Sáb 12h e 18h • Dom 08h, 10h e 18h"),
        LocalParish("loc_sp_7", "Basílica Santuário Nossa Senhora da Penha", "Largo do Rosário, s/n", "Penha", "São Paulo - SP", -23.5239, -46.5412, ChurchCategory.SANCTUARY, "Ter a Sáb 08h e 19h • Dom 07h, 09h, 11h e 19h"),
        LocalParish("loc_sp_8", "Santuário Nacional de Nossa Senhora Aparecida", "Av. Dr. Júlio Prestes, s/n", "Ponte Alta", "Aparecida - SP", -22.8505, -45.2339, ChurchCategory.SANCTUARY, "Seg a Sex 06h45, 09h, 12h, 16h e 18h • Dom 05h30, 08h, 10h, 12h, 16h e 18h"),

        // Rio de Janeiro - RJ
        LocalParish("loc_rj_1", "Catedral Metropolitana de São Sebastião", "Av. República do Chile, 245", "Centro", "Rio de Janeiro - RJ", -22.9107, -43.1806, ChurchCategory.CATHEDRAL, "Seg a Sex 12h e 18h • Sáb 17h • Dom 08h, 10h e 12h"),
        LocalParish("loc_rj_2", "Igreja de Nossa Senhora da Candelária", "Praça Pio X, s/n", "Centro", "Rio de Janeiro - RJ", -22.9006, -43.1776, ChurchCategory.CHURCH, "Seg a Sex 12h • Sáb 11h • Dom 10h30"),
        LocalParish("loc_rj_3", "Santuário Cristo Redentor", "Parque Nacional da Tijuca", "Alto da Boa Vista", "Rio de Janeiro - RJ", -22.9519, -43.2105, ChurchCategory.SANCTUARY, "Diariamente 08h e 11h"),
        LocalParish("loc_rj_4", "Paróquia Nossa Senhora da Paz", "Rua Visconde de Pirajá, 339", "Ipanema", "Rio de Janeiro - RJ", -22.9838, -43.2048, ChurchCategory.PARISH, "Seg a Sáb 08h e 18h30 • Dom 08h, 10h, 12h e 19h"),
        LocalParish("loc_rj_5", "Basílica Santuário de Nossa Senhora da Penha", "Largo da Penha, 19", "Penha", "Rio de Janeiro - RJ", -22.8453, -43.2772, ChurchCategory.SANCTUARY, "Ter a Sáb 08h e 17h • Dom 07h, 09h, 11h e 17h"),

        // Belo Horizonte, Curitiba, Salvador, Fortaleza, Recife, Porto Alegre
        LocalParish("loc_bh_1", "Catedral Cristo Rei", "Av. Cristiano Machado, 11910", "Juliana", "Belo Horizonte - MG", -19.8328, -43.9497, ChurchCategory.CATHEDRAL, "Dom 08h, 10h30 e 18h"),
        LocalParish("loc_bh_2", "Igreja São José", "Rua Tupis, 164", "Centro", "Belo Horizonte - MG", -19.9219, -43.9384, ChurchCategory.PARISH, "Seg a Sáb 07h, 12h e 18h • Dom 07h, 09h, 11h e 19h"),
        LocalParish("loc_bh_3", "Paróquia Nossa Senhora da Boa Viagem", "Rua Sergipe, 175", "Funcionários", "Belo Horizonte - MG", -19.9309, -43.9355, ChurchCategory.CATHEDRAL, "Seg a Sáb 07h e 18h • Dom 08h, 10h, 18h e 20h"),
        LocalParish("loc_bh_4", "Igreja São Francisco de Assis (Pampulha)", "Av. Otacílio Negrão de Lima, 3000", "Pampulha", "Belo Horizonte - MG", -19.8584, -43.9789, ChurchCategory.CHAPEL, "Dom 10h30"),
        LocalParish("loc_cwb_1", "Catedral Basílica Menor Nossa Senhora da Luz", "Praça Tiradentes, s/n", "Centro", "Curitiba - PR", -25.4288, -49.2712, ChurchCategory.CATHEDRAL, "Seg a Sáb 08h, 12h e 18h • Dom 08h, 10h e 18h"),
        LocalParish("loc_cwb_2", "Santuário Nossa Senhora de Guadalupe", "Praça Senador Correia, 128", "Centro", "Curitiba - PR", -25.4357, -49.2663, ChurchCategory.SANCTUARY, "Seg a Sáb 07h30, 12h e 18h • Dom 08h, 10h30 e 18h"),
        LocalParish("loc_cwb_3", "Paróquia Bom Jesus dos Perdões", "Praça Rui Barbosa, 149", "Centro", "Curitiba - PR", -25.4356, -49.2741, ChurchCategory.PARISH, "Seg a Sáb 07h, 12h e 18h • Dom 08h, 10h e 18h30"),
        LocalParish("loc_ssa_1", "Catedral Basílica Primacial de São Salvador", "Praça XV de Novembro, s/n", "Pelourinho", "Salvador - BA", -12.9729, -38.5105, ChurchCategory.CATHEDRAL, "Ter a Sáb 08h e 17h • Dom 08h e 10h"),
        LocalParish("loc_ssa_2", "Basílica Santuário Senhor do Bonfim", "Largo do Bonfim, s/n", "Bonfim", "Salvador - BA", -12.9237, -38.5082, ChurchCategory.SANCTUARY, "Ter a Sáb 07h30 e 17h • Sex 07h, 09h, 11h e 17h • Dom 07h30, 09h, 11h e 17h"),
        LocalParish("loc_for_1", "Catedral Metropolitana de Fortaleza", "Praça da Sé, s/n", "Centro", "Fortaleza - CE", -3.7244, -38.5245, ChurchCategory.CATHEDRAL, "Ter a Sáb 12h e 17h • Dom 08h30, 10h, 12h e 18h30"),
        LocalParish("loc_for_2", "Santuário de Nossa Senhora de Fátima", "Av. 13 de Maio, 200", "Fátima", "Fortaleza - CE", -3.7495, -38.5284, ChurchCategory.SANCTUARY, "Seg a Sáb 07h, 12h e 18h • Dom 07h, 09h, 11h, 17h e 19h"),
        LocalParish("loc_rec_1", "Catedral de São Pedro dos Clérigos", "Pátio de São Pedro, s/n", "São José", "Recife - PE", -8.0653, -34.8794, ChurchCategory.CATHEDRAL, "Ter a Sáb 12h • Dom 10h"),
        LocalParish("loc_rec_2", "Santuário de Nossa Senhora da Conceição", "Praça da Conceição", "Morro da Conceição", "Recife - PE", -8.0247, -34.9092, ChurchCategory.SANCTUARY, "Ter a Sáb 07h e 19h30 • Dom 07h, 09h, 11h e 18h"),
        LocalParish("loc_poa_1", "Catedral Metropolitana Mãe de Deus", "Rua Duque de Caxias, 1047", "Centro Histórico", "Porto Alegre - RS", -30.0333, -51.2302, ChurchCategory.CATHEDRAL, "Seg a Sáb 12h e 18h • Dom 09h, 11h e 18h"),
        LocalParish("loc_poa_2", "Santuário Nossa Senhora Mãe de Deus", "Rua Santuário, 400", "Glória", "Porto Alegre - RS", -30.0802, -51.2044, ChurchCategory.SANCTUARY, "Sáb 16h • Dom 09h, 11h e 16h")
    )

    suspend fun searchNearbyChurches(
        latitude: Double,
        longitude: Double,
        radiusKm: Int
    ): ChurchSearchResult = withContext(Dispatchers.IO) {
        val cappedRadiusKm = radiusKm.coerceIn(1, 25)
        val radiusMeters = cappedRadiusKm * 1000

        // 1. Resultados do catálogo local dentro do raio
        val localMatches = localCatalog.mapNotNull { item ->
            val dist = haversineKm(latitude, longitude, item.lat, item.lng)
            if (dist <= cappedRadiusKm.toDouble()) {
                val cached = enrichmentCache[item.id]
                ChurchPlace(
                    id = item.id,
                    name = item.name,
                    address = item.address,
                    neighborhood = item.neighborhood,
                    city = item.city,
                    latitude = item.lat,
                    longitude = item.lng,
                    distanceKm = dist,
                    category = item.category,
                    isFromLocalCatalog = true,
                    note = if (cached?.verifiedOnline == true) {
                        "Horário e foto atualizados online"
                    } else {
                        "Paróquia do catálogo • Atualizando foto e horários..."
                    },
                    photoUrl = cached?.photoUrl,
                    massScheduleText = cached?.massScheduleText ?: item.massScheduleText,
                    phone = cached?.phone ?: item.phone,
                    website = cached?.website,
                    isScheduleVerified = cached?.verifiedOnline ?: false
                )
            } else null
        }

        // 2. Consulta ampla ao OpenStreetMap Overpass + Nominatim complementar
        val overpassResults = fetchFromOverpass(latitude, longitude, radiusMeters)
        val nominatimResults = fetchFromNominatimNearby(latitude, longitude, cappedRadiusKm)

        val usedOfflineOnly = overpassResults == null && nominatimResults.isEmpty()
        val combinedOsm = overpassResults.orEmpty() + nominatimResults

        // Mescla colocando catálogo local primeiro e deduplicando por proximidade + nome
        val merged = mutableListOf<ChurchPlace>()
        merged.addAll(localMatches)

        for (osm in combinedOsm) {
            val isDuplicate = merged.any { existing ->
                val gapKm = haversineKm(existing.latitude, existing.longitude, osm.latitude, osm.longitude)
                gapKm < 0.08 || (gapKm < 0.25 && similarNames(existing.name, osm.name))
            }
            if (!isDuplicate) {
                val cached = enrichmentCache[osm.id]
                merged.add(
                    if (cached != null) {
                        osm.copy(
                            photoUrl = cached.photoUrl ?: osm.photoUrl,
                            massScheduleText = cached.massScheduleText ?: osm.massScheduleText,
                            phone = cached.phone ?: osm.phone,
                            website = cached.website ?: osm.website,
                            isScheduleVerified = osm.isScheduleVerified || cached.verifiedOnline
                        )
                    } else osm
                )
            }
        }

        val sorted = merged.sortedWith(
            compareBy<ChurchPlace> { !it.isFromLocalCatalog }.thenBy { it.distanceKm }
        )

        ChurchSearchResult(
            churches = sorted,
            localCatalogCount = localMatches.size,
            osmCount = (sorted.size - localMatches.size).coerceAtLeast(0),
            usedOfflineCatalogOnly = usedOfflineOnly
        )
    }

    /**
     * Atualiza foto real da igreja (Google Maps / Street View, Google Imagens, Bing Imagens verificado
     * com fallback para miniatura CDN HTTPS, DuckDuckGo Imagens, Wikimedia/Wikipedia ou site paroquial)
     * e verifica horários de missas mais recentes online.
     */
    suspend fun enrichChurchDetails(
        church: ChurchPlace,
        forceRefresh: Boolean = false
    ): ChurchPlace = withContext(Dispatchers.IO) {
        val cached = enrichmentCache[church.id]
        if (!forceRefresh && cached != null && !cached.photoUrl.isNullOrBlank()) {
            return@withContext church.copy(
                photoUrl = cached.photoUrl,
                massScheduleText = cached.massScheduleText ?: church.massScheduleText,
                phone = cached.phone ?: church.phone,
                website = cached.website ?: church.website,
                isScheduleVerified = church.isScheduleVerified || cached.verifiedOnline,
                note = if (cached.verifiedOnline) "Horários e foto atualizados online" else church.note
            )
        }

        val searchCity = church.city.ifBlank { church.neighborhood }
        val resolvedWebsite = church.website
        val existingPhoto = if (forceRefresh) null else church.photoUrl

        val (resolvedPhoto, livePair) = coroutineScope {
            val photoDeferred = async {
                if (!existingPhoto.isNullOrBlank()) {
                    existingPhoto
                } else {
                    resolveBestRealChurchPhoto(
                        name = church.name,
                        address = church.address,
                        neighborhood = church.neighborhood,
                        city = searchCity,
                        lat = church.latitude,
                        lng = church.longitude,
                        website = resolvedWebsite
                    )
                }
            }
            val scheduleDeferred = async {
                if (!forceRefresh && cached?.verifiedOnline == true && !cached.massScheduleText.isNullOrBlank()) {
                    cached.massScheduleText to cached.phone
                } else {
                    fetchLiveMassScheduleAndPhone(
                        name = church.name,
                        city = searchCity,
                        website = resolvedWebsite
                    )
                }
            }
            photoDeferred.await() to scheduleDeferred.await()
        }

        val (liveSchedule, livePhone) = livePair
        val verified = liveSchedule != null || church.isScheduleVerified
        val finalSchedule = liveSchedule ?: church.massScheduleText
        val finalPhone = livePhone ?: church.phone
        val finalPhoto = resolvedPhoto ?: church.photoUrl

        enrichmentCache[church.id] = EnrichedChurchMeta(
            photoUrl = finalPhoto,
            massScheduleText = liveSchedule,
            phone = finalPhone,
            website = resolvedWebsite,
            verifiedOnline = verified
        )

        val updatedNote = when {
            liveSchedule != null && !finalPhoto.isNullOrBlank() -> "Horários e foto real atualizados"
            liveSchedule != null -> "Horários verificados online"
            !finalPhoto.isNullOrBlank() -> "Foto real obtida online"
            else -> church.note
        }

        church.copy(
            photoUrl = finalPhoto,
            massScheduleText = finalSchedule,
            phone = finalPhone,
            isScheduleVerified = verified,
            note = updatedNote
        )
    }

    private fun resolveBestRealChurchPhoto(
        name: String,
        address: String,
        neighborhood: String,
        city: String,
        lat: Double,
        lng: Double,
        website: String?
    ): String? {
        fetchGoogleMapsChurchPhoto(
            name = name,
            address = address,
            neighborhood = neighborhood,
            city = city,
            lat = lat,
            lng = lng
        )?.let { return it }

        if (!website.isNullOrBlank()) {
            fetchOgImageFromSite(website)?.let { return it }
        }

        fetchVerifiedBingChurchPhoto(name, neighborhood, city)?.let { return it }

        fetchDuckDuckGoChurchPhoto(name, neighborhood, city)?.let { return it }

        fetchWikimediaAndWikipediaChurchPhoto(name, city, lat, lng)?.let { return it }

        return null
    }

    private fun fetchGoogleMapsChurchPhoto(
        name: String,
        address: String,
        neighborhood: String,
        city: String,
        lat: Double,
        lng: Double
    ): String? {
        val cleanName = name.replace(Regex("\\([^)]*\\)"), "").trim()
        val cleanCity = city.substringBefore("-").trim()
        val validAddress = address.takeIf {
            it.isNotBlank() && !it.contains("OpenStreetMap", true) && !it.contains("Localização", true)
        }.orEmpty()
        val queryWithCity = listOf(cleanName, neighborhood, cleanCity).filter { it.isNotBlank() }.distinct().joinToString(" ")
        val encodedQuery = URLEncoder.encode(queryWithCity, "UTF-8")
        val encodedImageQuery = URLEncoder.encode(
            listOf(cleanName, neighborhood, cleanCity, "igreja catolica").filter { it.isNotBlank() }.distinct().joinToString(" "),
            "UTF-8"
        )
        val encodedFullQuery = URLEncoder.encode(
            listOf(cleanName, validAddress, cleanCity).filter { it.isNotBlank() }.distinct().joinToString(" "),
            "UTF-8"
        )

        val targetUrls = listOf(
            String.format(Locale.US, "https://www.google.com/maps/search/%s/@%.6f,%.6f,17z?hl=pt-BR", encodedQuery, lat, lng),
            "https://www.google.com/search?q=$encodedImageQuery&tbm=isch&hl=pt-BR&gl=br",
            "https://www.google.com/search?q=$encodedFullQuery&hl=pt-BR&gl=br"
        )

        val consentCookie = "CONSENT=YES+cb.20210720-07-p0.pt-BR+FX+410; SOCS=CAESHAgBEhJnd3NfMjAyMzA4MTAtMF9SQzIaB3B0LUJSIAEaBgiA_LyaBg"

        for ((idx, targetUrl) in targetUrls.withIndex()) {
            try {
                val req = Request.Builder()
                    .url(targetUrl)
                    .header("User-Agent", DESKTOP_UA)
                    .header("Accept-Language", "pt-BR,pt;q=0.9")
                    .header("Cookie", consentCookie)
                    .build()
                fastClient.newCall(req).execute().use { resp ->
                    if (!resp.isSuccessful) return@use
                    val rawHtml = resp.body?.string().orEmpty()
                    extractGoogleMapsPhotoUrlFromHtml(rawHtml, cleanName, cleanCity)?.let { return it }
                    if (idx == 1) {
                        extractGoogleImagesFallbackUrl(rawHtml, cleanName, cleanCity)?.let { return it }
                    }
                }
            } catch (_: Exception) {
            }
        }
        return null
    }

    private fun extractGoogleMapsPhotoUrlFromHtml(
        rawHtml: String,
        churchName: String,
        city: String
    ): String? {
        val html = rawHtml
            .replace("\\/", "/")
            .replace("\\u003d", "=")
            .replace("\\u0026", "&")
            .replace("\\u002f", "/")
            .replace("\\x3d", "=")
            .replace("\\x26", "&")
            .replace("\\x2f", "/")

        val tokens = extractDistinctiveChurchTokens(churchName)
        val normPageHead = normalize(html.take(25000))
        val pageHasTokens = tokens.isEmpty() || tokens.any { normPageHead.contains(it) } ||
            normalize(html).let { fullNorm -> tokens.any { fullNorm.contains(it) } }

        // 1. Fotos reais enviadas para o local no Google Maps (lh3..lh6.googleusercontent.com/p/... ou /gps-cs-s/...)
        val gmapsPhotoRegex = Regex(
            """https://lh[3-6]\.googleusercontent\.com/(?:p|gps-cs-s|gps-proxy)/[A-Za-z0-9_\-]+(?:=[A-Za-z0-9_\-]+)?"""
        )
        gmapsPhotoRegex.findAll(html).forEach { match ->
            val raw = match.value
            if (raw.contains("=s16") || raw.contains("=s24") || raw.contains("=s32") || raw.contains("=s48")) {
                return@forEach
            }
            val ctxStart = (match.range.first - 900).coerceAtLeast(0)
            val ctxEnd = (match.range.last + 900).coerceAtMost(html.length)
            val ctx = html.substring(ctxStart, ctxEnd)
            val candidate = if (raw.contains("=")) {
                raw.substringBefore("=") + "=w800-h500-k-no"
            } else {
                "$raw=w800-h500-k-no"
            }
            val ctxRelevant = isChurchImageRelevant(churchName, city, ctx, candidate) || pageHasTokens
            if (ctxRelevant && isReachableImageUrl(candidate)) return candidate
        }

        // 2. Miniaturas reais do Google Street View do endereço da igreja
        val streetViewRegex = Regex(
            """https://(?:streetviewpixels-pa\.googleapis\.com/v1/thumbnail|geo[0-3]\.ggpht\.com/cbk)\?[^\s"'<>\\]+"""
        )
        streetViewRegex.find(html)?.let { match ->
            val svUrl = match.value.replace("&amp;", "&")
            if (svUrl.length > 35 && pageHasTokens && isReachableImageUrl(svUrl)) return svUrl
        }

        // 3. Meta og:image válido do Google Maps
        val ogMaps = Regex("""content=["'](https://lh[3-6]\.googleusercontent\.com/[^"']+)["']""", RegexOption.IGNORE_CASE)
            .find(html)?.groupValues?.getOrNull(1)?.replace("&amp;", "&")
        if (!ogMaps.isNullOrBlank() && !ogMaps.contains("branding") && pageHasTokens && isReachableImageUrl(ogMaps)) {
            return ogMaps
        }

        return null
    }

    private fun extractGoogleImagesFallbackUrl(
        rawHtml: String,
        churchName: String,
        city: String
    ): String? {
        val html = rawHtml
            .replace("\\/", "/")
            .replace("\\u003d", "=")
            .replace("\\u0026", "&")
            .replace("\\u002f", "/")
            .replace("\\x3d", "=")
            .replace("\\x26", "&")

        val fullImageRegex = Regex("""\["(https://[^"\s<>]+?)",\s*(\d{3,4}),\s*(\d{3,4})\]""")
        fullImageRegex.findAll(html).take(14).forEach { m ->
            val url = m.groupValues[1]
            val w = m.groupValues[2].toIntOrNull() ?: 0
            val h = m.groupValues[3].toIntOrNull() ?: 0
            val ctxStart = (m.range.first - 600).coerceAtLeast(0)
            val ctxEnd = (m.range.last + 600).coerceAtMost(html.length)
            val snippet = html.substring(ctxStart, ctxEnd)
            if (w >= 260 && h >= 180 &&
                isAcceptableChurchImageUrl(url) &&
                isChurchImageRelevant(churchName, city, snippet, url) &&
                isReachableImageUrl(url)
            ) {
                return url
            }
        }
        return null
    }

    private fun fetchWikimediaAndWikipediaChurchPhoto(
        name: String,
        city: String,
        lat: Double,
        lng: Double
    ): String? {
        val tokens = extractDistinctiveChurchTokens(name)
        val churchKeywords = listOf("igreja", "paroquia", "catedral", "capela", "santuario", "basilica", "matriz", "church", "cathedral")

        // 1. Wikimedia Commons GeoSearch restrito ao entorno imediato (350m) com validação do nome
        try {
            val url = String.format(
                Locale.US,
                "https://commons.wikimedia.org/w/api.php?action=query&generator=geosearch&ggscoord=%.6f%%7C%.6f&ggsradius=350&ggsnamespace=6&ggslimit=12&prop=imageinfo&iiprop=url&iiurlwidth=800&format=json",
                lat,
                lng
            )
            val req = Request.Builder()
                .url(url)
                .header("User-Agent", "VigiliaCatholicApp/1.6 (contato@vigilia.app)")
                .build()
            fastClient.newCall(req).execute().use { resp ->
                if (resp.isSuccessful) {
                    val body = resp.body?.string().orEmpty()
                    val pages = JSONObject(body).optJSONObject("query")?.optJSONObject("pages")
                    if (pages != null) {
                        val keys = pages.keys()
                        while (keys.hasNext()) {
                            val page = pages.optJSONObject(keys.next()) ?: continue
                            val title = normalize(page.optString("title"))
                            val hasNoun = churchKeywords.any { title.contains(it) }
                            val matchesTokens = tokens.isEmpty() || tokens.any { title.contains(it) }
                            if (!hasNoun || !matchesTokens) continue
                            val thumb = page.optJSONArray("imageinfo")?.optJSONObject(0)
                                ?.let { it.optString("thumburl").ifBlank { it.optString("url") } }
                            if (!thumb.isNullOrBlank() && thumb.startsWith("https://") && !thumb.endsWith(".svg", ignoreCase = true)) {
                                return thumb
                            }
                        }
                    }
                }
            }
        } catch (_: Exception) {
        }

        // 2. Wikipedia PT pageimages por nome + cidade
        try {
            val cleanCity = city.substringBefore("-").trim()
            val q = URLEncoder.encode(listOf(name, cleanCity).filter { it.isNotBlank() }.joinToString(" "), "UTF-8")
            val wpUrl = "https://pt.wikipedia.org/w/api.php?action=query&generator=search&gsrsearch=$q&gsrlimit=5&prop=pageimages&pithumbsize=800&format=json"
            val req = Request.Builder()
                .url(wpUrl)
                .header("User-Agent", "VigiliaCatholicApp/1.6 (contato@vigilia.app)")
                .build()
            fastClient.newCall(req).execute().use { resp ->
                if (resp.isSuccessful) {
                    val body = resp.body?.string().orEmpty()
                    val pages = JSONObject(body).optJSONObject("query")?.optJSONObject("pages")
                    if (pages != null) {
                        val keys = pages.keys()
                        while (keys.hasNext()) {
                            val page = pages.optJSONObject(keys.next()) ?: continue
                            val title = normalize(page.optString("title"))
                            val matchesChurch = churchKeywords.any { title.contains(it) } &&
                                (tokens.isEmpty() || tokens.any { title.contains(it) })
                            if (!matchesChurch) continue
                            val source = page.optJSONObject("thumbnail")?.optString("source")
                            if (!source.isNullOrBlank() && source.startsWith("https://") && !source.endsWith(".svg", true)) {
                                return source
                            }
                        }
                    }
                }
            }
        } catch (_: Exception) {
        }

        return null
    }

    private fun fetchOgImageFromSite(siteUrl: String): String? {
        return try {
            val req = Request.Builder()
                .url(siteUrl)
                .header("User-Agent", DESKTOP_UA)
                .build()
            fastClient.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return null
                val html = resp.body?.string() ?: return null
                val ogRegex = Regex(
                    """<meta\s+[^>]*(?:property|name)=["'](?:og:image|twitter:image)["'][^>]*content=["']([^"']+)["']""",
                    RegexOption.IGNORE_CASE
                )
                val raw = ogRegex.find(html)?.groupValues?.getOrNull(1)?.trim() ?: return null
                val lower = normalize(raw)
                val looksGraphic = listOf("logo", "brasao", "banner", "favicon", "avatar").any { lower.contains(it) }
                if (!looksGraphic && raw.startsWith("https://") && isAcceptableChurchImageUrl(raw) && isReachableImageUrl(raw)) raw else null
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun fetchVerifiedBingChurchPhoto(name: String, neighborhood: String, city: String): String? {
        val cleanName = name.replace(Regex("\\([^)]*\\)"), "").trim()
        val cleanCity = city.substringBefore("-").trim()
        val queries = listOf(
            listOf(cleanName, neighborhood, cleanCity).filter { it.isNotBlank() }.distinct().joinToString(" "),
            listOf(cleanName, cleanCity, "igreja catolica").filter { it.isNotBlank() }.distinct().joinToString(" "),
            listOf(cleanName, cleanCity, "paroquia fachada").filter { it.isNotBlank() }.distinct().joinToString(" ")
        ).distinct()

        for (rawQuery in queries) {
            try {
                val encodedQ = URLEncoder.encode(rawQuery, "UTF-8")
                val bingUrl = "https://www.bing.com/images/search?q=$encodedQ&first=1&mkt=pt-BR"
                val req = Request.Builder()
                    .url(bingUrl)
                    .header("User-Agent", DESKTOP_UA)
                    .header("Accept-Language", "pt-BR,pt;q=0.9")
                    .build()
                fastClient.newCall(req).execute().use { resp ->
                    if (!resp.isSuccessful) return@use
                    val html = resp.body?.string().orEmpty()
                    val blocks = html.split("class=\"iusc\"").drop(1).take(14)
                    val fallbackTurls = mutableListOf<String>()

                    for (block in blocks) {
                        val murl = Regex("""murl&quot;:&quot;(https?://.*?)&quot;""", RegexOption.IGNORE_CASE)
                            .find(block)?.groupValues?.getOrNull(1)?.replace("\\/", "/")?.replace("&amp;", "&")?.trim()
                        val turl = Regex("""turl&quot;:&quot;(https://.*?)&quot;""", RegexOption.IGNORE_CASE)
                            .find(block)?.groupValues?.getOrNull(1)?.replace("\\/", "/")?.replace("&amp;", "&")?.trim()
                            ?: Regex("""src=["'](https://tse\d+\.mm\.bing\.net/th[^"']+)["']""", RegexOption.IGNORE_CASE)
                                .find(block)?.groupValues?.getOrNull(1)?.replace("&amp;", "&")?.trim()

                        val rawTitle = Regex("""t&quot;:&quot;(.*?)&quot;""", RegexOption.IGNORE_CASE)
                            .find(block)?.groupValues?.getOrNull(1)
                            ?: Regex("""(?:aria-label|alt)=["']([^"']{4,140})["']""", RegexOption.IGNORE_CASE)
                                .find(block)?.groupValues?.getOrNull(1)
                            ?: ""

                        if (!isChurchImageRelevant(cleanName, cleanCity, rawTitle, murl.orEmpty())) {
                            continue
                        }

                        if (!murl.isNullOrBlank() && murl.startsWith("https://") && isAcceptableChurchImageUrl(murl)) {
                            if (isReachableImageUrl(murl)) return murl
                        }
                        if (!turl.isNullOrBlank() && turl.startsWith("https://") && isReachableImageUrl(turl)) {
                            fallbackTurls.add(turl)
                        }
                    }

                    fallbackTurls.firstOrNull()?.let { return it }
                }
            } catch (_: Exception) {
            }
        }
        return null
    }

    private fun fetchDuckDuckGoChurchPhoto(name: String, neighborhood: String, city: String): String? {
        return try {
            val cleanName = name.replace(Regex("\\([^)]*\\)"), "").trim()
            val cleanCity = city.substringBefore("-").trim()
            val query = listOf(cleanName, neighborhood, cleanCity, "igreja").filter { it.isNotBlank() }.distinct().joinToString(" ")
            val encodedQ = URLEncoder.encode(query, "UTF-8")

            val initReq = Request.Builder()
                .url("https://duckduckgo.com/?q=$encodedQ&iax=images&ia=images")
                .header("User-Agent", DESKTOP_UA)
                .header("Accept-Language", "pt-BR,pt;q=0.9")
                .build()
            val vqd = fastClient.newCall(initReq).execute().use { resp ->
                if (!resp.isSuccessful) return null
                val html = resp.body?.string().orEmpty()
                Regex("""vqd=["']?([0-9a-zA-Z_-]+)["']?""").find(html)?.groupValues?.getOrNull(1)
            } ?: return null

            val apiReq = Request.Builder()
                .url("https://duckduckgo.com/i.js?l=br-pt&o=json&q=$encodedQ&vqd=$vqd&f=,,,,,&p=1")
                .header("User-Agent", DESKTOP_UA)
                .header("Referer", "https://duckduckgo.com/")
                .build()
            fastClient.newCall(apiReq).execute().use { resp ->
                if (!resp.isSuccessful) return null
                val body = resp.body?.string().orEmpty()
                val results = JSONObject(body).optJSONArray("results") ?: return null
                var fallbackThumb: String? = null

                for (i in 0 until minOf(results.length(), 12)) {
                    val obj = results.optJSONObject(i) ?: continue
                    val imgTitle = obj.optString("title")
                    val imgUrl = obj.optString("image").trim()
                    val thumbUrl = obj.optString("thumbnail").trim()

                    if (!isChurchImageRelevant(cleanName, cleanCity, imgTitle, imgUrl)) {
                        continue
                    }

                    if (imgUrl.startsWith("https://") && isAcceptableChurchImageUrl(imgUrl) && isReachableImageUrl(imgUrl)) {
                        return imgUrl
                    }
                    if (fallbackThumb == null && thumbUrl.startsWith("https://") && isReachableImageUrl(thumbUrl)) {
                        fallbackThumb = thumbUrl
                    }
                }
                fallbackThumb
            }
        } catch (_: Exception) {
            null
        }
    }

    private val imageProbeClient = OkHttpClient.Builder()
        .connectTimeout(3, TimeUnit.SECONDS)
        .readTimeout(4, TimeUnit.SECONDS)
        .followRedirects(true)
        .build()

    private fun isReachableImageUrl(url: String): Boolean {
        return try {
            val req = Request.Builder()
                .url(url)
                .header("User-Agent", DESKTOP_UA)
                .header("Accept", "image/avif,image/webp,image/apng,image/*,*/*;q=0.8")
                .build()
            imageProbeClient.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return false
                val ct = resp.header("Content-Type").orEmpty().lowercase(Locale.ROOT)
                if (ct.isNotBlank() && !ct.startsWith("image/")) return false
                val declaredLength = resp.header("Content-Length")?.toLongOrNull()
                if (declaredLength != null && declaredLength < 1800L) return false
                val stream = resp.body?.byteStream() ?: return false
                val buffer = ByteArray(2048)
                var totalRead = 0
                while (totalRead < 1800) {
                    val read = stream.read(buffer, totalRead, buffer.size - totalRead)
                    if (read <= 0) break
                    totalRead += read
                }
                totalRead >= 1800
            }
        } catch (_: Exception) {
            false
        }
    }

    internal fun isChurchImageRelevant(
        churchName: String,
        city: String,
        titleOrSnippet: String,
        imageUrl: String
    ): Boolean {
        val normText = normalize(titleOrSnippet)
        val normUrl = normalize(imageUrl)
        val rejectedTerms = listOf(
            "logo", "brasao", "convite", "banner", "avatar", "flyer", "cartaz",
            "horario", "missa ao vivo", "folheto", "mapa", "icon", "silhouette",
            "vector", "clipart", "desenho", "youtube.com/vi/"
        )
        if (rejectedTerms.any { normText.contains(it) || normUrl.contains(it) }) return false

        val churchKeywords = listOf(
            "igreja", "paroquia", "catedral", "capela", "santuario",
            "basilica", "matriz", "church", "parish", "cathedral"
        )
        val hasChurchNoun = churchKeywords.any { normText.contains(it) || normUrl.contains(it) } ||
            normUrl.contains("googleusercontent.com/p/") ||
            normUrl.contains("streetviewpixels")

        val cityTokens = normalize(city.substringBefore("-").trim())
            .split(Regex("[^a-z0-9]+"))
            .filter { it.length >= 4 }
        val cityMatch = cityTokens.isNotEmpty() && cityTokens.any { normText.contains(it) || normUrl.contains(it) }

        val distinctiveTokens = extractDistinctiveChurchTokens(churchName)
        if (distinctiveTokens.isNotEmpty()) {
            val tokenMatches = distinctiveTokens.count { normText.contains(it) || normUrl.contains(it) }
            return tokenMatches >= 1 && (hasChurchNoun || cityMatch || tokenMatches >= 2)
        }
        return hasChurchNoun && (cityMatch || normText.contains(normalize(churchName)))
    }

    private fun extractDistinctiveChurchTokens(churchName: String): List<String> {
        val genericWords = setOf(
            "igreja", "catolica", "paroquia", "capela", "santuario", "basilica", "catedral",
            "matriz", "comunidade", "metropolitana", "nacional", "nossa", "senhora", "sao",
            "santa", "santo", "menino", "das", "dos", "de", "do", "da", "e", "em", "no", "na"
        )
        return normalize(churchName)
            .split(Regex("[^a-z0-9]+"))
            .filter { it.length >= 4 && !genericWords.contains(it) }
    }

    private fun isAcceptableChurchImageUrl(url: String): Boolean {
        val lower = url.lowercase(Locale.ROOT)
        if (!lower.startsWith("https://")) return false
        val blockedHosts = listOf(
            "google.com", "gstatic.com", "googleusercontent.com/kp", "bing.com",
            "microsoft.com", "w3.org", "schema.org", "favicon", "sprite",
            "doubleclick", "gravatar", "wordpress.com/wp-includes",
            "lookaside.fbsbx.com", "lookaside.instagram.com",
            ".svg", ".gif"
        )
        return blockedHosts.none { lower.contains(it) }
    }

    companion object {
        private const val DESKTOP_UA =
            "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0.0.0 Safari/537.36"
    }

    private fun fetchLiveMassScheduleAndPhone(
        name: String,
        city: String,
        website: String?
    ): Pair<String?, String?> {
        val candidateTexts = mutableListOf<String>()

        // 1. Site oficial da paróquia (se disponível)
        if (!website.isNullOrBlank()) {
            fetchPlainTextFromUrl(website)?.let { candidateTexts.add(it) }
        }

        // 2. Diretório da Arquidiocese de Goiânia quando aplicável
        val normCity = normalize(city)
        if (normCity.contains("goiania") || normCity.contains("trindade") || normCity.contains("aparecida de goiania") || normCity.contains("senador canedo")) {
            val archQuery = URLEncoder.encode(name.replace("Paróquia ", "", ignoreCase = true), "UTF-8")
            fetchPlainTextFromUrl("https://arquidiocesedegoiania.org.br/?s=$archQuery")?.let {
                candidateTexts.add(it)
            }
        }

        // 3. Busca web de horários atualizados de missas
        val cleanCity = city.substringBefore("-").trim()
        val bingQuery = URLEncoder.encode("\"$name\" $cleanCity \"horário\" missa domingo", "UTF-8")
        fetchPlainTextFromUrl("https://www.bing.com/search?q=$bingQuery")?.let {
            candidateTexts.add(it)
        }

        var extractedSchedule: String? = null
        var extractedPhone: String? = null

        for (text in candidateTexts) {
            if (extractedPhone == null) {
                extractedPhone = Regex("""\(\d{2}\)\s*9?\d{4}-?\d{4}""").find(text)?.value?.trim()
            }
            if (extractedSchedule == null) {
                extractedSchedule = extractScheduleSummaryFromText(text)
            }
            if (extractedSchedule != null && extractedPhone != null) break
        }

        return extractedSchedule to extractedPhone
    }

    private fun fetchPlainTextFromUrl(url: String): String? {
        return try {
            val req = Request.Builder()
                .url(url)
                .header("User-Agent", "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 Chrome/126.0 Mobile Safari/537.36")
                .header("Accept-Language", "pt-BR,pt;q=0.9")
                .build()
            fastClient.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return null
                val html = resp.body?.string() ?: return null
                html.replace(Regex("<script[^>]*>.*?</script>", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)), " ")
                    .replace(Regex("<style[^>]*>.*?</style>", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)), " ")
                    .replace(Regex("<[^>]+>"), " ")
                    .replace("&nbsp;", " ")
                    .replace(Regex("\\s+"), " ")
                    .trim()
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun extractScheduleSummaryFromText(text: String): String? {
        val timePattern = """\b(?:[01]?\d|2[0-3])(?:h(?:[0-5]\d)?|:[0-5]\d)\b"""
        val domRegex = Regex(
            """dom(?:ingo)?s?\s*[:\-–]?\s*((?:às\s*)?$timePattern(?:\s*(?:,|e|/|às|•|-)\s*$timePattern){0,6})""",
            RegexOption.IGNORE_CASE
        )
        val sabRegex = Regex(
            """s[áa]b(?:ado)?s?\s*[:\-–]?\s*((?:às\s*)?$timePattern(?:\s*(?:,|e|/|às|•|-)\s*$timePattern){0,4})""",
            RegexOption.IGNORE_CASE
        )
        val weekRegex = Regex(
            """(?:seg(?:unda)?|ter(?:ça|ca)?|qua(?:rta)?|qui(?:nta)?|sex(?:ta)?)(?:\s*(?:a|e|,|-|à)\s*(?:seg|ter|qua|qui|sex|sáb|sab)[a-záàãâéêíóôõúç]*)?\s*[:\-–]?\s*((?:às\s*)?$timePattern(?:\s*(?:,|e|/|às|•|-)\s*$timePattern){0,4})""",
            RegexOption.IGNORE_CASE
        )

        val domMatch = domRegex.find(text)
        val sabMatch = sabRegex.find(text)
        val weekMatch = weekRegex.find(text)

        if (domMatch == null) return null

        val parts = mutableListOf<String>()
        weekMatch?.let { m ->
            val snippet = m.value.replace(Regex("\\s+"), " ").trim()
            if (snippet.length in 8..65) parts.add(snippet.replaceFirstChar { it.uppercase() })
        }
        sabMatch?.let { m ->
            val times = normalizeTimesList(m.groupValues[1])
            if (times.isNotBlank()) parts.add("Sáb $times")
        }
        val domTimes = normalizeTimesList(domMatch.groupValues[1])
        if (domTimes.isNotBlank()) {
            parts.add("Dom $domTimes")
        }

        val combined = parts.distinct().joinToString(" • ")
        return combined.takeIf { parts.size >= 1 && domTimes.isNotBlank() && it.length in 8..130 }
    }

    private fun normalizeTimesList(raw: String): String {
        val matches = Regex("""\b([01]?\d|2[0-3])(?:h([0-5]\d)?|:([0-5]\d))\b""", RegexOption.IGNORE_CASE)
            .findAll(raw)
            .map { m ->
                val h = m.groupValues[1].padStart(2, '0')
                val min = m.groupValues[2].ifBlank { m.groupValues[3] }
                if (min.isNotBlank() && min != "00") "${h}h$min" else "${h}h"
            }
            .distinct()
            .toList()
        return when (matches.size) {
            0 -> ""
            1 -> matches.first()
            else -> matches.dropLast(1).joinToString(", ") + " e " + matches.last()
        }
    }

    suspend fun geocodeArea(query: String): List<GeocodedArea> = withContext(Dispatchers.IO) {
        val trimmed = query.trim()
        if (trimmed.isBlank()) return@withContext emptyList()
        val encoded = URLEncoder.encode(trimmed, "UTF-8")
        val url = "https://nominatim.openstreetmap.org/search?q=$encoded&format=json&limit=5&accept-language=pt-BR"

        try {
            val request = Request.Builder()
                .url(url)
                .header("User-Agent", "VigiliaCatholicApp/1.5 (contato@vigilia.app)")
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return@withContext emptyList()
                val body = response.body?.string() ?: return@withContext emptyList()
                val array = JSONArray(body)
                val list = mutableListOf<GeocodedArea>()
                for (i in 0 until array.length()) {
                    val obj = array.optJSONObject(i) ?: continue
                    val displayName = obj.optString("display_name")
                    val lat = obj.optString("lat").toDoubleOrNull() ?: continue
                    val lon = obj.optString("lon").toDoubleOrNull() ?: continue
                    if (displayName.isNotBlank()) {
                        list.add(GeocodedArea(displayName, lat, lon))
                    }
                }
                list
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun fetchFromOverpass(
        latitude: Double,
        longitude: Double,
        radiusMeters: Int
    ): List<ChurchPlace>? {
        val overpassQuery = String.format(
            Locale.US,
            """
            [out:json][timeout:20];
            (
              nwr["amenity"="place_of_worship"]["religion"!~"muslim|jewish|buddhist|hindu|spiritist|umbanda|candomble|shinto|sikh|taoist",i]["denomination"!~"evangelical|pentecostal|baptist|adventist|presbyterian|methodist|lutheran|assembly_of_god|jehovah|mormon|latter_day_saints|universal|reformed|anglican|spiritist|orthodox",i](around:%d,%.6f,%.6f);
              nwr["building"~"church|cathedral|chapel",i]["denomination"!~"evangelical|pentecostal|baptist|adventist|presbyterian|methodist|lutheran|assembly_of_god|jehovah|mormon|latter_day_saints|universal|reformed|anglican|spiritist",i](around:%d,%.6f,%.6f);
            );
            out center 300;
            """.trimIndent(),
            radiusMeters, latitude, longitude,
            radiusMeters, latitude, longitude
        )

        val endpoints = listOf(
            "https://overpass-api.de/api/interpreter",
            "https://overpass.kumi.systems/api/interpreter",
            "https://overpass.private.coffee/api/interpreter"
        )

        for (endpoint in endpoints) {
            try {
                val requestBody = ("data=" + URLEncoder.encode(overpassQuery, "UTF-8"))
                    .toRequestBody("application/x-www-form-urlencoded".toMediaType())

                val request = Request.Builder()
                    .url(endpoint)
                    .post(requestBody)
                    .header("User-Agent", "VigiliaCatholicApp/1.5")
                    .build()

                client.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) return@use
                    val raw = response.body?.string() ?: return@use
                    return parseOverpassResponse(raw, latitude, longitude)
                }
            } catch (_: Exception) {
                // Tenta próximo espelho
            }
        }
        return null
    }

    private fun fetchFromNominatimNearby(
        latitude: Double,
        longitude: Double,
        radiusKm: Int
    ): List<ChurchPlace> {
        val deltaLat = radiusKm / 111.0
        val cosLat = cos(Math.toRadians(latitude)).coerceAtLeast(0.2)
        val deltaLon = radiusKm / (111.0 * cosLat)
        val minLon = longitude - deltaLon
        val maxLon = longitude + deltaLon
        val maxLat = latitude + deltaLat
        val minLat = latitude - deltaLat

        val queries = listOf("paroquia", "igreja catolica", "capela")
        val found = mutableListOf<ChurchPlace>()

        for (q in queries) {
            try {
                val encodedQ = URLEncoder.encode(q, "UTF-8")
                val url = String.format(
                    Locale.US,
                    "https://nominatim.openstreetmap.org/search?q=%s&format=jsonv2&addressdetails=1&extratags=1&bounded=1&limit=25&viewbox=%.6f,%.6f,%.6f,%.6f&accept-language=pt-BR",
                    encodedQ, minLon, maxLat, maxLon, minLat
                )
                val req = Request.Builder()
                    .url(url)
                    .header("User-Agent", "VigiliaCatholicApp/1.5 (contato@vigilia.app)")
                    .build()

                client.newCall(req).execute().use { resp ->
                    if (!resp.isSuccessful) return@use
                    val body = resp.body?.string() ?: return@use
                    val arr = JSONArray(body)
                    for (i in 0 until arr.length()) {
                        val obj = arr.optJSONObject(i) ?: continue
                        val lat = obj.optString("lat").toDoubleOrNull() ?: continue
                        val lon = obj.optString("lon").toDoubleOrNull() ?: continue
                        val dist = haversineKm(latitude, longitude, lat, lon)
                        if (dist > radiusKm.toDouble()) continue

                        val name = obj.optString("name").ifBlank {
                            obj.optString("display_name").substringBefore(",").trim()
                        }
                        if (name.isBlank() || isClearlyNonCatholicName(name)) continue

                        val addr = obj.optJSONObject("address")
                        val street = addr?.optString("road")?.trim().orEmpty()
                        val house = addr?.optString("house_number")?.trim().orEmpty()
                        val suburb = addr?.optString("suburb")
                            ?.ifBlank { addr.optString("neighbourhood") }
                            ?.trim().orEmpty()
                        val city = addr?.optString("city")
                            ?.ifBlank { addr.optString("town") }
                            ?.trim().orEmpty()
                        val fullAddr = buildString {
                            if (street.isNotBlank()) {
                                append(street)
                                if (house.isNotBlank()) append(", $house")
                            }
                        }.ifBlank { "Localização no mapa" }

                        val extra = obj.optJSONObject("extratags")
                        val denom = extra?.optString("denomination").orEmpty().lowercase(Locale.ROOT)
                        if (denom.isNotBlank() && !denom.contains("catholic") && !denom.contains("catolic") && !denom.contains("roman")) {
                            continue
                        }

                        val rawServiceTimes = extra?.optString("service_times")?.takeIf { it.isNotBlank() }
                        val rawOpening = extra?.optString("opening_hours")?.takeIf { it.isNotBlank() }
                        val schedule = rawServiceTimes ?: rawOpening ?: "Ter a Sáb 19h • Dom 08h, 10h e 19h"
                        val commonsPhoto = resolveCommonsTagToUrl(extra?.optString("wikimedia_commons").orEmpty())
                            ?: extra?.optString("image")?.takeIf { it.startsWith("http") }

                        found.add(
                            ChurchPlace(
                                id = "nom_${obj.optLong("place_id")}",
                                name = name,
                                address = fullAddr,
                                neighborhood = suburb,
                                city = city,
                                latitude = lat,
                                longitude = lon,
                                distanceKm = dist,
                                category = inferCategory(name),
                                isFromLocalCatalog = false,
                                note = if (rawServiceTimes != null) {
                                    "Horário registrado no mapa"
                                } else {
                                    "Horário habitual de referência (buscando atualização...)"
                                },
                                photoUrl = commonsPhoto,
                                massScheduleText = schedule,
                                phone = extra?.optString("phone")?.takeIf { it.isNotBlank() }
                                    ?: extra?.optString("contact:phone")?.takeIf { it.isNotBlank() },
                                website = extra?.optString("website")?.takeIf { it.isNotBlank() }
                                    ?: extra?.optString("contact:website")?.takeIf { it.isNotBlank() },
                                isScheduleVerified = rawServiceTimes != null
                            )
                        )
                    }
                }
            } catch (_: Exception) {
                // Ignora falha pontual do Nominatim
            }
        }
        return found
    }

    private fun parseOverpassResponse(
        jsonRaw: String,
        originLat: Double,
        originLng: Double
    ): List<ChurchPlace> {
        val root = JSONObject(jsonRaw)
        val elements = root.optJSONArray("elements") ?: return emptyList()
        val seenIds = mutableSetOf<String>()
        val results = mutableListOf<ChurchPlace>()

        for (i in 0 until elements.length()) {
            val el = elements.optJSONObject(i) ?: continue
            val tags = el.optJSONObject("tags") ?: continue
            val denom = tags.optString("denomination").lowercase(Locale.ROOT)
            val isExplicitCatholic = denom.contains("catholic") || denom.contains("catolic") || denom.contains("roman")

            val rawName = tags.optString("name").trim().ifBlank {
                if (isExplicitCatholic) "Igreja Católica" else ""
            }
            if (rawName.isBlank()) continue

            if (denom.isNotBlank() && !isExplicitCatholic) {
                continue
            }
            if (!isExplicitCatholic && isClearlyNonCatholicName(rawName)) {
                continue
            }

            val center = el.optJSONObject("center")
            val lat = if (el.has("lat")) el.optDouble("lat") else center?.optDouble("lat") ?: Double.NaN
            val lon = if (el.has("lon")) el.optDouble("lon") else center?.optDouble("lon") ?: Double.NaN
            if (lat.isNaN() || lon.isNaN()) continue

            val id = "osm_${el.optString("type")}_${el.optLong("id")}"
            if (!seenIds.add(id)) continue

            val street = tags.optString("addr:street").trim()
            val number = tags.optString("addr:housenumber").trim()
            val suburb = tags.optString("addr:suburb").ifBlank { tags.optString("addr:neighbourhood") }.trim()
            val city = tags.optString("addr:city").trim()

            val address = buildString {
                if (street.isNotBlank()) {
                    append(street)
                    if (number.isNotBlank()) append(", $number")
                }
            }.ifBlank { "Endereço no mapa OpenStreetMap" }

            val massTimesTag = tags.optString("service_times")
                .ifBlank { tags.optString("mass_times") }
                .ifBlank { tags.optString("opening_hours") }
                .trim()
            val schedule = massTimesTag.ifBlank { "Ter a Sáb 19h • Dom 08h, 10h e 19h" }
            val photo = tags.optString("image").takeIf { it.startsWith("http") }
                ?: tags.optString("contact:photo").takeIf { it.startsWith("http") }
                ?: resolveCommonsTagToUrl(tags.optString("wikimedia_commons"))

            val distKm = haversineKm(originLat, originLng, lat, lon)
            results.add(
                ChurchPlace(
                    id = id,
                    name = rawName,
                    address = address,
                    neighborhood = suburb,
                    city = city,
                    latitude = lat,
                    longitude = lon,
                    distanceKm = distKm,
                    category = inferCategory(rawName),
                    isFromLocalCatalog = false,
                    note = if (massTimesTag.isNotBlank()) {
                        "Horário registrado no mapa"
                    } else {
                        "Horário habitual de referência (buscando atualização...)"
                    },
                    photoUrl = photo,
                    massScheduleText = schedule,
                    phone = tags.optString("phone").ifBlank { tags.optString("contact:phone") }.takeIf { it.isNotBlank() },
                    website = tags.optString("website").ifBlank { tags.optString("contact:website") }.takeIf { it.isNotBlank() },
                    isScheduleVerified = massTimesTag.isNotBlank()
                )
            )
        }
        return results
    }

    private fun resolveCommonsTagToUrl(rawTag: String): String? {
        val trimmed = rawTag.trim()
        if (trimmed.isBlank()) return null
        val filePart = when {
            trimmed.startsWith("File:", ignoreCase = true) -> trimmed.substringAfter(":").trim()
            trimmed.startsWith("http", ignoreCase = true) -> return trimmed
            else -> return null
        }
        val encoded = URLEncoder.encode(filePart.replace(" ", "_"), "UTF-8")
        return "https://commons.wikimedia.org/wiki/Special:FilePath/$encoded?width=800"
    }

    private fun isClearlyNonCatholicName(rawName: String): Boolean {
        val lower = rawName.lowercase(Locale("pt", "BR"))
        val blockedTerms = listOf(
            "assembleia de deus", "assembléia de deus", "batista", "adventista", "presbiteriana",
            "metodista", "universal", "quadrangular", "luterana", "testemunhas de jeov",
            "salão do reino", "salao do reino", "mórmon", "mormon", "santos dos últimos dias",
            "congregação cristã", "congregacao crista", "bola de neve", "sara nossa terra",
            "renascer", "fonte da vida", "videira", "paz e vida", "internacional da graça",
            "mundial do poder", "deus é amor", "deus e amor", "centro espírita", "centro espirita",
            "kardecista", "umbanda", "candomblé", "candomble", "terreiro", "sinagoga", "mesquita",
            "evangélica", "evangelica", "pentecostal", "ministério", "ministerio", "o brasil para cristo"
        )
        return blockedTerms.any { lower.contains(it) }
    }

    private fun inferCategory(rawName: String): ChurchCategory {
        val lowerName = rawName.lowercase(Locale("pt", "BR"))
        return when {
            lowerName.contains("catedral") -> ChurchCategory.CATHEDRAL
            lowerName.contains("santuário") || lowerName.contains("santuario") || lowerName.contains("basílica") || lowerName.contains("basilica") -> ChurchCategory.SANCTUARY
            lowerName.contains("capela") || lowerName.contains("comunidade") -> ChurchCategory.CHAPEL
            lowerName.contains("paróquia") || lowerName.contains("paroquia") || lowerName.contains("matriz") -> ChurchCategory.PARISH
            else -> ChurchCategory.CHURCH
        }
    }

    private fun similarNames(a: String, b: String): Boolean {
        val na = normalize(a).replace("paroquia", "").replace("igreja", "").trim()
        val nb = normalize(b).replace("paroquia", "").replace("igreja", "").trim()
        if (na.isBlank() || nb.isBlank()) return false
        return na.contains(nb) || nb.contains(na)
    }

    private fun normalize(input: String): String {
        val decomposed = Normalizer.normalize(input.lowercase(Locale("pt", "BR")), Normalizer.Form.NFD)
        return decomposed.replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "").trim()
    }

    private fun haversineKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val r = 6371.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2) * sin(dLat / 2) +
            cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
            sin(dLon / 2) * sin(dLon / 2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return r * c
    }
}
