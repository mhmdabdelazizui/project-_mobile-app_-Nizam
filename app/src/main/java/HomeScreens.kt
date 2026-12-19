package com.example.nizam

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.delay
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.layout.navigationBarsPadding

@Composable
fun SplashScreen(onFinished: () -> Unit) {
    LaunchedEffect(Unit) {
        delay(2000)
        onFinished()
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NizamColors.Teal)
    ) {
        Column(
            modifier = Modifier.align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                "Nizam",
                color = Color.White,
                fontSize = 52.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(8.dp))
            Text("Organize your study day", color = Color.White, fontSize = 15.sp)
        }
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 36.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("By", color = Color.White.copy(alpha = 0.7f), fontSize = 13.sp)
            Spacer(Modifier.height(2.dp))
            Text(
                "Eng Mohamed Abdelaziz",
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
fun HomeScreen(nav: NavHostController) {
    val context = LocalContext.current
    val firstName = AuthStore.currentName(context).substringBefore(" ")

    var tick by remember { mutableStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(30_000)
            tick = System.currentTimeMillis()
        }
    }

    val now = Date(tick)
    val today = SimpleDateFormat("EEEE", Locale.ENGLISH).format(now)
    val dateText = SimpleDateFormat("EEEE, d MMMM", Locale.ENGLISH).format(now)
    val nowTime = SimpleDateFormat("HH:mm", Locale.ENGLISH).format(now)
    val hour = Calendar.getInstance().apply { timeInMillis = tick }.get(Calendar.HOUR_OF_DAY)
    val greeting = when {
        hour < 12 -> "Good morning"
        hour < 18 -> "Good afternoon"
        else -> "Good evening"
    }
    val nextExam = SampleData.exams
        .filter { it.dateMillis >= tick }
        .minByOrNull { it.dateMillis }
    val todayLectures = SampleData.lectures
        .filter { it.day == today }
        .sortedBy { it.startTime }

    Scaffold(
        containerColor = NizamColors.Background,
        bottomBar = { NizamBottomBar(Screen.Home.route, nav) }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(dateText, color = NizamColors.Muted, fontSize = 13.sp)
                Text(
                    "Log out",
                    color = NizamColors.Teal,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier
                        .clickable {
                            AuthStore.logout(context)
                            nav.navigate(Screen.Login.route) {
                                popUpTo(Screen.Home.route) { inclusive = true }
                            }
                        }
                        .padding(vertical = 4.dp)
                )
            }
            Text(
                if (firstName.isBlank()) greeting else "$greeting, $firstName",
                color = NizamColors.Ink,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold
            )

            if (nextExam != null) {
                val subjectName = SampleData.subjects
                    .firstOrNull { it.id == nextExam.subjectId }?.name ?: "Exam"
                val (countValue, countUnit) = countdownParts(nextExam.dateMillis, tick)
                Column(
                    modifier = Modifier
                        .padding(top = 20.dp)
                        .fillMaxWidth()
                        .background(NizamColors.Teal, RoundedCornerShape(16.dp))
                        .padding(20.dp)
                ) {
                    Text("Next exam", color = Color.White, fontSize = 13.sp)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        subjectName,
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            countValue,
                            color = Color.White,
                            fontSize = 44.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            countUnit,
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                    }
                }
            }

            Text(
                "Today’s classes",
                color = NizamColors.Ink,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 24.dp)
            )

            if (todayLectures.isEmpty()) {
                Text(
                    "No classes today",
                    color = NizamColors.Muted,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(top = 12.dp)
                )
            } else {
                todayLectures.forEach { lecture ->
                    val name = SampleData.subjects
                        .firstOrNull { it.id == lecture.subjectId }?.name ?: ""
                    ClassCard(
                        time = lecture.startTime,
                        title = name,
                        subtitle = "${lecture.type} · ${lecture.place}",
                        status = when {
                            nowTime >= lecture.endTime -> "Done"
                            nowTime >= lecture.startTime -> "Now"
                            else -> null
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun ClassCard(
    time: String,
    title: String,
    subtitle: String,
    status: String? = null,
    onClick: (() -> Unit)? = null
) {
    val done = status == "Done"
    val shape = RoundedCornerShape(16.dp)
    Row(
        modifier = Modifier
            .padding(top = 12.dp)
            .fillMaxWidth()
            .shadow(1.dp, shape)
            .	background(NizamColors.Surface, shape)
            .clip(shape)
            .clickable(enabled = onClick != null) { onClick?.invoke() }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            time,
            color = if (done) NizamColors.Muted else NizamColors.Teal,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.width(48.dp)
        )
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                title,
                color = if (done) NizamColors.Muted else NizamColors.Ink,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold
            )
            Text(subtitle, color = NizamColors.Muted, fontSize = 13.sp)
        }
        if (status != null) {
            Box(
                modifier = Modifier
                    .background(
                        if (done) NizamColors.TealLight else NizamColors.Teal,
                        RoundedCornerShape(20.dp)
                    )
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Text(
                    status,
                    color = if (done) NizamColors.Muted else NizamColors.Surface,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}