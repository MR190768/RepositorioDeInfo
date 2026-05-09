package com.example.repositoriodeinfo.views

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.repositoriodeinfo.R
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.repositoriodeinfo.controller.resourcesController
import com.example.repositoriodeinfo.data.UserPreferences
import com.example.repositoriodeinfo.data.UserSession
import com.example.repositoriodeinfo.models.resourceModel
import com.example.repositoriodeinfo.models.resources
import com.example.repositoriodeinfo.network.connections
import com.example.repositoriodeinfo.controller.userController
import com.example.repositoriodeinfo.databinding.ActivityFavoriteBinding
import com.example.repositoriodeinfo.models.userModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext


class favoriteActivity : AppCompatActivity() {
    private lateinit var binding: ActivityFavoriteBinding
    private lateinit var userPreferences: UserPreferences
    private lateinit var adapter: ResourceAdapter
    private val resController = resourcesController(resourceModel(connections.create()))
    private val userController = userController(userModel(connections.create()))
    private var currentUser: UserSession? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding=ActivityFavoriteBinding.inflate(layoutInflater)
        userPreferences = UserPreferences(this)
        enableEdgeToEdge()
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        setupRecyclerView()
        loadUserDataAndResources()
    }

    private fun setupRecyclerView() {
        adapter = ResourceAdapter(emptyList(),
            onEdit = {  },
            onDelete = { deleteFavorite(it) },
            onClick = { openUrl(it.enlace) },
            "FAVORITE"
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
                val user=userController.getUser(currentUser!!.id)
                val list = withContext(Dispatchers.IO) {
                    resController.getFavorites(user.favorites)
                }
                adapter.updateList(list)
            } catch (e: Exception) {
                Toast.makeText(this@favoriteActivity, "Error al cargar recursos: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun deleteFavorite(resources: resources){
        lifecycleScope.launch {
            try {
                userController.deleteFavorite(currentUser!!.id, resources.id)
                loadResources()
                Toast.makeText(this@favoriteActivity, "Elemento removido con exito", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                Toast.makeText(this@favoriteActivity, "Error al cargar recursos: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

}