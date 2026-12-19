package com.example.nizam

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
private fun AddFab(onClick: () -> Unit) {
    FloatingActionButton(
        onClick = onClick,
        containerColor = NizamColors.Teal,
        contentColor = Color.White,
        shape = CircleShape
    ) {
        Text("+", fontSize = 28.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
fun ScheduleScreen(nav: NavHostController) {
    val days = listOf("Saturday", "Sunday", "Monday", "Tuesday", "Wednesday", "Thursday")
    val today = SimpleDateFormat("EEEE", Locale.ENGLISH).format(Date())
    var selected by remember { mutableStateOf(if (today in days) today else days[0]) }
    var actionLecture by remember { mutableStateOf<Lecture?>(null) }
    val classes = SampleData.lectures
        .filter { it.day == selected }
        .sortedBy { it.startTime }

    Scaffold(
        containerColor = NizamColors.Background,
        bottomBar = { NizamBottomBar(Screen.Schedule.route, nav) },
        floatingActionButton = {
            AddFab { nav.navigate(Screen.AddLecture.createRoute()) }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            Text(
                "Schedule",
                color = NizamColors.Ink,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                "$selected · ${classes.size} ${if (classes.size == 1) "class" else "classes"}",
                color = NizamColors.Muted,
                fontSize = 13.sp
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                days.forEach { day ->
                    val on = day == selected
                    val shape = RoundedCornerShape(12.dp)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp)
                            .background(if (on) NizamColors.Teal else NizamColors.Surface, shape)
                            .clip(shape)
                            .clickable { selected = day },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            day.take(3),
                            color = if (on) Color.White else NizamColors.Muted,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            if (classes.isEmpty()) {
                Text(
                    "No classes on $selected",
                    color = NizamColors.Muted,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(top = 16.dp)
                )
            } else {
                classes.forEach { lecture ->
                    val name = SampleData.subjects
                        .firstOrNull { it.id == lecture.subjectId }?.name ?: ""
                    ClassCard(
                        time = lecture.startTime,
                        title = name,
                        subtitle = "${lecture.type} · ${lecture.place}",
                        onClick = { actionLecture = lecture }
                    )
                }
            }

            actionLecture?.let { lec ->
                val lecName = SampleData.subjects
                    .firstOrNull { it.id == lec.subjectId }?.name ?: "Class"
                ItemActionsDialog(
                    title = lecName,
                    subtitle = "${lec.day} · ${lec.startTime} - ${lec.endTime} · ${lec.place}",
                    onEdit = {
                        actionLecture = null
                        nav.navigate(Screen.AddLecture.createRoute(lec.id))
                    },
                    onDelete = {
                        AppData.deleteLecture(lec.id)
                        actionLecture = null
                    },
                    onDismiss = { actionLecture = null }
                )
            }
            Spacer(Modifier.height(80.dp))
        }
    }
}

@Composable
fun ExamsScreen(nav: NavHostController) {
    val now = System.currentTimeMillis()
    val exams = SampleData.exams.sortedBy { it.dateMillis }
    var actionExam by remember { mutableStateOf<Exam?>(null) }

    Scaffold(
        containerColor = NizamColors.Background,
        bottomBar = { NizamBottomBar(Screen.Exams.route, nav) },
        floatingActionButton = {
            AddFab { nav.navigate(Screen.AddExam.createRoute()) }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            Text(
                "Exams",
                color = NizamColors.Ink,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold
            )
            Text("Countdown to each exam", color = NizamColors.Muted, fontSize = 13.sp)
            exams.forEach { exam ->
                ExamCard(exam, now, onClick = { actionExam = exam })
            }

            actionExam?.let { ex ->
                val examName = SampleData.subjects
                    .firstOrNull { it.id == ex.subjectId }?.name ?: "Exam"
                val whenText = SimpleDateFormat("d MMM yyyy · HH:mm", Locale.ENGLISH)
                    .format(Date(ex.dateMillis))
                ItemActionsDialog(
                    title = examName,
                    subtitle = "$whenText · ${ex.place}",
                    onEdit = {
                        actionExam = null
                        nav.navigate(Screen.AddExam.createRoute(ex.id))
                    },
                    onDelete = {
                        AppData.deleteExam(ex.id)
                        actionExam = null
                    },
                    onDismiss = { actionExam = null }
                )
            }
            Spacer(Modifier.height(80.dp))
        }
    }
}

@Composable
fun ExamCard(exam: Exam, now: Long, onClick: (() -> Unit)? = null) {
    val name = SampleData.subjects.firstOrNull { it.id == exam.subjectId }?.name ?: "Exam"
    val date = Date(exam.dateMillis)
    val dayText = SimpleDateFormat("dd", Locale.ENGLISH).format(date)
    val monthText = SimpleDateFormat("MMM", Locale.ENGLISH).format(date)
    val timeText = SimpleDateFormat("HH:mm", Locale.ENGLISH).format(date)
    val done = exam.dateMillis < now
    val pillText = countdownShort(exam.dateMillis, now)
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
        Column(
            modifier = Modifier
                .size(52.dp)
                .background(NizamColors.TealLight, RoundedCornerShape(12.dp)),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                dayText,
                color = NizamColors.Ink,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            Text(monthText, color = NizamColors.Muted, fontSize = 11.sp)
        }
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                name,
                color = NizamColors.Ink,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold
            )
            Text("$timeText · ${exam.place}", color = NizamColors.Muted, fontSize = 13.sp)
        }
        Box(
            modifier = Modifier
                .background(
                    if (done) NizamColors.TealLight else Color(0xFFFDE68A),
                    RoundedCornerShape(20.dp)
                )
                .padding(horizontal = 10.dp, vertical = 6.dp)
        ) {
            Text(
                pillText,
                color = if (done) NizamColors.Muted else Color(0xFF3B2A00),
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}