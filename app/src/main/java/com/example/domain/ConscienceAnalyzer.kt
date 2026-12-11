package com.example.domain

import com.example.model.ConscienceAnalysis
import com.example.model.ConscienceVerdict
import java.text.Normalizer

/**
 * Analisador local de Exame de Consciência baseado nos critérios clássicos do
 * Catecismo da Igreja Católica (CIC 1854–1864):
 * 1. Matéria (grave ou leve)
 * 2. Pleno conhecimento / consciência
 * 3. Consentimento deliberado / liberdade
 *
 * Toda análise ocorre exclusivamente em memória no aparelho, sem salvar nem enviar relatos.
 */
object ConscienceAnalyzer {

    private data class SinPattern(
        val keywords: List<String>,
        val theme: String,
        val isGrave: Boolean,
        val matterReason: String,
        val decisiveQuestionIfUnclear: String
    )

    private val gravePatterns = listOf(
        SinPattern(
            keywords = listOf("missa", "domingo", "preceito", "festejar", "dia do senhor", "faltei a igreja", "nao fui a missa", "deixei de ir a missa"),
            theme = "Preceito dominical e culto a Deus",
            isGrave = true,
            matterReason = "Faltar deliberadamente à Santa Missa nos domingos ou dias de preceito atinge o 3º Mandamento e constitui matéria grave (CIC 2181).",
            decisiveQuestionIfUnclear = "Você faltou por escolha livre e sem motivo sério, ou houve impedimento grave (doença, emergência familiar, trabalho inadiável ou impossibilidade real)?"
        ),
        SinPattern(
            keywords = listOf("comunguei", "comunhao", "eucaristia", "sacrilegio", "sem me confessar", "estado de pecado"),
            theme = "Recepção da Eucaristia",
            isGrave = true,
            matterReason = "Receber a Sagrada Comunhão tendo consciência de estar em pecado grave sem prévia Confissão é matéria grave contra a santidade da Eucaristia (CIC 1385).",
            decisiveQuestionIfUnclear = "Você tinha consciência clara de estar em pecado mortal no momento de comungar, ou agiu por dúvida sincera / esquecimento?"
        ),
        SinPattern(
            keywords = listOf("pornografia", "porno", "masturb", "impureza", "adulterio", "trai", "traicao", "fornic", "sexo fora", "relacao sexual", "infidelidade", "prostitu", "luxuria"),
            theme = "Castidade e pureza do coração",
            isGrave = true,
            matterReason = "Atos deliberados contra a castidade, o matrimônio ou o uso da sexualidade fora da aliança conjugal configuram matéria grave (CIC 2351–2356).",
            decisiveQuestionIfUnclear = "Houve consentimento livre e deliberado no ato, ou tratou-se apenas de tentação/pensamento repentino rejeitado, ou de forte pressão compulsiva que reduziu sua liberdade?"
        ),
        SinPattern(
            keywords = listOf("roubei", "furtei", "desviei", "fraude", "golpe", "suborno", "corrupcao", "nao paguei", "apropriei", "dinheiro que nao era meu", "soneguei", "calote"),
            theme = "Justiça e 7º Mandamento",
            isGrave = true,
            matterReason = "Apropriar-se injustamente de bens alheios, fraudar ou lesar alguém em valor relevante fere a justiça e configura matéria grave (CIC 2408–2414).",
            decisiveQuestionIfUnclear = "O prejuízo causado foi significativo ou o bem era de valor relevante? Além disso, você agiu conscientemente ou por engano sem intenção de lesar?"
        ),
        SinPattern(
            keywords = listOf("aborto", "abortei", "matei", "homicidio", "suicidio", "agredi", "bati", "espanc", "violencia", "ameacei", "coloquei em risco a vida"),
            theme = "Dignidade da vida humana (5º Mandamento)",
            isGrave = true,
            matterReason = "Atentar contra a vida humana, a integridade física ou agredir gravemente o próximo fere o 5º Mandamento e constitui matéria grave (CIC 2258–2272).",
            decisiveQuestionIfUnclear = "Você agiu de forma livre e consciente querendo o mal ou assumindo o risco grave, ou foi reação involuntária / legítima defesa / coação?"
        ),
        SinPattern(
            keywords = listOf("calunia", "caluniei", "difam", "falso testemunho", "destrui a reputacao", "acusei injustamente", "inventei mentira grave"),
            theme = "Verdade e honra do próximo (8º Mandamento)",
            isGrave = true,
            matterReason = "Caluniar, levantar falso testemunho ou destruir gravemente a fama de alguém causa dano sério e é matéria grave (CIC 2475–2479).",
            decisiveQuestionIfUnclear = "O que foi dito prejudicou seriamente a honra, o emprego ou a vida de alguém, e você sabia que era falso ou injusto ao falar?"
        ),
        SinPattern(
            keywords = listOf("blasfemei", "blasfemia", "amaldicoei a deus", "xinguei deus", "ocultismo", "feiticaria", "macumba", "tarot", "astrologia", "espiritismo", "amarração", "amarracao", "invocar espiritos"),
            theme = "1º e 2º Mandamentos — Fé e reverência a Deus",
            isGrave = true,
            matterReason = "Práticas de ocultismo, invocação fora de Deus ou blasfêmia direta contra o Senhor ferem o 1º e o 2º Mandamentos (CIC 2115–2117, 2148).",
            decisiveQuestionIfUnclear = "Você procurou ou praticou isso sabendo que contradiz a fé católica e aderindo com vontade livre, ou agiu por simples desconhecimento ou curiosidade sem adesão?"
        ),
        SinPattern(
            keywords = listOf("odio", "desejei a morte", "desejei mal grave", "nao perdoo", "recusei perdoar", "vinganca"),
            theme = "Caridade cristã e perdão",
            isGrave = true,
            matterReason = "Alimentar ódio deliberado, desejar um mal grave ao próximo ou planejar vingança opõe-se diretamente à caridade e configura matéria grave (CIC 2302–2303).",
            decisiveQuestionIfUnclear = "Foi um desejo alimentado e consentido pela vontade, ou apenas um sentimento passageiro de mágoa/raiva contra o qual você lutou?"
        ),
        SinPattern(
            keywords = listOf("confissao", "escondi pecado", "menti na confissao", "omiti pecado"),
            theme = "Sinceridade no Sacramento da Reconciliação",
            isGrave = true,
            matterReason = "Calar deliberadamente um pecado grave na Confissão torna o sacramento inválido e configura matéria grave (CIC 1456).",
            decisiveQuestionIfUnclear = "Você escondeu o pecado de propósito por vergonha ou medo, ou simplesmente esqueceu na hora da confissão?"
        ),
        SinPattern(
            keywords = listOf("menti", "mentira", "enganei", "fingi"),
            theme = "Verdade e sinceridade (8º Mandamento)",
            isGrave = false,
            matterReason = "A mentira fere a verdade; em si mesma costuma ser venial quando não causa dano grave, mas torna-se grave se prejudicar seriamente alguém na honra, bens ou consciência (CIC 2484).",
            decisiveQuestionIfUnclear = "Essa mentira causou algum dano sério a alguém (prejuízo financeiro, familiar, profissional ou moral), ou foi uma omissão/desculpa pequena?"
        ),
        SinPattern(
            keywords = listOf("bebi demais", "embriaguez", "droga", "cocaina", "maconha", "fiquei bebado", "perdi a razao", "enchi a cara"),
            theme = "Sobriedade e temperança",
            isGrave = true,
            matterReason = "Embriagar-se deliberadamente até perder o uso da razão ou usar drogas ilícitas coloca em risco a lucidez e a saúde, configurando matéria grave (CIC 2290–2291).",
            decisiveQuestionIfUnclear = "Você buscou ou aceitou perder a consciência/sobriedade de propósito, ou excedeu-se sem perceber o efeito e sem intenção?"
        ),
        SinPattern(
            keywords = listOf("contracept", "camisinha", "pilula", "diu", "anticoncepcional"),
            theme = "Abertura à vida no matrimônio",
            isGrave = true,
            matterReason = "Segundo o ensinamento da Igreja (Humanae Vitae e CIC 2370), o uso intencional de meios contraceptivos artificiais no ato conjugal toca matéria séria, exigindo discernimento com o confessor conforme as circunstâncias concretas.",
            decisiveQuestionIfUnclear = "A decisão foi tomada com pleno conhecimento do ensino da Igreja e escolha livre, ou sob ignorância, dúvida ou pressão séria?"
        )
    )

    private val venialPatterns = listOf(
        SinPattern(
            keywords = listOf("impaciencia", "impaciente", "gritei", "briguei", "discuti", "fui grosso", "grossa", "mal humor", "irritei", "raiva", "xinguei", "palavrao", "ofendi", "perdi a paciencia", "tratei mal"),
            theme = "Paciência, mansidão e domínio da língua",
            isGrave = false,
            matterReason = "Explosões passageiras de impaciência, palavrões no trânsito ou discussão sem ódio duradouro nem dano grave costumam ser matéria leve (pecado venial).",
            decisiveQuestionIfUnclear = ""
        ),
        SinPattern(
            keywords = listOf("fofoca", "fofoquei", "falei mal", "julguei", "critiquei", "murmurei", "reclamei", "maledicencia", "falta de caridade"),
            theme = "Caridade nas palavras",
            isGrave = false,
            matterReason = "Comentários críticos, murmuração, julgamento temerário leve ou fofoca sem intenção de destruir a reputação grave do próximo configuram normalmente pecado venial.",
            decisiveQuestionIfUnclear = ""
        ),
        SinPattern(
            keywords = listOf("preguica", "procrastinei", "deixei de rezar", "nao rezei", "distracao", "distrai na missa", "gula", "comi demais", "vaidade", "orgulho", "inveja", "cobic", "celular na missa", "mexi no celular"),
            theme = "Fervor espiritual e virtudes cotidianas",
            isGrave = false,
            matterReason = "Faltas cotidianas como preguiça espiritual, distração na oração, gula leve, vaidade ou inveja passageira ferem a caridade sem rompê-la totalmente, caracterizando pecado venial (CIC 1862).",
            decisiveQuestionIfUnclear = ""
        ),
        SinPattern(
            keywords = listOf("atrasei", "cheguei atrasado", "desobedeci", "respondi mal", "descuido", "omiti", "nao ajudei", "deixei de ajudar", "egoismo", "desperdicei"),
            theme = "Responsabilidade, obediência e caridade cotidiana",
            isGrave = false,
            matterReason = "Pequenos descuidos, atrasos, respostas ríspidas ou omissões leves de caridade sem prejuízo grave enquadram-se habitualmente como pecado venial.",
            decisiveQuestionIfUnclear = ""
        )
    )

    private val deliberateKeywords = listOf(
        "de proposito", "proposito", "sabendo", "consciente", "conscientemente", "quis", "queria",
        "planejei", "deliberad", "vontade propria", "por querer", "intencional", "mesmo sabendo",
        "insisti", "livremente", "escolhi", "decidi fazer", "sabia que era pecado", "sabia que era errado"
    )

    private val mitigatingKeywords = listOf(
        "sem querer", "acidente", "acidental", "esqueci", "esquecimento", "nao sabia", "desconhecia",
        "involuntari", "pensamento intrusivo", "rejeitei", "tentei evitar", "nao consenti", "lutei contra",
        "forcad", "obrigad", "coagid", "doente", "doenca", "hospital", "emergencia", "trabalho inadiavel",
        "nao tinha como", "impossivel", "sonolent", "dormindo", "sem perceber", "vicio", "compulsao", "compulsivo"
    )

    private val graveHarmModifiers = listOf(
        "prejuizo grave", "prejudiquei muito", "valor alto", "muito dinheiro", "destrui", "grave",
        "serio", "demitido", "separacao", "ferimento", "machuquei"
    )

    private val lightHarmModifiers = listOf(
        "pequeno", "pequena", "sem prejuizo", "bobeira", "besteira", "leve", "pouco", "nao prejudicou"
    )

    fun analyze(rawInput: String): ConscienceAnalysis {
        val text = normalize(rawInput)
        if (text.length < 6) {
            return ConscienceAnalysis(
                verdict = ConscienceVerdict.NEEDS_DETAIL,
                headline = "Falta descrever o que aconteceu",
                explanation = "Escreva com suas palavras a atitude, o pensamento ou a omissão que deseja examinar.",
                matterDetail = "Ainda não há relato suficiente para identificar a matéria.",
                knowledgeDetail = "Não informado.",
                consentDetail = "Não informado.",
                missingDetailPrompt = "Falta um detalhe decisivo: descreva o que aconteceu, se você tinha consciência na hora e se fez por escolha livre.",
                pastoralGuidance = "Não é necessário usar termos técnicos. Conte simplesmente o ocorrido; nada fica gravado no aparelho."
            )
        }

        val hasDeliberate = deliberateKeywords.any { text.contains(it) }
        val hasMitigating = mitigatingKeywords.any { text.contains(it) }
        val hasGraveModifier = graveHarmModifiers.any { text.contains(it) }
        val hasLightModifier = lightHarmModifiers.any { text.contains(it) }

        val matchedGrave = gravePatterns.firstOrNull { pattern ->
            pattern.keywords.any { kw -> text.contains(kw) }
        }
        val matchedVenial = venialPatterns.firstOrNull { pattern ->
            pattern.keywords.any { kw -> text.contains(kw) }
        }

        // Caso especial: pensamento ou tentação sem consentimento
        val isPureTemptation = (text.contains("pensamento") || text.contains("tentacao") || text.contains("vontade de")) &&
            (text.contains("rejeitei") || text.contains("nao fiz") || text.contains("nao consenti") || text.contains("lutei"))

        if (isPureTemptation) {
            return ConscienceAnalysis(
                verdict = ConscienceVerdict.NO_GRAVE_FAULT,
                headline = "Tentação não é pecado quando não há consentimento",
                explanation = "Ter um pensamento mau ou sentir uma tentação, sem aceitá-la na vontade, não constitui pecado mortal nem rompe a amizade com Deus.",
                matterDetail = "Impulso ou pensamento involuntário.",
                knowledgeDetail = "Você percebeu que não era bom e procurou afastar.",
                consentDetail = "Não houve consentimento deliberado da vontade.",
                missingDetailPrompt = null,
                pastoralGuidance = "Agradeça a Deus pela firmeza, renove a vigilância e faça uma breve oração."
            )
        }

        // Caso especial: "menti" precisa de contexto de dano ou intenção
        if (matchedGrave != null && matchedGrave.theme.startsWith("Verdade e sinceridade") && !matchedGrave.isGrave) {
            return analyzeLieCase(matchedGrave, hasDeliberate, hasMitigating, hasGraveModifier, hasLightModifier)
        }

        if (matchedGrave != null) {
            if (hasMitigating && !hasDeliberate) {
                val isGenuineImpossibility = text.contains("doent") || text.contains("hospital") ||
                    text.contains("emergencia") || text.contains("esqueci") ||
                    text.contains("acidente") || text.contains("nao sabia") || text.contains("sem querer")
                return if (isGenuineImpossibility) {
                    ConscienceAnalysis(
                        verdict = ConscienceVerdict.NO_GRAVE_FAULT,
                        headline = "Indício de ausência de culpa grave (ou falta leve)",
                        explanation = "Embora o tema envolva matéria séria (${matchedGrave.theme}), seu relato indica falta de pleno conhecimento, impossibilidade real ou ausência de intenção livre.",
                        matterDetail = matchedGrave.matterReason,
                        knowledgeDetail = "Há sinal de desconhecimento, esquecimento ou impedimento sério.",
                        consentDetail = "A liberdade plena de escolha parece ausente ou bastante reduzida.",
                        missingDetailPrompt = null,
                        pastoralGuidance = "Se houver dúvida sobre o grau de liberdade ou negligência prévia, você pode mencionar em confissão para ter paz de espírito."
                    )
                } else {
                    ConscienceAnalysis(
                        verdict = ConscienceVerdict.VENIAL,
                        headline = "Sugere pecado venial",
                        explanation = "O tema toca em matéria séria (${matchedGrave.theme}), porém você indicou fatores que reduziram o pleno conhecimento ou o consentimento livre (como impulso, fraqueza habitual ou pressão). Sem os três requisitos juntos, não se configura pecado mortal (CIC 1859–1860).",
                        matterDetail = matchedGrave.matterReason,
                        knowledgeDetail = "Consciência presente ou parcial no momento do ato.",
                        consentDetail = "Consentimento atenuado por impulso, hábito ou redução da liberdade.",
                        missingDetailPrompt = null,
                        pastoralGuidance = "Faça um Ato de Contrição sincero, peça a graça de Deus e procure a Confissão para fortalecer a vontade."
                    )
                }
            }

            if (hasDeliberate) {
                return ConscienceAnalysis(
                    verdict = ConscienceVerdict.MORTAL,
                    headline = "Sugere pecado mortal",
                    explanation = "Seu relato reúne os três elementos que a Igreja ensina para o pecado mortal (CIC 1857): matéria grave (${matchedGrave.theme}), conhecimento de que era errado e consentimento deliberado da vontade.",
                    matterDetail = matchedGrave.matterReason,
                    knowledgeDetail = "Havia consciência da gravidade moral do ato.",
                    consentDetail = "O relato indica escolha livre e deliberada.",
                    missingDetailPrompt = null,
                    pastoralGuidance = "Procure o sacramento da Confissão com um sacerdote antes de comungar, levando arrependimento sincero e propósito de mudança."
                )
            }

            // Matéria grave identificada, mas falta detalhe decisivo sobre conhecimento/consentimento/impedimento
            return ConscienceAnalysis(
                verdict = ConscienceVerdict.NEEDS_DETAIL,
                headline = "Falta um detalhe decisivo",
                explanation = "O assunto citado (${matchedGrave.theme}) envolve matéria grave, mas o relato ainda não esclarece se houve pleno conhecimento e consentimento livre — condições indispensáveis para distinguir entre pecado mortal, venial ou ausência de culpa.",
                matterDetail = matchedGrave.matterReason,
                knowledgeDetail = "Ainda não ficou claro se você sabia ou percebeu na hora.",
                consentDetail = "Ainda não ficou claro se foi uma escolha livre ou se houve impedimento/impulso.",
                missingDetailPrompt = "Falta um detalhe decisivo: ${matchedGrave.decisiveQuestionIfUnclear} Acrescente esse detalhe no mesmo campo acima e toque em Analisar situação.",
                pastoralGuidance = "Complete a descrição no campo acima para obter uma orientação mais precisa."
            )
        }

        if (matchedVenial != null) {
            return if (hasGraveModifier) {
                ConscienceAnalysis(
                    verdict = ConscienceVerdict.NEEDS_DETAIL,
                    headline = "Falta um detalhe decisivo",
                    explanation = "Normalmente esse tema (${matchedVenial.theme}) é matéria leve, mas você mencionou que houve consequência grave ou prejuízo sério.",
                    matterDetail = matchedVenial.matterReason,
                    knowledgeDetail = if (hasDeliberate) "Consciente do ato." else "Não detalhado.",
                    consentDetail = if (hasDeliberate) "Escolha deliberada indicada." else "Não detalhado.",
                    missingDetailPrompt = "Falta um detalhe decisivo: você quis causar esse prejuízo grave de propósito ou a consequência fugiu do seu controle? Acrescente isso no mesmo campo.",
                    pastoralGuidance = "Esclareça sua intenção e a gravidade do dano no mesmo texto acima."
                )
            } else {
                ConscienceAnalysis(
                    verdict = ConscienceVerdict.VENIAL,
                    headline = "Sugere pecado venial",
                    explanation = "${matchedVenial.matterReason} Mesmo quando cometido conscientemente, uma falta de matéria leve não rompe a graça santificante, sendo classificada como pecado venial (CIC 1862–1863).",
                    matterDetail = matchedVenial.matterReason,
                    knowledgeDetail = if (hasMitigating) "Atenção reduzida ou momento de fraqueza." else "Consciência comum de pequena falta.",
                    consentDetail = if (hasDeliberate) "Consentimento em matéria leve." else "Reação cotidiana ou fraqueza humana.",
                    missingDetailPrompt = null,
                    pastoralGuidance = "Reze o Ato de Contrição, peça perdão a Deus na oração diária, participe da Eucaristia e leve à Confissão regular."
                )
            }
        }

        // Caso genérico não mapeado diretamente por palavras-chave
        return when {
            hasGraveModifier && hasDeliberate -> ConscienceAnalysis(
                verdict = ConscienceVerdict.MORTAL,
                headline = "Sugere pecado mortal",
                explanation = "Você descreveu uma ação com consequência ou matéria grave realizada de forma consciente e deliberada, reunindo os critérios do pecado mortal (CIC 1857).",
                matterDetail = "Matéria grave indicada pelo prejuízo ou seriedade descrita.",
                knowledgeDetail = "Indica consciência do erro.",
                consentDetail = "Indica escolha livre e deliberada.",
                missingDetailPrompt = null,
                pastoralGuidance = "Busque a Confissão sacramental antes de comungar e confie na misericórdia de Deus."
            )
            hasLightModifier && !hasGraveModifier -> ConscienceAnalysis(
                verdict = ConscienceVerdict.VENIAL,
                headline = "Sugere pecado venial",
                explanation = "Pelo contexto descrito, trata-se de uma falta de menor gravidade (matéria leve), que fere a caridade sem destruí-la.",
                matterDetail = "Matéria leve indicada pelo próprio relato.",
                knowledgeDetail = if (hasMitigating) "Conhecimento ou atenção limitados." else "Consciência comum.",
                consentDetail = if (hasDeliberate) "Ato consciente em falta leve." else "Fraqueza cotidiana.",
                missingDetailPrompt = null,
                pastoralGuidance = "Faça um Ato de Contrição, repare o que for possível e apresente na próxima Confissão."
            )
            else -> ConscienceAnalysis(
                verdict = ConscienceVerdict.NEEDS_DETAIL,
                headline = "Falta um detalhe decisivo",
                explanation = "Para distinguir se a situação sugere pecado venial ou mortal, é preciso identificar melhor a gravidade da matéria envolvida e se houve plena consciência e liberdade.",
                matterDetail = "A gravidade concreta do ato ainda precisa de mais contexto.",
                knowledgeDetail = if (hasDeliberate) "Indica consciência." else "Não informado se você sabia da gravidade na hora.",
                consentDetail = if (hasMitigating) "Indica redução de liberdade ou acidente." else "Não informado se foi escolha livre e intencional.",
                missingDetailPrompt = "Falta um detalhe decisivo: qual foi exatamente o ato ou omissão, causou prejuízo grave a alguém ou a Deus, e você o fez de forma consciente e livre? Acrescente no mesmo campo acima.",
                pastoralGuidance = "Detalhe em poucas palavras o que foi feito, com qual intenção e se causou dano sério."
            )
        }
    }

    private fun analyzeLieCase(
        pattern: SinPattern,
        hasDeliberate: Boolean,
        hasMitigating: Boolean,
        hasGraveModifier: Boolean,
        hasLightModifier: Boolean
    ): ConscienceAnalysis {
        if (hasGraveModifier && hasDeliberate) {
            return ConscienceAnalysis(
                verdict = ConscienceVerdict.MORTAL,
                headline = "Sugere pecado mortal",
                explanation = "Mentir deliberadamente causando dano grave à honra, à justiça ou à vida de alguém ultrapassa a mentira leve e configura matéria grave com pleno consentimento (CIC 2484).",
                matterDetail = pattern.matterReason,
                knowledgeDetail = "Havia consciência da falsidade e do risco de dano.",
                consentDetail = "Escolha livre e deliberada.",
                missingDetailPrompt = null,
                pastoralGuidance = "Além de buscar a Confissão sacramental, procure reparar a verdade e o dano causado sempre que possível."
            )
        }
        if (hasLightModifier || hasMitigating) {
            return ConscienceAnalysis(
                verdict = ConscienceVerdict.VENIAL,
                headline = "Sugere pecado venial",
                explanation = "Uma mentira dita por fraqueza, vergonha momentânea ou sem prejuízo grave a terceiros é considerada matéria leve (pecado venial), embora devamos sempre amar a verdade.",
                matterDetail = pattern.matterReason,
                knowledgeDetail = if (hasMitigating) "Reação precipitada ou constrangimento." else "Consciência de faltar à verdade em coisa pequena.",
                consentDetail = "Sem intenção de causar dano grave.",
                missingDetailPrompt = null,
                pastoralGuidance = "Peça perdão a Deus, retifique a palavra se necessário e busque viver na simplicidade da verdade."
            )
        }
        return ConscienceAnalysis(
            verdict = ConscienceVerdict.NEEDS_DETAIL,
            headline = "Falta um detalhe decisivo",
            explanation = "A gravidade da mentira depende diretamente do dano causado e da intenção. Sem saber se houve prejuízo sério a alguém, não dá para afirmar se é venial ou mortal.",
            matterDetail = pattern.matterReason,
            knowledgeDetail = if (hasDeliberate) "Você sabia que não era verdade." else "Não detalhado.",
            consentDetail = if (hasDeliberate) "Feito conscientemente." else "Não detalhado se foi impulso ou planejado.",
            missingDetailPrompt = "Falta um detalhe decisivo: ${pattern.decisiveQuestionIfUnclear} Acrescente esse detalhe no mesmo campo acima.",
            pastoralGuidance = "Informe se foi algo leve do cotidiano ou se prejudicou gravemente outra pessoa."
        )
    }

    private fun normalize(input: String): String {
        val decomposed = Normalizer.normalize(input.lowercase(), Normalizer.Form.NFD)
        return decomposed.replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "")
            .replace(Regex("\\s+"), " ")
            .trim()
    }
}
