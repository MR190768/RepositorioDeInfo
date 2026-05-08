package com.example.repositoriodeinfo.views

import android.os.Bundle
import android.widget.ArrayAdapter
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.repositoriodeinfo.R
import com.example.repositoriodeinfo.databinding.ActivityItemAddBinding

class ItemAddActivity : AppCompatActivity() {

    private lateinit var binding: ActivityItemAddBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityItemAddBinding.inflate(layoutInflater)
        enableEdgeToEdge()
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        val categorias = resources.getStringArray(R.array.categorias_array)

        val adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, categorias)
        binding.actvCategoria.setAdapter(adapter)



    }
}