package com.example.vehiculositla.ui.catalog
import com.example.vehiculositla.utils.resolveImageUrl

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.vehiculositla.data.models.CatalogItem
import com.example.vehiculositla.databinding.ItemCatalogBinding
import com.example.vehiculositla.utils.formatMoney

class CatalogAdapter(
    private val onClick: (CatalogItem) -> Unit
) : ListAdapter<CatalogItem, CatalogAdapter.VH>(DIFF) {

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<CatalogItem>() {
            override fun areItemsTheSame(a: CatalogItem, b: CatalogItem) = a.id == b.id
            override fun areContentsTheSame(a: CatalogItem, b: CatalogItem) = a == b
        }
    }

    inner class VH(val binding: ItemCatalogBinding) : RecyclerView.ViewHolder(binding.root) {
        init { binding.root.setOnClickListener { onClick(getItem(adapterPosition)) } }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        VH(ItemCatalogBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = getItem(position)
        with(holder.binding) {
            tvMarcaModelo.text = "${item.marca ?: ""} ${item.modelo ?: ""}".trim()
            tvAnio.text = item.anio?.toString() ?: ""
            tvPrecio.text = formatMoney(item.precio)

            if (!item.imagenUrl.isNullOrEmpty()) {
                Glide.with(ivCatalogImage.context)
                    .load(resolveImageUrl(item.imagenUrl))
                    .centerCrop()
                    .into(ivCatalogImage)
            }
        }
    }
}
