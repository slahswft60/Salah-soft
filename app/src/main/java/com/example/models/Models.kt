package com.example.models

enum class ContentType {
    MOVIE, SERIES
}

data class Movie(
    val id: String,
    val titleAr: String,
    val titleEn: String,
    val descriptionAr: String,
    val descriptionEn: String,
    val categoryAr: String,
    val categoryEn: String,
    val rating: Double,
    val durationAr: String,
    val durationEn: String,
    val year: String,
    val imageUrl: String = "",
    val accentColor: Long = 0xFFE50914 // Netflix Red as fallback
)

data class Series(
    val id: String,
    val titleAr: String,
    val titleEn: String,
    val descriptionAr: String,
    val descriptionEn: String,
    val categoryAr: String,
    val categoryEn: String,
    val rating: Double,
    val year: String,
    val seasonsCount: Int,
    val episodesPerSeason: Int,
    val imageUrl: String = "",
    val seasons: List<Season> = emptyList(),
    val accentColor: Long = 0xFFE50914
)

data class Season(
    val number: Int,
    val titleAr: String,
    val titleEn: String,
    val episodes: List<Episode>
)

data class Episode(
    val id: String,
    val number: Int,
    val titleAr: String,
    val titleEn: String,
    val durationAr: String,
    val durationEn: String,
    val descriptionAr: String,
    val descriptionEn: String,
    val watched: Boolean = false
)

data class SportMatch(
    val id: String,
    val teamAAr: String,
    val teamAEn: String,
    val teamALogo: Int = 0, // Option vector ref
    val teamBAr: String,
    val teamBEn: String,
    val teamBLogo: Int = 0,
    val scoreA: Int? = null,
    val scoreB: Int? = null,
    val matchTime: String, // e.g. "21:45"
    val matchDateAr: String, // e.g. "اليوم" or "غداً"
    val matchDateEn: String, // e.g. "Today" or "Tomorrow"
    val leagueAr: String,
    val leagueEn: String,
    val channelsAr: String, // e.g. "بي إن سبورت 1"
    val channelsEn: String, // e.g. "beIN Sports 1"
    val status: MatchStatus = MatchStatus.UPCOMING
)

enum class MatchStatus {
    LIVE, UPCOMING, FINISHED
}

data class User(
    val username: String,
    val email: String,
    val isLoggedIn: Boolean = false
)
