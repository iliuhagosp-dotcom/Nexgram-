package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.firebase.attemptAutoSignIn
import com.example.data.firebase.onGoogleSignInClicked
import com.example.data.firebase.signOutUser
import com.example.data.model.UiState
import com.example.data.repository.NexgramRepository
import com.example.ui.screens.MainMessengerScreen
import com.example.ui.screens.PhoneRegistrationScreen
import com.example.ui.screens.WelcomeScreen
import com.example.ui.theme.NexgramTheme
import com.example.ui.viewmodel.NexgramViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      NexgramRootApp()
    }
  }
}

private enum class UnauthStep {
  WELCOME,
  PHONE_REGISTRATION,
}

@Composable
fun NexgramRootApp() {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val credentialManager = remember(context) { CredentialManager.create(context) }

  var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
  var unauthStep by remember { mutableStateOf(UnauthStep.WELCOME) }
  var pendingPhone by remember { mutableStateOf<String?>(null) }
  var isAuthLoading by remember { mutableStateOf(false) }
  var authError by remember { mutableStateOf<String?>(null) }

  DisposableEffect(Unit) {
    val listener = FirebaseAuth.AuthStateListener { auth ->
      currentUser = auth.currentUser
    }
    Firebase.auth.addAuthStateListener(listener)
    onDispose { Firebase.auth.removeAuthStateListener(listener) }
  }

  LaunchedEffect(Unit) {
    if (Firebase.auth.currentUser == null) {
      attemptAutoSignIn(
        context = context,
        credentialManager = credentialManager,
        onAuthSuccess = { currentUser = Firebase.auth.currentUser },
        onUnauthenticated = {},
        scope = scope,
      )
    }
  }

  val triggerGoogleSignIn: () -> Unit = {
    isAuthLoading = true
    authError = null
    onGoogleSignInClicked(
      context = context,
      credentialManager = credentialManager,
      onAuthSuccess = {
        isAuthLoading = false
        currentUser = Firebase.auth.currentUser
      },
      onAuthError = { msg ->
        isAuthLoading = false
        authError = msg
      },
      scope = scope,
      onAuthCancelled = {
        isAuthLoading = false
      },
    )
  }

  val user = currentUser
  if (user == null) {
    NexgramTheme(darkTheme = true) {
      when (unauthStep) {
        UnauthStep.WELCOME -> {
          WelcomeScreen(
            isAuthLoading = isAuthLoading,
            authError = authError,
            onStartRegistration = {
              authError = null
              unauthStep = UnauthStep.PHONE_REGISTRATION
            },
            onSignInWithGoogle = triggerGoogleSignIn,
            onClearError = { authError = null },
          )
        }
        UnauthStep.PHONE_REGISTRATION -> {
          PhoneRegistrationScreen(
            initialDigits = "",
            isLoading = isAuthLoading,
            errorMessage = authError,
            isUpdatingExistingAccount = false,
            onBack = {
              authError = null
              unauthStep = UnauthStep.WELCOME
            },
            onSubmitPhone = { formattedPhone ->
              pendingPhone = formattedPhone
              triggerGoogleSignIn()
            },
            onClearError = { authError = null },
          )
        }
      }
    }
  } else {
    val uid = user.uid
    key(uid) {
      AuthenticatedNexgramApp(
        currentUserId = uid,
        pendingPhone = pendingPhone,
        onConsumePendingPhone = { pendingPhone = null },
        onSignOut = {
          signOutUser(
            credentialManager = credentialManager,
            scope = scope,
            onSignOutComplete = {
              unauthStep = UnauthStep.WELCOME
              currentUser = null
            },
          )
        },
      )
    }
  }
}

@Composable
private fun AuthenticatedNexgramApp(
  currentUserId: String,
  pendingPhone: String?,
  onConsumePendingPhone: () -> Unit,
  onSignOut: () -> Unit,
) {
  val viewModel: NexgramViewModel = viewModel(
    key = currentUserId,
    factory = viewModelFactory {
      initializer {
        val app = checkNotNull(this[APPLICATION_KEY]) {
          "APPLICATION_KEY missing from CreationExtras"
        }
        val databaseId = app.getString(R.string.firestore_database_id)
        val db = FirebaseFirestore.getInstance(databaseId)
        NexgramViewModel(
          repository = NexgramRepository(db),
          currentUserId = currentUserId,
          initialPendingPhone = pendingPhone,
          onConsumePendingPhone = onConsumePendingPhone,
        )
      }
    },
  )

  val profileState by viewModel.userProfile.collectAsStateWithLifecycle()
  val profile = (profileState as? UiState.Success)?.data
  val darkTheme = profile?.darkThemeEnabled ?: true
  var showPhoneEditor by remember { mutableStateOf(false) }

  NexgramTheme(darkTheme = darkTheme) {
    if (showPhoneEditor) {
      PhoneRegistrationScreen(
        initialDigits = profile?.phoneNumber?.substringAfter(" ") ?: "",
        isLoading = false,
        errorMessage = null,
        isUpdatingExistingAccount = true,
        onBack = { showPhoneEditor = false },
        onSubmitPhone = { formattedPhone ->
          viewModel.updateProfile(phoneNumber = formattedPhone) {
            showPhoneEditor = false
          }
        },
      )
    } else {
      MainMessengerScreen(
        viewModel = viewModel,
        onEditPhoneNumber = { showPhoneEditor = true },
        onSignOut = onSignOut,
      )
    }
  }
}
