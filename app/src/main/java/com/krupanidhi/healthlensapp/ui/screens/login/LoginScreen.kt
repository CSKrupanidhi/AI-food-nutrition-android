package com.krupanidhi.healthlensapp.ui.screens.login

import android.app.Activity
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.tasks.Task
import com.krupanidhi.healthlensapp.navigation.Screen

@Composable
fun LoginScreen(navController: NavController) {
    val context = LocalContext.current

    val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
        .requestIdToken("547787963536-bj8r148jp35h9vempu4nkml3r7b1k9mm.apps.googleusercontent.com")
        .requestEmail()
        .build()

    val mGoogleSignInClient: GoogleSignInClient = GoogleSignIn.getClient(context, gso)

    val googleSignInLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult(),
        onResult = { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
                handleSignInResult(task, navController, context)
            } else {
                Log.w("LoginScreen", "Sign-in flow was cancelled or failed.")
            }
        }
    )

    // Automatically sign in if already logged in
    LaunchedEffect(key1 = Unit) {
        val account = GoogleSignIn.getLastSignedInAccount(context)
        if (account != null) {
            navigateToHome(navController)
        }
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Welcome to HealthLens")
        Spacer(modifier = Modifier.height(24.dp))
        Button(onClick = { googleSignInLauncher.launch(mGoogleSignInClient.signInIntent) }) {
            Text("Sign in with Google")
        }
    }
}

private fun handleSignInResult(completedTask: Task<GoogleSignInAccount>, navController: NavController, context: android.content.Context) {
    try {
        val account = completedTask.getResult(ApiException::class.java)
        val displayName = account.displayName
        Toast.makeText(context, "Welcome, $displayName", Toast.LENGTH_LONG).show()
        navigateToHome(navController)
    } catch (e: ApiException) {
        Log.w("LoginScreen", "signInResult:failed code=" + e.statusCode)
        Toast.makeText(context, "Google sign-in failed. Error: ${e.statusCode}", Toast.LENGTH_SHORT).show()
    }
}

private fun navigateToHome(navController: NavController) {
    navController.navigate(Screen.Home.route) {
        popUpTo(Screen.Login.route) { inclusive = true }
    }
}
