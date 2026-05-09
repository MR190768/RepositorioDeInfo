package com.example.repositoriodeinfo.views

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.repositoriodeinfo.R
import com.example.repositoriodeinfo.controller.resourcesController
import com.example.repositoriodeinfo.data.UserPreferences
import com.example.repositoriodeinfo.data.UserSession
import com.example.repositoriodeinfo.databinding.ActivityStudentBinding
import com.example.repositoriodeinfo.models.resourceModel
import com.example.repositoriodeinfo.models.resources
import com.example.repositoriodeinfo.network.connections
import com.example.repositoriodeinfo.controller.userController
import com.example.repositoriodeinfo.models.user
import com.example.repositoriodeinfo.models.userModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.Int

class StudentActivity : AppCompatActivity() {

    private lateinit var binding: ActivityStudentBinding
    private lateinit var userPreferences: UserPreferences
    private lateinit var adapter: ResourceAdapter
    private val resController = resourcesController(resourceModel(connections.create()))
    private val userController = userController(userModel(connections.create()))
    private var currentUser: UserSession? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityStudentBinding.inflate(layoutInflater)
        userPreferences = UserPreferences(this)
        enableEdgeToEdge()
        setContentView(binding.root)
        
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        binding.btnLogout.setOnClickListener {
            logout()
        }

        setupRecyclerView()
        loadUserDataAndResources()
    }

    private fun logout() {
        lifecycleScope.launch {
            userPreferences.clearSession()
            val intent = Intent(this@StudentActivity, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }
    }

    private fun setupRecyclerView() {
        adapter = ResourceAdapter(emptyList(),
            onEdit = { showRatingDialog(it) },
            onDelete = { addOnFavorite(it) },
            onClick = { openUrl(it.enlace) },
            "STUDENT"
        )
        binding.rvResources.layoutManager = LinearLayoutManager(this)
        binding.rvResources.adapter = adapter
    }

    private fun openUrl(url: String) {
        if (url.isNotEmpty()) {
            try {
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                startActivity(intent)
            } catch (e: Exception) {
                Toast.makeText(this, "No se pudo abrir el enlace", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun loadUserDataAndResources() {
        lifecycleScope.launch {
            currentUser = userPreferences.userSession.first()
            loadResources()
        }
    }

    private fun loadResources() {
        lifecycleScope.launch {
            try {
                val list = withContext(Dispatchers.IO) {
                    resController.getResources()
                }
                adapter.updateList(list)
            } catch (e: Exception) {
                Toast.makeText(this@StudentActivity, "Error al cargar recursos: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun showRatingDialog(resource: resources){

    }

    private fun addOnFavorite(resource: resources){
        lifecycleScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    userController.addFavorite(currentUser?.id ?: 0, resource.id)
                }
                Toast.makeText(this@StudentActivity, "Agregado exitosamente", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                Toast.makeText(this@StudentActivity, "Error al agregar: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }

    }
}
