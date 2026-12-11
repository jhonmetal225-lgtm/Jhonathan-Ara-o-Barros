package com.example.data

import com.example.model.OccasionCategory
import com.example.model.OccasionPrayerItem

object OccasionPrayersRepository {

    val allPrayers: List<OccasionPrayerItem> = listOf(
        // VIAGENS
        OccasionPrayerItem(
            id = "occ_travel_1",
            category = OccasionCategory.TRAVEL,
            title = "Oração do Viajante antes de Partir",
            momentHint = "Ao iniciar uma viagem de carro, ônibus ou avião",
            text = "Senhor Deus, que guiastes os passos de Abraão pela terra estrangeira, acompanhastes Tobias pelo arcanjo São Rafael e caminhastes ao lado dos discípulos rumo a Emaús, abençoai hoje esta viagem que estamos iniciando.\n\n" +
                "Colocamos sob a vossa proteção cada quilômetro do percurso, o veículo que utilizamos, a atenção e a prudência de quem conduz, as condições das estradas e dos ares, e todas as pessoas que encontraremos no caminho. Livrai-nos de acidentes, imprevistos perigosos, distrações e todo mal visível ou invisível.\n\n" +
                "São Cristóvão e São Rafael Arcanjo, companheiros fiéis dos viajantes, intercedei por nós. Virgem Maria, Rainha da Paz, cobri-nos com o vosso manto materno. Dai-nos chegar em segurança ao nosso destino, cumprir nossos deveres com alegria e regressar em paz ao nosso lar.\n\n" +
                "Em nome do Pai, do Filho e do Espírito Santo. Amém."
        ),
        OccasionPrayerItem(
            id = "occ_travel_2",
            category = OccasionCategory.TRAVEL,
            title = "Oração nos Deslocamentos Diários e Trânsito",
            momentHint = "Para o trajeto diário ao trabalho ou em trânsito intenso",
            text = "Senhor Jesus, enquanto sigo por este caminho no meio da correria do dia, acalmai o meu coração e dai-me um espírito paciente, atento e vigilante.\n\n" +
                "Afastai de mim a pressa exagerada, a irritação e a imprudência. Abençoai os demais motoristas, passageiros e pedestres que partilham comigo esta via, para que todos cheguem com vida e tranquilidade junto às suas famílias.\n\n" +
                "Que meu Santo Anjo da Guarda me conduza e defenda em cada cruzamento e em cada curva, lembrando-me de que minha vida pertence a Vós. Por Cristo, nosso Senhor. Amém."
        ),

        // REFEIÇÕES
        OccasionPrayerItem(
            id = "occ_meals_1",
            category = OccasionCategory.MEALS,
            title = "Bênção da Mesa antes das Refeições",
            momentHint = "Antes do almoço ou jantar em família",
            text = "Abençoai, Senhor Deus, a nós e a estes alimentos que da vossa bondade vamos receber. Reconhecemos que o pão sobre a nossa mesa é fruto da vossa providência e do trabalho humano que Vós abençoais.\n\n" +
                "Abençoai quem preparou esta refeição, quem cultivou e transportou cada alimento, e fazei-nos lembrar com caridade de tantos irmãos e irmãs que hoje passam necessidade, movendo nosso coração à partilha concreta.\n\n" +
                "Que este alimento renove as forças do nosso corpo para melhor vos servir e amar o próximo durante todo este dia. Por Cristo, nosso Senhor. Amém."
        ),
        OccasionPrayerItem(
            id = "occ_meals_2",
            category = OccasionCategory.MEALS,
            title = "Ação de Graças após as Refeições",
            momentHint = "Ao concluir a refeição",
            text = "Nós vos damos graças, Deus todo-poderoso, por todos os vossos benefícios, especialmente por esta refeição que nos sustentou na alegria da fraternidade.\n\n" +
                "Vós que saciais os famintos com bens espirituais e temporais, conservai nossa casa na paz, abençoai o fruto do nosso trabalho e não deixeis que falte o necessário à nossa família nem aos mais pobres de nossa comunidade.\n\n" +
                "Por Cristo, nosso Senhor, que vive e reina pelos séculos dos séculos. Amém."
        ),

        // DESCANSO
        OccasionPrayerItem(
            id = "occ_rest_1",
            category = OccasionCategory.REST,
            title = "Oração da Noite para um Sono Tranquilo",
            momentHint = "Ao deitar para descansar após o dia",
            text = "Senhor meu Deus, ao encerrar as atividades deste dia, venho depositar em vossas mãos minhas alegrias, meu cansaço, meus acertos e também as falhas que cometi por fraqueza. Perdão, Senhor, pelo bem que deixei de fazer.\n\n" +
                "Entrego agora ao vosso cuidado minhas preocupações, minha família e todas as pendências que não posso resolver durante a noite. Enquanto meus olhos descansam, que o meu coração vele em Vós com serena confiança.\n\n" +
                "Visitai, Senhor, esta casa, afastai dela todas as ciladas do inimigo, enviai os vossos santos anjos para guardarem nosso sono e fazei-nos despertar amanhã com ânimo renovado para vos amar e servir. Por Cristo, nosso Senhor. Amém."
        ),
        OccasionPrayerItem(
            id = "occ_rest_2",
            category = OccasionCategory.REST,
            title = "Pausa de Repouso no Meio do Dia",
            momentHint = "Quando o cansaço físico ou mental apertar",
            text = "Vinde a mim todos vós que estais cansados, dissestes Vós, Senhor Jesus. Eis-me aqui diante de Vós com minha fadiga e o peso das responsabilidades de hoje.\n\n" +
                "Dai-me alguns minutos de verdadeiro repouso interior na vossa presença. Renovai minha mente, serenai minha respiração e ensinai-me a distinguir o que realmente importa do que apenas me desgasta.\n\n" +
                "Com o vosso auxílio, retomo agora meus afazeres sem angústia, sabendo que caminhais comigo. Amém."
        ),

        // PROVAS E ESTUDOS
        OccasionPrayerItem(
            id = "occ_exams_1",
            category = OccasionCategory.EXAMS,
            title = "Oração Antes de Provas, Concursos e Avaliações",
            momentHint = "Antes de entrar na sala de prova ou apresentar um trabalho",
            text = "Espírito Santo, fonte de toda sabedoria, inteligência e ciência, ilumina neste momento minha mente, acalma meu coração e fortalece minha memória.\n\n" +
                "Senhor Jesus, ofereço-Vos todo o esforço e as horas de estudo que dediquei até aqui. Afastai de mim o nervosismo, o branco repentino e o medo, concedendo-me clareza de raciocínio, calma para ler cada questão e discernimento para responder com precisão e honestidade.\n\n" +
                "São Tomás de Aquino e São José de Cupertino, padroeiros dos estudantes, rogai por mim. Que o resultado desta prova sirva sempre para o meu crescimento e para o bem dos meus irmãos, segundo a vontade de Deus. Amém."
        ),
        OccasionPrayerItem(
            id = "occ_exams_2",
            category = OccasionCategory.EXAMS,
            title = "Oração do Estudante ao Iniciar os Estudos",
            momentHint = "Antes de começar a estudar uma matéria difícil",
            text = "Criador inefável, que nas vossas infinitas riquezas de sabedoria ordenais todas as coisas, infundi um raio da vossa claridade nas trevas da minha inteligência e afastai de mim a preguiça e a distração.\n\n" +
                "Dai-me agudeza para entender, capacidade para reter, método e facilidade para aprender, graça abundante para me expressar com clareza e humildade para reconhecer que todo dom vem de Vós.\n\n" +
                "Acompanhai o início, guiai o progresso e abençoai a conclusão do meu estudo. Por Cristo, nosso Senhor. Amém."
        ),

        // MOMENTOS DE PREOCUPAÇÃO
        OccasionPrayerItem(
            id = "occ_worry_1",
            category = OccasionCategory.WORRY,
            title = "Entrega nas Horas de Angústia e Preocupação",
            momentHint = "Quando o coração estiver apertado por problemas ou incertezas",
            text = "Senhor Jesus Cristo, Vós conheceis exatamente o peso que aperta hoje o meu coração e os pensamentos que tiram a minha paz. Não quero carregar sozinho esta preocupação que ultrapassa as minhas forças.\n\n" +
                "Eu Vos entrego agora este problema, esta decisão e as pessoas que amo, repetindo com fé: Jesus, eu confio em Vós. Mesmo sem enxergar ainda a saída, creio que o Pai do Céu sabe de tudo o que necessito e transforma até as provações em caminho de graça.\n\n" +
                "Substituí meu medo pela coragem serena, minha ansiedade pela esperança e ensinai-me qual passo concreto posso dar hoje com paz e retidão. Nossa Senhora Desatadora dos Nós, passai à frente desta causa e intercedei por mim. Amém."
        ),
        OccasionPrayerItem(
            id = "occ_worry_2",
            category = OccasionCategory.WORRY,
            title = "Súplica pela Paz Interior diante de Más Notícias",
            momentHint = "Para recuperar a calma e a confiança na Providência",
            text = "Ó Deus de toda consolação, meu refúgio seguro na tribulação, inclinai o vosso ouvido ao meu pedido neste momento difícil.\n\n" +
                "Quando as notícias assustam e o futuro parece incerto, lembrai-me da promessa do Evangelho de que nem um só fio de cabelo cai sem o consentimento do Pai. Dai-me lucidez para agir no que depende de mim e abandono filial no que depende somente de Vós.\n\n" +
                "Guardai a minha fé firme na tempestade e cercai minha casa com a vossa paz, que o mundo não pode dar nem tirar. Por Cristo, nosso Senhor. Amém."
        )
    )

    fun prayersForCategory(category: OccasionCategory?): List<OccasionPrayerItem> {
        return if (category == null) allPrayers else allPrayers.filter { it.category == category }
    }
}
