package com.example.repositoriodeinfo.views

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.repositoriodeinfo.R
import com.example.repositoriodeinfo.controller.userController
import com.example.repositoriodeinfo.databinding.ActivityRegisterBinding
import com.example.repositoriodeinfo.models.user
import com.example.repositoriodeinfo.models.userModel
import com.example.repositoriodeinfo.network.connections
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding
    private val userController = userController(userModel(connections.create()))

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        enableEdgeToEdge()
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        binding.btnRegister.setOnClickListener {
            val name = binding.etName.text.toString().trim()
            val email = binding.etEmail.text.toString().trim()
            val password = binding.etPassword.text.toString().trim()
            
            val type = if (binding.rbTeacher.isChecked) "Estudiante" else "Profesor"

            if (validateFields(name, email, password)) {
                val newUser = user(0, name, email, password, type)
                registerUser(newUser)
            }
        }
    }

    private fun validateFields(name: String, email: String, password: String): Boolean {
        var isValid = true

        if (name.isEmpty()) {
            binding.etName.error = "El nombre es requerido"
            isValid = false
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.etEmail.error = "Correo electrónico no válido"
            isValid = false
        }

        // Basic password validation according to UI hints
        val hasMinLength = password.length >= 12
        val hasUpperCase = password.any { it.isUpperCase() }
        val hasLowerCase = password.any { it.isLowerCase() }
        val hasDigit = password.any { it.isDigit() }
        val hasSpecial = password.any { !it.isLetterOrDigit() }

        binding.txtMin.visibility = if (hasMinLength) View.GONE else View.VISIBLE
        binding.txtMay.visibility = if (hasUpperCase) View.GONE else View.VISIBLE
        binding.txtMins.visibility = if (hasLowerCase) View.GONE else View.VISIBLE
        binding.txtNum.visibility = if (hasDigit) View.GONE else View.VISIBLE
        binding.txtChar.visibility = if (hasSpecial) View.GONE else View.VISIBLE

        if (!hasMinLength || !hasUpperCase || !hasLowerCase || !hasDigit || !hasSpecial) {
            isValid = false
        }

        return isValid
    }

    private fun registerUser(user: user) {
        lifecycleScope.launch {
            try {
                val result = withContext(Dispatchers.IO) {
                    // Check if email already exists
                    val existingUsers = userController.getUsers()
                    if (existingUsers.any { it.email == user.email }) {
                        null
                    } else {
                        userController.addUser(user)
                    }
                }

                if (result != null) {
                    Toast.makeText(this@RegisterActivity, "Registro exitoso", Toast.LENGTH_SHORT).show()
                    startActivity(Intent(this@RegisterActivity, LoginActivity::class.java))
                    finish()
                } else {
                    Toast.makeText(this@RegisterActivity, "El correo ya está registrado", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@RegisterActivity, "Error al registrar: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
