package com.example.repositoriodeinfo.views

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SearchView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.repositoriodeinfo.R
import com.example.repositoriodeinfo.controller.resourcesController
import com.example.repositoriodeinfo.controller.userController
import com.example.repositoriodeinfo.data.UserPreferences
import com.example.repositoriodeinfo.data.UserSession
import com.example.repositoriodeinfo.databinding.ActivityStudentBinding
import com.example.repositoriodeinfo.databinding.DialogRatingBinding
import com.example.repositoriodeinfo.models.resourceModel
import com.example.repositoriodeinfo.models.resources
import com.example.repositoriodeinfo.models.userModel
import com.example.repositoriodeinfo.network.connections
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class StudentActivity : AppCompatActivity() {

    private lateinit var binding: ActivityStudentBinding
    private lateinit var userPreferences: UserPreferences
    private lateinit var adapter: ResourceAdapter
    private val resController = resourcesController(resourceModel(connections.create()))
    private val userController = userController(userModel(connections.create()))
    private var currentUser: UserSession? = null
    private var allResources = listOf<resources>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityStudentBinding.inflate(layoutInflater)
        userPreferences = UserPreferences(this)
        enableEdgeToEdge()
        setContentView(binding.root)
        
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        binding.btnLogout.setOnClickListener {
            logout()
        }

        binding.fabAdd.setOnClickListener {
            val intent = Intent(this, favoriteActivity::class.java)
            startActivity(intent)
        }

        setupRecyclerView()
        setupFilters()
        loadUserDataAndResources()
    }

    private fun setupFilters() {
        // Setup Spinner
        val categories = mutableListOf("Todos")
        categories.addAll(resources.getStringArray(R.array.categorias_array))
        val spinnerAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, categories)
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerFilter.adapter = spinnerAdapter

        binding.spinnerFilter.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                applyFilters()
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        // Setup SearchView
        binding.searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                return false
            }
            override fun onQueryTextChange(newText: String?): Boolean {
                applyFilters()
                return true
            }
        })
    }

    private fun applyFilters() {
        val query = binding.searchView.query.toString().lowercase()
        val selectedCategory = binding.spinnerFilter.selectedItem?.toString() ?: "Todos"

        val filteredList = allResources.filter { resource ->
            val matchesQuery = resource.titulo.lowercase().contains(query) || 
                             resource.descripcion.lowercase().contains(query)
            val matchesCategory = selectedCategory == "Todos" || resource.tipo == selectedCategory
            
            matchesQuery && matchesCategory
        }
        adapter.updateList(filteredList)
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
                allResources = list
                applyFilters()
            } catch (e: Exception) {
                Toast.makeText(this@StudentActivity, "Error al cargar recursos: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun showRatingDialog(resource: resources){
        val dialogBinding = DialogRatingBinding.inflate(layoutInflater)
        dialogBinding.ratingBar.setOnRatingBarChangeListener { _, rating, _ ->
            dialogBinding.tvCalificacion.text = rating.toString()
        }
        AlertDialog.Builder(this)
            .setTitle("Calificar")
            .setView(dialogBinding.root)
            .setPositiveButton("Calificar") { _, _ ->
                val rating = dialogBinding.ratingBar.rating.toDouble()
                saveResource(resource.id, rating)
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun addOnFavorite(resource: resources){
        lifecycleScope.launch {
            try {
                var message=""
                withContext(Dispatchers.IO) {
                    if(userController.addFavorite(currentUser?.id ?: 0, resource.id)==1){
                        message="Ya esta agregado"
                    }
                    else{
                        message="Agregado exitosamente"
                    }
                }
                Toast.makeText(this@StudentActivity, message, Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                Toast.makeText(this@StudentActivity, "Error al agregar: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }

    }

    private fun saveResource(id:Int, rating:Double) {
        lifecycleScope.launch {
            try {
                withContext(Dispatchers.IO) {
                        resController.addRating(id,rating)
                }
                loadResources()
                Toast.makeText(this@StudentActivity, "Guardado exitosamente", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                Toast.makeText(this@StudentActivity, "Error al guardar: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
