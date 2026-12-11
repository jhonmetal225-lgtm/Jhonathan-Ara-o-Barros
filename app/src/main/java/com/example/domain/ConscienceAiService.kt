package com.example.domain

import android.util.Log
import com.example.model.ConscienceAnalysis
import com.example.model.ConscienceVerdict
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "ConscienceAiService"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded"
)

class ConscienceAiService {

    private val conscienceSchema = Schema.obj(
        properties = mapOf(
            "verdict" to Schema.enumeration(
                values = listOf("VENIAL", "MORTAL", "NO_GRAVE_FAULT", "NEEDS_DETAIL"),
                description = "Classificação moral católica: VENIAL, MORTAL, NO_GRAVE_FAULT ou NEEDS_DETAIL."
            ),
            "headline" to Schema.string(
                description = "Título claro em português (ex.: Sugere pecado venial, Sugere pecado mortal)."
            ),
            "explanation" to Schema.string(
                description = "Explicação fiel ao Catecismo da Igreja Católica e à teologia moral dos padres sobre o porquê da classificação."
            ),
            "matterDetail" to Schema.string(
                description = "Análise da matéria envolvida (grave ou leve) segundo os Mandamentos e o CIC."
            ),
            "knowledgeDetail" to Schema.string(
                description = "Análise do pleno conhecimento na situação descrita."
            ),
            "consentDetail" to Schema.string(
                description = "Análise do consentimento deliberado e liberdade na situação descrita."
            ),
            "missingDetailPrompt" to Schema.string(
                description = "Pergunta objetiva apenas se verdict for NEEDS_DETAIL; caso contrário null.",
                nullable = true
            ),
            "pastoralGuidance" to Schema.string(
                description = "Orientação pastoral prática (Ato Penitencial e Comunhão se venial; Confissão sacramental se mortal)."
            )
        ),
        optionalProperties = listOf("missingDetailPrompt")
    )

    private val systemPrompt = content {
        text(
            """
            Você é um assistente de teologia moral católica fiel ao Magistério da Igreja Católica, ao Catecismo da Igreja Católica (CIC 1854–1864) e à orientação pastoral de confessores e padres católicos.

            Sua tarefa é examinar a situação escrita pelo fiel em português e identificar AUTOMATICAMENTE se ela configura ou sugere:
            - "VENIAL": falta de matéria leve, ou falta em matéria séria cometida sem pleno conhecimento ou sem consentimento deliberado. Deixe claro que pecados veniais são perdoados no Ato Penitencial da Missa com arrependimento sincero, permitindo comungar.
            - "MORTAL": quando reúne matéria grave (contra os Dez Mandamentos / preceitos da Igreja / caridade grave), consciência clara e consentimento livre/deliberado (ou é objetivamente um pecado grave praticado voluntariamente, como faltar à Missa dominical sem motivo grave, comungar em pecado grave consciente, adultério, pornografia consentida, roubo relevante, aborto, ocultismo aderido, ódio grave, calúnia grave). Oriente buscar a Confissão sacramental antes de comungar.
            - "NO_GRAVE_FAULT": quando foi apenas tentação rejeitada sem consentimento, acidente involuntário ou impedimento real (como doença grave impedindo a Missa).
            - "NEEDS_DETAIL": use SOMENTE se o relato for vago demais para saber sequer qual foi o ato (ex.: "fiz uma coisa ruim") ou se faltar uma circunstância essencial que muda totalmente entre venial e mortal (ex.: "menti" sem saber se causou dano grave, ou "não fui à missa" sem dizer se foi por preguiça ou doença). Em todos os outros casos cotidianos claros (ex.: briguei, xinguei no trânsito, tive inveja, fofoquei, comi demais, me distraí na oração, desejei o mal de propósito, roubei algo valioso, etc.), classifique diretamente como VENIAL ou MORTAL e explique os motivos teológicos com clareza e caridade.

            Responda sempre em português do Brasil, de forma respeitosa, precisa e acolhedora.
            """.trimIndent()
        )
    }

    private fun buildModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = systemPrompt,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = conscienceSchema
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryModel by lazy {
        buildModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
    }

    private val fallbackModel by lazy {
        buildModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    suspend fun analyzeSituation(situationText: String): ConscienceAnalysis {
        val prompt = """
            Situação descrita pelo fiel para Exame de Consciência:
            "$situationText"
            
            Analise de acordo com o Catecismo da Igreja Católica (CIC) e a teologia moral dos padres.
        """.trimIndent()

        val jsonString = runWithFallback { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                }
            }
            buffer.toString()
        }

        if (jsonString.isBlank()) {
            throw IllegalStateException("O serviço de análise retornou resposta vazia.")
        }

        val json = JSONObject(jsonString)
        val verdictStr = json.optString("verdict", "VENIAL").uppercase()
        val verdict = when (verdictStr) {
            "MORTAL" -> ConscienceVerdict.MORTAL
            "NO_GRAVE_FAULT" -> ConscienceVerdict.NO_GRAVE_FAULT
            "NEEDS_DETAIL" -> ConscienceVerdict.NEEDS_DETAIL
            else -> ConscienceVerdict.VENIAL
        }
        val missingPrompt = json.optString("missingDetailPrompt")
            .takeIf { it.isNotBlank() && !it.equals("null", ignoreCase = true) }

        return ConscienceAnalysis(
            verdict = verdict,
            headline = json.optString("headline").ifBlank { verdict.labelPt },
            explanation = json.optString("explanation"),
            matterDetail = json.optString("matterDetail"),
            knowledgeDetail = json.optString("knowledgeDetail"),
            consentDetail = json.optString("consentDetail"),
            missingDetailPrompt = if (verdict == ConscienceVerdict.NEEDS_DETAIL) missingPrompt else null,
            pastoralGuidance = json.optString("pastoralGuidance")
        )
    }
}
