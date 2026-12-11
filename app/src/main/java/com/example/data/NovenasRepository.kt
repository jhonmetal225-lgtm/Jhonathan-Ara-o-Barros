package com.example.data

import com.example.model.CatholicNovena
import com.example.model.NovenaDay

object NovenasRepository {

    private fun buildNineDays(
        patron: String,
        themes: List<Triple<String, String, String>>
    ): List<NovenaDay> {
        return themes.mapIndexed { idx, (theme, quote, focus) ->
            val dayNum = idx + 1
            val reflectionText =
                "$focus\n\n" +
                    "Neste ${dayNum}º dia da novena em honra a $patron, reservemos alguns instantes de silêncio diante de Deus para contemplar o tema \"$theme\" à luz da Sagrada Escritura ($quote). " +
                    "A fé católica não permanece apenas nas palavras: ela nos convida a transformar a oração em gestos concretos de caridade, humildade, perdão e fidelidade dentro da família, no trabalho e na comunidade paroquial.\n\n" +
                    "Propósito prático de hoje: ofereça a Deus uma pequena renúncia ou uma atitude paciente com quem mais exige do seu coração, unindo esta intenção à intercessão de $patron."

            val prayerText =
                "Senhor Deus de infinita bondade e misericórdia, prostrados diante da vossa presença neste ${dayNum}º dia de oração, nós Vos agradecemos por todas as graças visíveis e invisíveis que derramais sobre a nossa vida. " +
                    "Pela poderosa intercessão de $patron, concedei-nos a virtude que contemplamos hoje — $theme — para que o nosso coração cresça na confiança filial, na pureza de intenção e no amor fiel ao Evangelho.\n\n" +
                    "Apresentamos agora diante do vosso altar o pedido especial desta novena, as necessidades de nossa família, a saúde dos enfermos e a conversão dos pecadores. Se for para a vossa maior glória e para a salvação da nossa alma, atendei com misericórdia a esta súplica. Por Cristo, nosso Senhor. Amém.\n\n" +
                    "Rezar 1 Pai-Nosso, 1 Ave-Maria e 1 Glória ao Pai."

            NovenaDay(
                dayNumber = dayNum,
                theme = theme,
                scriptureQuote = quote,
                reflection = reflectionText,
                prayer = prayerText
            )
        }
    }

    val allNovenas: List<CatholicNovena> = listOf(
        CatholicNovena(
            id = "novena_sagrada_familia",
            title = "Novena à Sagrada Família",
            monthNumber = 1,
            monthLabel = "Janeiro",
            subtitle = "Pela paz, diálogo e fé dentro do lar",
            openingPrayer = "Jesus, Maria e José, em vós contemplamos o esplendor do amor verdadeiro. Consagramos nossa casa à vossa proteção.",
            closingPrayer = "Sagrada Família de Nazaré, fazei da nossa família um lugar de oração, perdão e acolhimento. Amém.",
            days = buildNineDays(
                "Sagrada Família",
                listOf(
                    Triple("Oração no lar", "Lc 2,39", "Uma família que reza junta encontra força para atravessar qualquer tribulação."),
                    Triple("Obediência e respeito", "Lc 2,51", "O respeito mútuo transforma as tarefas cotidianas em caminho de santidade."),
                    Triple("Paciência nas provas", "Mt 2,13-14", "Na fuga para o Egito, José e Maria confiaram na Providência sem reclamar."),
                    Triple("Perdão diário", "Cl 3,13", "Guardar mágoa enfraquece a casa; o perdão rápido devolve a alegria."),
                    Triple("Trabalho santificado", "Mt 13,55", "Em Nazaré, o trabalho manual foi unido à presença silenciosa de Deus."),
                    Triple("Cuidado com os filhos e pais", "Ef 6,1-4", "Educar na fé e honrar os mais velhos constrói raízes firmes."),
                    Triple("Sobriedade e partilha", "At 2,44", "A simplicidade liberta a família da escravidão do consumo."),
                    Triple("Acolhida aos que sofrem", "Hb 13,2", "Que a mesa do lar seja sinal de caridade para com os necessitados."),
                    Triple("Consagração definitiva", "Js 24,15", "Eu e minha casa serviremos ao Senhor em todos os dias de nossa vida.")
                )
            )
        ),
        CatholicNovena(
            id = "novena_ns_lourdes",
            title = "Novena a Nossa Senhora de Lourdes",
            monthNumber = 2,
            monthLabel = "Fevereiro",
            subtitle = "Saúde dos enfermos e conversão",
            openingPrayer = "Ó Imaculada Virgem de Lourdes, Saúde dos Enfermos, voltamos os olhos para vossa gruta pedindo cura para o corpo e para a alma.",
            closingPrayer = "Nossa Senhora de Lourdes, rogai por nós e por todos os doentes. Amém.",
            days = buildNineDays(
                "Nossa Senhora de Lourdes",
                listOf(
                    Triple("Humildade diante de Deus", "Lc 1,48", "Maria escolheu a pequenez de Santa Bernadette para revelar o amor de Deus."),
                    Triple("Oração pelos doentes", "Tg 5,14-15", "Apresentamos todos os enfermos nos hospitais e em suas casas."),
                    Triple("Conversão do coração", "Mc 1,15", "O primeiro apelo de Lourdes é penitência e retorno sincero ao Pai."),
                    Triple("Água viva da graça", "Jo 4,14", "No Batismo e na Confissão recebemos a água que limpa a alma."),
                    Triple("Consolo na dor", "Mt 11,28", "Mesmo quando a cura física demora, Deus dá força para carregar a cruz."),
                    Triple("Amor ao Rosário", "Lc 2,19", "Rezar o terço une nossa respiração aos mistérios de Cristo."),
                    Triple("Caridade com os abandonados", "Mt 25,36", "Visitar e cuidar de quem sofre é tocar o próprio Cristo."),
                    Triple("Confiança sem medo", "Sl 22,4", "Nas horas escuras da enfermidade, a Mãe permanece ao nosso lado."),
                    Triple("Gratidão e esperança", "Ap 21,4", "Caminhamos para a Pátria onde não haverá mais dor nem pranto.")
                )
            )
        ),
        CatholicNovena(
            id = "novena_sao_jose",
            title = "Novena a São José",
            monthNumber = 3,
            monthLabel = "Março",
            subtitle = "Providência, emprego e guarda da Igreja",
            openingPrayer = "Glorioso São José, patrono da Igreja universal, recorremos à vossa intercessão nas necessidades materiais e espirituais.",
            closingPrayer = "São José, valei-nos com vosso patrocínio paternal agora e na hora de nossa morte. Amém.",
            days = buildNineDays(
                "São José",
                listOf(
                    Triple("Justiça e retidão", "Mt 1,19", "Homem justo é quem busca o bem do outro acima do próprio orgulho."),
                    Triple("Escuta na oração", "Mt 1,20", "No silêncio da noite, José soube discernir a voz do anjo."),
                    Triple("Prontidão para obedecer", "Mt 1,24", "Ao despertar, José cumpriu sem demora o que o Senhor pediu."),
                    Triple("Providência no trabalho", "Gn 39,3", "Pedimos trabalho digno e honestidade em cada ofício."),
                    Triple("Proteção contra perigos", "Mt 2,14", "Guardai nossas famílias das ciladas materiais e espirituais."),
                    Triple("Paternidade responsável", "Lc 2,48", "Ensinai os pais a educar pelo exemplo e pela fé."),
                    Triple("Castidade e pureza", "Mt 5,8", "Coração limpo é aquele que guarda o sagrado com respeito."),
                    Triple("Paz nos conflitos", "Rm 12,18", "A serenidade de José apazigua as tensões do lar."),
                    Triple("Boa morte na graça", "Sl 30,6", "Morrer nos braços de Jesus e Maria é a maior graça da vida.")
                )
            )
        ),
        CatholicNovena(
            id = "novena_divina_misericordia",
            title = "Novena da Divina Misericórdia",
            monthNumber = 4,
            monthLabel = "Abril",
            subtitle = "Confiança no Coração aberto de Jesus",
            openingPrayer = "Jesus Misericordioso, confiamos na fonte de graça que jorrou do vosso lado aberto na Cruz.",
            closingPrayer = "Jesus, eu confio em Vós! Derramai vossa misericórdia sobre nós e sobre o mundo inteiro. Amém.",
            days = buildNineDays(
                "Jesus Misericordioso",
                listOf(
                    Triple("Toda a humanidade", "Jo 3,16", "Rezamos pelos pecadores para que ninguém se perca."),
                    Triple("Sacerdotes e religiosos", "Hb 5,1", "Pelos ministros que administram os sacramentos da misericórdia."),
                    Triple("Almas fiéis e devotas", "Jo 15,5", "Pela perseverança dos que já buscam seguir o Evangelho."),
                    Triple("Os que ainda não creem", "Jo 10,16", "Pela iluminação dos que ainda não conhecem o amor de Cristo."),
                    Triple("Unidade dos cristãos", "Jo 17,21", "Para que se curem as feridas da divisão entre os batizados."),
                    Triple("Manso e humilde", "Mt 5,5", "Pelos corações simples e pelas crianças."),
                    Triple("Devoção à Misericórdia", "Sl 135,1", "Pelos que confiam e propagam o perdão de Deus."),
                    Triple("Almas do Purgatório", "2Mc 12,46", "Pelos fiéis falecidos que aguardam a visão beatífica."),
                    Triple("Almas tíbias", "Ap 3,16", "Para que Deus reacenda o fogo da caridade nos corações frios.")
                )
            )
        ),
        CatholicNovena(
            id = "novena_ns_fatima",
            title = "Novena a Nossa Senhora de Fátima",
            monthNumber = 5,
            monthLabel = "Maio",
            subtitle = "Oração do Terço, conversão e paz",
            openingPrayer = "Senhora do Rosário de Fátima, acolhemos vosso apelo maternal à oração diária e à reparação dos pecados.",
            closingPrayer = "Por fim, o meu Imaculado Coração triunfará! Rogai por nós, Santa Mãe de Deus. Amém.",
            days = buildNineDays(
                "Nossa Senhora de Fátima",
                listOf(
                    Triple("Não ofender mais a Deus", "Jo 8,11", "A decisão firme de abandonar o pecado é o início da paz."),
                    Triple("Oração pela paz", "Jo 14,27", "Rezar todos os dias pelo fim das guerras e da violência."),
                    Triple("Amor ao Imaculado Coração", "Lc 2,35", "Consolar o coração de Maria por meio da fidelidade cotidiana."),
                    Triple("Reparação e sacrifício", "Cl 1,24", "Oferecer os pequenos contratempos do dia pela conversão."),
                    Triple("Adoração Eucarística", "Lc 24,35", "Como o anjo de Fátima, adorar Jesus presente no sacrário."),
                    Triple("Devoção dos Primeiros Sábados", "1Jo 1,9", "Confissão frequente e Comunhão reparadora."),
                    Triple("Cuidado com os jovens", "Mc 10,14", "Pelos filhos e crianças, à semelhança dos três pastorinhos."),
                    Triple("Oração pelo Santo Padre", "Mt 16,18", "Sustentar com nossas orações a missão do Papa e dos bispos."),
                    Triple("Triunfo da graça", "Rm 5,20", "Onde abundou o pecado, superabundou a graça de Deus.")
                )
            )
        ),
        CatholicNovena(
            id = "novena_sagrado_coracao",
            title = "Novena ao Sagrado Coração de Jesus",
            monthNumber = 6,
            monthLabel = "Junho",
            subtitle = "Reparação e entrega ao amor de Cristo",
            openingPrayer = "Coração de Jesus, fornalha ardente de caridade, acolhei minha vida e tornai meu coração semelhante ao vosso.",
            closingPrayer = "Sagrado Coração de Jesus, eu confio e espero em Vós! Amém.",
            days = buildNineDays(
                "Sagrado Coração de Jesus",
                listOf(
                    Triple("Amor que ama primeiro", "1Jo 4,19", "Antes de nossos méritos, Cristo nos amou na Cruz."),
                    Triple("Mansidão e humildade", "Mt 11,29", "Aprender de Jesus a não responder ao mal com rancor."),
                    Triple("Reparação pelas ingratidões", "Jo 19,34", "Consolar o Senhor pela frieza de tantos corações."),
                    Triple("Eucaristia como centro", "Jo 6,56", "Comungar em estado de graça e com profundo fervor."),
                    Triple("Caridade com os próximos", "Jo 13,34", "Amar concretamente dentro de casa e no trabalho."),
                    Triple("Paz nas tribulações", "Jo 16,33", "No Coração de Cristo encontramos abrigo seguro."),
                    Triple("Zelo pelas almas", "Lc 15,4", "Rezar pela volta dos familiares afastados da Igreja."),
                    Triple("Perdão sem limites", "Mt 18,22", "Perdoar como fomos perdoados pelo Pai."),
                    Triple("Consagração da família", "Ap 3,20", "Entronizar Cristo como Rei do nosso lar.")
                )
            )
        ),
        CatholicNovena(
            id = "novena_ns_carmo",
            title = "Novena a Nossa Senhora do Carmo",
            monthNumber = 7,
            monthLabel = "Julho",
            subtitle = "Proteção do Escapulário e vida interior",
            openingPrayer = "Virgem Santíssima do Monte Carmelo, revesti nossa alma com a graça da perseverança e da oração silenciosa.",
            closingPrayer = "Nossa Senhora do Carmo, guardai-nos sob o vosso escapulário de amor. Amém.",
            days = buildNineDays(
                "Nossa Senhora do Carmo",
                listOf(
                    Triple("Oração silenciosa", "1Rs 19,12", "Deus fala na brisa leve a quem sabe silenciar o coração."),
                    Triple("Perseverança na fé", "Mt 24,13", "Fidelidade constante nos dias comuns da vida."),
                    Triple("Sinal de consagração", "Gl 3,27", "Revestir-se das virtudes de Cristo no dia a dia."),
                    Triple("Desapego do supérfluo", "Mt 6,21", "Colocar o tesouro do coração no que é eterno."),
                    Triple("Proteção na hora da prova", "Sl 90,1", "Habitar sob a proteção do Altíssimo."),
                    Triple("Amor à Palavra", "Sl 118,105", "Fazer da Escritura lâmpada para nossos passos."),
                    Triple("Fraternidade na Igreja", "Sl 132,1", "Viver em comunhão com nossa paróquia."),
                    Triple("Esperança na eternidade", "Fl 3,20", "Nossa pátria definitiva está nos Céus."),
                    Triple("Fidelidade até o fim", "Ap 2,10", "Seguir com Maria até a visão plena de Deus.")
                )
            )
        ),
        CatholicNovena(
            id = "novena_assuncao",
            title = "Novena da Assunção de Nossa Senhora",
            monthNumber = 8,
            monthLabel = "Agosto",
            subtitle = "Esperança na ressurreição e vocações",
            openingPrayer = "Pai eterno, que elevastes a Virgem Maria em corpo e alma ao Céu, despertai em nós o desejo das coisas do alto.",
            closingPrayer = "Rainha assunta aos Céus, rogai por nós e pelas vocações da Igreja. Amém.",
            days = buildNineDays(
                "Nossa Senhora da Assunção",
                listOf(
                    Triple("Chamado à santidade", "1Pd 1,15", "Todos somos convidados a caminhar para o Céu."),
                    Triple("Dignidade do corpo", "1Cor 6,19", "Nosso corpo é templo do Espírito Santo."),
                    Triple("Magnificat de gratidão", "Lc 1,46", "Louvar a Deus pelas maravilhas já realizadas."),
                    Triple("Vocações sacerdotais", "Mt 9,38", "Rezar por mais padres e consagrados santos."),
                    Triple("Vocações matrimoniais", "Ef 5,25", "Fortalecer a fidelidade dos esposos cristãos."),
                    Triple("Coragem na missão", "Mt 28,19", "Testemunhar a fé sem vergonha no trabalho e nos estudos."),
                    Triple("Esperança na morte", "1Cor 15,54", "A morte foi vencida pela Páscoa de Jesus."),
                    Triple("Olhar para o alto", "Cl 3,1", "Não nos prendermos às ilusões passageiras."),
                    Triple("Coroação da fidelidade", "Ap 12,1", "Maria é sinal de esperança segura para toda a Igreja.")
                )
            )
        ),
        CatholicNovena(
            id = "novena_sao_miguel",
            title = "Novena a São Miguel Arcanjo",
            monthNumber = 9,
            monthLabel = "Setembro",
            subtitle = "Combate espiritual, proteção e defesa da fé",
            openingPrayer = "São Miguel Arcanjo, príncipe da milícia celeste, vinde em auxílio do povo de Deus contra todo mal.",
            closingPrayer = "Quem como Deus? Ninguém como Deus! Protegei-nos, São Miguel. Amém.",
            days = buildNineDays(
                "São Miguel Arcanjo",
                listOf(
                    Triple("Primazia de Deus", "Ex 20,3", "Só o Senhor merece nossa adoração e confiança."),
                    Triple("Vigilância espiritual", "1Pd 5,8", "Manter a alma sóbria e atenta às tentações."),
                    Triple("Defesa da família", "Sl 120,7", "Pedir proteção dos santos anjos sobre o lar."),
                    Triple("Força na confissão", "Tg 4,7", "Submeter-se a Deus e resistir ao mal com os sacramentos."),
                    Triple("Pureza de mente", "Fl 4,8", "Rejeitar pensamentos de ódio, impureza e desespero."),
                    Triple("Guarda da Igreja", "Ef 6,11", "Revestir-se da armadura espiritual da verdade e da fé."),
                    Triple("Coragem diante do medo", "Is 41,10", "O medo não paralisa quem confia no Senhor dos Exércitos."),
                    Triple("Caridade que vence o mal", "Rm 12,21", "Vencer o mal praticando o bem com firmeza."),
                    Triple("Vitória final de Cristo", "Ap 12,7", "Na luz de Deus, toda treva é dissipada.")
                )
            )
        ),
        CatholicNovena(
            id = "novena_aparecida",
            title = "Novena a Nossa Senhora Aparecida",
            monthNumber = 10,
            monthLabel = "Outubro",
            subtitle = "Padroeira do Brasil e Mãe dos humildes",
            openingPrayer = "Ó Senhora Aparecida, Mãe do povo brasileiro, reunimos nossas intenções e necessidades diante da vossa imagem.",
            closingPrayer = "Nossa Senhora da Conceição Aparecida, abençoai nossas famílias e nossa pátria. Amém.",
            days = buildNineDays(
                "Nossa Senhora Aparecida",
                listOf(
                    Triple("Acolher a Palavra", "Jo 2,5", "Fazei tudo o que Ele vos disser."),
                    Triple("Fé dos simples", "Mt 11,25", "Deus se revela aos humildes de coração."),
                    Triple("União nas famílias", "Sl 127,3", "Cuidar dos filhos e dos idosos com ternura."),
                    Triple("Justiça e honestidade", "Mq 6,8", "Construir um país mais justo a partir das próprias escolhas."),
                    Triple("Consolo aos enfermos", "Sl 146,3", "Amparar os que sofrem sem acesso ou apoio."),
                    Triple("Trabalho e pão digno", "2Ts 3,10", "Pedir sustento para cada família trabalhadora."),
                    Triple("Juventude com esperança", "1Tm 4,12", "Iluminar o futuro dos jovens na fé."),
                    Triple("Missão da Igreja", "At 1,8", "Ser comunidade acolhedora e missionária."),
                    Triple("Consagração do Brasil", "Lc 1,42", "Bendita entre as mulheres, guiando o povo até Jesus.")
                )
            )
        ),
        CatholicNovena(
            id = "novena_almas",
            title = "Novena pelos Fiéis Defuntos",
            monthNumber = 11,
            monthLabel = "Novembro",
            subtitle = "Sufrágio pelas almas do Purgatório",
            openingPrayer = "Deus de misericórdia, apresentamos as almas de nossos entes queridos e daquelas que ninguém mais lembra.",
            closingPrayer = "Dai-lhes, Senhor, o descanso eterno, e a luz perpétua os ilumine. Amém.",
            days = buildNineDays(
                "Fiéis Defuntos",
                listOf(
                    Triple("Esperança cristã", "1Ts 4,13", "Não sofremos como quem não tem esperança."),
                    Triple("Comunhão dos santos", "2Mc 12,46", "A oração pelos mortos é um gesto santo de caridade."),
                    Triple("Memória dos pais e avós", "Eclo 44,1", "Gratidão por quem nos transmitiu a vida e a fé."),
                    Triple("Almas mais esquecidas", "Sl 129,1", "Interceder por quem não tem ninguém que reze por elas."),
                    Triple("Eucaristia em sufrágio", "Jo 6,54", "Oferecer a Santa Missa pelos falecidos."),
                    Triple("Purificação pela misericórdia", "1Cor 3,15", "O fogo do amor de Deus purifica para a glória."),
                    Triple("Consolo aos enlutados", "Mt 5,4", "Bem-aventurados os que choram, pois serão consolados."),
                    Triple("Preparar o próprio coração", "Mt 25,13", "Viver cada dia em paz com Deus e com os irmãos."),
                    Triple("Ressurreição prometida", "Jo 11,25", "Quem crê em Jesus, ainda que morra, viverá.")
                )
            )
        ),
        CatholicNovena(
            id = "novena_natal",
            title = "Novena da Imaculada e do Natal",
            monthNumber = 12,
            monthLabel = "Dezembro",
            subtitle = "Preparação vigilante para o nascimento de Jesus",
            openingPrayer = "Vinde, Senhor Jesus! Preparai nosso coração com Maria e José para acolher o Menino de Belém.",
            closingPrayer = "Maranatha! Vinde, Senhor Jesus, e habitai em nossa casa. Amém.",
            days = buildNineDays(
                "Menino Jesus e Virgem Imaculada",
                listOf(
                    Triple("Vigilância do Advento", "Mc 13,33", "Despertar o coração do sono da rotina."),
                    Triple("Pureza de Maria", "Lc 1,28", "Cheia de graça, modelo de acolhida a Deus."),
                    Triple("Preparar os caminhos", "Is 40,3", "Aplainar o orgulho através de uma boa Confissão."),
                    Triple("Alegria verdadeira", "Fl 4,4", "Alegrai-vos sempre: o Senhor está perto."),
                    Triple("Pobreza de Belém", "Lc 2,7", "Deus prefere a simplicidade de uma manjedoura."),
                    Triple("Paz reconciliada", "Lc 2,14", "Reconciliar-se com familiares antes do Natal."),
                    Triple("Caridade com os pobres", "Lc 3,11", "Partilhar com quem tem menos que nós."),
                    Triple("Silêncio adorador", "Sb 18,14", "Em meio ao silêncio, desce a Palavra eterna."),
                    Triple("Emanuel, Deus conosco", "Mt 1,23", "Jesus nasce hoje em nosso coração e nossa família.")
                )
            )
        )
    )

    fun getNovenasForMonth(month1To12: Int): List<CatholicNovena> {
        val current = allNovenas.filter { it.monthNumber == month1To12 }
        // Inclui também a do mês seguinte ou Maria caso queira mais opções no mês
        val companion = allNovenas.filter { it.monthNumber == ((month1To12 % 12) + 1) }
        return (current + companion).distinctBy { it.id }
    }
}
