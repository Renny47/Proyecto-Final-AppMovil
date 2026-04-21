package com.example.vehiculositla.ui.videos

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.vehiculositla.data.models.VideoItem
import com.example.vehiculositla.databinding.ItemVideoBinding

class VideoAdapter(
    private val onClick: (VideoItem) -> Unit
) : ListAdapter<VideoItem, VideoAdapter.VH>(DIFF) {

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<VideoItem>() {
            override fun areItemsTheSame(a: VideoItem, b: VideoItem) = a.id == b.id
            override fun areContentsTheSame(a: VideoItem, b: VideoItem) = a == b
        }
    }

    inner class VH(val binding: ItemVideoBinding) : RecyclerView.ViewHolder(binding.root) {
        init { binding.root.setOnClickListener { onClick(getItem(adapterPosition)) } }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        VH(ItemVideoBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = getItem(position)
        with(holder.binding) {
            tvTitulo.text = item.titulo ?: ""
            tvDescripcion.text = item.descripcion ?: ""
            tvCategoria.text = item.categoria ?: "VIDEO"

            val thumb = item.thumbnail
                ?: "https://img.youtube.com/vi/${item.youtubeId}/hqdefault.jpg"

            Glide.with(ivThumbnail.context)
                .load(thumb)
                .centerCrop()
                .into(ivThumbnail)
        }
    }
}
