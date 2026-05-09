package com.example.repositoriodeinfo.views

import android.R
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
    private val onClick: (resources) -> Unit,
    private val purpose: String
) : RecyclerView.Adapter<ResourceAdapter.ViewHolder>() {

    class ViewHolder(val binding: ItemCardBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemCardBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = list[position]
        if (purpose=="STUDENT"){
            holder.binding.btnEdit.text="calificar"
            holder.binding.btnDelete.text="+ favoritos"
        }
        if (purpose=="FAVORITE"){
            holder.binding.btnEdit.visibility=android.view.View.GONE
            holder.binding.btnDelete.text="- favoritos"
        }
        holder.binding.txtTitle.text = item.titulo
        holder.binding.txtCat.text = item.tipo
        holder.binding.txtDescrip.text=item.descripcion
        val calFormatted="%.2f".format(item.calification)
        holder.binding.txtCal.text=calFormatted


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
