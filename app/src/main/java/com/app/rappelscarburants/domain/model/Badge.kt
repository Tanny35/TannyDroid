package com.app.rappelscarburants.domain.model

data class Badge(
    val id: Long = 0,
    val key: String,
    val title: String,
    val emoji: String,
    val description: String,
    val unlockedAt: Long
)

object BadgeDefinitions {
    data class BadgeDef(val key: String, val title: String, val emoji: String, val description: String, val requiredStreak: Int, val category: String)

    val all = listOf(
        BadgeDef("HEALTH_10",  "Sourire d'acier",   "😁", "10 jours consécutifs en Santé",   10, "HEALTH"),
        BadgeDef("HEALTH_30",  "Hygiène de fer",    "🏅", "30 jours consécutifs en Santé",   30, "HEALTH"),
        BadgeDef("CAR_10",     "Mécanicien pro",    "🔧", "10 jours consécutifs Voiture",    10, "CAR"),
        BadgeDef("CAR_30",     "Pilote de légende", "🏎️", "30 jours consécutifs Voiture",   30, "CAR"),
        BadgeDef("HOME_10",    "Maison propre",     "🏠", "10 jours consécutifs Maison",     10, "HOME"),
        BadgeDef("HOME_30",    "Intérieur parfait", "✨", "30 jours consécutifs Maison",     30, "HOME"),
        BadgeDef("SPORT_10",   "Athlète régulier",  "💪", "10 jours consécutifs Sport",      10, "SPORT"),
        BadgeDef("SPORT_30",   "Champion",          "🥇", "30 jours consécutifs Sport",      30, "SPORT"),
        BadgeDef("OTHER_10",   "Habitude solide",   "⭐", "10 jours consécutifs Autre",      10, "OTHER"),
        BadgeDef("GLOBAL_7",   "Une semaine",       "🗓️", "7 jours totaux accomplis",        7,  "GLOBAL"),
        BadgeDef("GLOBAL_50",  "Cinquante jours",   "🎯", "50 jours totaux accomplis",       50, "GLOBAL"),
        BadgeDef("GLOBAL_100", "Centurion",         "💯", "100 jours totaux accomplis",     100, "GLOBAL"),
    )
}
