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
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController

private val SubjectFieldBorder = Color(0xFFCBD8D5)

@Composable
private fun SubjectField(
    label: String,
    value: String,
    onChange: (String) -> Unit,
    placeholder: String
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
                unfocusedBorderColor = SubjectFieldBorder,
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
fun AddSubjectScreen(nav: NavHostController, editId: Int = -1) {
    val editing = remember { SampleData.subjects.firstOrNull { it.id == editId } }
    var name by remember { mutableStateOf(editing?.name ?: "") }
    var doctor by remember { mutableStateOf(editing?.doctor ?: "") }
    var error by remember { mutableStateOf<String?>(null) }
    val code = makeSubjectCode(name)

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
        Text(
            if (editing != null) "Edit Subject" else "Add Subject",
            color = NizamColors.Ink,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )

        SubjectField("Subject name", name, { name = it }, "Algorithms")
        SubjectField("Doctor", doctor, { doctor = it }, "Dr. Ahmed")

        Row(
            modifier = Modifier
                .padding(top = 24.dp)
                .fillMaxWidth()
                .background(NizamColors.Surface, RoundedCornerShape(16.dp))
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                "Code",
                color = NizamColors.Ink,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold
            )
            Box(
                modifier = Modifier
                    .background(NizamColors.TealLight, RoundedCornerShape(12.dp))
                    .padding(horizontal = 14.dp, vertical = 8.dp)
            ) {
                Text(
                    if (code.isEmpty()) "—" else code,
                    color = NizamColors.Teal,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        if (error != null) {
            Text(
                error ?: "",
                color = Color(0xFFB42318),
                fontSize = 13.sp,
                modifier = Modifier.padding(top = 12.dp)
            )
        }

        Button(
            onClick = {
                val cleanName = name.trim()
                val cleanDoctor = doctor.trim()
                val duplicate = SampleData.subjects.any {
                    it.id != editing?.id && it.name.equals(cleanName, ignoreCase = true)
                }
                if (cleanName.isEmpty()) {
                    error = "Enter the subject name"
                } else if (cleanDoctor.isEmpty()) {
                    error = "Enter the doctor’s name"
                } else if (duplicate) {
                    error = "This subject already exists"
                } else if (editing != null) {
                    AppData.updateSubject(
                        Subject(editing.id, cleanName, cleanDoctor, makeSubjectCode(cleanName))
                    )
                    nav.popBackStack()
                } else {
                    val newId = (SampleData.subjects.maxOfOrNull { it.id } ?: 0) + 1
                    AppData.addSubject(
                        Subject(newId, cleanName, cleanDoctor, makeSubjectCode(cleanName))
                    )
                    nav.popBackStack()
                }
            },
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
}

@Composable
fun EmptySubjectsNotice(nav: NavHostController) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NizamColors.Background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            "Add a subject first",
            color = NizamColors.Ink,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            "Lectures and exams belong to a subject.",
            color = NizamColors.Muted,
            fontSize = 14.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 8.dp)
        )
        Button(
            onClick = { nav.navigate(Screen.AddSubject.createRoute()) },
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
            Text("Add subject", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
        TextButton(onClick = { nav.popBackStack() }) {
            Text("Back", color = NizamColors.Muted)
        }
    }
}