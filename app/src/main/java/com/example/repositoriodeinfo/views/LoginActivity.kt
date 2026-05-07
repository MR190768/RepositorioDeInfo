package com.example.repositoriodeinfo.views

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.repositoriodeinfo.R
import com.example.repositoriodeinfo.controller.userController
import com.example.repositoriodeinfo.databinding.ActivityLoginBinding
import com.example.repositoriodeinfo.models.userModel
import com.example.repositoriodeinfo.network.connections
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private val userController = userController(userModel(connections.create()))

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        enableEdgeToEdge()
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        binding.btnLogin.setOnClickListener {
            val email = binding.etEmail.text.toString().trim()
            val password = binding.etPassword.text.toString().trim()

            if (email.isNotEmpty() && password.isNotEmpty()) {
                loginUser(email, password)
            } else {
                Toast.makeText(this, "Por favor complete todos los campos", Toast.LENGTH_SHORT).show()
            }
        }

        binding.txtRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }

    private fun loginUser(email: String, password: String) {
        lifecycleScope.launch {
            try {
                val users = withContext(Dispatchers.IO) {
                    userController.getUsers()
                }

                val user = users.find { it.email == email && it.password == password }

                if (user != null) {
                    Toast.makeText(this@LoginActivity, "Bienvenido ${user.name}", Toast.LENGTH_SHORT).show()
                    
                    // Navigate based on user type
                    val intent = when (user.type) {
                        "Profesor" -> Intent(this@LoginActivity, TeacherActivity::class.java)
                        "Estudiante" -> Intent(this@LoginActivity, StudentActivity::class.java)
                        else -> Intent(this@LoginActivity, StudentActivity::class.java)
                    }
                    
                    // Optional: Pass user info to next activity
                    intent.putExtra("USER_ID", user.id)
                    intent.putExtra("USER_NAME", user.name)
                    
                    startActivity(intent)
                    finish()
                } else {
                    Toast.makeText(this@LoginActivity, "Credenciales incorrectas", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@LoginActivity, "Error al iniciar sesión: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
