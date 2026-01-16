package com.test.authsigning

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.button.MaterialButton
import com.signingauth.googlesignin.GoogleSignInCallback
import com.signingauth.googlesignin.GoogleSignInSDK
import com.signingauth.googlesignin.model.GoogleUser
import com.signingauth.facebook.FacebookSignInSDK
import com.signingauth.facebook.FacebookSignInCallback
import com.signingauth.facebook.model.FacebookUser

class MainActivity : AppCompatActivity() {
    
    private lateinit var googleSignInSDK: GoogleSignInSDK
    private lateinit var facebookSignInSDK: FacebookSignInSDK
    private lateinit var btnSignInGoogle: MaterialButton
    private lateinit var btnSignInFacebook: MaterialButton
    private lateinit var btnSignOut: MaterialButton
    private lateinit var userInfoText: android.widget.TextView
    
    private var currentUserType: UserType? = null
    
    enum class UserType {
        GOOGLE,
        FACEBOOK
    }
    
    // Replace with your actual Web Client ID from Google Cloud Console
    private val WEB_CLIENT_ID = "274444581047-ctuo5musntgv71pvp1p7gv1m94fumr2l.apps.googleusercontent.com"
    
    // Replace with your actual Facebook App ID
    private val FACEBOOK_APP_ID = "YOUR_FACEBOOK_APP_ID"
    
    private val signInLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        googleSignInSDK.handleSignInResult(result.data)
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        
        // Initialize Google Sign-In SDK
        if (WEB_CLIENT_ID == "Your_Web_Client_ID" || WEB_CLIENT_ID == "YOUR_WEB_CLIENT_ID_HERE") {
            Toast.makeText(
                this,
                "Please set your Web Client ID in MainActivity.kt",
                Toast.LENGTH_LONG
            ).show()
        }
        googleSignInSDK = GoogleSignInSDK.initialize(
            context = applicationContext,
            webClientId = WEB_CLIENT_ID,
            requestIdToken = true,
            requestServerAuthCode = false
        )
        
        // Initialize Facebook Sign-In SDK
        if (FACEBOOK_APP_ID == "YOUR_FACEBOOK_APP_ID") {
            Toast.makeText(
                this,
                "Please set your Facebook App ID in MainActivity.kt and strings.xml",
                Toast.LENGTH_LONG
            ).show()
        }
        facebookSignInSDK = FacebookSignInSDK.initialize(
            context = applicationContext,
            appId = FACEBOOK_APP_ID
        )
        
        btnSignInGoogle = findViewById(R.id.btnSignInGoogle)
        btnSignInFacebook = findViewById(R.id.btnSignInFacebook)
        btnSignOut = findViewById(R.id.btnSignOut)
        userInfoText = findViewById(R.id.userInfoText)
        
        btnSignInGoogle.setOnClickListener {
            signInWithGoogle()
        }
        
        btnSignInFacebook.setOnClickListener {
            signInWithFacebook()
        }
        
        btnSignOut.setOnClickListener {
            signOut()
        }
        
        // Check if user is already signed in
        checkSignInStatus()
    }
    
    private fun signInWithGoogle() {
        val callback = object : GoogleSignInCallback {
            override fun onSuccess(user: GoogleUser) {
                runOnUiThread {
                    currentUserType = UserType.GOOGLE
                    updateUI(user, null)
                    Toast.makeText(this@MainActivity, "Google sign in successful!", Toast.LENGTH_SHORT).show()
                }
            }
            
            override fun onError(error: Throwable) {
                runOnUiThread {
                    val errorMsg = error.message ?: "Unknown error"
                    android.util.Log.e("GoogleSignIn", "Sign-in error: $errorMsg", error)
                    Toast.makeText(
                        this@MainActivity,
                        "Google sign in failed: $errorMsg",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
            
            override fun onCancelled() {
                runOnUiThread {
                    Toast.makeText(this@MainActivity, "Google sign in cancelled", Toast.LENGTH_SHORT).show()
                }
            }
        }
        
        googleSignInSDK.signIn(signInLauncher, callback)
    }
    
    private fun signInWithFacebook() {
        val callback = object : FacebookSignInCallback {
            override fun onSuccess(user: FacebookUser) {
                runOnUiThread {
                    currentUserType = UserType.FACEBOOK
                    updateUI(null, user)
                    Toast.makeText(this@MainActivity, "Facebook sign in successful!", Toast.LENGTH_SHORT).show()
                }
            }
            
            override fun onError(error: Throwable) {
                runOnUiThread {
                    val errorMsg = error.message ?: "Unknown error"
                    android.util.Log.e("FacebookSignIn", "Sign-in error: $errorMsg", error)
                    Toast.makeText(
                        this@MainActivity,
                        "Facebook sign in failed: $errorMsg",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
            
            override fun onCancelled() {
                runOnUiThread {
                    Toast.makeText(this@MainActivity, "Facebook sign in cancelled", Toast.LENGTH_SHORT).show()
                }
            }
        }
        
        facebookSignInSDK.signIn(
            activity = this,
            permissions = listOf("email", "public_profile"),
            callback = callback
        )
    }
    
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        facebookSignInSDK.handleActivityResult(requestCode, resultCode, data)
    }
    
    private fun signOut() {
        when (currentUserType) {
            UserType.GOOGLE -> {
                googleSignInSDK.signOut {
                    runOnUiThread {
                        currentUserType = null
                        updateUI(null, null)
                        Toast.makeText(this@MainActivity, "Signed out successfully", Toast.LENGTH_SHORT).show()
                    }
                }
            }
            UserType.FACEBOOK -> {
                facebookSignInSDK.signOut {
                    runOnUiThread {
                        currentUserType = null
                        updateUI(null, null)
                        Toast.makeText(this@MainActivity, "Signed out successfully", Toast.LENGTH_SHORT).show()
                    }
                }
            }
            null -> {
                // Already signed out
            }
        }
    }
    
    private fun checkSignInStatus() {
        val googleUser = googleSignInSDK.getLastSignedInAccount()
        if (googleUser != null) {
            currentUserType = UserType.GOOGLE
            updateUI(googleUser, null)
            return
        }
        
        if (facebookSignInSDK.isSignedIn()) {
            currentUserType = UserType.FACEBOOK
            // Fetch full user info for Facebook
            facebookSignInSDK.fetchCurrentUserInfo { facebookUser ->
                runOnUiThread {
                    if (facebookUser != null) {
                        updateUI(null, facebookUser)
                    } else {
                        updateUI(null, null)
                    }
                }
            }
            return
        }
        
        updateUI(null, null)
    }
    
    private fun updateUI(googleUser: GoogleUser?, facebookUser: FacebookUser?) {
        when {
            googleUser != null -> {
                btnSignInGoogle.isEnabled = false
                btnSignInFacebook.isEnabled = false
                btnSignOut.isEnabled = true
                val idToken = googleUser.idToken
                userInfoText.text = buildString {
                    appendLine("Signed in with Google:")
                    appendLine("Name: ${googleUser.displayName ?: "N/A"}")
                    appendLine("Email: ${googleUser.email ?: "N/A"}")
                    appendLine("ID: ${googleUser.id}")
                    if (idToken != null) {
                        appendLine("ID Token: ${idToken.take(50)}...")
                    }
                }
            }
            facebookUser != null -> {
                btnSignInGoogle.isEnabled = false
                btnSignInFacebook.isEnabled = false
                btnSignOut.isEnabled = true
                userInfoText.text = buildString {
                    appendLine("Signed in with Facebook:")
                    appendLine("Name: ${facebookUser.name ?: "N/A"}")
                    appendLine("Email: ${facebookUser.email ?: "N/A"}")
                    appendLine("ID: ${facebookUser.id}")
                    if (facebookUser.firstName != null || facebookUser.lastName != null) {
                        appendLine("First Name: ${facebookUser.firstName ?: "N/A"}")
                        appendLine("Last Name: ${facebookUser.lastName ?: "N/A"}")
                    }
                    if (facebookUser.pictureUrl != null) {
                        appendLine("Picture: ${facebookUser.pictureUrl}")
                    }
                }
            }
            else -> {
                btnSignInGoogle.isEnabled = true
                btnSignInFacebook.isEnabled = true
                btnSignOut.isEnabled = false
                userInfoText.text = "Not signed in"
            }
        }
    }
}