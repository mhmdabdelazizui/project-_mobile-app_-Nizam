package com.example.nizam

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.NavType
import androidx.navigation.navArgument
import androidx.compose.runtime.LaunchedEffect
import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat


sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Login : Screen("login")
    object Register : Screen("register")
    object Home : Screen("home")
    object Schedule : Screen("schedule")
    object AddLecture : Screen("add_lecture?id={id}") {
        fun createRoute(id: Int = -1) = "add_lecture?id=$id"
    }
    object Subjects : Screen("subjects")
    object SubjectDetails : Screen("subject_details/{subjectId}") {
        fun createRoute(id: Int) = "subject_details/$id"
    }
    object Exams : Screen("exams")
    object AddExam : Screen("add_exam?id={id}") {
        fun createRoute(id: Int = -1) = "add_exam?id=$id"
    }

    object AddSubject : Screen("add_subject?id={id}") {
        fun createRoute(id: Int = -1) = "add_subject?id=$id"
    }
}

@Composable
fun NizamNavGraph() {
    val nav = rememberNavController()
    val context = LocalContext.current
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }
    LaunchedEffect(Unit) {
        AppData.init(context)
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }
    NavHost(navController = nav, startDestination = Screen.Splash.route) {
        composable(Screen.Splash.route) {
            SplashScreen(onFinished = {
                val destination = if (AuthStore.isLoggedIn(context)) {
                    Screen.Home.route
                } else {
                    Screen.Login.route
                }
                nav.navigate(destination) {
                    popUpTo(Screen.Splash.route) { inclusive = true }
                }
            })
        }
        composable(Screen.Login.route) {
            LoginScreen(nav)
        }
        composable(Screen.Register.route) {
            RegisterScreen(nav)
        }
        composable(Screen.Home.route) {
            HomeScreen(nav)
        }
        composable(Screen.Schedule.route) {
            ScheduleScreen(nav)
        }
        composable(
            route = Screen.AddLecture.route,
            arguments = listOf(
                navArgument("id") {
                    type = NavType.IntType
                    defaultValue = -1
                }
            )
        ) { entry ->
            AddLectureScreen(nav, entry.arguments?.getInt("id") ?: -1)
        }
        composable(Screen.Subjects.route) {
            SubjectsScreen(nav)
        }
        composable(
            route = Screen.SubjectDetails.route,
            arguments = listOf(navArgument("subjectId") { type = NavType.IntType })
        ) { entry ->
            SubjectDetailsScreen(nav, entry.arguments?.getInt("subjectId") ?: 0)
        }
        composable(Screen.Exams.route) {
            ExamsScreen(nav)
        }
        composable(
            route = Screen.AddExam.route,
            arguments = listOf(
                navArgument("id") {
                    type = NavType.IntType
                    defaultValue = -1
                }
            )
        ) { entry ->
            AddExamScreen(nav, entry.arguments?.getInt("id") ?: -1)
        }
        composable(
            route = Screen.AddSubject.route,
            arguments = listOf(
                navArgument("id") {
                    type = NavType.IntType
                    defaultValue = -1
                }
            )
        ) { entry ->
            AddSubjectScreen(nav, entry.arguments?.getInt("id") ?: -1)
        }
    }
}

@Composable
fun PlaceholderScreen(title: String, buttons: List<Pair<String, () -> Unit>>) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(title, style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(24.dp))
        buttons.forEach { (label, action) ->
            Button(onClick = action, modifier = Modifier.fillMaxWidth()) { Text(label) }
            Spacer(Modifier.height(8.dp))
        }
    }
}