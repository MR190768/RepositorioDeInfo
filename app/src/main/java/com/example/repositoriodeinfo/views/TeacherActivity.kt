package com.example.repositoriodeinfo.views

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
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
import com.example.repositoriodeinfo.data.UserPreferences
import com.example.repositoriodeinfo.data.UserSession
import com.example.repositoriodeinfo.databinding.ActivityTeacherBinding
import com.example.repositoriodeinfo.databinding.DialogResourceBinding
import com.example.repositoriodeinfo.models.resourceModel
import com.example.repositoriodeinfo.models.resources
import com.example.repositoriodeinfo.controller.resourcesController
import com.example.repositoriodeinfo.network.connections
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class TeacherActivity : AppCompatActivity() {

    private lateinit var binding: ActivityTeacherBinding
    private lateinit var userPreferences: UserPreferences
    private lateinit var adapter: ResourceAdapter
    private val resController = resourcesController(resourceModel(connections.create()))
    private var currentUser: UserSession? = null
    private var allResources = listOf<resources>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTeacherBinding.inflate(layoutInflater)
        userPreferences = UserPreferences(this)
        enableEdgeToEdge()
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        setupRecyclerView()
        setupFilters()
        loadUserDataAndResources()

        binding.fabAdd.setOnClickListener {
            showResourceDialog(null)
        }

        binding.btnLogout.setOnClickListener {
            logout()
        }
    }

    private fun setupRecyclerView() {
        adapter = ResourceAdapter(emptyList(),
            onEdit = { showResourceDialog(it) },
            onDelete = { deleteResource(it) },
            onClick = { openUrl(it.enlace) },
            "TEACHER"
        )
        binding.rvResources.layoutManager = LinearLayoutManager(this)
        binding.rvResources.adapter = adapter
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
            override fun onQueryTextSubmit(query: String?): Boolean = false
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
                Toast.makeText(this@TeacherActivity, "Error al cargar recursos: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun showResourceDialog(resource: resources?) {
        val dialogBinding = DialogResourceBinding.inflate(LayoutInflater.from(this))
        
        val cats = resources.getStringArray(R.array.categorias_array)
        val adapterSpinner = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, cats)
        dialogBinding.actvCategoria.setAdapter(adapterSpinner)

        resource?.let {
            dialogBinding.etTitle.setText(it.titulo)
            dialogBinding.etDescription.setText(it.descripcion)
            dialogBinding.actvCategoria.setText(it.tipo, false)
            dialogBinding.etLink.setText(it.enlace)
            dialogBinding.etImg.setText(it.img)
        }

        AlertDialog.Builder(this)
            .setTitle(if (resource == null) "Nuevo Recurso" else "Editar Recurso")
            .setView(dialogBinding.root)
            .setPositiveButton("Guardar") { _, _ ->
                val title = dialogBinding.etTitle.text.toString().trim()
                val desc = dialogBinding.etDescription.text.toString().trim()
                val type = dialogBinding.actvCategoria.text.toString().trim()
                val link = dialogBinding.etLink.text.toString().trim()
                val img = dialogBinding.etImg.text.toString().trim()

                if (title.isNotEmpty()) {
                    val resourceToSave = resources(
                        id = resource?.id ?: 0,
                        titulo = title,
                        descripcion = desc,
                        tipo = type,
                        enlace = link,
                        img = img,
                        userName = currentUser?.name ?: "Profesor",
                        userId = currentUser?.id ?: 0,
                        calification = resource?.calification ?: 0.0,
                        NoCalifications = resource?.NoCalifications ?: 0
                    )
                    saveResource(resourceToSave)
                } else {
                    Toast.makeText(this, "El título es obligatorio", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun saveResource(resource: resources) {
        lifecycleScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    if (resource.id == 0) {
                        resController.addResource(resource)
                    } else {
                        resController.updateResource(resource.id, resource)
                    }
                }
                loadResources()
                Toast.makeText(this@TeacherActivity, "Guardado exitosamente", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                Toast.makeText(this@TeacherActivity, "Error al guardar: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun deleteResource(resource: resources) {
        AlertDialog.Builder(this)
            .setTitle("Eliminar Recurso")
            .setMessage("¿Estás seguro de que deseas eliminar '${resource.titulo}'?")
            .setPositiveButton("Eliminar") { _, _ ->
                lifecycleScope.launch {
                    try {
                        withContext(Dispatchers.IO) {
                            resController.deleteResource(resource.id)
                        }
                        loadResources()
                        Toast.makeText(this@TeacherActivity, "Recurso eliminado", Toast.LENGTH_SHORT).show()
                    } catch (e: Exception) {
                        Toast.makeText(this@TeacherActivity, "Error al eliminar: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun logout() {
        lifecycleScope.launch {
            userPreferences.clearSession()
            val intent = Intent(this@TeacherActivity, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }
    }
}
