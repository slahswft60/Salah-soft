package com.example.data

import com.example.models.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class Repository(private val db: AppDatabase) {

    val favoriteDao = db.favoriteDao()
    val watchHistoryDao = db.watchHistoryDao()
    val userPreferenceDao = db.userPreferenceDao()

    // Room operations
    val favorites: Flow<List<FavoriteEntity>> = favoriteDao.getAllFavorites()
    val watchHistory: Flow<List<WatchHistoryEntity>> = watchHistoryDao.getWatchHistory()

    suspend fun addFavorite(id: String, type: String) {
        favoriteDao.insertFavorite(FavoriteEntity(id = id, type = type))
    }

    suspend fun removeFavorite(id: String) {
        favoriteDao.deleteFavoriteById(id)
    }

    fun isFavorite(id: String): Flow<Boolean> = favoriteDao.isFavorite(id)

    suspend fun addToHistory(id: String, type: String, titleAr: String, titleEn: String) {
        watchHistoryDao.insertHistoryItem(
            WatchHistoryEntity(id = id, type = type, titleAr = titleAr, titleEn = titleEn)
        )
    }

    suspend fun deleteHistoryItem(id: String) {
        watchHistoryDao.deleteHistoryItem(id)
    }

    suspend fun clearHistory() {
        watchHistoryDao.clearHistory()
    }

    // App Preferences operations
    fun observeLanguage(): Flow<String> = userPreferenceDao.observePreference("language")
        .map { it?.value ?: "ar" } // default is Arabic

    suspend fun saveLanguage(lang: String) {
        userPreferenceDao.insertPreference(UserPreferenceEntity("language", lang))
    }

    fun observeTheme(): Flow<Boolean> = userPreferenceDao.observePreference("theme")
        .map { it?.value?.toBoolean() ?: true } // default is Dark Mode (true)

    suspend fun saveTheme(isDark: Boolean) {
        userPreferenceDao.insertPreference(UserPreferenceEntity("theme", isDark.toString()))
    }

    fun observeNotifications(): Flow<Boolean> = userPreferenceDao.observePreference("notifications")
        .map { it?.value?.toBoolean() ?: true }

    suspend fun saveNotifications(enabled: Boolean) {
        userPreferenceDao.insertPreference(UserPreferenceEntity("notifications", enabled.toString()))
    }

    fun observeLoggedInUser(): Flow<User?> = userPreferenceDao.observePreference("logged_in_user_email")
        .map { emailEntity ->
            if (emailEntity == null) null
            else {
                val nameEntity = userPreferenceDao.getPreference("logged_in_user_name")
                User(
                    username = nameEntity?.value ?: "مستخدم استراحة",
                    email = emailEntity.value,
                    isLoggedIn = true
                )
            }
        }

    suspend fun loginUser(username: String, email: String) {
        userPreferenceDao.insertPreference(UserPreferenceEntity("logged_in_user_email", email))
        userPreferenceDao.insertPreference(UserPreferenceEntity("logged_in_user_name", username))
    }

    suspend fun logoutUser() {
        userPreferenceDao.deletePreference("logged_in_user_email")
        userPreferenceDao.deletePreference("logged_in_user_name")
    }

    // --- Hardcoded Mock Data sources ---

    fun getMovies(): List<Movie> = listOf(
        Movie(
            id = "m1",
            titleAr = "صراع الأبطال",
            titleEn = "Clash of Heroes",
            descriptionAr = "في عالم مليء بالتحديات، يتكاتف خمسة أبطال من خلفيات مختلفة لإنقاذ مدينتهم التاريخية من تهديد خارجي يهدد بزوال الحضارة.",
            descriptionEn = "In a world full of challenges, five heroes from different backgrounds unite to save their historic city from an external threat to civilization.",
            categoryAr = "أكشن",
            categoryEn = "Action",
            rating = 8.9,
            durationAr = "ساعتان و ١٠ دقائق",
            durationEn = "2h 10m",
            year = "2025",
            accentColor = 0xFFE50914
        ),
        Movie(
            id = "m2",
            titleAr = "رحلة الكنوز المفقودة",
            titleEn = "Lost Treasure Voyage",
            descriptionAr = "مغامرة مثيرة تأخذ عالم آثار يائسًا وفريقه عبر جزر مجهولة في المحيط الهادي بحثًا عن سفينة مفقودة تحمل تاريخًا مخفيًا.",
            descriptionEn = "An exciting adventure takes a desperate archaeologist and his team across uncharted Pacific islands in search of a lost ship carrying hidden history.",
            categoryAr = "مغامرات",
            categoryEn = "Adventure",
            rating = 7.5,
            durationAr = "ساعة و ٥٠ دقيقة",
            durationEn = "1h 50m",
            year = "2026",
            accentColor = 0xFFFF9800
        ),
        Movie(
            id = "m3",
            titleAr = "رعب في منتصف الليل",
            titleEn = "Midnight Terror",
            descriptionAr = "تدور أحداث الفيلم في فندق معزول مهجور حيث تقرر مجموعة من الأصدقاء قضاء ليلة، ليجدوا أنفسهم محاطين بظواهر غامضة ومرعبة.",
            descriptionEn = "The film takes place in an isolated, abandoned hotel where a group of friends decide to spend the night, only to find themselves surrounded by mysterious and terrifying phenomena.",
            categoryAr = "رعب",
            categoryEn = "Horror",
            rating = 6.8,
            durationAr = "ساعة و ٤٠ دقيقة",
            durationEn = "1h 40m",
            year = "2024",
            accentColor = 0xFF4CAF50
        ),
        Movie(
            id = "m4",
            titleAr = "ضحك بلا حدود",
            titleEn = "Laughter Unlimited",
            descriptionAr = "كوميديا غنائية تحكي قصة عائلة متعثرة مادياً تقرر تنظيم مهرجان كوميدي في حيهم، وينتهي بهم المطاف بمواقف فكاهية مضحكة للغاية.",
            descriptionEn = "A musical comedy about a financially struggling family that decides to organize a comedy festival in their neighborhood, ending with hilarious and heartwarming situations.",
            categoryAr = "كوميديا",
            categoryEn = "Comedy",
            rating = 8.2,
            durationAr = "ساعة و ٤٥ دقيقة",
            durationEn = "1h 45m",
            year = "2025",
            accentColor = 0xFF2196F3
        ),
        Movie(
            id = "m5",
            titleAr = "عالم الأسرار",
            titleEn = "World of Secrets",
            descriptionAr = "فيلم رومانسي ودرامي يدور حول عالم شاب يكتشف معادلات زمنية فريدة تُمكنه من تعديل أخطاء ماضيه لاسترجاع حب حياته.",
            descriptionEn = "A romantic and dramatic film about a young scientist who discovers unique temporal equations enabling him to edit past mistakes and reclaim the love of his life.",
            categoryAr = "دراما",
            categoryEn = "Drama",
            rating = 7.9,
            durationAr = "ساعتان و ٥ دقائق",
            durationEn = "2h 05m",
            year = "2025",
            accentColor = 0xFF9C27B0
        ),
        Movie(
            id = "m6",
            titleAr = "بطل خارق غير متوقع",
            titleEn = "Accidental Superhero",
            descriptionAr = "شاب عادي يكتسب قدرات خارقة بالصدفة بعد تعرضه لتجربة مخبرية خاطئة، ويحاول جاهدًا الموازنة بين واجباته اليومية وحماية مدينته.",
            descriptionEn = "An ordinary young man accidentally gains superpowers after an experiment goes wrong, struggling to balance daily duties with protecting his city.",
            categoryAr = "أكشن",
            categoryEn = "Action",
            rating = 8.0,
            durationAr = "ساعة و ٥٥ دقيقة",
            durationEn = "2h 10m",
            year = "2026",
            accentColor = 0xFF9C27B0
        )
    )

    fun getSeries(): List<Series> {
        // Build detailed series with 2 seasons, each has 3 episodes
        val series1EpisodesS1 = listOf(
            Episode("s1_s1_e1", 1, "البداية الجديدة", "A New Beginning", "٤٥ دقيقة", "45m", "مقدمة للقصة وتعريف بالشخصيات الرئيسية وصراع البداية.", "An introduction to the story, main characters, and the initial conflict."),
            Episode("s1_s1_e2", 2, "المؤامرة المظلمة", "Dark Conspiracy", "٤٢ دقيقة", "42m", "أسرار غامضة تبدأ بالظهور وتشكك العلاقات بين الأصدقاء.", "Mysterious secrets begin to unfold, creating friction among friends."),
            Episode("s1_s1_e3", 3, "المواجهة الأولى", "The First Confrontation", "٤٨ دقيقة", "48m", "يحدث اصطدام مباشر غير متوقع يسفر عن حقائق صادمة.", "An unexpected direct confrontation occurs, leading to shocking revelations.")
        )
        val series1EpisodesS2 = listOf(
            Episode("s1_s2_e1", 1, "العودة من الرماد", "Return from the Ashes", "٤٤ دقيقة", "44m", "بعد الخسارة الكبيرة، يحاول الفريق إعادة التجمع لوضع خطة جديدة.", "After a major loss, the team tries to regroup and build a new path."),
            Episode("s1_s2_e2", 2, "الخيانة غير المتوقعة", "The Untamed Betrayal", "٤١ دقيقة", "41m", "يكتشف الأبطال خائناً قريباً جداً مما يغير مسار الأحداث بالكامل.", "The heroes uncover a traitor in their inner circle, changing everything."),
            Episode("s1_s2_e3", 3, "النهاية الحاسمة", "The Decisive End", "٥٥ دقيقة", "55m", "مواجهة نهائية ملحمية تحدد مصير المدينة بأكملها.", "An epic final clash that determines the fate of the entire city.")
        )

        val series2EpisodesS1 = listOf(
            Episode("s2_s1_e1", 1, "فكرة مجنونة", "A Crazy Idea", "٣٥ دقيقة", "35m", "بداية مغامرة كوميدية مع خطة تسويقية كارثية للمحل العائلي.", "The start of a comedic adventure with a disastrous marketing plan."),
            Episode("s2_s1_e2", 2, "الزبون الأول", "The First Client", "٣٦ دقيقة", "36m", "يصل زبون غريب الأطوار يسبب فوضى عارمة تثير الضحك المتواصل.", "An eccentric customer arrives, generating endless laughter and chaos."),
            Episode("s2_s1_e3", 3, "حفلة الشواء الكبرى", "The Grand BBQ", "٤٠ دقيقة", "40m", "تنظيم حفلة لجمع التبرعات تنتهي بشكل غير متوقع ومضحك.", "An attempt to host a community fundraiser ends in a spectacular failure.")
        )

        return listOf(
            Series(
                id = "s1",
                titleAr = "سر الوادي",
                titleEn = "Valley of Secrets",
                descriptionAr = "مسلسل يعج بالغموض والدراما، يركز على بلدة صغيرة تقع في وادٍ تحيط به أسرار غريبة تمتد لعقود وتظهر فجأة للعلن.",
                descriptionEn = "A mystery drama that focuses on a small town located in a valley shrouded in decades-old secrets which suddenly emerge.",
                categoryAr = "غموض",
                categoryEn = "Mystery",
                rating = 8.5,
                year = "2024-2025",
                seasonsCount = 2,
                episodesPerSeason = 3,
                accentColor = 0xFFE50914,
                seasons = listOf(
                    Season(1, "الموسم الأول", "Season 1", series1EpisodesS1),
                    Season(2, "الموسم الثاني", "Season 2", series1EpisodesS2)
                )
            ),
            Series(
                id = "s2",
                titleAr = "مواقف كوميدية الليلة",
                titleEn = "Comedy Situations Tonight",
                descriptionAr = "مسلسل كوميدي خفيف الظل يتبع عائلة غريبة الأطوار تدير محلاً صغيراً للهدايا، وتواجه يومياً مواقف مضحكة مع زوار غريبين.",
                descriptionEn = "A lighthearted comedy series following an eccentric family running a gift shop, facing daily funny encounters with strange visitors.",
                categoryAr = "كوميديا",
                categoryEn = "Comedy",
                rating = 8.1,
                year = "2025",
                seasonsCount = 1,
                episodesPerSeason = 3,
                accentColor = 0xFF2196F3,
                seasons = listOf(
                    Season(1, "الموسم الأول", "Season 1", series2EpisodesS1)
                )
            ),
            Series(
                id = "s3",
                titleAr = "طريق الملوك",
                titleEn = "Kings' Way",
                descriptionAr = "ملحمة درامية تاريخية مميزة تروي قصة الصراعات العشائرية في العصور الوسطى للسيطرة على العرش وبناء إمبراطورية قوية.",
                descriptionEn = "An epic historical drama recounting medieval clan struggles to claim the legendary throne and build an empire.",
                categoryAr = "تاريخي",
                categoryEn = "Historical",
                rating = 9.2,
                year = "2025",
                seasonsCount = 1,
                episodesPerSeason = 3,
                accentColor = 0xFFFF9800,
                seasons = listOf(
                    Season(1, "الموسم الأول", "Season 1", series2EpisodesS1) // reused mock epis
                )
            )
        )
    }

    fun getMatches(): List<SportMatch> = listOf(
        SportMatch(
            id = "match1",
            teamAAr = "ريال مدريد",
            teamAEn = "Real Madrid",
            teamBAr = "برشلونة",
            teamBEn = "Barcelona",
            scoreA = 2,
            scoreB = 1,
            matchTime = "٨٥'",
            matchDateAr = "اليوم",
            matchDateEn = "Today",
            leagueAr = "الدوري الإسباني",
            leagueEn = "La Liga",
            channelsAr = "بي إن سبورت ١ HD",
            channelsEn = "beIN Sports 1 HD",
            status = MatchStatus.LIVE
        ),
        SportMatch(
            id = "match2",
            teamAAr = "الهلال",
            teamAEn = "Al Hilal",
            teamBAr = "النصر",
            teamBEn = "Al Nassr",
            scoreA = 0,
            scoreB = 0,
            matchTime = "١٢'",
            matchDateAr = "اليوم",
            matchDateEn = "Today",
            leagueAr = "الدوري السعودي للمحترفين",
            leagueEn = "Saudi Pro League",
            channelsAr = "SSC Sports 1",
            channelsEn = "SSC Sports 1",
            status = MatchStatus.LIVE
        ),
        SportMatch(
            id = "match3",
            teamAAr = "مانشستر سيتي",
            teamAEn = "Manchester City",
            teamBAr = "ليفربول",
            teamBEn = "Liverpool",
            matchTime = "21:00",
            matchDateAr = "الليلة",
            matchDateEn = "Tonight",
            leagueAr = "الدوري الإنجليزي الممتاز",
            leagueEn = "Premier League",
            channelsAr = "بي إن سبورت بريميوم ١",
            channelsEn = "beIN Premium 1",
            status = MatchStatus.UPCOMING
        ),
        SportMatch(
            id = "match4",
            teamAAr = "بايرن ميونخ",
            teamAEn = "Bayern Munich",
            teamBAr = "بوروسيا دورتموند",
            teamBEn = "Borussia Dortmund",
            matchTime = "غداً - 19:30",
            matchDateAr = "غداً",
            matchDateEn = "Tomorrow",
            leagueAr = "الدوري الألماني",
            leagueEn = "Bundesliga",
            channelsAr = "بي إن سبورت ٤",
            channelsEn = "beIN Sports 4",
            status = MatchStatus.UPCOMING
        ),
        SportMatch(
            id = "match5",
            teamAAr = "الأهلي",
            teamAEn = "Al Ahly",
            teamBAr = "الزمالك",
            teamBEn = "Zamalek",
            scoreA = 3,
            scoreB = 1,
            matchTime = "انتهت",
            matchDateAr = "أمس",
            matchDateEn = "Yesterday",
            leagueAr = "الدوري المصري الممتاز",
            leagueEn = "Egyptian Premier League",
            channelsAr = "أون تايم سبورتس",
            channelsEn = "OnTime Sports",
            status = MatchStatus.FINISHED
        )
    )
}
