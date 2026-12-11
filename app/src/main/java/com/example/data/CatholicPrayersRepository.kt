package com.example.data

import com.example.model.CatholicPrayerItem

object CatholicPrayersRepository {

    val allPrayers: List<CatholicPrayerItem> = listOf(
        // Essenciais
        CatholicPrayerItem(
            id = "sinal_da_cruz",
            title = "Sinal da Cruz",
            category = "Essenciais",
            subtitle = "Início e término de toda oração",
            text = "Pelo sinal da Santa Cruz, livrai-nos, Deus, Nosso Senhor, dos nossos inimigos. " +
                "Em nome do Pai, e do Filho, e do Espírito Santo. Amém."
        ),
        CatholicPrayerItem(
            id = "pai_nosso",
            title = "Pai-Nosso",
            category = "Essenciais",
            subtitle = "Oração ensinada por Jesus",
            text = DailyPrayerRepository.PAI_NOSSO
        ),
        CatholicPrayerItem(
            id = "ave_maria",
            title = "Ave-Maria",
            category = "Essenciais",
            subtitle = "Saudação angélica a Nossa Senhora",
            text = DailyPrayerRepository.AVE_MARIA
        ),
        CatholicPrayerItem(
            id = "gloria_ao_pai",
            title = "Glória ao Pai",
            category = "Essenciais",
            subtitle = "Doxologia trinitária",
            text = "Glória ao Pai, ao Filho e ao Espírito Santo. " +
                "Como era no princípio, agora e sempre. Amém."
        ),
        CatholicPrayerItem(
            id = "credo_apostolico",
            title = "Creio (Símbolo dos Apóstolos)",
            category = "Essenciais",
            subtitle = "Profissão de fé cristã",
            text = "Creio em Deus Pai todo-poderoso, criador do céu e da terra; e em Jesus Cristo, " +
                "seu único Filho, nosso Senhor, que foi concebido pelo poder do Espírito Santo; nasceu da Virgem Maria, " +
                "padeceu sob Pôncio Pilatos, foi crucificado, morto e sepultado; desceu à mansão dos mortos; " +
                "ressuscitou ao terceiro dia; subiu aos céus, está sentado à direita de Deus Pai todo-poderoso, " +
                "donde há de vir a julgar os vivos e os mortos. Creio no Espírito Santo, na Santa Igreja Católica, " +
                "na comunhão dos santos, na remissão dos pecados, na ressurreição da carne, na vida eterna. Amém."
        ),
        CatholicPrayerItem(
            id = "ato_contricao",
            title = "Ato de Contrição",
            category = "Confissão e Penitência",
            subtitle = "Pedido sincero de perdão a Deus",
            text = "Meu Deus, porque sois infinitamente bom e Vos amo de todo o meu coração, " +
                "pesa-me de Vos ter ofendido e, com o auxílio da vossa graça, proponho firmemente " +
                "emendar-me e nunca mais Vos tornar a ofender. Peço e espero o perdão das minhas culpas " +
                "pela vossa infinita misericórdia. Amém."
        ),

        // Marianas
        CatholicPrayerItem(
            id = "salve_rainha",
            title = "Salve Rainha",
            category = "Marianas",
            subtitle = "Antífona mariana tradicional",
            text = "Salve, Rainha, Mãe de misericórdia, vida, doçura e esperança nossa, salve! " +
                "A vós bradamos, os degredados filhos de Eva; a vós suspiramos, gemendo e chorando neste vale de lágrimas. " +
                "Eia, pois, advogada nossa, esses vossos olhos misericordiosos a nós volvei; e depois deste desterro " +
                "mostrai-nos Jesus, bendito fruto do vosso ventre, ó clemente, ó piedosa, ó doce sempre Virgem Maria. " +
                "Rogai por nós, Santa Mãe de Deus, para que sejamos dignos das promessas de Cristo. Amém."
        ),
        CatholicPrayerItem(
            id = "angelus",
            title = "Ângelus",
            category = "Marianas",
            subtitle = "Oração das 6h, 12h e 18h",
            text = "O Anjo do Senhor anunciou a Maria. E ela concebeu do Espírito Santo. (Ave-Maria)\n\n" +
                "Eis aqui a serva do Senhor. Faça-se em mim segundo a vossa palavra. (Ave-Maria)\n\n" +
                "E o Verbo se fez carne. E habitou entre nós. (Ave-Maria)\n\n" +
                "Rogai por nós, Santa Mãe de Deus, para que sejamos dignos das promessas de Cristo.\n\n" +
                "Oremos: Infundi, Senhor, em nossos corações a vossa graça, para que nós, que pela anunciação do Anjo " +
                "conhecemos a Encarnação de Jesus Cristo, vosso Filho, pela sua Paixão e Cruz sejamos conduzidos " +
                "à glória da Ressurreição. Por Cristo, nosso Senhor. Amém."
        ),
        CatholicPrayerItem(
            id = "lembrai_vos",
            title = "Lembrai-vos (São Bernardo)",
            category = "Marianas",
            subtitle = "Súplica confiante a Maria",
            text = "Lembrai-vos, ó piíssima Virgem Maria, que nunca se ouviu dizer que algum daqueles que têm " +
                "recorrido à vossa proteção, implorado a vossa assistência e reclamado o vosso socorro, fosse por vós " +
                "desamparado. Animado eu, pois, com igual confiança, a vós, Virgem entre todas singular, como a Mãe " +
                "recorro, de vós me valho e, gemendo sob o peso dos meus pecados, me prostro a vossos pés. " +
                "Não desprezeis as minhas súplicas, ó Mãe do Verbo de Deus humanado, mas dignai-vos de as ouvir propícia " +
                "e de me alcançar o que vos rogo. Amém."
        ),
        CatholicPrayerItem(
            id = "consagracao_ns",
            title = "Consagração a Nossa Senhora",
            category = "Marianas",
            subtitle = "Entrega diária à Mãe de Jesus",
            text = "Ó minha Senhora e minha Mãe, eu me ofereço todo a vós e, em prova da minha devoção para convosco, " +
                "vos consagro neste dia os meus olhos, os meus ouvidos, a minha boca, o meu coração e inteiramente todo o meu ser. " +
                "E porque assim sou vosso, ó incomparável Mãe, guardai-me e defendei-me como coisa e propriedade vossa. Amém."
        ),
        CatholicPrayerItem(
            id = "aparecida",
            title = "Oração a Nossa Senhora Aparecida",
            category = "Marianas",
            subtitle = "Padroeira do Brasil",
            text = "Ó incomparável Senhora da Conceição Aparecida, Mãe de Deus, Rainha dos Anjos, Advogada dos pecadores, " +
                "Refúgio e Consolação dos aflitos e atribulados: olhai com piedade para este povo que em vós confia. " +
                "Abençoai as famílias brasileiras, protegei as crianças e os idosos, iluminai nossos passos na justiça e na paz, " +
                "e conduzi-nos sempre ao Coração do vosso Filho Jesus. Amém."
        ),

        // Espírito Santo
        CatholicPrayerItem(
            id = "vinde_espirito_santo",
            title = "Vinde, Espírito Santo",
            category = "Espírito Santo",
            subtitle = "Invocação antes de decisões e leituras",
            text = "Vinde, Espírito Santo, enchei os corações dos vossos fiéis e acendei neles o fogo do vosso amor. " +
                "Enviai o vosso Espírito e tudo será criado, e renovareis a face da terra.\n\n" +
                "Oremos: Ó Deus, que instruístes os corações dos vossos fiéis com a luz do Espírito Santo, " +
                "fazei que apreciemos retamente todas as coisas segundo o mesmo Espírito e gozemos sempre da sua consolação. " +
                "Por Cristo, nosso Senhor. Amém."
        ),

        // Eucaristia
        CatholicPrayerItem(
            id = "alma_de_cristo",
            title = "Alma de Cristo",
            category = "Eucaristia",
            subtitle = "Ação de graças após a Comunhão",
            text = "Alma de Cristo, santificai-me. Corpo de Cristo, salvai-me. Sangue de Cristo, inebriai-me. " +
                "Água do lado de Cristo, lavai-me. Paixão de Cristo, confortai-me. Ó bom Jesus, ouvi-me. " +
                "Dentro das vossas chagas, escondei-me. Não permitais que eu me separe de vós. " +
                "Do espírito maligno, defendei-me. Na hora da minha morte, chamai-me, e mandai-me ir para vós, " +
                "para que com os vossos santos vos louve por todos os séculos dos séculos. Amém."
        ),
        CatholicPrayerItem(
            id = "comunhao_espiritual",
            title = "Comunhão Espiritual",
            category = "Eucaristia",
            subtitle = "Quando não é possível comungar sacramentalmente",
            text = "Meu Jesus, creio que estais realmente presente no Santíssimo Sacramento do Altar. " +
                "Amo-Vos sobre todas as coisas e desejo ardentemente receber-Vos na minha alma. " +
                "Como agora não posso receber-Vos sacramentalmente, vinde ao menos espiritualmente ao meu coração. " +
                "Como se já tivésseis vindo, eu Vos abraço e me uno inteiramente a Vós. Nunca permitais que eu me separe de Vós. Amém."
        ),

        // Proteção e Santos
        CatholicPrayerItem(
            id = "sao_miguel",
            title = "Oração a São Miguel Arcanjo",
            category = "Proteção",
            subtitle = "Defesa espiritual nas tentações",
            text = "São Miguel Arcanjo, defendei-nos no combate; sede o nosso refúgio contra as maldades e ciladas do demônio. " +
                "Ordene-lhe Deus, instantemente o pedimos; e vós, príncipe da milícia celeste, pela virtude divina, " +
                "precipitai no inferno a satanás e aos outros espíritos malignos que andam pelo mundo para perder as almas. Amém."
        ),
        CatholicPrayerItem(
            id = "anjo_da_guarda",
            title = "Santo Anjo do Senhor",
            category = "Proteção",
            subtitle = "Oração ao Anjo da Guarda",
            text = "Santo Anjo do Senhor, meu zeloso guardador, se a ti me confiou a piedade divina, " +
                "sempre me rege, me guarda, me governa e me ilumina. Amém."
        ),
        CatholicPrayerItem(
            id = "sao_francisco",
            title = "Oração da Paz (São Francisco)",
            category = "Santos",
            subtitle = "Instrumento da paz de Cristo",
            text = "Senhor, fazei-me instrumento de vossa paz. Onde houver ódio, que eu leve o amor; " +
                "onde houver ofensa, que eu leve o perdão; onde houver discórdia, que eu leve a união; " +
                "onde houver dúvida, que eu leve a fé; onde houver erro, que eu leve a verdade; " +
                "onde houver desespero, que eu leve a esperança; onde houver tristeza, que eu leve a alegria; " +
                "onde houver trevas, que eu leve a luz. Ó Mestre, fazei que eu procure mais consolar que ser consolado; " +
                "compreender que ser compreendido; amar que ser amado. Pois é dando que se recebe, é perdoando que se é perdoado, " +
                "e é morrendo que se vive para a vida eterna. Amém."
        ),
        CatholicPrayerItem(
            id = "sao_jose",
            title = "Oração a São José",
            category = "Santos",
            subtitle = "Patrono da Igreja e das famílias",
            text = "A vós, São José, recorremos em nossa tribulação e, depois de implorar o auxílio de vossa santíssima esposa, " +
                "cheios de confiança solicitamos o vosso patrocínio. Por aquele laço sagrado de caridade que vos uniu à Virgem " +
                "Imaculada Mãe de Deus e pelo amor paternal que tivestes ao Menino Jesus, olhai benigno para a herança que Jesus Cristo " +
                "conquistou com seu sangue e socorrei-nos em nossas necessidades com o vosso poder e auxílio. Amém."
        ),
        CatholicPrayerItem(
            id = "sao_bento",
            title = "Oração da Medalha de São Bento",
            category = "Proteção",
            subtitle = "Fidelidade à Santa Cruz",
            text = "A Cruz Sagrada seja a minha luz, não seja o dragão o meu guia. Retira-te, satanás, " +
                "nunca me aconselhes coisas vãs. É mau o que tu me ofereces; bebe tu mesmo os teus venenos. " +
                "Pela graça de Cristo Jesus, nosso Senhor, guardai minha casa, minha família e meus passos na paz. Amém."
        ),
        CatholicPrayerItem(
            id = "oracao_manha",
            title = "Oferecimento da Manhã",
            category = "Manhã e Noite",
            subtitle = "Consagração do dia ao levantar",
            text = "Senhor meu Deus, agradeço-Vos pelo descanso desta noite e por mais um dia de vida. " +
                "Ofereço-Vos todos os meus pensamentos, palavras, trabalhos, alegrias e sacrifícios de hoje, " +
                "em união com o sacrifício de Jesus na Santa Missa. Dai-me pureza de intenção, coragem nos deveres " +
                "e amor sincero por todas as pessoas que encontrarei hoje. Amém."
        ),
        CatholicPrayerItem(
            id = "oracao_noite",
            title = "Oração da Noite",
            category = "Manhã e Noite",
            subtitle = "Agradecimento e exame antes de dormir",
            text = "Senhor, ao terminar este dia, agradeço por todos os benefícios que recebi de vossas mãos. " +
                "Perdoai as faltas que cometi por pensamento, palavra, ação ou omissão. Guardai meu sono e o sono " +
                "de toda a minha família, afastai os pesadelos e perigos, e concedei que amanhã eu desperte renovado " +
                "para Vos servir melhor. Em vossas mãos, Senhor, entrego o meu espírito. Amém."
        ),
        CatholicPrayerItem(
            id = "pelos_falecidos",
            title = "Oração pelos Fiéis Defuntos",
            category = "Família",
            subtitle = "Sufrágio pelas almas",
            text = "Dai-lhes, Senhor, o descanso eterno, e a luz perpétua os ilumine. " +
                "Descansem em paz. Amém. Senhor Jesus, acolhei em vossa misericórdia todos os nossos familiares " +
                "e amigos falecidos e as almas que mais precisam de vossa luz."
        )
    )

    val categories: List<String> = listOf("Todas") + allPrayers.map { it.category }.distinct()
}
