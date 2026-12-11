package com.example.data

import com.example.model.DailyPrayer
import java.util.Calendar
import java.util.Locale

object DailyPrayerRepository {

    const val SINAL_DA_CRUZ_ABERTURA =
        "Pelo sinal da Santa Cruz, livrai-nos, Deus, Nosso Senhor, dos nossos inimigos. " +
            "Em nome do Pai, e do Filho, e do Espírito Santo. Amém."

    const val SINAL_DA_CRUZ_ENCERRAMENTO =
        "Em nome do Pai, e do Filho, e do Espírito Santo. Amém."

    const val PAI_NOSSO =
        "Pai nosso que estais nos Céus, santificado seja o vosso Nome, venha a nós o vosso Reino, " +
            "seja feita a vossa vontade assim na terra como no Céu. O pão nosso de cada dia nos dai hoje, " +
            "perdoai-nos as nossas ofensas assim como nós perdoamos a quem nos tem ofendido, " +
            "e não nos deixeis cair em tentação, mas livrai-nos do mal. Amém."

    const val AVE_MARIA =
        "Ave Maria, cheia de graça, o Senhor é convosco, bendita sois vós entre as mulheres " +
            "e bendito é o fruto do vosso ventre, Jesus. Santa Maria, Mãe de Deus, rogai por nós " +
            "pecadores, agora e na hora da nossa morte. Amém."

    private data class PrayerThemeSeed(
        val title: String,
        val theme: String,
        val p1: String,
        val p2: String,
        val p3: String,
        val p4: String,
        val intention: String
    )

    private val specialFeasts: Map<Pair<Int, Int>, PrayerThemeSeed> = mapOf(
        (1 to 1) to PrayerThemeSeed(
            title = "Santa Maria, Mãe de Deus",
            theme = "Solenidade e Bênção do Novo Ano",
            p1 = "Senhor Deus de bondade, no limiar deste dia consagrado a Santa Maria, Mãe de Deus, coloco diante do vosso altar toda a minha história, os projetos que trago no coração e as pessoas que amo.",
            p2 = "Assim como Maria guardava todas as palavras e acontecimentos meditando-os em silêncio, ensinai-me a acolher o tempo como dom sagrado das vossas mãos, sem me perder na ansiedade.",
            p3 = "Afastai de minha casa a pressa vazia, o medo do futuro e toda palavra que fere a paz. Derramai sobre o meu trabalho e sobre a minha família a serenidade de quem confia na vossa Providência.",
            p4 = "Pela intercessão maternal da Virgem Maria, conduzi os meus passos na justiça, na ternura e na fidelidade ao Evangelho de Cristo durante todos os dias deste ano. Amém.",
            intention = "Pela paz nas famílias e pela perseverança na fé."
        ),
        (3 to 19) to PrayerThemeSeed(
            title = "São José, Esposo de Maria",
            theme = "Fidelidade Silenciosa e Trabalho",
            p1 = "Deus Pai, que confiastes os primeiros mistérios da salvação à guarda fiel de São José, concedei-me um coração atento, justo e corajoso para cumprir com retidão os deveres de cada hora.",
            p2 = "Santificai o meu trabalho, as minhas responsabilidades domésticas e o cuidado com aqueles que dependem de mim, para que nada seja feito por vaidade ou negligência.",
            p3 = "Quando as dúvidas pesarem sobre o caminho e as respostas tardarem, dai-me a obediência pronta, silenciosa e humilde do carpinteiro de Nazaré que confiou plenamente em vossa Palavra.",
            p4 = "Protegei os trabalhadores, os pais e mães de família e toda a Santa Igreja sob o manto da vossa graça. Por Cristo, nosso Senhor. Amém.",
            intention = "Pelos trabalhadores, pais de família e pela proteção do lar."
        ),
        (5 to 13) to PrayerThemeSeed(
            title = "Nossa Senhora de Fátima",
            theme = "Conversão, Oração e Paz",
            p1 = "Senhor Jesus Cristo, contemplando o apelo maternal de Nossa Senhora em Fátima, abro o meu coração à conversão sincera e à reparação pelas faltas cometidas contra o vosso amor.",
            p2 = "Ensinai-me a rezar com perseverança pela conversão dos pecadores, pelo Santo Padre, pelos doentes e por aqueles que já perderam a esperança em meio às tempestades da vida.",
            p3 = "Dai-me firmeza para renunciar ao pecado, vencer a indiferença cotidiana e oferecer com generosidade os pequenos sacrifícios de cada dia pela salvação das almas.",
            p4 = "Que o Imaculado Coração de Maria seja refúgio seguro nas provações e caminho luminoso que sempre me conduz até Vós. Amém.",
            intention = "Pela conversão dos corações e pela paz no mundo."
        ),
        (6 to 13) to PrayerThemeSeed(
            title = "Santo Antônio de Pádua",
            theme = "Palavra Viva e Caridade aos Pobres",
            p1 = "Senhor, que fizestes de Santo Antônio um pregador incansável do Evangelho e defensor dos humildes, acendei em mim o amor pela Sagrada Escritura e a sensibilidade diante da dor do próximo.",
            p2 = "Que eu não passe indiferente diante de quem tem fome de pão, de justiça, de escuta ou de consolo, mas reconheça a vossa face nos mais pequenos.",
            p3 = "Renovai minha generosidade, libertai-me do apego exagerado aos bens materiais e restituí à minha alma a alegria simples de servir sem esperar recompensas humanas.",
            p4 = "Dai-me clareza nas decisões, fortaleza nas tentações e fidelidade ao vosso chamado até o fim da minha vida. Amém.",
            intention = "Pelos pobres, aflitos e pela fidelidade à Palavra."
        ),
        (10 to 12) to PrayerThemeSeed(
            title = "Nossa Senhora da Conceição Aparecida",
            theme = "Padroeira do Brasil e Esperança",
            p1 = "Deus todo-poderoso, que nas águas humildes do rio Paraíba quisestes revelar a pequenez fecunda de Maria sob o título de Aparecida, elevamos hoje nossa gratidão e nossa súplica por todo o povo brasileiro.",
            p2 = "Olhai pelos que lutam diariamente pelo sustento honesto, pelos enfermos nos hospitais, pelos jovens em busca de sentido e pelas famílias que enfrentam provações silenciosas.",
            p3 = "Fazei-nos instrumentos de fraternidade, honestidade e misericórdia em nossas comunidades, vencendo a violência e o egoísmo com a força mansa do Evangelho.",
            p4 = "Sob a proteção da Mãe Aparecida, fortalecei nossa fé católica e renovai nossa esperança no vosso Filho Jesus Cristo. Amém.",
            intention = "Pelo Brasil, pelos governantes e pelas famílias."
        ),
        (12 to 8) to PrayerThemeSeed(
            title = "Imaculada Conceição de Maria",
            theme = "Pureza do Coração e Graça",
            p1 = "Pai santo, que preservastes a Virgem Maria de toda mancha do pecado para ser morada digna do vosso Filho, contemplamos maravilhados a beleza da graça que triunfa sobre a fragilidade humana.",
            p2 = "Limpai o meu coração dos pensamentos mesquinhos, das mágoas guardadas há tempos e das pequenas concessões que vão esfriando a minha vida espiritual.",
            p3 = "Dai-me a transparência interior de quem busca agradar somente a Vós, vigiando os sentidos, a língua e as intenções ocultas do coração.",
            p4 = "Ó Maria concebida sem pecado, rogai por nós que recorremos a vós, hoje e na hora de nossas lutas diárias. Amém.",
            intention = "Pela pureza de intenção e fortaleza contra as tentações."
        ),
        (12 to 25) to PrayerThemeSeed(
            title = "Natal do Senhor",
            theme = "O Verbo se fez Carne",
            p1 = "Senhor Jesus, Menino de Belém, diante da humildade da manjedoura silencio todas as minhas inquietações para adorar o vosso amor infinito, que escolheu a pequenez para nos salvar.",
            p2 = "Nascei de novo dentro da minha casa, reconciliai os corações afastados, visitai os solitários e enchei os pobres de dignidade, calor e alegria verdadeira.",
            p3 = "Que nenhuma porta do meu ser permaneça fechada à vossa luz, e que eu saiba partilhar o pão e a ternura com aqueles que cruzarem o meu caminho.",
            p4 = "Com os anjos, Maria e São José, bendigo e adoro o vosso Santo Nome hoje e pelos séculos sem fim. Amém.",
            intention = "Pela alegria cristã e reconciliação nos lares."
        )
    )

    private val weeklyBaseThemes = listOf(
        PrayerThemeSeed(
            title = "Oração do Dia do Senhor",
            theme = "Ressurreição e Eucaristia",
            p1 = "Senhor ressuscitado, neste dia consagrado à memória da vossa vitória sobre o pecado e a morte, elevo a Vós um coração agradecido pela dádiva da vida, da fé e da Igreja.",
            p2 = "Libertai minha mente da agitação e das preocupações estéreis para que eu viva o encontro convosco na escuta atenta da Palavra e na Santa Missa.",
            p3 = "Renovai os laços de caridade na minha família, confortai os enfermos e os que passam o dia na solidão, e abençoai todos os que trabalham pelo bem comum.",
            p4 = "Que a graça deste Dia do Senhor sustente meus passos durante toda a semana que começa, na alegria e na fidelidade aos vossos mandamentos. Amém.",
            intention = "Pela participação fervorosa na Santa Missa e pela união familiar."
        ),
        PrayerThemeSeed(
            title = "Consagração do Trabalho e do Dever",
            theme = "Fidelidade nas Pequenas Coisas",
            p1 = "Deus criador e providente, ao iniciar as tarefas deste dia, entrego em vossas mãos o meu trabalho, a minha inteligência, o meu cansaço e cada responsabilidade que me espera.",
            p2 = "Não permitais que eu viva no automático nem que busque apenas reconhecimento humano; transformai o dever cotidiano em oferenda sincera e agradável a Vós.",
            p3 = "Dai-me honestidade nas pequenas escolhas, paciência diante dos atrasos e mansidão ao tratar colegas, familiares e desconhecidos, guardando-me da murmuração.",
            p4 = "Caminhai à minha frente hoje, Senhor, para que tudo o que eu construir reflita a vossa verdade e o vosso amor. Amém.",
            intention = "Pela retidão no trabalho e serenidade nos deveres."
        ),
        PrayerThemeSeed(
            title = "Súplica por Sabedoria e Discernimento",
            theme = "Luz do Espírito Santo",
            p1 = "Espírito Santo de Deus, luz das consciências e conselheiro dos humildes, vinde iluminar meus pensamentos antes que eu tome qualquer decisão neste dia.",
            p2 = "Sem a vossa claridade, facilmente confundo vontade própria com verdade e reajo por impulso. Dai-me prudência para medir minhas palavras e humildade para escutar.",
            p3 = "Concedei-me discernimento para reconhecer as tentações disfarçadas de bem e curai minha memória de ressentimentos antigos que ainda influenciam meus julgamentos.",
            p4 = "Conduzi minha consciência na liberdade dos filhos de Deus e fazei-me instrumento de paz onde houver atrito. Amém.",
            intention = "Pelo discernimento espiritual e domínio das palavras."
        ),
        PrayerThemeSeed(
            title = "Oração pela Família e pelos Enfermos",
            theme = "Cuidado e Proteção do Lar",
            p1 = "Senhor Jesus, que santificastes a vida simples de família em Nazaré, volto hoje o meu olhar para os meus familiares, amigos e todos os que sofrem no corpo ou na alma.",
            p2 = "Visitai os doentes, os idosos e os que enfrentam angústias financeiras ou emocionais silenciosas, derramando alívio e confiança sobre cada um deles.",
            p3 = "Dai fortaleza aos cuidadores, sabedoria aos pais, respeito aos filhos e coragem para pedir e oferecer perdão sempre que o orgulho tentar levantar muros dentro de casa.",
            p4 = "Sob a intercessão de São José e da Virgem Maria, guardai nosso lar de todo mal espiritual e material. Amém.",
            intention = "Pela saúde dos enfermos e pela paz nos lares."
        ),
        PrayerThemeSeed(
            title = "Adoração Eucarística e Amor à Igreja",
            theme = "Eucaristia e Serviço",
            p1 = "Senhor Jesus Cristo, que na Última Ceia nos destes o vosso Corpo e Sangue como alimento de vida eterna e nos ensinastes a lavar os pés uns dos outros, desperto hoje minha gratidão.",
            p2 = "Fazei crescer em minha alma a reverência diante do sacrário, a fome da Comunhão bem preparada e a disposição concreta de servir sem esperar aplausos.",
            p3 = "Abençoai o Santo Padre, os bispos, sacerdotes, diáconos e seminaristas, para que sejam pastores zelosos, fiéis ao Evangelho e próximos dos que sofrem.",
            p4 = "Permanecei comigo hoje, Senhor, e ensinai-me a amar até o fim, como Vós nos amastes. Amém.",
            intention = "Pelos sacerdotes, vocações e amor à Eucaristia."
        ),
        PrayerThemeSeed(
            title = "Contemplação da Cruz e Conversão",
            theme = "Misericórdia e Penitência",
            p1 = "Senhor Jesus crucificado, neste dia marcado pela memória da vossa Paixão redentora, inclino-me diante da Cruz onde revelastes até onde chega o vosso amor por mim.",
            p2 = "Reconheço com humildade as minhas quedas, omissões e friezas, e peço a graça da verdadeira contrição que nasce do amor ferido e não apenas do medo.",
            p3 = "Unindo minhas pequenas renúncias e contrariedades ao vosso sacrifício, intercedo pelos que sofrem injustiças e pelos que vivem afastados da vossa misericórdia.",
            p4 = "Lavai minha alma no vosso precioso Sangue e fortalecei minha vontade para resistir a toda ocasião de pecado. Amém.",
            intention = "Pela conversão sincera e pelos que carregam cruzes pesadas."
        ),
        PrayerThemeSeed(
            title = "Consagração a Nossa Senhora",
            theme = "Escola de Maria",
            p1 = "Ó Deus de ternura, neste dia dedicado à Virgem Maria, coloco minha vida sob o cuidado materno daquela que soube dizer 'sim' na alegria e permanecer firme junto à Cruz.",
            p2 = "Ensinai-me com Maria a cultivar o silêncio interior, a gratidão que reconhece as vossas maravilhas e a prontidão caridosa para servir quem precisa sem demora.",
            p3 = "Afastai do meu coração a vaidade, a impaciência e a murmuração, revestindo meus gestos da delicadeza e da firmeza da Mãe do Senhor.",
            p4 = "Mãe da Igreja e Consoladora dos aflitos, cobri-me com o vosso manto hoje e conduzi-me sempre a Jesus. Amém.",
            intention = "Pela pureza de coração e devoção filial a Maria."
        )
    )

    private val openingVariations = listOf(
        "Ao amanhecer deste novo dia que recebo da vossa bondade,",
        "Neste instante de silêncio e recolhimento diante de vossa presença,",
        "Com o coração voltado para o vosso altar invisível no meio do cotidiano,",
        "Reconhecendo que tudo o que sou e respiro vem do vosso amor,",
        "Confiando na vossa fidelidade que se renova a cada manhã,",
        "Acolhendo a graça de mais um dia para amar e servir,",
        "Unindo a minha voz à oração da Igreja espalhada por toda a terra,"
    )

    private val secondParagraphVariations = listOf(
        "dai-me olhos atentos para perceber as necessidades de quem vive perto de mim e mãos prontas para ajudar sem reclamar.",
        "guardai a minha mente dos pensamentos de comparação, inveja e ansiedade que enfraquecem a confiança em vossa Providência.",
        "ensinai-me a responder com mansidão quando alguém for impaciente comigo, lembrando o quanto tendes sido paciente com minhas próprias falhas.",
        "purificai minhas palavras para que não saia da minha boca nenhuma fofoca, crítica injusta ou palavra que diminua a dignidade de alguém.",
        "fortalecei minha vontade na temperança e na vigilância, para que eu não negocie os meus valores cristãos por comodidade ou respeito humano.",
        "dai-me serenidade diante dos imprevistos, saúde para cumprir meus deveres e gratidão sincera pelas pequenas bênçãos que muitas vezes passo sem notar.",
        "renovai meu fervor na oração diária, para que eu não reze apenas quando estou em aperto, mas também na paz e na alegria."
    )

    private val closingVariations = listOf(
        "Tudo isso vos peço pela intercessão de Nossa Senhora e de São José.",
        "Permanecei em mim e fazei de mim testemunha da vossa misericórdia hoje.",
        "Sustentai-me até o entardecer na vossa paz que o mundo não pode dar.",
        "Bendito seja o vosso Santo Nome agora e para sempre.",
        "Recebei meu dia como oferta de louvor e reparação.",
        "Conduzi minha família e meus amigos sob a luz do vosso Espírito."
    )

    private val dailyIntentions = listOf(
        "Pela santificação das famílias e perseverança na oração.",
        "Pelos doentes, idosos e pelos que cuidam deles com amor.",
        "Pela paz nas cidades e pela justiça social cristã.",
        "Pelas vocações sacerdotais, religiosas e matrimoniais.",
        "Pelos que passam por desemprego ou dificuldades financeiras.",
        "Pela conversão dos corações endurecidos e reconciliação nos lares.",
        "Pelas almas do purgatório e pelos falecidos de nossas famílias.",
        "Pela proteção das crianças e formação cristã da juventude."
    )

    fun getPrayerForDate(calendar: Calendar): DailyPrayer {
        val month = calendar.get(Calendar.MONTH) + 1
        val dayOfMonth = calendar.get(Calendar.DAY_OF_MONTH)
        val dayOfYear = calendar.get(Calendar.DAY_OF_YEAR)
        val dayOfWeekIndex = (calendar.get(Calendar.DAY_OF_WEEK) - Calendar.SUNDAY).coerceIn(0, 6)

        val special = specialFeasts[month to dayOfMonth]
        val base = special ?: weeklyBaseThemes[dayOfWeekIndex]

        val fullPrayerText = if (special != null) {
            listOf(special.p1, special.p2, special.p3, special.p4).joinToString("\n\n")
        } else {
            val openVar = openingVariations[(dayOfYear - 1).mod(openingVariations.size)]
            val p2Var = secondParagraphVariations[(dayOfYear * 3).mod(secondParagraphVariations.size)]
            val closeVar = closingVariations[(dayOfYear * 5).mod(closingVariations.size)]

            val paragraph1 = "$openVar ${base.p1.replaceFirstChar { it.lowercase() }}"
            val paragraph2 = "${base.p2} Além disso, $p2Var"
            val paragraph3 = base.p3
            val paragraph4 = "${base.p4} $closeVar"

            listOf(paragraph1, paragraph2, paragraph3, paragraph4).joinToString("\n\n")
        }

        val monthName = calendar.getDisplayName(Calendar.MONTH, Calendar.LONG, Locale("pt", "BR"))
            ?.replaceFirstChar { it.uppercase() } ?: ""
        val weekDayName = calendar.getDisplayName(Calendar.DAY_OF_WEEK, Calendar.LONG, Locale("pt", "BR"))
            ?.replaceFirstChar { it.uppercase() } ?: ""

        val intention = special?.intention ?: dailyIntentions[(dayOfYear - 1).mod(dailyIntentions.size)]

        return DailyPrayer(
            dayOfYear = dayOfYear,
            dateLabel = "$weekDayName, $dayOfMonth de $monthName",
            title = base.title,
            liturgicalTheme = base.theme,
            openingSignOfCross = SINAL_DA_CRUZ_ABERTURA,
            prayerOfTheDay = fullPrayerText,
            ourFather = PAI_NOSSO,
            hailMary = AVE_MARIA,
            closingSignOfCross = SINAL_DA_CRUZ_ENCERRAMENTO,
            intention = intention
        )
    }
}
