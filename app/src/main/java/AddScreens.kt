package com.example.nizam

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import androidx.compose.foundation.layout.fillMaxSize

private val FieldBorder = Color(0xFFCBD8D5)
private val TIME_REGEX = Regex("^([01]\\d|2[0-3]):[0-5]\\d$")

@Composable
private fun FormScaffold(
    title: String,
    onBack: () -> Unit,
    content: @Composable () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NizamColors.Background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .clickable { onBack() }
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
        Text(
            title,
            color = NizamColors.Ink,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )
        content()
    }
}

@Composable
private fun FormTextField(
    label: String,
    value: String,
    onChange: (String) -> Unit,
    placeholder: String = ""
) {
    Column(modifier = Modifier.padding(top = 16.dp)) {
        Text(label, color = NizamColors.Muted, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(6.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onChange,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            placeholder = { Text(placeholder, color = NizamColors.Muted.copy(alpha = 0.6f)) },
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = NizamColors.Teal,
                unfocusedBorderColor = FieldBorder,
                focusedContainerColor = NizamColors.Surface,
                unfocusedContainerColor = NizamColors.Surface,
                focusedTextColor = NizamColors.Ink,
                unfocusedTextColor = NizamColors.Ink,
                cursorColor = NizamColors.Teal
            )
        )
    }
}

@Composable
private fun FormDropdown(
    label: String,
    options: List<String>,
    selected: String,
    onSelect: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(12.dp)
    Column(modifier = Modifier.padding(top = 16.dp)) {
        Text(label, color = NizamColors.Muted, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(6.dp))
        Box {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .	background(NizamColors.Surface, shape)
                    .border(1.dp, FieldBorder, shape)
                    .clip(shape)
                    .clickable { expanded = true }
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(selected, color = NizamColors.Ink, fontSize = 15.sp)
                Text("▾", color = NizamColors.Muted, fontSize = 16.sp)
            }
            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                options.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(option) },
                        onClick = {
                            onSelect(option)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun ErrorText(message: String?) {
    if (message != null) {
        Text(
            message,
            color = Color(0xFFB42318),
            fontSize = 13.sp,
            modifier = Modifier.padding(top = 12.dp)
        )
    }
}

@Composable
private fun SaveButton(onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .padding(top = 24.dp)
            .fillMaxWidth()
            .height(52.dp),
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = NizamColors.Teal,
            contentColor = Color.White
        )
    ) {
        Text("Save", fontSize = 16.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun AddLectureScreen(nav: NavHostController, editId: Int = -1) {
    if (SampleData.subjects.isEmpty()) {
        EmptySubjectsNotice(nav)
        return
    }
    val subjects = SampleData.subjects
    val days = listOf("Saturday", "Sunday", "Monday", "Tuesday", "Wednesday", "Thursday")
    val editing = remember { SampleData.lectures.firstOrNull { it.id == editId } }

    var type by remember { mutableStateOf(editing?.type ?: "Lecture") }
    var subjectName by remember {
        mutableStateOf(
            subjects.firstOrNull { it.id == editing?.subjectId }?.name ?: subjects.first().name
        )
    }
    var day by remember { mutableStateOf(editing?.day ?: days[0]) }
    var start by remember { mutableStateOf(editing?.startTime ?: "") }
    var end by remember { mutableStateOf(editing?.endTime ?: "") }
    var room by remember { mutableStateOf(editing?.place ?: "") }
    var error by remember { mutableStateOf<String?>(null) }
    val doctor = subjects.firstOrNull { it.name == subjectName }?.doctor ?: ""

    FormScaffold(
        title = if (editing != null) "Edit Lecture" else "Add Lecture",
        onBack = { nav.popBackStack() }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("Lecture", "Lab").forEach { option ->
                val on = option == type
                val shape = RoundedCornerShape(12.dp)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(40.dp)
                        .background(if (on) NizamColors.Teal else NizamColors.Surface, shape)
                        .clip(shape)
                        .clickable { type = option },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        option,
                        color = if (on) Color.White else NizamColors.Muted,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        FormDropdown("Subject", subjects.map { it.name }, subjectName) { subjectName = it }
        Text(
            doctor,
            color = NizamColors.Muted,
            fontSize = 13.sp,
            modifier = Modifier.padding(top = 6.dp)
        )
        FormDropdown("Day", days, day) { day = it }
        FormTextField("Start time", start, { start = it }, "09:00")
        FormTextField("End time", end, { end = it }, "10:10")
        FormTextField("Room", room, { room = it }, "Hall G")
        ErrorText(error)

        SaveButton {
            if (!TIME_REGEX.matches(start) || !TIME_REGEX.matches(end)) {
                error = "Enter time like 09:00"
            } else if (end <= start) {
                error = "End time must be after start time"
            } else if (room.isBlank()) {
                error = "Enter the room"
            } else {
                val subject = subjects.first { it.name == subjectName }
                if (editing != null) {
                    AppData.updateLecture(
                        Lecture(editing.id, subject.id, day, start, end, room.trim(), type)
                    )
                } else {
                    val newId = (SampleData.lectures.maxOfOrNull { it.id } ?: 0) + 1
                    AppData.addLecture(
                        Lecture(newId, subject.id, day, start, end, room.trim(), type)
                    )
                }
                nav.popBackStack()
            }
        }
    }
}

@Composable
fun AddExamScreen(nav: NavHostController, editId: Int = -1) {
    if (SampleData.subjects.isEmpty()) {
        EmptySubjectsNotice(nav)
        return
    }
    val subjects = SampleData.subjects
    val editing = remember { SampleData.exams.firstOrNull { it.id == editId } }

    var subjectName by remember {
        mutableStateOf(
            subjects.firstOrNull { it.id == editing?.subjectId }?.name ?: subjects.first().name
        )
    }
    var date by remember {
        mutableStateOf(
            editing?.let {
                SimpleDateFormat("dd/MM/yyyy", Locale.ENGLISH).format(Date(it.dateMillis))
            } ?: ""
        )
    }
    var time by remember {
        mutableStateOf(
            editing?.let {
                SimpleDateFormat("HH:mm", Locale.ENGLISH).format(Date(it.dateMillis))
            } ?: ""
        )
    }
    var room by remember { mutableStateOf(editing?.place ?: "") }
    var error by remember { mutableStateOf<String?>(null) }

    val parsed: Long? = try {
        val format = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.ENGLISH)
        format.isLenient = false
        format.parse("${date.trim()} ${time.trim()}")?.time
    } catch (e: Exception) {
        null
    }
    val previewText = if (parsed == null) {
        "—"
    } else if (parsed < System.currentTimeMillis()) {
        "Passed"
    } else {
        countdownShort(parsed, System.currentTimeMillis())
    }

    FormScaffold(
        title = if (editing != null) "Edit Exam" else "Add Exam",
        onBack = { nav.popBackStack() }
    ) {
        FormDropdown("Subject", subjects.map { it.name }, subjectName) { subjectName = it }
        FormTextField("Date", date, { date = it }, "06/12/2026")
        FormTextField("Time", time, { time = it }, "09:00")
        FormTextField("Room", room, { room = it }, "Hall 1")

        Row(
            modifier = Modifier
                .padding(top = 24.dp)
                .fillMaxWidth()
                .background(NizamColors.Surface,RoundedCornerShape(16.dp))
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                "Countdown preview",
                color = NizamColors.Ink,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold
            )
            Box(
                modifier = Modifier
                    .background(Color(0xFFFDE68A), RoundedCornerShape(20.dp))
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Text(
                    previewText,
                    color = Color(0xFF3B2A00),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        ErrorText(error)

        SaveButton {
            if (parsed == null) {
                error = "Enter date like 06/12/2026 and time like 09:00"
            } else if (room.isBlank()) {
                error = "Enter the room"
            } else {
                val subject = subjects.first { it.name == subjectName }
                if (editing != null) {
                    AppData.updateExam(Exam(editing.id, subject.id, parsed, room.trim()))
                } else {
                    val newId = (SampleData.exams.maxOfOrNull { it.id } ?: 0) + 1
                    AppData.addExam(Exam(newId, subject.id, parsed, room.trim()))
                }
                nav.popBackStack()
            }
        }
    }
}