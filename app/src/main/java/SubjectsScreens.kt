package com.example.nizam

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController

@Composable
fun SubjectsScreen(nav: NavHostController) {
    val subjects = SampleData.subjects
    Scaffold(
        containerColor = NizamColors.Background,
        bottomBar = { NizamBottomBar(Screen.Subjects.route, nav) },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { nav.navigate(Screen.AddSubject.createRoute()) },
                containerColor = NizamColors.Teal,
                contentColor = Color.White,
                shape = CircleShape
            ) {
                Text("+", fontSize = 28.sp, fontWeight = FontWeight.Medium)
            }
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
                "Subjects",
                color = NizamColors.Ink,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                "${subjects.size} ${if (subjects.size == 1) "subject" else "subjects"} this semester",
                color = NizamColors.Muted,
                fontSize = 13.sp
            )
            if (subjects.isEmpty()) {
                Text(
                    "No subjects yet. Tap + to add one.",
                    color = NizamColors.Muted,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(top = 16.dp)
                )
            }
            subjects.forEach { subject ->
                SubjectCard(subject) {
                    nav.navigate(Screen.SubjectDetails.createRoute(subject.id))
                }
            }
            Spacer(Modifier.height(80.dp))
        }
    }
}

@Composable
private fun SubjectCard(subject: Subject, onClick: () -> Unit) {
    val shape = RoundedCornerShape(16.dp)
    Row(
        modifier = Modifier
            .padding(top = 12.dp)
            .fillMaxWidth()
            .shadow(1.dp, shape)
            .background(NizamColors.Surface, shape)
            .clip(shape)
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .background(NizamColors.TealLight, RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                subject.code,
                color = NizamColors.Teal,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                subject.name,
                color = NizamColors.Ink,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold
            )
            Text(subject.doctor, color = NizamColors.Muted, fontSize = 13.sp)
        }
        Text("›", color = NizamColors.Muted, fontSize = 22.sp)
    }
}