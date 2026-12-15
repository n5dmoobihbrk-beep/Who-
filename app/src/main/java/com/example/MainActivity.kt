package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.auth.signOutTeacher
import com.example.data.ClassroomProgressRepository
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.GameplayScreen
import com.example.ui.screens.HomeMapScreen
import com.example.ui.theme.ClassroomDetectiveTheme
import com.example.viewmodel.ClassroomViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                ClassroomDetectiveTheme {
                    ClassroomDetectiveApp()
                }
            }
        }
    }
}

@Composable
fun ClassroomDetectiveApp() {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose {
            Firebase.auth.removeAuthStateListener(listener)
        }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(
            onAuthSuccess = {
                currentUser = Firebase.auth.currentUser
            },
        )
    } else {
        val uid = user.uid
        val displayName = user.displayName?.takeIf { it.isNotBlank() } ?: "الأستاذ المحقق"
        key(uid) {
            AuthenticatedClassroomContent(
                currentUserId = uid,
                teacherName = displayName,
            )
        }
    }
}

@Composable
private fun AuthenticatedClassroomContent(
    currentUserId: String,
    teacherName: String,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val viewModel: ClassroomViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                ClassroomViewModel(
                    repository = ClassroomProgressRepository(db),
                    currentUserId = currentUserId,
                    displayName = teacherName,
                )
            }
        },
    )

    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val levelsState by viewModel.levelsState.collectAsStateWithLifecycle()
    val gameplayState by viewModel.gameplayState.collectAsStateWithLifecycle()

    val activeGameplay = gameplayState
    if (activeGameplay == null) {
        HomeMapScreen(
            teacherName = teacherName,
            profileState = profileState,
            levelsState = levelsState,
            onStartLevel = { levelNumber -> viewModel.startLevel(levelNumber) },
            onSignOut = {
                viewModel.exitLevel()
                signOutTeacher(
                    credentialManager = credentialManager,
                    scope = scope,
                )
            },
        )
    } else {
        GameplayScreen(
            state = activeGameplay,
            onSelectStudent = { studentId -> viewModel.selectStudent(studentId) },
            onDismissStudentSheet = { viewModel.dismissStudentSheet() },
            onToggleClearStudent = { studentId -> viewModel.toggleClearStudent(studentId) },
            onAccuseStudent = { studentId -> viewModel.accuseStudent(studentId) },
            onUseHint = { viewModel.useHint() },
            onRestartLevel = { viewModel.startLevel(activeGameplay.level.levelNumber) },
            onNextLevel = { nextLevelNumber -> viewModel.startLevel(nextLevelNumber) },
            onExitLevel = { viewModel.exitLevel() },
        )
    }
}
