package com.example.repositoriodeinfo.views

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import android.widget.Toast
import androidx.core.view.WindowInsetsCompat
import com.example.repositoriodeinfo.R
import com.example.repositoriodeinfo.databinding.ActivityRegisterBinding
import com.example.repositoriodeinfo.controller.userController
import com.example.repositoriodeinfo.models.user
import com.example.repositoriodeinfo.models.userModel
import com.example.repositoriodeinfo.network.connections
import kotlinx.coroutines.*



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

        binding.btnRegister.setOnClickListener{
            val name =binding.etName.text.toString()
            val email=binding.etEmail.text.toString()
            val password=binding.etPassword.text.toString()

            val user=user(25,name,email,password)
            try {
                registerUser(user)
                Toast.makeText(this, "Registro fue un exito", Toast.LENGTH_SHORT).show()
            }catch(e: Exception) {
                Toast.makeText(this, "Registro fallo", Toast.LENGTH_SHORT).show()
            }



        }
    }

    private fun registerUser(user: user){
        CoroutineScope(Dispatchers.IO).launch {
            userController.addUser(user)
        }
    }
}

