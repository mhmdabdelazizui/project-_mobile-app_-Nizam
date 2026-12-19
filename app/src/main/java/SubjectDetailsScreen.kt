package com.example.nizam

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController

@Composable
fun SubjectDetailsScreen(nav: NavHostController, subjectId: Int) {
    val subject = SampleData.subjects.firstOrNull { it.id == subjectId }
    val days = listOf("Saturday", "Sunday", "Monday", "Tuesday", "Wednesday", "Thursday")
    val lectures = SampleData.lectures
        .filter { it.subjectId == subjectId }
        .sortedBy { days.indexOf(it.day) }
    val now = System.currentTimeMillis()
    val subjectExams = SampleData.exams.filter { it.subjectId == subjectId }
    val nextExam = subjectExams
        .filter { it.dateMillis >= now }
        .minByOrNull { it.dateMillis }
    var confirmDelete by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = NizamColors.Background,
        bottomBar = { NizamBottomBar(Screen.Subjects.route, nav) }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { nav.popBackStack() }
                    .padding(vertical = 10.dp, horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = NizamIcons.Back,
                    contentDescription = "Back",
                    tint = NizamColors.Ink
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    "Back",
                    color = NizamColors.Ink,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            if (subject == null) {
                Text(
                    "Subject not found",
                    color = NizamColors.Muted,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(top = 12.dp)
                )
            } else {
                Column(
                    modifier = Modifier
                        .padding(top = 8.dp)
                        .fillMaxWidth()
                        .background(NizamColors.Teal, RoundedCornerShape(16.dp))
                        .padding(20.dp)
                ) {
                    Text(
                        subject.name,
                        color = Color.White,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        subject.doctor,
                        color = Color.White,
                        fontSize = 14.sp,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }

                Row(
                    modifier = Modifier
                        .padding(top = 12.dp)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = { nav.navigate(Screen.AddSubject.createRoute(subject.id)) },
                        modifier = Modifier
                            .weight(1f)
                            .height(46.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = NizamColors.TealLight,
                            contentColor = NizamColors.Teal
                        )
                    ) {
                        Text("Edit", fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = { confirmDelete = true },
                        modifier = Modifier
                            .weight(1f)
                            .height(46.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFFDE8E6),
                            contentColor = Color(0xFFB42318)
                        )
                    ) {
                        Text("Delete", fontWeight = FontWeight.Bold)
                    }
                }

                Text(
                    "Weekly classes",
                    color = NizamColors.Ink,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 24.dp)
                )
                if (lectures.isEmpty()) {
                    Text(
                        "No classes added yet",
                        color = NizamColors.Muted,
                        fontSize = 14.sp,
                        modifier = Modifier.padding(top = 12.dp)
                    )
                } else {
                    lectures.forEach { lecture ->
                        ClassCard(
                            time = lecture.day.take(3),
                            title = "${lecture.type} · ${lecture.startTime}",
                            subtitle = lecture.place
                        )
                    }
                }

                Text(
                    "Next exam",
                    color = NizamColors.Ink,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 24.dp)
                )
                if (nextExam == null) {
                    Text(
                        "No upcoming exam",
                        color = NizamColors.Muted,
                        fontSize = 14.sp,
                        modifier = Modifier.padding(top = 12.dp)
                    )
                } else {
                    ExamCard(nextExam, now)
                }
                Spacer(Modifier.height(24.dp))

                if (confirmDelete) {
                    ConfirmDialog(
                        title = "Delete ${subject.name}?",
                        message = "This also deletes its ${lectures.size} " +
                                "${if (lectures.size == 1) "class" else "classes"} and " +
                                "${subjectExams.size} ${if (subjectExams.size == 1) "exam" else "exams"}. " +
                                "This can't be undone.",
                        confirmText = "Delete",
                        onConfirm = {
                            confirmDelete = false
                            AppData.deleteSubject(subject.id)
                            nav.popBackStack()
                        },
                        onDismiss = { confirmDelete = false }
                    )
                }
            }
        }
    }
}