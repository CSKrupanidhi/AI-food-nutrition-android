package com.krupanidhi.healthlensapp // Your package name is correct

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.tasks.Task
import com.krupanidhi.healthlensapp.databinding.ActivitySignInBinding // This line is for View Binding

class SignInActivity : AppCompatActivity() {

    // Use 'lazy' for safe and efficient View Binding initialization
    private val binding by lazy { ActivitySignInBinding.inflate(layoutInflater) }

    private lateinit var mGoogleSignInClient: GoogleSignInClient

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Set the content view using the binding object. Replaces setContentView(R.layout.activity_sign_in)
        setContentView(binding.root)

        // 1. Configure Google Sign-In options. THIS IS A CRITICAL STEP.
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            // You MUST get this ID from your Google Cloud Console
            .requestIdToken("547787963536-bj8r148jp35h9vempu4nkml3r7b1k9mm.apps.googleusercontent.com") // <-- PASTE YOUR WEB CLIENT ID HERE
            .requestEmail() // Request user's email address
            .build()

        // 2. Build the GoogleSignInClient
        mGoogleSignInClient = GoogleSignIn.getClient(this, gso)

        // 3. Set the click listener using the binding object (safer than findViewById)
        binding.googleSignInButton.setOnClickListener {
            signIn()
        }
    }

    override fun onStart() {
        super.onStart()
        // Check if a user is already signed in
        val account = GoogleSignIn.getLastSignedInAccount(this)
        if (account != null) {
            // If so, go directly to the main activity
            navigateToMainActivity()
        }
    }

    private fun signIn() {
        val signInIntent = mGoogleSignInClient.signInIntent
        // Launch the Google Sign-In flow
        googleSignInLauncher.launch(signInIntent)
    }

    // 4. Handle the result from the Google Sign-In flow
    private val googleSignInLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
            handleSignInResult(task)
        } else {
            Log.w("SignInActivity", "Sign-in flow was cancelled or failed.")
            Toast.makeText(this, "Sign-in cancelled.", Toast.LENGTH_SHORT).show()
        }
    }

    // 5. Process the sign-in result
    private fun handleSignInResult(completedTask: Task<GoogleSignInAccount>) {
        try {
            val account = completedTask.getResult(ApiException::class.java)
            // Signed in successfully
            val displayName = account.displayName
            Toast.makeText(this, "Welcome, $displayName", Toast.LENGTH_LONG).show()
            navigateToMainActivity()
        } catch (e: ApiException) {
            // Sign in failed
            Log.w("SignInActivity", "signInResult:failed code=" + e.statusCode)
            Toast.makeText(this, "Google sign-in failed. Error: ${e.statusCode}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun navigateToMainActivity() {
        // Make sure you have a "MainActivity.kt"
        val intent = Intent(this, MainActivity::class.java)
        startActivity(intent)
        finish() // Finish this activity so the user can't press 'back' to get to it
    }
}
