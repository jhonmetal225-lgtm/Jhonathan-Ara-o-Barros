package com.example.data

import com.example.model.OneMinutePrayerItem
import java.util.Calendar

object OneMinutePrayerRepository {

    private val oneMinuteMorningEntries: List<OneMinutePrayerItem> = listOf(
        OneMinutePrayerItem(
            dayOfYear = 1,
            title = "Entrega da Manhã em Um Minuto",
            verseReference = "Sl 117(118),24",
            verseText = "Este é o dia que o Senhor fez para nós: alegremo-nos e nele exultemos!",
            prayerText = "Senhor Deus, diante das pressas e tarefas deste dia, paro sessenta segundos para reconhecer que tudo recebo das vossas mãos.\n\n" +
                "Consagro-Vos meus pensamentos, minhas palavras e cada encontro que terei hoje. Dai-me clareza nas decisões difíceis, paciência com quem pensa diferente e alegria serena no cumprimento do meu dever.\n\n" +
                "Caminhai comigo a cada hora deste dia, pois sem Vós nada posso fazer de verdadeiramente bom. Amém.",
            durationMinutes = 1,
            slotIndex = 0,
            topicKeyword = "entrega da manha consagracao dia"
        ),
        OneMinutePrayerItem(
            dayOfYear = 2,
            title = "Paz em Meio à Correria",
            verseReference = "Jo 14,27",
            verseText = "Deixo-vos a paz, dou-vos a minha paz. Não se perturbe o vosso coração nem se atemorize.",
            prayerText = "Jesus, Príncipe da Paz, respiro fundo neste breve instante de silêncio para acolher a vossa presença viva dentro da minha rotina agitada.\n\n" +
                "Afastai de mim a ansiedade pelo que ainda não aconteceu e a culpa paralisante pelo que já passou. Ensinai-me a viver bem o momento presente, fazendo com amor cada pequena coisa que está diante de mim.\n\n" +
                "Ficai comigo agora e devolvei ao meu coração a tranquilidade dos filhos de Deus. Amém.",
            durationMinutes = 1,
            slotIndex = 0,
            topicKeyword = "paz interior vencer ansiedade"
        ),
        OneMinutePrayerItem(
            dayOfYear = 3,
            title = "Força para Não Desanimar",
            verseReference = "Is 41,10",
            verseText = "Não temas, porque eu estou contigo; não te assustes, porque eu sou o teu Deus.",
            prayerText = "Pai de bondade, quando sinto que minhas forças diminuem e as exigências aumentam, lembro-me de que nunca estou só nas batalhas do cotidiano.\n\n" +
                "Sustentai meus passos pela mão forte do vosso Espírito. Transformai o desânimo em perseverança, o cansaço em oferta amorosa e cada dificuldade em ocasião de confiar ainda mais na vossa providência.\n\n" +
                "Eu confio em Vós, Senhor, e sigo adiante na certeza do vosso cuidado. Amém.",
            durationMinutes = 1,
            slotIndex = 0,
            topicKeyword = "forca animo nao desanimar confianca"
        ),
        OneMinutePrayerItem(
            dayOfYear = 4,
            title = "Coração Manso e Paciente",
            verseReference = "Mt 11,29",
            verseText = "Aprendei de mim, porque sou manso e humilde de coração, e encontrareis descanso.",
            prayerText = "Senhor Jesus, antes de responder a qualquer provocação ou agir por impulso neste dia, peço-Vos um coração parecido com o vosso.\n\n" +
                "Guardai os meus lábios de palavras duras, julgamentos apressados ou murmurações estéreis. Dai-me a graça de escutar antes de falar, compreender antes de exigir e perdoar depressa quando alguém me ferir.\n\n" +
                "Que quem cruzar comigo hoje perceba um reflexo discreto da vossa mansidão. Amém.",
            durationMinutes = 1,
            slotIndex = 0,
            topicKeyword = "paciencia mansidao humildade"
        ),
        OneMinutePrayerItem(
            dayOfYear = 5,
            title = "Luz para as Escolhas de Hoje",
            verseReference = "Sl 118(119),105",
            verseText = "Vossa palavra é lâmpada para os meus pés e luz para o meu caminho.",
            prayerText = "Espírito Santo, neste minuto de oração, peço o dom do conselho e da prudência para todas as decisões que precisarei tomar nas próximas horas.\n\n" +
                "Não permitais que eu busque apenas o que é mais fácil ou imediato, mas o que é justo, verdadeiro e agradável a Deus. Se algum caminho não vier de Vós, dai-me humildade para recuar a tempo.\n\n" +
                "Iluminai minha consciência hoje e sempre. Amém.",
            durationMinutes = 1,
            slotIndex = 0,
            topicKeyword = "espirito santo sabedoria decisoes"
        ),
        OneMinutePrayerItem(
            dayOfYear = 6,
            title = "Gratidão pelas Pequenas Bênçãos",
            verseReference = "1Ts 5,18",
            verseText = "Em tudo dai graças, porque esta é a vontade de Deus a vosso respeito em Cristo Jesus.",
            prayerText = "Deus eterno, hoje não quero começar apenas pedindo, mas agradecendo de coração pelo dom da vida, pelo ar que respiro, pela saúde possível e pelas pessoas que colocastes em minha história.\n\n" +
                "Mesmo quando faltam respostas completas, reconheço quantos livramentos silenciosos já recebi da vossa misericórdia sem sequer perceber.\n\n" +
                "Conservai em mim um coração agradecido e atento às maravilhas simples deste dia. Amém.",
            durationMinutes = 1,
            slotIndex = 0,
            topicKeyword = "gratidao agradecer a deus bencaos"
        ),
        OneMinutePrayerItem(
            dayOfYear = 7,
            title = "Proteção sobre a Casa e a Família",
            verseReference = "Sl 120(121),8",
            verseText = "O Senhor guardará a tua saída e a tua entrada, desde agora e para sempre.",
            prayerText = "Sagrada Família de Nazaré — Jesus, Maria e José — estendei hoje um manto de proteção sobre o meu lar e sobre cada pessoa da minha família.\n\n" +
                "Abençoai os que saem para trabalhar ou estudar, confortai os que permanecem em casa e curai qualquer distância ou mágoa que tente dividir os nossos corações.\n\n" +
                "Que Deus seja o alicerce da nossa casa hoje e todos os dias. Amém.",
            durationMinutes = 1,
            slotIndex = 0,
            topicKeyword = "protecao familia lar sagrada familia"
        ),
        OneMinutePrayerItem(
            dayOfYear = 8,
            title = "Fidelidade nas Pequenas Coisas",
            verseReference = "Lc 16,10",
            verseText = "Quem é fiel no pouco também é fiel no muito.",
            prayerText = "Senhor, muitas vezes sonho com grandes realizações, mas esqueço que a santidade floresce na fidelidade escondida das tarefas simples.\n\n" +
                "Santificai meu trabalho, minhas obrigações domésticas, meus horários e o capricho com que trato as pessoas que servem ao meu redor. Fazei de cada pequeno gesto um ato concreto de amor a Vós.\n\n" +
                "Recebei meu dia como uma oferta simples e sincera. Amém.",
            durationMinutes = 1,
            slotIndex = 0,
            topicKeyword = "trabalho fidelidade santificacao"
        ),
        OneMinutePrayerItem(
            dayOfYear = 9,
            title = "Confiança Diante do Imprevisto",
            verseReference = "Rm 8,28",
            verseText = "Sabemos que tudo contribui para o bem daqueles que amam a Deus.",
            prayerText = "Pai celestial, nem tudo neste dia sairá exatamente conforme os meus planos, mas nada escapa ao vosso amor de Pai.\n\n" +
                "Quando surgirem contratempos, atrasos ou mudanças inesperadas, livrai-me do desespero e ensinai-me a perguntar com serenidade: o que o Senhor deseja construir em mim através disto?\n\n" +
                "Coloco o meu dia inteiro sob a vossa providência amorosa. Amém.",
            durationMinutes = 1,
            slotIndex = 0,
            topicKeyword = "providencia divina confianca em deus"
        ),
        OneMinutePrayerItem(
            dayOfYear = 10,
            title = "Vigília e Pureza de Coração",
            verseReference = "Sl 50(51),12",
            verseText = "Criai em mim um coração puro, ó Deus, e renovai dentro de mim um espírito firme.",
            prayerText = "Senhor Jesus, que sondais o íntimo do coração humano, purificai hoje minhas intenções de toda vaidade, inveja e egoísmo.\n\n" +
                "Ajudai-me a guardar os olhos, os pensamentos e os afetos para que eu permaneça na amizade convosco e livre de qualquer queda que fira a minha consciência.\n\n" +
                "Se eu tropeçar, levantai-me depressa pela vossa misericórdia. Amém.",
            durationMinutes = 1,
            slotIndex = 0,
            topicKeyword = "pureza coracao vencendo tentacoes"
        ),
        OneMinutePrayerItem(
            dayOfYear = 11,
            title = "Caridade com Quem Cruzar Meu Caminho",
            verseReference = "Jo 13,34",
            verseText = "Amai-vos uns aos outros como eu vos amei.",
            prayerText = "Senhor, dai-me olhos atentos para enxergar Cristo nas pessoas que encontrarei hoje, especialmente naquelas que costumam passar despercebidas ou que exigem mais paciência.\n\n" +
                "Inspirai-me um sorriso sincero, uma palavra de encorajamento ou uma ajuda concreta a quem precisar de alívio.\n\n" +
                "Que o vosso amor torne o meu ambiente mais humano e fraterno neste dia. Amém.",
            durationMinutes = 1,
            slotIndex = 0,
            topicKeyword = "caridade amor ao proximo"
        ),
        OneMinutePrayerItem(
            dayOfYear = 12,
            title = "Nos Braços da Mãe Aparecida",
            verseReference = "Lc 1,38",
            verseText = "Eis aqui a serva do Senhor; faça-se em mim segundo a tua palavra.",
            prayerText = "Virgem Maria, Mãe de Deus e nossa Mãe, neste breve minuto de oração consagro o meu dia inteiro ao vosso Coração Imaculado.\n\n" +
                "Ensinai-me a dizer sim à vontade de Deus com humildade e prontidão, mesmo quando não compreendo todo o caminho à minha frente.\n\n" +
                "Rogai por mim agora e guiai sempre os meus passos até Jesus, vosso Filho. Amém.",
            durationMinutes = 1,
            slotIndex = 0,
            topicKeyword = "consagracao nossa senhora aparecida"
        )
    )

    private val oneMinuteSecondEntries: List<OneMinutePrayerItem> = listOf(
        OneMinutePrayerItem(
            dayOfYear = 1,
            title = "Coragem para Vencer o Medo",
            verseReference = "2Tm 1,7",
            verseText = "Deus não nos deu um espírito de timidez, mas de fortaleza, de amor e de sobriedade.",
            prayerText = "Senhor Jesus, neste segundo momento de pausa, entrego em vossas mãos todo temor que paralisa a minha fé e estreita o meu olhar.\n\n" +
                "Derramai sobre mim a coragem dos apóstolos para enfrentar as responsabilidades, assumir a verdade com serenidade e não fugir dos desafios que me fazem crescer.\n\n" +
                "Com Vós ao meu lado, nenhum obstáculo é grande demais. Amém.",
            durationMinutes = 1,
            slotIndex = 1,
            topicKeyword = "coragem vencer o medo fe"
        ),
        OneMinutePrayerItem(
            dayOfYear = 2,
            title = "Perdão e Reconciliação Interior",
            verseReference = "Ef 4,32",
            verseText = "Sede bons e compassivos uns para com os outros, perdoando-vos mutuamente.",
            prayerText = "Pai de misericórdia, limpai a minha memória de qualquer ressentimento antigo ou ferida recente que ainda rouba a paz da minha alma.\n\n" +
                "Não consigo perdoar apenas com minhas forças humanas, mas pela graça do Sangue de Cristo decido soltar a mágoa e desejar o bem a quem me ofendeu.\n\n" +
                "Curai meu coração e devolvei-me a liberdade interior. Amém.",
            durationMinutes = 1,
            slotIndex = 1,
            topicKeyword = "perdao curar magoas reconciliacao"
        ),
        OneMinutePrayerItem(
            dayOfYear = 3,
            title = "Clamor ao Espírito Santo",
            verseReference = "Rm 8,26",
            verseText = "O Espírito vem em auxílio à nossa fraqueza, pois não sabemos o que pedir.",
            prayerText = "Vinde, Espírito Santo, enchei os corações dos vossos fiéis e acendei neles o fogo do vosso amor neste breve minuto de recolhimento.\n\n" +
                "Soprai sobre o meu cansaço mental, ordenai os meus pensamentos e dai-me discernimento para distinguir a vossa voz no meio de tanto barulho.\n\n" +
                "Sede minha luz, minha força e meu consolo hoje. Amém.",
            durationMinutes = 1,
            slotIndex = 1,
            topicKeyword = "vinde espirito santo oracao"
        ),
        OneMinutePrayerItem(
            dayOfYear = 4,
            title = "Sob a Guarda de São Miguel Arcanjo",
            verseReference = "Sl 90(91),11",
            verseText = "Aos seus anjos Ele mandou que te guardem em todos os teus caminhos.",
            prayerText = "São Miguel Arcanjo, defendei-nos no combate e sede o nosso refúgio contra as ciladas do mal ao longo de todo este dia.\n\n" +
                "Guardai minha mente contra pensamentos sombrios, protegei meus passos de todo perigo espiritual e físico e fortalecei a minha fidelidade à Igreja de Cristo.\n\n" +
                "Quem como Deus? Ninguém como Deus! Amém.",
            durationMinutes = 1,
            slotIndex = 1,
            topicKeyword = "sao miguel arcanjo protecao combate"
        ),
        OneMinutePrayerItem(
            dayOfYear = 5,
            title = "Sagrado Coração de Jesus, Eu Confio",
            verseReference = "Mt 11,28",
            verseText = "Vinde a mim todos vós que estais cansados e fatigados, e eu vos aliviarei.",
            prayerText = "Coração Sacratíssimo de Jesus, fornalha ardente de caridade, acolhei dentro da vossa chaga aberta todas as preocupações que trago hoje.\n\n" +
                "Quando me faltar paciência ou esperança, fazei o meu coração manso e semelhante ao vosso, descansando na certeza do vosso amor fiel.\n\n" +
                "Sagrado Coração de Jesus, eu confio e espero em Vós. Amém.",
            durationMinutes = 1,
            slotIndex = 1,
            topicKeyword = "sagrado coracao de jesus confianca"
        ),
        OneMinutePrayerItem(
            dayOfYear = 6,
            title = "Com São José no Trabalho e no Lar",
            verseReference = "Cl 3,23",
            verseText = "Tudo o que fizerdes, fazei-o de bom coração, como para o Senhor.",
            prayerText = "Glorioso São José, homem justo, silencioso e trabalhador fiel, abençoai as obras das minhas mãos e o sustento da minha casa.\n\n" +
                "Ensinai-me a cumprir meus deveres sem murmuração, a proteger quem depende de mim com ternura e a permanecer em constante intimidade com Jesus e Maria.\n\n" +
                "Valei-me hoje com a vossa paterna intercessão. Amém.",
            durationMinutes = 1,
            slotIndex = 1,
            topicKeyword = "sao jose trabalho familia"
        ),
        OneMinutePrayerItem(
            dayOfYear = 7,
            title = "Cura Interior nas Feridas da Alma",
            verseReference = "Sl 146(147),3",
            verseText = "Ele sara os corações quebrantados e cuida de suas feridas.",
            prayerText = "Senhor Jesus, Médico divino das almas, passai neste minuto pelos lugares escondidos onde carrego tristeza, cansaço ou rejeição.\n\n" +
                "Tocai com o vosso bálsamo de ternura cada lembrança dolorida e renovai a minha alegria de saber que sou amado eternamente pelo Pai.\n\n" +
                "Restaurai a minha esperança neste instante. Amém.",
            durationMinutes = 1,
            slotIndex = 1,
            topicKeyword = "cura interior restauracao alma"
        ),
        OneMinutePrayerItem(
            dayOfYear = 8,
            title = "Jesus Misericordioso, Tende Piedade",
            verseReference = "Lm 3,22",
            verseText = "As misericórdias do Senhor não se esgotam; renovam-se cada manhã.",
            prayerText = "Ó Sangue e Água que jorrastes do Coração de Jesus como fonte de misericórdia para nós, eu confio em Vós!\n\n" +
                "Diante das minhas fraquezas e quedas humanas, não quero fugir de Vós pelo desânimo, mas correr para o vosso abraço que perdoa e levanta.\n\n" +
                "Alcançai-me hoje um coração mais generoso e misericordioso. Amém.",
            durationMinutes = 1,
            slotIndex = 1,
            topicKeyword = "divina misericordia jesus eu confio em vos"
        ),
        OneMinutePrayerItem(
            dayOfYear = 9,
            title = "Esperança Cristã na Tribulação",
            verseReference = "Rm 12,12",
            verseText = "Sede alegres na esperança, pacientes na tribulação e perseverantes na oração.",
            prayerText = "Senhor, quando as notícias e os problemas tentam roubar a alegria cristã, reavivai em mim a certeza de que a última palavra pertence ao Ressuscitado.\n\n" +
                "Não permitais que eu me entregue à amargura ou ao pessimismo. Fazei de mim uma testemunha serena de esperança no meio da minha casa e do meu trabalho.\n\n" +
                "Aumentai a minha fé hoje, Senhor. Amém.",
            durationMinutes = 1,
            slotIndex = 1,
            topicKeyword = "esperanca fe tribulação perseveranca"
        ),
        OneMinutePrayerItem(
            dayOfYear = 10,
            title = "Silêncio para Ouvir a Voz de Deus",
            verseReference = "1Rs 19,12",
            verseText = "Após o fogo ouviu-se o murmúrio de uma brisa suave.",
            prayerText = "Senhor meu Deus, desligo por um minuto o ruído das pressas e das telas para entrar no sacrário silencioso do meu coração.\n\n" +
                "Falai, Senhor, que o vosso servo escuta. Acalmai minha mente dispersa e mostrai-me o essencial que devo guardar e viver no restante deste dia.\n\n" +
                "Ficai comigo no silêncio fecundo da oração. Amém.",
            durationMinutes = 1,
            slotIndex = 1,
            topicKeyword = "silencio escutar voz de deus"
        ),
        OneMinutePrayerItem(
            dayOfYear = 11,
            title = "Oração pela Saúde e Pelos que Sofrem",
            verseReference = "Sl 29(30),3",
            verseText = "Senhor, meu Deus, clamei a Vós e Vós me curastes.",
            prayerText = "Senhor Jesus, que passastes fazendo o bem e curando toda enfermidade, derramai hoje a vossa bênção sobre a saúde do meu corpo e da minha mente.\n\n" +
                "Lembrai-Vos também dos doentes nos hospitais, dos idosos solitários e de quem cuida deles com amor. Sede força e alívio para todos os que sofrem.\n\n" +
                "Pelas mãos da Virgem Maria, Saúde dos Enfermos, ouvi-nos. Amém.",
            durationMinutes = 1,
            slotIndex = 1,
            topicKeyword = "saude cura doentes oracao catolica"
        ),
        OneMinutePrayerItem(
            dayOfYear = 12,
            title = "Humildade no Serviço Diário",
            verseReference = "Fl 2,3",
            verseText = "Nada façais por espírito de partido ou vanglória, mas com humildade.",
            prayerText = "Mestre Jesus, que Vos ajoelhastes para lavar os pés dos discípulos, curai-me do orgulho sutil e da sede de reconhecimento.\n\n" +
                "Ensinai-me a alegrar-me com o bem do próximo, a reconhecer meus limites sem tristeza e a servir com discrição onde Ninguém vê, senão o Pai que está nos céus.\n\n" +
                "Dai-me a alegria dos humildes de coração. Amém.",
            durationMinutes = 1,
            slotIndex = 1,
            topicKeyword = "humildade servir cristo evangelho"
        )
    )

    private val threeMinuteDeepEntries: List<OneMinutePrayerItem> = listOf(
        OneMinutePrayerItem(
            dayOfYear = 1,
            title = "Meditação de 3 Minutos: União com Cristo na Rotina",
            verseReference = "Jo 15,5",
            verseText = "Eu sou a videira e vós os ramos. Quem permanece em mim e eu nele, esse dá muito fruto.",
            prayerText = "Senhor Jesus Cristo, Filho do Deus vivo, paro por três minutos inteiros diante da vossa presença real que habita em minha alma batizada. Muitas vezes corro de uma tarefa para outra acreditando que tudo depende apenas do meu esforço, e esqueço a palavra tão clara do vosso Evangelho: sem Vós, nada posso fazer.\n\n" +
                "Olho agora para o meu dia com sinceridade. Apresento-Vos as minhas responsabilidades profissionais, os compromissos com a minha família, as conversas que ainda terei e até as pequenas preocupações que insistem em ocupar o meu pensamento. Como um ramo que só tem seiva quando unido ao tronco, quero enxertar cada intenção minha no vosso Coração.\n\n" +
                "Purificai o meu modo de olhar para as pessoas. Quando encontrar alguém difícil, impaciente ou distraído, lembrai-me de que também eu sou amado e perdoado gratuitamente por Vós todos os dias. Dai-me a sobriedade de não responder com dureza, a firmeza de fazer o que é justo e a ternura de acolher quem precisa de escuta.\n\n" +
                "Entregai ao meu espírito o ritmo da vossa paz. Que a pressa do mundo não roube a profundidade da minha fé, nem o cansaço apague o fogo da caridade. Santificai o meu trabalho para que ele seja oração silenciosa, e guardai os meus passos longe de toda tentação ou dispersão.\n\n" +
                "Unido à Virgem Maria, que guardava todas as coisas no coração, consagro a Vós as próximas horas e toda a minha vida. Permanecei em mim, Senhor Jesus, para que eu dê frutos duradouros de paz, justiça e amor. Amém.",
            durationMinutes = 3,
            slotIndex = 2,
            topicKeyword = "uniao com cristo oracao longa entrega"
        ),
        OneMinutePrayerItem(
            dayOfYear = 2,
            title = "Meditação de 3 Minutos: Abandono na Divina Providência",
            verseReference = "Mt 6,33",
            verseText = "Buscai em primeiro lugar o Reino de Deus e a sua justiça, e todas as coisas vos serão dadas por acréscimo.",
            prayerText = "Pai de infinita bondade, neste retiro breve de três minutos, coloco diante do vosso altar tudo o que me inquieta sobre o futuro, os projetos inacabados, as contas, a saúde dos que amo e as portas que ainda não se abriram.\n\n" +
                "Reconheço quantas vezes a ansiedade tenta me fazer acreditar que preciso controlar cada detalhe sozinho. Hoje, porém, escolho recordar tudo o que já fizestes por mim até aqui: os caminhos que abristes quando eu não via saída, os conselhos que chegaram na hora certa e as graças silenciosas que sustentaram a minha casa.\n\n" +
                "Senhor, não vos peço uma vida sem desafios, mas uma fé mais firme do que os meus medos. Dai-me prudência para cumprir a minha parte com zelo e humildade para deixar nas vossas mãos aquilo que ultrapassa o meu alcance.\n\n" +
                "Ensinai-me a buscar primeiro a santidade de vida, a honestidade nas escolhas e o bem dos meus irmãos. Que nenhuma preocupação material ou insegurança abafe a gratidão pelo dom da vida e pelos sacramentos da Igreja.\n\n" +
                "Pai nosso que estais nos céus, confio plenamente na vossa providência amorosa. Conduzi cada decisão deste dia segundo a vossa santa vontade, pois Vós sabeis do que realmente preciso antes mesmo que eu peça. Amém.",
            durationMinutes = 3,
            slotIndex = 2,
            topicKeyword = "abandono providencia divina vencer ansiedade"
        ),
        OneMinutePrayerItem(
            dayOfYear = 3,
            title = "Meditação de 3 Minutos: Adoração e Ação de Graças Eucarística",
            verseReference = "Jo 6,35",
            verseText = "Eu sou o pão da vida: quem vem a mim nunca mais terá fome, e quem crê em mim nunca mais terá sede.",
            prayerText = "Senhor Jesus sacramentado, ainda que eu esteja no meio dos afazeres deste dia, volto o meu coração em espírito para o sacrário mais próximo, onde permaneceis vivo no Santíssimo Sacramento do Altar.\n\n" +
                "Adoro-Vos como meu Deus, meu Criador e meu Salvador. Agradeço porque não nos deixastes órfãos após a vossa Páscoa, mas quisestes ficar no Pão Consagrado como alimento, remédio e companhia constante na caminhada para o Céu.\n\n" +
                "Neste momento de oração, faço uma comunhão espiritual sincera: desejo receber-Vos no centro da minha alma. Alimentai a minha fome de sentido, saciai a minha sede de paz e afastai de mim todo apego vazio que promete alegria e deixa apenas cansaço.\n\n" +
                "Transformai o meu coração em um pequeno sacrário de caridade. Assim como Vos doais inteiramente na Santa Missa, ensinai-me a doar o meu tempo, a minha atenção e o meu trabalho com generosidade para minha família e para os mais pobres.\n\n" +
                "Com todos os anjos e santos, rendo-Vos louvor, honra e glória pelos séculos dos séculos. Ficai comigo, Senhor Jesus, Pão vivo descido do Céu. Amém.",
            durationMinutes = 3,
            slotIndex = 2,
            topicKeyword = "adoracao eucaristia comunhao espiritual jesus"
        ),
        OneMinutePrayerItem(
            dayOfYear = 4,
            title = "Meditação de 3 Minutos: Renovação pelo Espírito Santo",
            verseReference = "Gl 5,22",
            verseText = "O fruto do Espírito é caridade, alegria, paz, paciência, afabilidade, bondade, fidelidade.",
            prayerText = "Vinde, Espírito Santo Criador, renovai em mim hoje a graça do meu Batismo e da minha Crisma. Por três minutos paro diante de Vós para pedir que o vosso sopro transforme o que está frio, cansado ou dividido dentro de mim.\n\n" +
                "Iluminai minha inteligência com o dom da Sabedoria e do Entendimento para compreender a Palavra de Deus e o sentido cristão dos acontecimentos de hoje. Fortalecei a minha vontade com o dom da Fortaleza para dizer não ao pecado e sim ao bem, mesmo quando custar esforço.\n\n" +
                "Derramai sobre os meus relacionamentos o dom do Conselho e da Piedade, para que minhas palavras curem em vez de ferir, e para que o respeito e a justiça guiem as minhas atitudes em casa e no trabalho.\n\n" +
                "Fazei crescer em minha alma os frutos do Espírito: alegria serena mesmo nas provações, paciência na espera, mansidão nas respostas e fidelidade constante na oração.\n\n" +
                "Ó Espírito consolador, conduzi a minha vida como fizestes com Maria no Cenáculo, para que em tudo glorifique ao Pai e a Jesus Cristo, nosso Senhor. Amém.",
            durationMinutes = 3,
            slotIndex = 2,
            topicKeyword = "oracao ao espirito santo dons renovacao"
        ),
        OneMinutePrayerItem(
            dayOfYear = 5,
            title = "Meditação de 3 Minutos: Misericórdia e Novo Recomeço",
            verseReference = "Sl 102(103),8",
            verseText = "O Senhor é compassivo e misericordioso, lento para a cólera e cheio de clemência.",
            prayerText = "Senhor Jesus, rosto vivo da misericórdia do Pai, entro neste momento de oração trazendo não apenas minhas virtudes, mas também minhas fragilidades, impaciências e falhas de hoje e de ontem.\n\n" +
                "Muitas vezes a tentação sussurra que não adianta recomeçar ou que nossos defeitos nunca mudarão. Rejeito esse desânimo diante da vossa Cruz! Vossas chagas gloriosas lembram que nenhum pecado arrependido é maior do que o vosso perdão sacramental.\n\n" +
                "Ajudai-me a fazer um exame sincero do que precisa mudar na minha vida: meus pensamentos, o uso do meu tempo, o modo como trato os mais próximos e a fidelidade às preces diárias.\n\n" +
                "Enquanto me conduzis ao arrependimento verdadeiro e a uma boa confissão quando necessário, dai-me também um coração misericordioso com os erros dos outros, sem rancor nem julgamento duro.\n\n" +
                "Jesus manso e humilde de coração, recomeço convosco neste instante. Eu confio na vossa infinita misericórdia. Amém.",
            durationMinutes = 3,
            slotIndex = 2,
            topicKeyword = "divina misericordia confissao recomeco"
        ),
        OneMinutePrayerItem(
            dayOfYear = 6,
            title = "Meditação de 3 Minutos: Entrega da Família ao Coração de Maria",
            verseReference = "Jo 19,27",
            verseText = "Eis aí a tua mãe! E desde aquela hora o discípulo a recebeu em sua casa.",
            prayerText = "Santíssima Virgem Maria, Mãe da Igreja e Senhora Nossa, durante três minutos consagro a Deus, pelas vossas mãos puríssimas, o meu lar e todas as pessoas que trago no coração.\n\n" +
                "Apresento-Vos nossos pais, filhos, cônjuges, irmãos, amigos e também aqueles familiares que se afastaram da fé ou vivem momentos de provação e doença. Levai cada nome até o altar de Jesus, como fizestes nas Bodas de Caná ao perceber que faltava o vinho da alegria.\n\n" +
                "Afastai da nossa casa toda discórdia, frieza, impaciência e influência contrária ao Evangelho. Ensinai-nos a rezar juntos, a dialogar com respeito, a celebrar o domingo na Santa Missa e a agradecer pelo pão cotidiano.\n\n" +
                "Quando eu enfrentar escolhas difíceis ou noites escuras da fé, cobri-me com o vosso manto e repeti no silêncio da minha consciência: fazei tudo o que Ele vos disser.\n\n" +
                "Nossa Senhora Aparecida e Mãe da Divina Graça, rogai por nós agora e na hora de nossa morte. Amém.",
            durationMinutes = 3,
            slotIndex = 2,
            topicKeyword = "consagracao familia nossa senhora aparecida"
        ),
        OneMinutePrayerItem(
            dayOfYear = 7,
            title = "Meditação de 3 Minutos: Carregar a Cruz com Esperança",
            verseReference = "Lc 9,23",
            verseText = "Se alguém quer vir após mim, renuncie a si mesmo, tome a sua cruz cada dia e siga-me.",
            prayerText = "Senhor Jesus, meu Salvador crucificado e ressuscitado, neste instante de oração mais profunda, coloco aos pés da vossa Cruz as cruzes pequenas e grandes que carrego nesta estação da vida.\n\n" +
                "Não quero sofrer murmurando nem perder o sentido das minhas lutas. Uni as minhas dificuldades ao vosso sacrifício de amor no Calvário, oferecendo-as pela minha conversão, pela paz na minha família e pela salvação das almas.\n\n" +
                "Quando o peso parecer maior do que minhas forças, mandai-me um Cirineu na hora certa, e dai-me graça para ser também cirineu para quem caminha exausto ao meu lado.\n\n" +
                "Lembrai-me de que a Sexta-feira da Paixão nunca é a última página para quem crê em Vós: toda cruz abraçada com amor conduz à luz do Domingo da Páscoa.\n\n" +
                "Nós Vos adoramos, Senhor Jesus Cristo, e Vos bendizemos, porque pela vossa Santa Cruz remistes o mundo. Amém.",
            durationMinutes = 3,
            slotIndex = 2,
            topicKeyword = "cruz de cristo perseveranca na fe"
        ),
        OneMinutePrayerItem(
            dayOfYear = 8,
            title = "Meditação de 3 Minutos: Gratidão e Oferta Completa do Dia",
            verseReference = "Sl 115(116),12",
            verseText = "Que retribuirei ao Senhor por todo o bem que Ele me fez?",
            prayerText = "Deus Pai todo-poderoso, neste momento de recolhimento de três minutos, paro para reconhecer tantas maravilhas da vossa fidelidade ao longo da minha história e das últimas horas.\n\n" +
                "Agradeço pelo dom da fé católica recebida na Igreja, pelos sacramentos que alimentam a minha alma, pela saúde, pelo trabalho, pelo teto que me abriga e pelas amizades verdadeiras que espelham o vosso cuidado.\n\n" +
                "Agradeço até mesmo pelos tropeços em que me segurastes e pelas respostas negativas que me livraram de caminhos errados que eu não enxergava.\n\n" +
                "Como retribuir tanto amor? Ofereço-Vos a minha liberdade, a minha memória, a minha inteligência e toda a minha vontade: fazei de mim instrumento manso do vosso Evangelho no mundo de hoje.\n\n" +
                "Dai-me apenas o vosso amor e a vossa graça, Senhor, pois isto me basta para viver e servir com alegria. Amém.",
            durationMinutes = 3,
            slotIndex = 2,
            topicKeyword = "oracao de gratidao louvor santo inacio"
        ),
        OneMinutePrayerItem(
            dayOfYear = 9,
            title = "Meditação de 3 Minutos: Confiança como Criança nos Braços do Pai",
            verseReference = "Sl 130(131),2",
            verseText = "Eu sosseguei e acalmei minha alma, como uma criança nos braços de sua mãe.",
            prayerText = "Abba, Pai querido, venho a Vós neste tempo de silêncio orante deixando de lado orgulhos, defesas e preocupações excessivas. Diante do vosso infinito amor, sou apenas um filho pequeno chamado a descansar nos vossos braços.\n\n" +
                "Quantas vezes complico o que é simples querendo provar valor ou prevendo problemas distantes. Ensinai-me a infância espiritual de Santa Teresinha: fazer as pequenas obrigações de hoje por amor a Vós e confiar na vossa ternura até nas minhas fraquezas.\n\n" +
                "Acalmai meu ritmo interior, restaurai o sono e a serenidade da minha mente e curai qualquer pressa doentia que me afasta dos que amo.\n\n" +
                "Sede o Pai providente da minha casa, o refúgio das minhas dúvidas e o sentido verdadeiro de todos os meus sonhos.\n\n" +
                "Glória ao Pai, ao Filho e ao Espírito Santo, como era no princípio, agora e sempre. Amém.",
            durationMinutes = 3,
            slotIndex = 2,
            topicKeyword = "infancia espiritual santa teresinha confianca"
        ),
        OneMinutePrayerItem(
            dayOfYear = 10,
            title = "Meditação de 3 Minutos: Luz da Palavra de Deus no Coração",
            verseReference = "Sl 18(19),9",
            verseText = "Os preceitos do Senhor são retos e alegram o coração; o mandamento do Senhor é puro e ilumina os olhos.",
            prayerText = "Senhor Jesus, Verbo eterno do Pai, agradeço porque não falais apenas no passado distante, mas continuais iluminando a Igreja e a minha vida pela Sagrada Escritura.\n\n" +
                "Neste momento de três minutos, peço um amor renovado pela leitura diária da Bíblia e pela Liturgia da Palavra. Que os versículos do Evangelho não sejam apenas frases bonitas lidas depressa, mas critério concreto para minhas decisões.\n\n" +
                "Quando o mundo me propuser atalhos fáceis, egoísmo ou indiferença, gravai em meu espírito a sabedoria das Bem-Aventuranças e o mandamento novo da caridade.\n\n" +
                "Fazei que a minha boca pronuncie palavras que edificam e que o meu testemunho silencioso desperte em outros a saudade de Deus.\n\n" +
                "Fala, Senhor, que o teu servo escuta e deseja cumprir a tua Palavra com fidelidade. Amém.",
            durationMinutes = 3,
            slotIndex = 2,
            topicKeyword = "lectio divina palavra de deus meditacao"
        ),
        OneMinutePrayerItem(
            dayOfYear = 11,
            title = "Meditação de 3 Minutos: Oração pela Igreja, Pastores e Vocacionados",
            verseReference = "Mt 9,38",
            verseText = "Pedi ao Senhor da messe que envie trabalhadores para a sua messe.",
            prayerText = "Senhor Jesus Cristo, Bom Pastor das ovelhas, neste momento de oração de três minutos elevo o meu coração não apenas pelas minhas necessidades, mas por toda a Igreja Católica espalhada pelo mundo.\n\n" +
                "Abençoai e protegei o Santo Padre o Papa, os bispos, os sacerdotes da minha paróquia, os diáconos, religiosos, seminaristas e todos os leigos que servem nas pastorais e nos trabalhos de caridade.\n\n" +
                "Sustentai os padres nos momentos de solidão ou cansaço, conservai-os fiéis ao Evangelho e dai-nos o coração grato para rezar sempre por quem nos administra os sacramentos.\n\n" +
                "Despertai novas e santas vocações sacerdotais, religiosas e matrimoniais nas famílias cristãs, para que nunca falte quem anuncie a esperança e celebre a Eucaristia.\n\n" +
                "Maria, Mãe da Igreja e Rainha do Clero, guardai todos os vossos filhos no amor de Cristo. Amém.",
            durationMinutes = 3,
            slotIndex = 2,
            topicKeyword = "oracao pela igreja padres vocacoes"
        ),
        OneMinutePrayerItem(
            dayOfYear = 12,
            title = "Meditação de 3 Minutos: Fidelidade e Paz até o Fim do Dia",
            verseReference = "Fl 4,7",
            verseText = "E a paz de Deus, que excede toda compreensão, guardará os vossos corações e pensamentos em Cristo Jesus.",
            prayerText = "Senhor do tempo e da eternidade, concluo esta pausa de três minutos colocando sob a vossa luz as próximas horas de trabalho, descanso, família e silêncio.\n\n" +
                "Que nenhuma distração nem desgaste deste mundo apague a lembrança do quanto sou amado por Vós. Se eu errar em palavras ou pensamentos, corrigi-me logo por dentro; se tiver êxito em algo bom, guardai-me na humildade.\n\n" +
                "Ensinai-me a viver cada instante com presença de espírito, tratando a todos com respeito, cumprindo meus deveres com generosidade e reservando tempo para amar quem caminha comigo.\n\n" +
                "Ao cair da tarde e na hora do repouso, conduzi-me a um exame de consciência sereno, em paz com Deus, com o próximo e comigo mesmo.\n\n" +
                "Vinde em meu auxílio, Senhor, apressai-Vos em me socorrer, hoje e por toda a eternidade. Amém.",
            durationMinutes = 3,
            slotIndex = 2,
            topicKeyword = "paz de deus fidelidade oracao catolica"
        )
    )

    fun getPrayerForDate(calendar: Calendar): OneMinutePrayerItem {
        val dayOfYear = calendar.get(Calendar.DAY_OF_YEAR).coerceAtLeast(1)
        val template = oneMinuteMorningEntries[(dayOfYear - 1).mod(oneMinuteMorningEntries.size)]
        return template.copy(dayOfYear = dayOfYear)
    }

    /**
     * Retorna 2 cartões diários distintos e rotativos por dia do ano:
     * - Cartão 1 (~1 minuto): Prece breve de 1 minuto
     * - Cartão 2 (~3 minutos): Meditação longa e oração profunda de 3 minutos
     */
    fun getDailyQuickPrayers(calendar: Calendar): List<OneMinutePrayerItem> {
        val dayOfYear = calendar.get(Calendar.DAY_OF_YEAR).coerceAtLeast(1)
        val oneMin = oneMinuteMorningEntries[(dayOfYear - 1).mod(oneMinuteMorningEntries.size)]
            .copy(dayOfYear = dayOfYear, durationMinutes = 1, slotIndex = 0)
        val threeMin = threeMinuteDeepEntries[(dayOfYear - 1).mod(threeMinuteDeepEntries.size)]
            .copy(dayOfYear = dayOfYear, durationMinutes = 3, slotIndex = 1)
        return listOf(oneMin, threeMin)
    }
}
