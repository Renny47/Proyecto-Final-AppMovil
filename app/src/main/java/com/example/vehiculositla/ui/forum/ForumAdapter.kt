package com.example.vehiculositla.ui.forum
import com.example.vehiculositla.utils.resolveImageUrl

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.vehiculositla.R
import com.example.vehiculositla.data.models.ForumTopic
import com.example.vehiculositla.databinding.ItemForumTopicBinding

class ForumAdapter(
    private val onClick: (ForumTopic) -> Unit
) : ListAdapter<ForumTopic, ForumAdapter.ForumVH>(DIFF) {

    companion object {

        private val DIFF = object : DiffUtil.ItemCallback<ForumTopic>() {
            override fun areItemsTheSame(a: ForumTopic, b: ForumTopic) = a.id == b.id
            override fun areContentsTheSame(a: ForumTopic, b: ForumTopic) = a == b
        }
    }

    inner class ForumVH(val binding: ItemForumTopicBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ForumVH {
        val binding = ItemForumTopicBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ForumVH(binding)
    }

    override fun onBindViewHolder(holder: ForumVH, position: Int) {
        val topic = getItem(position)
        with(holder.binding) {

            tvTopicTitle.text = topic.titulo ?: "Sin título"
            tvTopicDesc.text = topic.descripcion ?: ""
            tvAuthor.text = "// ${(topic.autor ?: "USUARIO").uppercase()}"
            tvDate.text = topic.fecha ?: ""
            tvVehiculo.text = "🚗 ${topic.vehiculo ?: "Vehículo"}"

            val count = topic.totalRespuestas ?: 0
            tvRepliesCount.text = "$count RESPUESTAS"

            // Load vehicle photo
            val fotoUrl = topic.vehiculoFoto
            if (!fotoUrl.isNullOrEmpty()) {
                Glide.with(root.context)
                    .load(resolveImageUrl(fotoUrl))
                    .placeholder(R.drawable.ic_launcher_foreground)
                    .error(R.drawable.ic_launcher_foreground)
                    .centerCrop()
                    .into(ivVehiclePhoto)
            } else {
                ivVehiclePhoto.setImageResource(R.drawable.ic_launcher_foreground)
            }

            root.setOnClickListener { onClick(topic) }
        }
    }
}
