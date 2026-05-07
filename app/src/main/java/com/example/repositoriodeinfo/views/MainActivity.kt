package com.example.repositoriodeinfo.views

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.repositoriodeinfo.R
import com.example.repositoriodeinfo.data.UserPreferences
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var userPreferences: UserPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        userPreferences = UserPreferences(this)
        
        // No need to set content view if we are just redirecting
        checkLoginStatus()
    }

    private fun checkLoginStatus() {
        lifecycleScope.launch {
            val session = userPreferences.userSession.first()
            
            if (session == null) {
                // Not logged in
                startActivity(Intent(this@MainActivity, LoginActivity::class.java))
            } else {
                // Logged in, redirect based on type
                val intent = when (session.type) {
                    "Profesor" -> Intent(this@MainActivity, TeacherActivity::class.java)
                    "Estudiante" -> Intent(this@MainActivity, StudentActivity::class.java)
                    else -> Intent(this@MainActivity, StudentActivity::class.java)
                }
                startActivity(intent)
            }
            finish() // Close MainActivity
        }
    }
}
