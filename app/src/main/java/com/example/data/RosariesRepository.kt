package com.example.data

import com.example.model.CatholicRosary
import com.example.model.RosaryStep
import java.util.Calendar

object RosariesRepository {

    private val salvacaoJaculatoria =
        "Ó meu Jesus, perdoai-nos, livrai-nos do fogo do inferno; levai as almas todas para o Céu " +
            "e socorrei principalmente as que mais precisarem."

    private fun buildMarianRosary(
        id: String,
        title: String,
        daysLabel: String,
        mysteries: List<Pair<String, String>>
    ): CatholicRosary {
        val steps = mutableListOf<RosaryStep>()
        var idx = 0

        steps.add(
            RosaryStep(
                index = idx++,
                title = "Oferecimento do Terço",
                sectionLabel = "Início",
                prayerText = "Divino Jesus, nós Vos oferecemos este terço que vamos rezar, contemplando os mistérios " +
                    "da nossa Redenção. Concedei-nos, pela intercessão da Virgem Maria, Mãe de Deus e nossa Mãe, " +
                    "as virtudes que nos são necessárias para bem rezá-lo e a graça de ganharmos as indulgências " +
                    "desta santa devoção."
            )
        )
        steps.add(
            RosaryStep(
                index = idx++,
                title = "Sinal da Cruz e Creio",
                sectionLabel = "Cruz do Terço",
                prayerText = "${DailyPrayerRepository.SINAL_DA_CRUZ_ABERTURA}\n\n" +
                    "Creio em Deus Pai todo-poderoso, criador do céu e da terra; e em Jesus Cristo, seu único Filho, " +
                    "nosso Senhor, que foi concebido pelo poder do Espírito Santo; nasceu da Virgem Maria, padeceu sob " +
                    "Pôncio Pilatos, foi crucificado, morto e sepultado; desceu à mansão dos mortos; ressuscitou ao terceiro dia; " +
                    "subiu aos céus, está sentado à direita de Deus Pai todo-poderoso, donde há de vir a julgar os vivos e os mortos. " +
                    "Creio no Espírito Santo, na Santa Igreja Católica, na comunhão dos santos, na remissão dos pecados, " +
                    "na ressurreição da carne, na vida eterna. Amém."
            )
        )
        steps.add(
            RosaryStep(
                index = idx++,
                title = "Pai-Nosso Inicial",
                sectionLabel = "1ª Conta Grande",
                prayerText = DailyPrayerRepository.PAI_NOSSO
            )
        )
        steps.add(
            RosaryStep(
                index = idx++,
                title = "Três Ave-Marias (Fé, Esperança e Caridade)",
                sectionLabel = "3 Contas Iniciais",
                prayerText = "Rezemos pela virtude da Fé, da Esperança e da Caridade.\n\n${DailyPrayerRepository.AVE_MARIA}",
                targetBeads = 3
            )
        )
        steps.add(
            RosaryStep(
                index = idx++,
                title = "Glória ao Pai",
                sectionLabel = "Abertura dos Mistérios",
                prayerText = "Glória ao Pai, ao Filho e ao Espírito Santo. Como era no princípio, agora e sempre. Amém."
            )
        )

        mysteries.forEachIndexed { mIdx, (mTitle, mMeditation) ->
            val mysteryNumber = mIdx + 1
            steps.add(
                RosaryStep(
                    index = idx++,
                    title = "${mysteryNumber}º Mistério: $mTitle",
                    sectionLabel = "Contemplação e Pai-Nosso",
                    prayerText = "$mMeditation\n\n${DailyPrayerRepository.PAI_NOSSO}"
                )
            )
            steps.add(
                RosaryStep(
                    index = idx++,
                    title = "Dezena do ${mysteryNumber}º Mistério (10 Ave-Marias)",
                    sectionLabel = "${mysteryNumber}ª Dezena",
                    prayerText = DailyPrayerRepository.AVE_MARIA,
                    targetBeads = 10
                )
            )
            steps.add(
                RosaryStep(
                    index = idx++,
                    title = "Glória e Jaculatória",
                    sectionLabel = "Fim da ${mysteryNumber}ª Dezena",
                    prayerText = "Glória ao Pai, ao Filho e ao Espírito Santo. Como era no princípio, agora e sempre. Amém.\n\n$salvacaoJaculatoria"
                )
            )
        }

        steps.add(
            RosaryStep(
                index = idx++,
                title = "Agradecimento e Salve Rainha",
                sectionLabel = "Encerramento",
                prayerText = "Infinitas graças vos damos, Soberana Rainha, pelos benefícios que todos os dias recebemos " +
                    "de vossas mãos liberais. Dignai-vos, agora e para sempre, tomar-nos debaixo do vosso poderoso amparo.\n\n" +
                    "Salve, Rainha, Mãe de misericórdia, vida, doçura e esperança nossa, salve! A vós bradamos, os degredados " +
                    "filhos de Eva; a vós suspiramos, gemendo e chorando neste vale de lágrimas. Eia, pois, advogada nossa, " +
                    "esses vossos olhos misericordiosos a nós volvei; e depois deste desterro mostrai-nos Jesus, bendito fruto " +
                    "do vosso ventre, ó clemente, ó piedosa, ó doce sempre Virgem Maria. Rogai por nós, Santa Mãe de Deus, " +
                    "para que sejamos dignos das promessas de Cristo. Amém.\n\n${DailyPrayerRepository.SINAL_DA_CRUZ_ENCERRAMENTO}"
            )
        )

        return CatholicRosary(
            id = id,
            title = title,
            subtitle = "Terço Mariano Completo",
            daysLabel = daysLabel,
            description = "Contemplação guiada em passos com Pai-Nosso, dezenas de Ave-Marias, Glória e Salve Rainha.",
            steps = steps
        )
    }

    val gozosos = buildMarianRosary(
        id = "mariano_gozosos",
        title = "Terço Mariano — Mistérios Gozosos",
        daysLabel = "Segunda-feira e Sábado",
        mysteries = listOf(
            "Anunciação do Anjo a Nossa Senhora" to "Contemplamos a humildade de Maria ao acolher o plano de Deus dizendo: 'Eis aqui a serva do Senhor'.",
            "Visitação de Nossa Senhora a Santa Isabel" to "Contemplamos a caridade pronta de Maria levando Jesus no ventre até a casa de sua prima Isabel.",
            "Nascimento do Menino Jesus em Belém" to "Contemplamos a pobreza luminosa da manjedoura onde nasce o Salvador do mundo.",
            "Apresentação do Menino Jesus no Templo" to "Contemplamos a obediência de Maria e José entregando Jesus ao Pai no Templo.",
            "Perda e Encontro do Menino Jesus no Templo" to "Contemplamos a busca confiante de Maria e José e a sabedoria de Jesus entre os doutores."
        )
    )

    val dolorosos = buildMarianRosary(
        id = "mariano_dolorosos",
        title = "Terço Mariano — Mistérios Dolorosos",
        daysLabel = "Terça e Sexta-feira",
        mysteries = listOf(
            "Agonia de Jesus no Horto das Oliveiras" to "Contemplamos Jesus suando sangue no Getsêmani e entregando sua vontade ao Pai.",
            "Flagelação de Nosso Senhor Jesus Cristo" to "Contemplamos a paciência silenciosa de Jesus diante dos açoites para curar nossas feridas.",
            "Coroação de Espinhos" to "Contemplamos a realeza humilde de Cristo escarnecido pelos soldados.",
            "Jesus carrega a Cruz até o Calvário" to "Contemplamos o peso de nossos pecados sobre os ombros do Senhor no caminho da Cruz.",
            "Crucifixão e Morte de Jesus" to "Contemplamos o amor extremo de Jesus na Cruz, que nos entrega Maria como Mãe."
        )
    )

    val gloriosos = buildMarianRosary(
        id = "mariano_gloriosos",
        title = "Terço Mariano — Mistérios Gloriosos",
        daysLabel = "Quarta-feira e Domingo",
        mysteries = listOf(
            "Ressurreição de Nosso Senhor Jesus Cristo" to "Contemplamos o triunfo da vida sobre a morte na madrugada da Páscoa.",
            "Ascensão de Jesus ao Céu" to "Contemplamos Jesus subindo ao Pai e enviando os discípulos em missão.",
            "Vinda do Espírito Santo em Pentecostes" to "Contemplamos o Espírito descendo em línguas de fogo sobre Maria e os Apóstolos.",
            "Assunção de Nossa Senhora ao Céu" to "Contemplamos Maria elevada em corpo e alma à glória celeste.",
            "Coroação de Nossa Senhora como Rainha" to "Contemplamos Maria coroada de estrelas ao lado do seu Filho Jesus."
        )
    )

    val luminosos = buildMarianRosary(
        id = "mariano_luminosos",
        title = "Terço Mariano — Mistérios Luminosos",
        daysLabel = "Quinta-feira",
        mysteries = listOf(
            "Batismo de Jesus no Rio Jordão" to "Contemplamos a voz do Pai que proclama Jesus como Filho amado.",
            "Autorrevelação de Jesus nas Bodas de Caná" to "Contemplamos o primeiro sinal de Jesus atendendo ao pedido atento de Maria.",
            "Anúncio do Reino de Deus e Convite à Conversão" to "Contemplamos o chamado de Cristo à mudança de vida e à misericórdia.",
            "Transfiguração de Jesus no Monte Tabor" to "Contemplamos a glória divina manifestada diante de Pedro, Tiago e João.",
            "Instituição da Eucaristia na Última Ceia" to "Contemplamos Jesus que se dá por inteiro no Pão e no Vinho."
        )
    )

    val divinaMisericordia = CatholicRosary(
        id = "divina_misericordia",
        title = "Terço da Divina Misericórdia",
        subtitle = "Inspirado em Santa Faustina",
        daysLabel = "Todos os dias (especialmente às 15h)",
        description = "Súplica pela misericórdia de Deus sobre o mundo inteiro, unindo-se ao Sacrifício da Cruz.",
        steps = buildList {
            var idx = 0
            add(
                RosaryStep(
                    index = idx++,
                    title = "Sinal da Cruz e Orações Iniciais",
                    sectionLabel = "Início",
                    prayerText = "${DailyPrayerRepository.SINAL_DA_CRUZ_ABERTURA}\n\n" +
                        "${DailyPrayerRepository.PAI_NOSSO}\n\n${DailyPrayerRepository.AVE_MARIA}\n\n" +
                        "Creio em Deus Pai todo-poderoso, criador do céu e da terra..."
                )
            )
            for (dezena in 1..5) {
                add(
                    RosaryStep(
                        index = idx++,
                        title = "${dezena}ª Dezena — Conta Grande",
                        sectionLabel = "Oferecimento ao Pai",
                        prayerText = "Eterno Pai, eu Vos ofereço o Corpo e o Sangue, a Alma e a Divindade de vosso " +
                            "diletíssimo Filho, Nosso Senhor Jesus Cristo, em expiação dos nossos pecados e dos do mundo inteiro."
                    )
                )
                add(
                    RosaryStep(
                        index = idx++,
                        title = "${dezena}ª Dezena — 10 Contas Pequenas",
                        sectionLabel = "Súplica da Misericórdia",
                        prayerText = "Pela sua dolorosa Paixão, tende misericórdia de nós e do mundo inteiro.",
                        targetBeads = 10
                    )
                )
            }
            add(
                RosaryStep(
                    index = idx,
                    title = "Triságio Final (3 vezes)",
                    sectionLabel = "Encerramento",
                    prayerText = "Deus Santo, Deus Forte, Deus Imortal, tende piedade de nós e do mundo inteiro.\n\n" +
                        "Ó Sangue e Água que jorrastes do Coração de Jesus como fonte de misericórdia para nós, " +
                        "eu confio em Vós!\n\n${DailyPrayerRepository.SINAL_DA_CRUZ_ENCERRAMENTO}",
                    targetBeads = 3
                )
            )
        }
    )

    val saoJose = CatholicRosary(
        id = "terco_sao_jose",
        title = "Terço de São José",
        subtitle = "Patrono das Famílias e do Trabalho",
        daysLabel = "Quartas-feiras e dia 19",
        description = "Devoção confiada ao pai adotivo de Jesus pela proteção do lar, emprego e santidade familiar.",
        steps = buildList {
            var idx = 0
            add(
                RosaryStep(
                    index = idx++,
                    title = "Abertura e Invocação a São José",
                    sectionLabel = "Início",
                    prayerText = "${DailyPrayerRepository.SINAL_DA_CRUZ_ABERTURA}\n\n" +
                        "São José, guarda fiel de Jesus e esposo puríssimo de Maria, acolhei nossas intenções familiares " +
                        "e alcançai-nos a graça que humildemente vos pedimos."
                )
            )
            for (dezena in 1..5) {
                add(
                    RosaryStep(
                        index = idx++,
                        title = "${dezena}º Mistério — Conta Grande",
                        sectionLabel = "Louvor à Sagrada Família",
                        prayerText = "Jesus, Maria e José, eu Vos amo, salvai almas!"
                    )
                )
                add(
                    RosaryStep(
                        index = idx++,
                        title = "${dezena}ª Dezena — 10 Contas",
                        sectionLabel = "Súplica a São José",
                        prayerText = "São José, valei-nos pela vossa paternal proteção e ensinai-nos a fazer sempre a vontade de Deus.",
                        targetBeads = 10
                    )
                )
            }
            add(
                RosaryStep(
                    index = idx,
                    title = "Oração Final a São José",
                    sectionLabel = "Encerramento",
                    prayerText = "São José, protetor dos lares e dos trabalhadores, rogai por nós e por toda a Igreja. Amém.\n\n" +
                        DailyPrayerRepository.SINAL_DA_CRUZ_ENCERRAMENTO
                )
            )
        }
    )

    val saoMiguel = CatholicRosary(
        id = "terco_sao_miguel",
        title = "Terço de São Miguel Arcanjo",
        subtitle = "Coroa Angélica dos 9 Coros",
        daysLabel = "Segunda-feira e dia 29",
        description = "Oração tradicional em honra dos nove coros dos anjos pedindo proteção e fortaleza espiritual.",
        steps = buildList {
            var idx = 0
            add(
                RosaryStep(
                    index = idx++,
                    title = "Abertura",
                    sectionLabel = "Sinal da Cruz e Invocação",
                    prayerText = "${DailyPrayerRepository.SINAL_DA_CRUZ_ABERTURA}\n\n" +
                        "Deus, vinde em nosso auxílio. Senhor, socorrei-nos e salvai-nos."
                )
            )
            val coros = listOf(
                "Serafins", "Querubins", "Tronos",
                "Dominações", "Potestades", "Virtudes",
                "Principados", "Arcanjos", "Anjos"
            )
            coros.forEachIndexed { cIdx, coro ->
                add(
                    RosaryStep(
                        index = idx++,
                        title = "${cIdx + 1}ª Saudação — Coro dos $coro",
                        sectionLabel = "1 Pai-Nosso + 3 Ave-Marias",
                        prayerText = "Pela intercessão de São Miguel e do coro celeste dos $coro, acendei em nós a caridade perfeita.\n\n" +
                            "1 Pai-Nosso e 3 Ave-Marias.",
                        targetBeads = 3
                    )
                )
            }
            add(
                RosaryStep(
                    index = idx,
                    title = "Oração Final a São Miguel",
                    sectionLabel = "Encerramento",
                    prayerText = "São Miguel Arcanjo, defendei-nos no combate; sede o nosso refúgio contra as ciladas do mal. Amém.\n\n" +
                        DailyPrayerRepository.SINAL_DA_CRUZ_ENCERRAMENTO
                )
            )
        }
    )

    val desatadoraDosNos = CatholicRosary(
        id = "terco_desatadora_nos",
        title = "Terço de N. Sra. Desatadora dos Nós",
        subtitle = "Pelos impasses difíceis da vida",
        daysLabel = "Qualquer dia da semana",
        description = "Entregando a Maria os conflitos familiares, profissionais e espirituais que parecem sem solução.",
        steps = buildList {
            var idx = 0
            add(
                RosaryStep(
                    index = idx++,
                    title = "Oferecimento Inicial",
                    sectionLabel = "Início",
                    prayerText = "${DailyPrayerRepository.SINAL_DA_CRUZ_ABERTURA}\n\n" +
                        "Virgem Maria, Mãe do belo amor, coloco em vossas mãos todos os nós da minha vida que me impedem " +
                        "de viver na paz de Cristo."
                )
            )
            for (d in 1..5) {
                add(
                    RosaryStep(
                        index = idx++,
                        title = "${d}º Nó — Pai-Nosso",
                        sectionLabel = "Entrega do Nó $d",
                        prayerText = "Mãe Santíssima, desatai este nó com a graça do Espírito Santo.\n\n${DailyPrayerRepository.PAI_NOSSO}"
                    )
                )
                add(
                    RosaryStep(
                        index = idx++,
                        title = "${d}ª Dezena — 10 Ave-Marias",
                        sectionLabel = "Confiança em Maria",
                        prayerText = "${DailyPrayerRepository.AVE_MARIA}\n\nMaria, Desatadora dos Nós, rogai por nós!",
                        targetBeads = 10
                    )
                )
            }
            add(
                RosaryStep(
                    index = idx,
                    title = "Salve Rainha e Encerramento",
                    sectionLabel = "Fim",
                    prayerText = "Santa Maria, cheia da presença de Deus, desatai os nós do nosso coração e conduzi-nos a Jesus. Amém.\n\n" +
                        DailyPrayerRepository.SINAL_DA_CRUZ_ENCERRAMENTO
                )
            )
        }
    )

    val allRosaries: List<CatholicRosary> = listOf(
        gozosos,
        dolorosos,
        gloriosos,
        luminosos,
        divinaMisericordia,
        saoJose,
        saoMiguel,
        desatadoraDosNos
    )

    fun getMarianoRosaryForDate(calendar: Calendar): CatholicRosary {
        return when (calendar.get(Calendar.DAY_OF_WEEK)) {
            Calendar.MONDAY, Calendar.SATURDAY -> gozosos
            Calendar.TUESDAY, Calendar.FRIDAY -> dolorosos
            Calendar.THURSDAY -> luminosos
            else -> gloriosos // Domingo e Quarta
        }
    }

    fun buildStepSpeechText(step: RosaryStep): String {
        if (step.targetBeads <= 1) {
            return "${step.title}. ${step.prayerText}"
        }
        val repeatedBody = when {
            step.title.contains("Três Ave-Marias", ignoreCase = true) -> {
                val intro = "Rezemos pela virtude da Fé, da Esperança e da Caridade."
                val graces = listOf("Primeira Ave-Maria, pela Fé.", "Segunda Ave-Maria, pela Esperança.", "Terceira Ave-Maria, pela Caridade.")
                "$intro " + graces.joinToString(" ") { "$it ${DailyPrayerRepository.AVE_MARIA}" }
            }
            step.title.contains("São Miguel", ignoreCase = true) || step.sectionLabel.contains("1 Pai-Nosso + 3 Ave-Marias", ignoreCase = true) -> {
                val intro = step.prayerText.substringBefore("1 Pai-Nosso").trim()
                val aves = (1..step.targetBeads).joinToString(" ") { idx ->
                    "${idx}ª Ave-Maria. ${DailyPrayerRepository.AVE_MARIA}"
                }
                "$intro ${DailyPrayerRepository.PAI_NOSSO} $aves"
            }
            step.title.contains("Triságio", ignoreCase = true) -> {
                val repeated = (1..step.targetBeads).joinToString(" ") { idx ->
                    "${idx}ª vez. Deus Santo, Deus Forte, Deus Imortal, tende piedade de nós e do mundo inteiro."
                }
                "$repeated Ó Sangue e Água que jorrastes do Coração de Jesus como fonte de misericórdia para nós, eu confio em Vós! ${DailyPrayerRepository.SINAL_DA_CRUZ_ENCERRAMENTO}"
            }
            else -> {
                (1..step.targetBeads).joinToString(" ") { beadIdx ->
                    "${beadIdx}ª de ${step.targetBeads}. ${step.prayerText}"
                }
            }
        }
        return "${step.title}. $repeatedBody"
    }

    fun buildWholeRosarySpeechText(rosary: CatholicRosary): String {
        val body = rosary.steps.joinToString(". ") { buildStepSpeechText(it) }
        return "${rosary.title}. $body"
    }
}

