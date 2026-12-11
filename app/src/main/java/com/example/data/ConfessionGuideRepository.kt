package com.example.data

import com.example.model.ConfessionStepItem

object ConfessionGuideRepository {

    val steps: List<ConfessionStepItem> = listOf(
        ConfessionStepItem(
            stepNumber = 1,
            title = "O que fazer ao chegar à igreja",
            subtitle = "Preparação no silêncio antes de entrar na fila",
            body = "Ao chegar à igreja para o Sacramento da Reconciliação, procure antes de tudo recolher o coração diante do Sacrário. Faça o Sinal da Cruz com respeito, ajoelhe-se ou sente-se em silêncio e peça luz ao Espírito Santo para enxergar seus pecados com verdade, humildade e confiança no amor misericordioso de Deus.\n\n" +
                "Confira discretamente onde está o atendimento das confissões (confessionário tradicional ou sala reservada de atendimento), observe se há fila e respeite a vez de quem chegou antes. Aproveite os minutos de espera para fazer um bom Exame de Consciência repassando os Dez Mandamentos, suas responsabilidades familiares e profissionais e o amor ao próximo — evitando mexer no celular para preservar a oração pessoal e o recolhimento de todos."
        ),
        ConfessionStepItem(
            stepNumber = 2,
            title = "Como iniciar ao entrar no confessionário",
            subtitle = "Acolhida do sacerdote e abertura simples",
            body = "Ao entrar ou se ajoelhar diante do sacerdote, lembre-se de que você não está diante de um juiz humano que condena, mas de Cristo mesmo agindo através do padre para perdoar e curar a sua alma.\n\n" +
                "Comece fazendo o Sinal da Cruz com calma. Em seguida, cumprimente o sacerdote, diga há quanto tempo aproximadamente fez sua última confissão (ou se é a primeira vez após muitos anos) e informe brevemente seu estado de vida (solteiro, casado, pai/mãe de família, jovem, sacerdote), pois isso ajuda o padre a orientá-lo melhor.",
            highlightFormula = "\"Em nome do Pai, do Filho e do Espírito Santo. Amém. Abençoai-me, Padre, porque pequei. Faz [tempo] desde a minha última confissão.\""
        ),
        ConfessionStepItem(
            stepNumber = 3,
            title = "Como confessar os pecados com clareza",
            subtitle = "Objetividade, sinceridade e arrependimento",
            body = "Apresente seus pecados com simplicidade, sinceridade e objetividade, sem justificar suas quedas nem acusar outras pessoas. Para uma confissão íntegra, diga todos os pecados graves (mortais) de que se recordar após o exame de consciência, informando a espécie (o que fez) e o número aproximado de vezes, além de eventuais circunstâncias que mudem a gravidade do ato.\n\n" +
                "Você também pode e deve confessar pecados veniais recorrentes que mais atrapalham sua caminhada espiritual. Não tenha vergonha nem medo: o sacerdote está ligado pelo segredo absoluto do sigilo sacramental e deseja apenas a sua libertação em Cristo. Se ficar nervoso ou travar, peça tranquilamente: \"Padre, estou um pouco nervoso, pode me ajudar?\"."
        ),
        ConfessionStepItem(
            stepNumber = 4,
            title = "Ouvir o conselho e rezar o Ato de Contrição",
            subtitle = "Arrependimento sincero e propósito de mudança",
            body = "Depois de você concluir sua confissão (pode dizer \"Estes são os meus pecados, Padre, e peço perdão a Deus por todos eles\"), escute com atenção as orientações pastorais do sacerdote e anote mentalmente qual penitência ele indicou.\n\n" +
                "Antes de receber a absolvição, o padre pedirá que você reze o Ato de Contrição para manifestar arrependimento sincero pela ofensa a Deus e firme propósito de evitar o pecado.",
            highlightFormula = "\"Meu Deus, eu me arrependo de todo coração de Vos ter ofendido, porque sois infinitamente bom e amável, e o pecado Vos desagrada. Com o auxílio da vossa graça, proponho firmemente não mais pecar e evitar as ocasiões próximas de pecado. Amém.\""
        ),
        ConfessionStepItem(
            stepNumber = 5,
            title = "O que significa cumprir a penitência",
            subtitle = "Reparação espiritual e resposta de amor",
            body = "Cumprir a penitência (como rezar alguns Pai-Nossos, Ave-Marias, um Salmo, ler um trecho do Evangelho ou praticar uma obra de caridade) NÃO significa \"pagar\" ou \"comprar\" o perdão de Deus — o perdão já foi dado gratuitamente pelo sangue de Jesus no momento da absolvição!\n\n" +
                "A penitência significa um gesto concreto de humildade, medicina espiritual e reparação pelos estragos que o pecado deixou no nosso coração e na comunidade. Cumprindo a penitência logo após sair da confissão (de preferência ali mesmo na igreja diante do Sacrário), colaboramos com a graça para curar nossos maus hábitos, fortalecer a vontade contra futuras tentações e reeducar nosso amor a Deus e aos irmãos."
        ),
        ConfessionStepItem(
            stepNumber = 6,
            title = "A absolvição e a paz depois da confissão",
            subtitle = "Agradecendo a misericórdia recebida",
            body = "Enquanto o sacerdote estende a mão sobre você e pronuncia a oração da absolvição — \"Eu te absolvo dos teus pecados em nome do Pai, e do Filho, e do Espírito Santo\" — responda com fé: \"Amém!\" fazendo o Sinal da Cruz. Nesse exato instante todos os seus pecados confessados foram verdadeiramente apagados pela misericórdia de Deus.\n\n" +
                "Ao sair do confessionário, volte ao banco da igreja, cumpra com calma a penitência recebida, agradeça a Jesus pela vida nova devolvida à sua alma e viva com alegria a reconciliação: você pode voltar a receber a Santa Comunhão com coração limpo e em paz!"
        )
    )
}
