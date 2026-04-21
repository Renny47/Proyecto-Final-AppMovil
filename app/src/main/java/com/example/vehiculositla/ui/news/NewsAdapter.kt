package com.example.vehiculositla.ui.news
import com.example.vehiculositla.utils.resolveImageUrl

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.vehiculositla.R
import com.example.vehiculositla.data.models.NewsItem
import com.example.vehiculositla.databinding.ItemNewsBinding

class NewsAdapter(
    private val onClick: (NewsItem) -> Unit
) : ListAdapter<NewsItem, NewsAdapter.NewsVH>(DIFF) {

    companion object {

        private val DIFF = object : DiffUtil.ItemCallback<NewsItem>() {
            override fun areItemsTheSame(a: NewsItem, b: NewsItem) = a.id == b.id
            override fun areContentsTheSame(a: NewsItem, b: NewsItem) = a == b
        }
    }

    inner class NewsVH(val binding: ItemNewsBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NewsVH {
        val binding = ItemNewsBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return NewsVH(binding)
    }

    override fun onBindViewHolder(holder: NewsVH, position: Int) {
        val item = getItem(position)
        with(holder.binding) {
            tvTitulo.text = item.titulo ?: "Sin título"
            tvResumen.text = item.resumen ?: ""
            tvFecha.text = item.fecha ?: ""
            tvFuente.text = "// ${(item.fuente ?: "FUENTE").uppercase()}"

            val imgUrl = item.imagenUrl
            if (!imgUrl.isNullOrEmpty()) {
                Glide.with(root.context)
                    .load(resolveImageUrl(imgUrl))
                    .placeholder(R.drawable.ic_launcher_foreground)
                    .error(R.drawable.ic_launcher_foreground)
                    .centerCrop()
                    .into(ivNewsImage)
            } else {
                ivNewsImage.setImageResource(R.drawable.ic_launcher_foreground)
            }

            root.setOnClickListener { onClick(item) }
        }
    }
}
