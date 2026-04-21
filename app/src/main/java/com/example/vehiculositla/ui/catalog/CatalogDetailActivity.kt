package com.example.vehiculositla.ui.catalog
import com.example.vehiculositla.utils.resolveImageUrl

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager2.widget.ViewPager2
import com.bumptech.glide.Glide
import com.example.vehiculositla.data.api.RetrofitClient
import com.example.vehiculositla.data.local.SessionManager
import com.example.vehiculositla.databinding.ActivityCatalogDetailBinding
import com.example.vehiculositla.utils.formatMoney
import com.example.vehiculositla.utils.gone
import com.example.vehiculositla.utils.toast
import com.example.vehiculositla.utils.visible
import kotlinx.coroutines.launch
import android.graphics.Color
import android.widget.ImageView
import com.example.vehiculositla.R

class CatalogDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCatalogDetailBinding
    private lateinit var session: SessionManager

    companion object {
        private const val EXTRA_ID = "catalog_id"

        fun launch(context: Context, id: Int) {
            context.startActivity(Intent(context, CatalogDetailActivity::class.java).apply {
                putExtra(EXTRA_ID, id)
            })
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCatalogDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        session = SessionManager(this)
        binding.btnBack.setOnClickListener { finish() }

        val id = intent.getIntExtra(EXTRA_ID, -1)
        if (id != -1) loadDetail(id)
    }

    private fun loadDetail(id: Int) {
        binding.progressDetail.visible()
        lifecycleScope.launch {
            try {
                val response = RetrofitClient.api.getCatalogDetail(session.getBearerToken(), id)
                binding.progressDetail.gone()
                if (response.isSuccessful) {
                    val item = response.body()?.data ?: return@launch
                    binding.tvMarcaModelo.text = "${item.marca ?: ""} ${item.modelo ?: ""}".trim()
                    binding.tvAnio.text = item.anio?.toString() ?: ""
                    binding.tvPrecio.text = formatMoney(item.precio)
                    binding.tvDescripcion.text = item.descripcion ?: ""
                    binding.tvToolbarTitle.text = "${item.marca} ${item.modelo}"

                    // Images ViewPager2
                    val images = item.imagenes ?: emptyList()
                    if (images.isNotEmpty()) {
                        val imgAdapter = ImagePagerAdapter(images)
                        binding.vpImages.adapter = imgAdapter
                    }

                    // Especificaciones
                    item.especificaciones?.forEach { (key, value) ->
                        addSpecRow(binding.layoutEspecificaciones, key, value)
                    }
                } else {
                    toast("Error al cargar detalle")
                }
            } catch (e: Exception) {
                binding.progressDetail.gone()
                toast("Sin conexión")
            }
        }
    }

    private fun addSpecRow(container: LinearLayout, key: String, value: String) {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = 8 }
        }
        val tvKey = TextView(this).apply {
            text = key.uppercase()
            setTextColor(Color.parseColor("#888888"))
            textSize = 12f
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }
        val tvVal = TextView(this).apply {
            text = value
            setTextColor(Color.parseColor("#F0F0F0"))
            textSize = 12f
            textAlignment = TextView.TEXT_ALIGNMENT_TEXT_END
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }
        row.addView(tvKey)
        row.addView(tvVal)
        container.addView(row)
    }

    inner class ImagePagerAdapter(private val urls: List<String>) :
        RecyclerView.Adapter<ImagePagerAdapter.ImgVH>() {

        inner class ImgVH(val iv: ImageView) : RecyclerView.ViewHolder(iv)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ImgVH {
            val iv = ImageView(parent.context).apply {
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
                scaleType = ImageView.ScaleType.CENTER_CROP
            }
            return ImgVH(iv)
        }

        override fun onBindViewHolder(holder: ImgVH, position: Int) {
            Glide.with(holder.iv.context)
                .load(resolveImageUrl(urls[position]))
                .centerCrop()
                .placeholder(R.drawable.ic_launcher_foreground)
                .into(holder.iv)
        }

        override fun getItemCount() = urls.size
    }
}
