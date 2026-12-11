package com.example

import com.example.data.BibleArtworkHelper
import com.example.data.ChurchRepository
import com.example.data.ConfessionGuideRepository
import com.example.data.DailyPrayerRepository
import com.example.data.LiturgyRepository
import com.example.data.MassLeafletRepository
import com.example.data.NextMassCalculator
import com.example.data.NovenasRepository
import com.example.data.OccasionPrayersRepository
import com.example.data.OneMinutePrayerRepository
import com.example.data.RosariesRepository
import com.example.data.SaintAndContentRepository
import com.example.domain.ConscienceAnalyzer
import com.example.model.BibleTestament
import com.example.model.ConscienceVerdict
import com.example.model.LiturgicalColor
import com.example.model.OccasionCategory
import com.example.notifications.DailyPracticeReminderScheduler
import com.example.notifications.PrayerReminderSlot
import com.example.ui.home.AltarSectionIds
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

class VigiliaCoreTest {

    @Test
    fun dailyPrayerCoversFullLeapYearWithSinalDaCruzAndLongText() {
        val cal = Calendar.getInstance().apply {
            set(2024, Calendar.JANUARY, 1)
        }
        for (day in 1..366) {
            val prayer = DailyPrayerRepository.getPrayerForDate(cal)
            assertEquals(day, prayer.dayOfYear)
            assertTrue(prayer.openingSignOfCross.contains("sinal da Santa Cruz", ignoreCase = true))
            assertTrue(prayer.closingSignOfCross.contains("Em nome do Pai"))
            assertTrue(prayer.prayerOfTheDay.length > 250)
            assertTrue(prayer.ourFather.contains("Pai nosso"))
            assertTrue(prayer.hailMary.contains("Ave Maria"))
            cal.add(Calendar.DAY_OF_YEAR, 1)
        }
    }

    @Test
    fun conscienceAnalyzerDetectsMortalVenialAndMissingDetail() {
        val mortal = ConscienceAnalyzer.analyze("Faltei à missa no domingo de propósito sabendo que era preceito")
        assertEquals(ConscienceVerdict.MORTAL, mortal.verdict)

        val missingDetail = ConscienceAnalyzer.analyze("Faltei à missa no domingo")
        assertEquals(ConscienceVerdict.NEEDS_DETAIL, missingDetail.verdict)
        assertNotNull(missingDetail.missingDetailPrompt)

        val venial = ConscienceAnalyzer.analyze("Fui impaciente e falei com grosseria hoje")
        assertEquals(ConscienceVerdict.VENIAL, venial.verdict)

        val temptation = ConscienceAnalyzer.analyze("Tive um pensamento impuro mas rejeitei na hora e não consenti")
        assertEquals(ConscienceVerdict.NO_GRAVE_FAULT, temptation.verdict)
    }

    @Test
    fun rosariesRepositoryMapsWeekdaysAndBuildsSequentialSteps() {
        val monday = Calendar.getInstance().apply { set(2026, Calendar.JUNE, 8) } // Monday
        assertEquals("mariano_gozosos", RosariesRepository.getMarianoRosaryForDate(monday).id)

        val tuesday = Calendar.getInstance().apply { set(2026, Calendar.JUNE, 9) } // Tuesday
        assertEquals("mariano_dolorosos", RosariesRepository.getMarianoRosaryForDate(tuesday).id)

        val wednesday = Calendar.getInstance().apply { set(2026, Calendar.JUNE, 10) } // Wednesday
        assertEquals("mariano_gloriosos", RosariesRepository.getMarianoRosaryForDate(wednesday).id)

        val thursday = Calendar.getInstance().apply { set(2026, Calendar.JUNE, 11) } // Thursday
        assertEquals("mariano_luminosos", RosariesRepository.getMarianoRosaryForDate(thursday).id)

        assertTrue(RosariesRepository.allRosaries.size >= 8)
        RosariesRepository.allRosaries.forEach { rosary ->
            assertTrue(rosary.steps.size >= 5)
            rosary.steps.forEachIndexed { idx, step ->
                assertEquals(idx, step.index)
                assertTrue(step.prayerText.isNotBlank())
            }
        }
    }

    @Test
    fun novenasRepositoryCoversAllTwelveMonthsWithNineDaysEach() {
        for (month in 1..12) {
            val monthNovenas = NovenasRepository.getNovenasForMonth(month)
            assertTrue("Mês $month deve ter novenas", monthNovenas.isNotEmpty())
            assertTrue(monthNovenas.any { it.monthNumber == month })
        }
        NovenasRepository.allNovenas.forEach { novena ->
            assertEquals(9, novena.days.size)
        }
    }

    @Test
    fun liturgicalCalendarComputesColorsMeaningsAndAll36KidsStories() {
        val repo = SaintAndContentRepository()
        // 2026 Easter is April 5; Good Friday is April 3; Christmas is Dec 25
        val aprilDays = repo.getMonthLiturgicalCalendar(2026, 4)
        assertEquals(30, aprilDays.size)
        assertEquals(LiturgicalColor.RED, aprilDays.first { it.dayOfMonth == 3 }.color)
        assertEquals(LiturgicalColor.WHITE, aprilDays.first { it.dayOfMonth == 5 }.color)

        val decDays = repo.getMonthLiturgicalCalendar(2026, 12)
        assertEquals(LiturgicalColor.WHITE, decDays.first { it.dayOfMonth == 25 }.color)

        LiturgicalColor.entries.forEach { color ->
            assertTrue(color.meaningPt.isNotBlank())
        }

        assertEquals(36, repo.kidsBibleStories.size)
        assertTrue(repo.kidsBibleStories.any { it.testament == BibleTestament.OLD })
        assertTrue(repo.kidsBibleStories.any { it.testament == BibleTestament.NEW })
        assertEquals(6, repo.kidsBibleStories.map { it.sectionTitle }.distinct().size)
        val watchRegex = Regex("^https://www\\.youtube\\.com/watch\\?v=([A-Za-z0-9_-]{11})$")
        val directIds = mutableSetOf<String>()
        repo.kidsBibleStories.forEach { story ->
            assertTrue(story.youtubeSearchUrl.contains("3d", ignoreCase = true))
            assertTrue(story.youtubeSearchUrl.contains("-2d", ignoreCase = true))
            val direct = story.directVideoUrl
            assertNotNull("História ${story.id} deve ter link direto de vídeo 3D", direct)
            val match = watchRegex.matchEntire(direct!!)
            assertNotNull("Link direto inválido em ${story.id}: $direct", match)
            val vid = match!!.groupValues[1]
            directIds.add(vid)
            assertEquals("https://i.ytimg.com/vi/$vid/hqdefault.jpg", story.thumbnailUrl)
        }
        assertEquals(36, directIds.size)
    }

    @Test
    fun leafletDateExtractionReturnsOnlyShortDateAndIso() {
        val (short1, iso1) = MassLeafletRepository.extractDateFromLeaflet(
            "02 2ºD. ADVENTO ANO B n. 2488 06 dez 26",
            "https://arquidiocesedegoiania.org.br/folheto-2488.pdf"
        )
        assertEquals("06 dez 26", short1)
        assertEquals("2026-12-06", iso1)

        val (short2, iso2) = MassLeafletRepository.extractDateFromLeaflet(
            "03 3o D. ADVENTO ANO B n. 2489 13 dez 26",
            "https://arquidiocesedegoiania.org.br/folheto-2489.pdf"
        )
        assertEquals("13 dez 26", short2)
        assertEquals("2026-12-13", iso2)

        val (short3, iso3) = MassLeafletRepository.extractDateFromLeaflet(
            "02&nbsp;2&ordm;D.&nbsp;ADVENTO&nbsp;ANO&nbsp;B&nbsp;n.&nbsp;2488&nbsp;06/12/26",
            "https://arquidiocesedegoiania.org.br/folheto.pdf"
        )
        assertEquals("06 dez 26", short3)
        assertEquals("2026-12-06", iso3)

        val (short4, iso4) = MassLeafletRepository.extractDateFromLeaflet(
            "04 4ºD. ADVENTO ANO B n. 2490 20 dez",
            "https://arquidiocesedegoiania.org.br/folheto-2490.pdf"
        )
        assertTrue(short4.startsWith("20 dez "))
        assertTrue(iso4 != null && iso4.endsWith("-12-20"))
    }

    @Test
    fun preceitoCalendarFiltersOnlySundaysAndHolyDaysOfObligation() {
        val repo = SaintAndContentRepository()
        // December 2026 Sundays: 6, 13, 20, 27; Holy Days of Obligation: Dec 8, Dec 25
        val decPreceito = repo.getSundaysAndPreceitoForMonth(2026, 12)
        assertEquals(listOf(6, 8, 13, 20, 25, 27), decPreceito.map { it.dayOfMonth })
        assertFalse(decPreceito.any { it.dayOfMonth == 10 })
    }

    @Test
    fun nextMassCalculatorParsesCustomScheduleCorrectly() {
        val sundayMorning = Calendar.getInstance().apply {
            set(2026, Calendar.DECEMBER, 13, 9, 0) // Sunday 09:00
        }
        val label = NextMassCalculator.getNextMassLabel(
            "Ter a Sáb 19h • Dom 08h, 10h30 e 19h",
            now = sundayMorning
        )
        assertEquals("Hoje às 10:30", label)
    }

    @Test
    fun kidsBibleStrict3dRejects2dAndOffTopicVideos() {
        val repo = SaintAndContentRepository()
        // Rejeita vídeo 2D mesmo sendo da história correta
        assertFalse(
            repo.isKidsVideoMatchAndStrict3d(
                storyId = "kb_2",
                storyTitle = "A Arca de Noé",
                videoTitle = "A Arca de Noé Desenho Bíblico Infantil 2D",
                channelName = "Canal Infantil"
            )
        )
        // Rejeita vídeo sem evidência de 3D
        assertFalse(
            repo.isKidsVideoMatchAndStrict3d(
                storyId = "kb_2",
                storyTitle = "A Arca de Noé",
                videoTitle = "A Arca de Noé História Bíblica Completa",
                channelName = "Desenhos da Bíblia"
            )
        )
        // Rejeita vídeo 3D de outra história bíblica que não seja a pedida
        assertFalse(
            repo.isKidsVideoMatchAndStrict3d(
                storyId = "kb_2",
                storyTitle = "A Arca de Noé",
                videoTitle = "Davi e Golias Animação 3D Bíblia Infantil",
                channelName = "Bíblia 3D"
            )
        )
        // Aceita animação 3D correspondente à história
        assertTrue(
            repo.isKidsVideoMatchAndStrict3d(
                storyId = "kb_2",
                storyTitle = "A Arca de Noé",
                videoTitle = "A Arca de Noé - Animação 3D em Português",
                channelName = "Bíblia Infantil 3D"
            )
        )
        // Aceita episódio moderno Superlivro (3D) da história exata
        assertTrue(
            repo.isKidsVideoMatchAndStrict3d(
                storyId = "kb_15",
                storyTitle = "Daniel na Cova dos Leões",
                videoTitle = "Superlivro - Daniel na Cova dos Leões",
                channelName = "Superlivro Oficial"
            )
        )
        // Rejeita Superlivro Clássico (2D de 1981)
        assertFalse(
            repo.isKidsVideoMatchAndStrict3d(
                storyId = "kb_15",
                storyTitle = "Daniel na Cova dos Leões",
                videoTitle = "Superlivro Clássico 1981 - Daniel na Cova dos Leões",
                channelName = "Clássicos"
            )
        )
        // Rejeita vídeos estilo Minecraft/Minicraft
        assertFalse(
            repo.isKidsVideoMatchAndStrict3d(
                storyId = "kb_3",
                storyTitle = "A Torre de Babel",
                videoTitle = "A Torre de Babel no Minicraft 3D",
                channelName = "Blocos Kids"
            )
        )
        // Aceita animação estilo Pixar 3D
        assertTrue(
            repo.isKidsVideoMatchAndStrict3d(
                storyId = "kb_10",
                storyTitle = "Rute e Noemi",
                videoTitle = "A História de Rute em Estilo Pixar",
                channelName = "Bíblia Kids"
            )
        )
    }

    @Test
    fun dailyReminderSchedulesMorning0630Afternoon1500AndNight2100() {
        val earlyMorning = Calendar.getInstance().apply {
            set(2026, Calendar.DECEMBER, 10, 5, 45, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val morningSameDay = Calendar.getInstance().apply {
            timeInMillis = DailyPracticeReminderScheduler.computeNext0630TriggerMillis(earlyMorning)
        }
        assertEquals(10, morningSameDay.get(Calendar.DAY_OF_MONTH))
        assertEquals(6, morningSameDay.get(Calendar.HOUR_OF_DAY))
        assertEquals(30, morningSameDay.get(Calendar.MINUTE))

        val laterMorning = Calendar.getInstance().apply {
            set(2026, Calendar.DECEMBER, 10, 7, 15, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val morningNextDay = Calendar.getInstance().apply {
            timeInMillis = DailyPracticeReminderScheduler.computeNext0630TriggerMillis(laterMorning)
        }
        assertEquals(11, morningNextDay.get(Calendar.DAY_OF_MONTH))
        assertEquals(6, morningNextDay.get(Calendar.HOUR_OF_DAY))
        assertEquals(30, morningNextDay.get(Calendar.MINUTE))

        // Tarde (15:00) no mesmo dia quando agendado pela manhã
        val afternoonSameDay = Calendar.getInstance().apply {
            timeInMillis = DailyPracticeReminderScheduler.computeNextTriggerMillis(
                PrayerReminderSlot.AFTERNOON_PRAYER,
                laterMorning
            )
        }
        assertEquals(10, afternoonSameDay.get(Calendar.DAY_OF_MONTH))
        assertEquals(15, afternoonSameDay.get(Calendar.HOUR_OF_DAY))
        assertEquals(0, afternoonSameDay.get(Calendar.MINUTE))

        // Noite (21:00) no mesmo dia às 18:00 e no dia seguinte às 21:30
        val earlyEvening = Calendar.getInstance().apply {
            set(2026, Calendar.DECEMBER, 10, 18, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val nightSameDay = Calendar.getInstance().apply {
            timeInMillis = DailyPracticeReminderScheduler.computeNextTriggerMillis(
                PrayerReminderSlot.NIGHT_PRAYER,
                earlyEvening
            )
        }
        assertEquals(10, nightSameDay.get(Calendar.DAY_OF_MONTH))
        assertEquals(21, nightSameDay.get(Calendar.HOUR_OF_DAY))
        assertEquals(0, nightSameDay.get(Calendar.MINUTE))

        val lateNight = Calendar.getInstance().apply {
            set(2026, Calendar.DECEMBER, 10, 21, 30, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val nightNextDay = Calendar.getInstance().apply {
            timeInMillis = DailyPracticeReminderScheduler.computeNextTriggerMillis(
                PrayerReminderSlot.NIGHT_PRAYER,
                lateNight
            )
        }
        assertEquals(11, nightNextDay.get(Calendar.DAY_OF_MONTH))
        assertEquals(21, nightNextDay.get(Calendar.HOUR_OF_DAY))
        assertEquals(0, nightNextDay.get(Calendar.MINUTE))

        // Todos os 3 slots possuem IDs e ações distintas e textos preenchidos
        assertEquals(3, PrayerReminderSlot.entries.size)
        assertEquals(3, PrayerReminderSlot.entries.map { it.notificationId }.toSet().size)
        assertEquals(3, PrayerReminderSlot.entries.map { it.action }.toSet().size)
        PrayerReminderSlot.entries.forEach { slot ->
            val body = DailyPracticeReminderScheduler.buildNotificationBody(slot, earlyMorning)
            assertTrue(body.length > 30)
        }
    }

    @Test
    fun rosarySpeechRepeatsAllTenHailMarysInEachDecade() {
        val monday = Calendar.getInstance().apply { set(2026, Calendar.JUNE, 8) }
        val rosary = RosariesRepository.getMarianoRosaryForDate(monday)
        val firstMysteryStep = rosary.steps.first { it.targetBeads == 10 }
        val speech = RosariesRepository.buildStepSpeechText(firstMysteryStep)
        val hailMaryOccurrences = Regex("Ave Maria, cheia de graça").findAll(speech).count()
        assertEquals(10, hailMaryOccurrences)

        val threeHailMarysStep = rosary.steps.first { it.targetBeads == 3 }
        val threeSpeech = RosariesRepository.buildStepSpeechText(threeHailMarysStep)
        assertEquals(3, Regex("Ave Maria, cheia de graça").findAll(threeSpeech).count())
    }

    @Test
    fun liturgyCleanTextFixesJammedVerseNumbersAndParagraphSpacing() {
        val repo = LiturgyRepository()
        val cleaned = repo.cleanText("13Eu sou o Senhor.<p>14Não temas, Jacó.</p>")
        assertTrue(cleaned.contains("13 Eu sou o Senhor."))
        assertTrue(cleaned.contains("14 Não temas, Jacó."))
    }

    @Test
    fun novenasContainExpandedMultiParagraphReflectionsAndPrayers() {
        NovenasRepository.allNovenas.forEach { novena ->
            novena.days.forEach { day ->
                assertTrue("Reflexão curta em ${novena.id} dia ${day.dayNumber}", day.reflection.length > 300)
                assertTrue("Oração curta em ${novena.id} dia ${day.dayNumber}", day.prayer.length > 260)
                assertTrue(day.reflection.contains("\n\n"))
                assertTrue(day.prayer.contains("\n\n"))
            }
        }
    }

    @Test
    fun occasionOneMinuteAndConfessionGuideRepositoriesAreComplete() {
        OccasionCategory.entries.forEach { cat ->
            val items = OccasionPrayersRepository.prayersForCategory(cat)
            assertTrue("Categoria ${cat.name} deve ter orações", items.isNotEmpty())
            items.forEach { prayer ->
                assertTrue(prayer.text.contains("\n\n"))
                assertTrue(prayer.text.length > 250)
            }
        }

        val day1 = OneMinutePrayerRepository.getPrayerForDate(Calendar.getInstance().apply { set(2026, Calendar.JANUARY, 1) })
        val day2 = OneMinutePrayerRepository.getPrayerForDate(Calendar.getInstance().apply { set(2026, Calendar.JANUARY, 2) })
        assertTrue(day1.title != day2.title)
        assertTrue(day1.verseText.isNotBlank())
        assertTrue(day1.prayerText.length > 180)

        assertEquals(6, ConfessionGuideRepository.steps.size)
        assertTrue(ConfessionGuideRepository.steps.any { it.title.contains("penitência", ignoreCase = true) })
        assertTrue(ConfessionGuideRepository.steps.any { !it.highlightFormula.isNullOrBlank() })
    }

    @Test
    fun catholicVideosParserAndFilterValidateDurationAndCatholicContent() {
        val repo = SaintAndContentRepository()
        assertEquals(185, repo.parseDurationToSeconds("3:05"))
        assertEquals(600, repo.parseDurationToSeconds("10:00"))
        assertTrue(repo.isCatholicFaithVideo("Oração da Manhã - Padre Paulo Ricardo", "Canção Nova"))
        assertFalse(repo.isCatholicFaithVideo("Vlog de Receita Rápida no Almoço", "Culinária"))
        assertFalse(repo.isCatholicFaithVideo("Corte de Podcast aleatório", "Cortes Gerais"))
    }

    @Test
    fun catholicFilterRejectsProtestantChannelsAndPreachers() {
        val repo = SaintAndContentRepository()
        assertFalse(repo.isCatholicFaithVideo("Culto de Domingo à Noite", "Pastor Silas Malafaia"))
        assertFalse(repo.isCatholicFaithVideo("Estudo Bíblico Completo", "Presbitério Igreja Batista"))
        assertFalse(repo.isCatholicFaithVideo("Panorama do Antigo Testamento", "BibleProject Português"))
        assertTrue(repo.isCatholicFaithVideo("Catecismo da Igreja Católica Explicado", "Padre Paulo Ricardo"))
        assertTrue(repo.isCatholicFaithVideo("Adoração ao Santíssimo Sacramento", "Canção Nova"))
    }

    @Test
    fun extractYouTubeRenderersParsesNestedLengthTextAndOverlayDurations() {
        val repo = SaintAndContentRepository()
        val sampleHtml = """
            {"videoRenderer":{"videoId":"abc12345678","title":{"runs":[{"text":"Oração Católica de 3 Minutos"}]},"ownerText":{"runs":[{"text":"Canção Nova"}]},"lengthText":{"accessibility":{"accessibilityData":{"label":"3 minutos e 15 segundos"}},"simpleText":"3:15"}}}
            {"gridVideoRenderer":{"videoId":"def98765432","title":{"simpleText":"Catecismo em 5 Minutos"},"longBylineText":{"runs":[{"text":"Padre Paulo Ricardo"}]},"lengthText":{"runs":[{"text":"5:08"}]}}}
            {"compactVideoRenderer":{"videoId":"ghi55556666","title":{"runs":[{"text":"História da Santa Missa"}]},"shortBylineText":{"runs":[{"text":"TV Aparecida"}]},"thumbnailOverlayTimeStatusRenderer":{"text":{"accessibility":{"accessibilityData":{"label":"10 minutos"}},"simpleText":"10:12"}}}}
        """.trimIndent()
        val parsed = repo.extractYouTubeRenderers(sampleHtml)
        assertEquals(3, parsed.size)
        assertEquals("3:15", parsed[0].durationText)
        assertEquals(195, parsed[0].durationSeconds)
        assertEquals("5:08", parsed[1].durationText)
        assertEquals(308, parsed[1].durationSeconds)
        assertEquals("10:12", parsed[2].durationText)
        assertEquals(612, parsed[2].durationSeconds)
    }

    @Test
    fun datedDailyRosaryMatcherValidatesTodayDates() {
        val repo = SaintAndContentRepository()
        val friDec11 = Calendar.getInstance().apply { set(2026, Calendar.DECEMBER, 11, 8, 0) }
        assertTrue(repo.matchesTodayRosaryDate("Terço de Aparecida com Pe. Antônio Maria 11/12", null, friDec11))
        assertTrue(repo.matchesTodayRosaryDate("Santo Terço de Aparecida - 11/12/2026", null, friDec11))
        assertTrue(repo.matchesTodayRosaryDate("Terço de 11 de dezembro com Frei Gilson", null, friDec11))
        assertTrue(repo.matchesTodayRosaryDate("Terço de Aparecida", "2026-12-11T09:00:00+00:00", friDec11))
        assertFalse(repo.matchesTodayRosaryDate("Terço de Aparecida 10/12/2026", "2026-12-10T09:00:00+00:00", friDec11))

        assertTrue(
            repo.isRosaryCandidateValidForDay(
                title = "Santo Terço de Hoje 11/12/2026 - Mistérios Dolorosos",
                channelName = "Frei Gilson",
                publishedIso = "2026-12-11T04:00:00Z",
                calendar = friDec11
            )
        )
        assertTrue(
            repo.isRosaryCandidateValidForDay(
                title = "Santo Terço - Mistérios Dolorosos (Sexta-feira)",
                channelName = "Canção Nova",
                publishedIso = null,
                calendar = friDec11
            )
        )
        assertFalse(
            repo.isRosaryCandidateValidForDay(
                title = "Terço de Aparecida 10/12/2026",
                channelName = "TV Aparecida",
                publishedIso = "2026-12-10T09:00:00Z",
                calendar = friDec11
            )
        )
        assertFalse(
            repo.isRosaryCandidateValidForDay(
                title = "Santo Terço - Mistérios Luminosos (Quinta-feira)",
                channelName = "Canção Nova",
                publishedIso = null,
                calendar = friDec11
            )
        )
        assertFalse(
            repo.isRosaryCandidateValidForDay(
                title = "Terço de Aparecida com Padre Antônio Maria",
                channelName = "TV Aparecida",
                publishedIso = "2026-12-09T09:00:00Z",
                calendar = friDec11
            )
        )
    }

    @Test
    fun dailyQuickPrayersReturnSingleOneMinuteCardAndOneThreeMinuteCardThatRotate() {
        val day1Cal = Calendar.getInstance().apply { set(2026, Calendar.DECEMBER, 10) }
        val day2Cal = Calendar.getInstance().apply { set(2026, Calendar.DECEMBER, 11) }

        val day1Cards = OneMinutePrayerRepository.getDailyQuickPrayers(day1Cal)
        val day2Cards = OneMinutePrayerRepository.getDailyQuickPrayers(day2Cal)

        assertEquals(2, day1Cards.size)
        assertEquals(listOf(0, 1), day1Cards.map { it.slotIndex })
        assertEquals(1, day1Cards.count { it.durationMinutes == 1 })
        assertEquals(1, day1Cards.count { it.durationMinutes == 3 })
        assertTrue(day1Cards[0].title != day1Cards[1].title)
        assertTrue(day1Cards[1].prayerText.length > 450)
        assertTrue(day1Cards[0].title != day2Cards[0].title)
        assertTrue(day1Cards[1].title != day2Cards[1].title)
        assertFalse(AltarSectionIds.defaultOrder.contains("igrejas"))
    }

    @Test
    fun churchImageRelevanceAcceptsRealParishPhotosAndRejectsLogosOrOtherCities() {
        val repo = ChurchRepository()
        assertTrue(
            repo.isChurchImageRelevant(
                churchName = "Paróquia Nossa Senhora Rosa Mística",
                city = "Goiânia - GO",
                titleOrSnippet = "Fachada da Paróquia Nossa Senhora Rosa Mística em Goiânia",
                imageUrl = "https://example.org/paroquia-rosa-mistica-goiania.jpg"
            )
        )
        assertFalse(
            repo.isChurchImageRelevant(
                churchName = "Paróquia Nossa Senhora Rosa Mística",
                city = "Goiânia - GO",
                titleOrSnippet = "Convite missa banner logo Paróquia Nossa Senhora Rosa Mística",
                imageUrl = "https://example.org/logo-rosa-mistica.png"
            )
        )
        assertFalse(
            repo.isChurchImageRelevant(
                churchName = "Paróquia Nossa Senhora Rosa Mística",
                city = "Goiânia - GO",
                titleOrSnippet = "Paróquia São João em Recife",
                imageUrl = "https://example.org/paroquia-sao-joao-recife.jpg"
            )
        )
    }

    @Test
    fun bibleArtworkHelperCoversAll73BooksWith73DistinctSubjectQueries() {
        assertEquals(73, BibleArtworkHelper.bookArtSpecs.size)
        assertEquals(73, BibleArtworkHelper.bookArtSpecs.values.map { it.wikiEnTitle }.toSet().size)
        assertEquals(73, BibleArtworkHelper.bookArtSpecs.values.map { it.wikiPtTitle }.toSet().size)
        assertEquals(73, BibleArtworkHelper.bookArtSpecs.values.map { it.commonsQuery }.toSet().size)
        val drawables = (1..73).map { idx ->
            assertTrue("Falta especificação para livro $idx", BibleArtworkHelper.bookArtSpecs.containsKey(idx))
            val drawableId = BibleArtworkHelper.fallbackDrawableForBook(idx)
            assertTrue("Drawable inválido para livro $idx", drawableId != 0)
            drawableId
        }.toSet()
        assertTrue("Deve usar múltiplos drawables distintos por categoria bíblica", drawables.size >= 8)
    }

    @Test
    fun nextMassCalculatorFormatsCountdownAndWeekdaySchedulesAccurately() {
        val schedule = "Seg a Sex 07h30 e 18h • Sáb 18h • Dom 08h, 10h e 19h"

        val friMorning = Calendar.getInstance().apply { set(2026, Calendar.DECEMBER, 11, 16, 59) }
        val friInfo = NextMassCalculator.getNextMassInfo(schedule, friMorning)
        assertEquals("18:00", friInfo.timeLabel)
        assertEquals("em 61 min", friInfo.countdownLabel)

        val friNight = Calendar.getInstance().apply { set(2026, Calendar.DECEMBER, 11, 21, 0) }
        val tomorrowInfo = NextMassCalculator.getNextMassInfo(schedule, friNight)
        assertEquals("18:00", tomorrowInfo.timeLabel)
        assertEquals("Amanhã", tomorrowInfo.countdownLabel)

        assertEquals(listOf("08:00", "10:00", "19:00"), NextMassCalculator.getTimesForWeekday(schedule, Calendar.SUNDAY))
        assertEquals(listOf("07:30", "18:00"), NextMassCalculator.getTimesForWeekday(schedule, Calendar.WEDNESDAY))
        assertEquals(listOf("18:00"), NextMassCalculator.getTimesForWeekday(schedule, Calendar.SATURDAY))
    }
}
