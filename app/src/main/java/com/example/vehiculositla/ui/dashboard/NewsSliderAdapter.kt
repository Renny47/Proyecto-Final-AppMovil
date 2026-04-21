package com.example.vehiculositla.ui.dashboard
import com.example.vehiculositla.utils.resolveImageUrl

import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.vehiculositla.R
import com.example.vehiculositla.data.models.NewsItem
import android.graphics.Color
import android.view.View

class NewsSliderAdapter(
    private val onClick: (NewsItem) -> Unit
) : ListAdapter<NewsItem, NewsSliderAdapter.SliderVH>(DIFF) {

    companion object {

        private val DIFF = object : DiffUtil.ItemCallback<NewsItem>() {
            override fun areItemsTheSame(a: NewsItem, b: NewsItem) = a.id == b.id
            override fun areContentsTheSame(a: NewsItem, b: NewsItem) = a == b
        }
    }

    inner class SliderVH(val card: CardView) : RecyclerView.ViewHolder(card)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SliderVH {
        val card = CardView(parent.context).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            radius = 0f
            cardElevation = 0f
            setCardBackgroundColor(Color.parseColor("#242424"))
        }

        val container = LinearLayout(parent.context).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            orientation = LinearLayout.VERTICAL
        }

        val image = ImageView(parent.context).apply {
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
            scaleType = ImageView.ScaleType.CENTER_CROP
            setBackgroundColor(Color.parseColor("#1A1A1A"))
        }

        val overlay = LinearLayout(parent.context).apply {
            val px = (3 * parent.context.resources.displayMetrics.density).toInt()
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#CC0F0F0F"))
            setPadding(px * 4, px * 3, px * 4, px * 3)
        }

        val labelTag = TextView(parent.context).apply {
            val px = (parent.context.resources.displayMetrics.density).toInt()
            text = "// NOTICIAS"
            textSize = 9f
            setTextColor(Color.parseColor("#CCFF00"))
            letterSpacing = 0.1f
            isAllCaps = true
        }

        val titleTv = TextView(parent.context).apply {
            textSize = 13f
            setTextColor(Color.parseColor("#F0F0F0"))
            maxLines = 2
            ellipsize = android.text.TextUtils.TruncateAt.END
            setTypeface(null, android.graphics.Typeface.BOLD)
        }

        image.id = R.id.ivVehiclePhoto
        titleTv.id = R.id.tvTopicTitle

        overlay.addView(labelTag)
        overlay.addView(titleTv)
        container.addView(image)
        container.addView(overlay)
        card.addView(container)

        return SliderVH(card)
    }

    override fun onBindViewHolder(holder: SliderVH, position: Int) {
        val item = getItem(position)
        val image = holder.card.findViewById<ImageView>(R.id.ivVehiclePhoto)
        val titleTv = holder.card.findViewById<TextView>(R.id.tvTopicTitle)

        titleTv.text = item.titulo ?: ""

        if (!item.imagenUrl.isNullOrEmpty()) {
            Glide.with(holder.card.context)
                .load(resolveImageUrl(item.imagenUrl))
                .placeholder(R.drawable.ic_launcher_foreground)
                .error(R.drawable.ic_launcher_foreground)
                .into(image)
        }

        holder.card.setOnClickListener { onClick(item) }
    }
}
