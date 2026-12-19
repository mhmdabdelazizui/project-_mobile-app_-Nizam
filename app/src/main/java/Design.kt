package com.example.nizam

import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily

object NizamColors {
    val Teal: Color
        @Composable get() = if (isSystemInDarkTheme()) Color(0xFF1B9488) else Color(0xFF0F766E)
    val TealLight: Color
        @Composable get() = if (isSystemInDarkTheme()) Color(0xFF163A36) else Color(0xFFD9F0EC)
    val Background: Color
        @Composable get() = if (isSystemInDarkTheme()) Color(0xFF0E1514) else Color(0xFFF4F7F6)
    val Surface: Color
        @Composable get() = if (isSystemInDarkTheme()) Color(0xFF18221F) else Color(0xFFFFFFFF)
    val Ink: Color
        @Composable get() = if (isSystemInDarkTheme()) Color(0xFFE6F0EE) else Color(0xFF0F2B29)
    val Muted: Color
        @Composable get() = if (isSystemInDarkTheme()) Color(0xFF9BB0AB) else Color(0xFF53645F)
}

private fun strokeIcon(name: String, path: String): ImageVector =
    ImageVector.Builder(
        name = name,
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).addPath(
        pathData = addPathNodes(path),
        stroke = SolidColor(Color.Black),
        strokeLineWidth = 2f,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round
    ).build()

object NizamIcons {
    val Home = strokeIcon("home", "M3 11l9-8 9 8v10h-6v-6H9v6H3z")
    val Schedule = strokeIcon("schedule", "M4 5h16v15H4z M4 10h16 M9 3v4 M15 3v4")
    val Subjects = strokeIcon("subjects", "M5 4h10a4 4 0 0 1 4 4v12H9a4 4 0 0 1-4-4z M5 16a4 4 0 0 1 4-4h10")
    val Exams = strokeIcon("exams", "M12 3a9 9 0 1 0 0 18 9 9 0 0 0 0-18z M12 7v5l3 2")

    val Back = strokeIcon("back", "M15 18l-6-6 6-6")
}

@Composable
fun NizamBottomBar(currentRoute: String, nav: NavHostController) {
    val items = listOf(
        Triple(Screen.Home.route, "Home", NizamIcons.Home),
        Triple(Screen.Schedule.route, "Schedule", NizamIcons.Schedule),
        Triple(Screen.Subjects.route, "Subjects", NizamIcons.Subjects),
        Triple(Screen.Exams.route, "Exams", NizamIcons.Exams)
    )
    NavigationBar(containerColor = NizamColors.Surface) {
        items.forEach { (route, label, icon) ->
            NavigationBarItem(
                selected = currentRoute == route,
                onClick = {
                    val topRoute = nav.currentBackStackEntry?.destination?.route
                    if (topRoute != route) {
                        nav.navigate(route) {
                            popUpTo(Screen.Home.route)
                            launchSingleTop = true
                        }
                    }
                },
                icon = { Icon(imageVector = icon, contentDescription = label) },
                label = { Text(label, fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = NizamColors.Teal,
                    selectedTextColor = NizamColors.Teal,
                    indicatorColor = NizamColors.TealLight,
                    unselectedIconColor = NizamColors.Muted,
                    unselectedTextColor = NizamColors.Muted
                )
            )
        }
    }
}
private const val COUNTDOWN_HOUR = 3_600_000L
private const val COUNTDOWN_DAY = 86_400_000L

fun countdownParts(targetMillis: Long, nowMillis: Long): Pair<String, String> {
    val diff = targetMillis - nowMillis
    return if (diff >= COUNTDOWN_DAY) {
        val days = (diff + COUNTDOWN_DAY - 1) / COUNTDOWN_DAY
        days.toString() to (if (days == 1L) "day left" else "days left")
    } else {
        val hours = ((diff + COUNTDOWN_HOUR - 1) / COUNTDOWN_HOUR).coerceAtLeast(1)
        hours.toString() to (if (hours == 1L) "hour left" else "hours left")
    }
}

fun countdownShort(targetMillis: Long, nowMillis: Long): String {
    if (targetMillis < nowMillis) return "Done"
    val (value, unit) = countdownParts(targetMillis, nowMillis)
    return "$value ${unit.removeSuffix(" left")}"
}
val InterFamily = FontFamily(
    Font(R.font.inter_regular, FontWeight.Normal),
    Font(R.font.inter_medium, FontWeight.Medium),
    Font(R.font.inter_semibold, FontWeight.SemiBold),
    Font(R.font.inter_bold, FontWeight.Bold)
)