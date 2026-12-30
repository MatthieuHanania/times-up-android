package com.timesup.app.ui.theme

import androidx.compose.ui.graphics.Color
import com.timesup.app.domain.model.TeamId

val CreamCanvas = Color(0xFFFFF8F0)
val SurfaceWhite = Color(0xFFFFFFFF)
val SurfaceWarm = Color(0xFFFFF0E0)
val SoftOutline = Color(0xFFE7DCD0)
val SubtleDivider = Color(0xFFF0E6DA)

val DeepInk = Color(0xFF1F1D36)
val MutedInk = Color(0xFF625E7A)

val Team1Coral = Color(0xFFFF5A36)
val Team1CoralDark = Color(0xFFD93E1C)
val Team1CoralSoft = Color(0xFFFFEBE5)
val Team1CoralBorder = Color(0xFFFFB8A8)

val Team2Teal = Color(0xFF00A896)
val Team2TealDark = Color(0xFF007D70)
val Team2TealSoft = Color(0xFFE0F7F4)
val Team2TealBorder = Color(0xFF93DDD5)

val SunshineGold = Color(0xFFFFB703)
val SunshineGoldDark = Color(0xFFD49200)
val SunshineGoldSoft = Color(0xFFFFF4D1)
val SunshineGoldBorder = Color(0xFFF8D678)

val EmeraldGuessed = Color(0xFF16A34A)
val EmeraldDark = Color(0xFF12803A)
val EmeraldSoft = Color(0xFFDCFCE7)

val AmberPass = Color(0xFFF59E0B)
val AmberDark = Color(0xFFC97B05)
val AmberSoft = Color(0xFFFEF3C7)

val UrgentRose = Color(0xFFE11D48)
val UrgentRoseSoft = Color(0xFFFFE4E6)

val LockedGray = Color(0xFF9C97B0)
val LockedSurface = Color(0xFFF0EEF5)
val LockedBorder = Color(0xFFDCD8E6)

val ConfettiPalette = listOf(
    Team1Coral,
    Team2Teal,
    SunshineGold,
    EmeraldGuessed,
    Color(0xFF7C3AED),
    Color(0xFFEC4899),
)

fun teamAccentColor(teamId: TeamId): Color = when (teamId) {
    TeamId.TEAM_1 -> Team1Coral
    TeamId.TEAM_2 -> Team2Teal
}

fun teamDarkColor(teamId: TeamId): Color = when (teamId) {
    TeamId.TEAM_1 -> Team1CoralDark
    TeamId.TEAM_2 -> Team2TealDark
}

fun teamSoftColor(teamId: TeamId): Color = when (teamId) {
    TeamId.TEAM_1 -> Team1CoralSoft
    TeamId.TEAM_2 -> Team2TealSoft
}

fun teamBorderColor(teamId: TeamId): Color = when (teamId) {
    TeamId.TEAM_1 -> Team1CoralBorder
    TeamId.TEAM_2 -> Team2TealBorder
}
