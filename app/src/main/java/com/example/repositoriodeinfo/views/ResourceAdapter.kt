package com.example.repositoriodeinfo.views

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.example.repositoriodeinfo.databinding.ItemCardBinding
import com.example.repositoriodeinfo.models.resources

class ResourceAdapter(
    private var list: List<resources>,
    private val onEdit: (resources) -> Unit,
    private val onDelete: (resources) -> Unit,
    private val onClick: (resources) -> Unit
) : RecyclerView.Adapter<ResourceAdapter.ViewHolder>() {

    class ViewHolder(val binding: ItemCardBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemCardBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = list[position]
        holder.binding.txtTitle.text = item.titulo
        holder.binding.txtCat.text = item.tipo
        holder.binding.txtDescrip.text=item.descripcion
        holder.binding.txtCal.text=item.calification.toString()


        // Carga de imagen con Coil
        holder.binding.imgItem.load(item.img) {}

        // Click en la tarjeta para abrir el enlace
        holder.binding.cvItem.setOnClickListener { onClick(item) }

        holder.binding.btnEdit.setOnClickListener { onEdit(item) }
        holder.binding.btnDelete.setOnClickListener { onDelete(item) }
    }

    override fun getItemCount(): Int = list.size

    fun updateList(newList: List<resources>) {
        list = newList
        notifyDataSetChanged()
    }
}
