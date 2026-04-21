package com.example.vehiculositla.ui.news
import com.example.vehiculositla.utils.resolveImageUrl

import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.text.Html
import android.text.method.LinkMovementMethod
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.example.vehiculositla.R
import com.example.vehiculositla.data.api.RetrofitClient
import com.example.vehiculositla.data.local.SessionManager
import com.example.vehiculositla.databinding.ActivityNewsDetailBinding
import com.example.vehiculositla.utils.gone
import com.example.vehiculositla.utils.toast
import com.example.vehiculositla.utils.visible
import kotlinx.coroutines.launch

class NewsDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityNewsDetailBinding
    private lateinit var session: SessionManager

    companion object {
        private const val EXTRA_ID = "news_id"
        private const val EXTRA_TITULO = "news_titulo"
        private const val EXTRA_RESUMEN = "news_resumen"
        private const val EXTRA_IMAGEN = "news_imagen"
        private const val EXTRA_FUENTE = "news_fuente"
        private const val EXTRA_FECHA = "news_fecha"

        fun launch(
            context: Context,
            id: Int,
            titulo: String?,
            resumen: String?,
            imagenUrl: String?,
            fuente: String?,
            fecha: String?
        ) {
            val intent = Intent(context, NewsDetailActivity::class.java).apply {
                putExtra(EXTRA_ID, id)
                putExtra(EXTRA_TITULO, titulo)
                putExtra(EXTRA_RESUMEN, resumen)
                putExtra(EXTRA_IMAGEN, imagenUrl)
                putExtra(EXTRA_FUENTE, fuente)
                putExtra(EXTRA_FECHA, fecha)
            }
            context.startActivity(intent)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityNewsDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        session = SessionManager(this)

        val newsId = intent.getIntExtra(EXTRA_ID, -1)
        val titulo = intent.getStringExtra(EXTRA_TITULO)
        val resumen = intent.getStringExtra(EXTRA_RESUMEN)
        val imagenUrl = intent.getStringExtra(EXTRA_IMAGEN)
        val fuente = intent.getStringExtra(EXTRA_FUENTE)
        val fecha = intent.getStringExtra(EXTRA_FECHA)

        // Populate with extras first for instant display
        binding.tvDetailTitulo.text = titulo ?: "Noticia"
        binding.tvDetailFuente.text = "// ${(fuente ?: "FUENTE").uppercase()}"
        binding.tvDetailFecha.text = fecha ?: ""
        binding.tvDetailContenido.text = resumen ?: ""

        if (!imagenUrl.isNullOrEmpty()) {
            Glide.with(this)
                .load(resolveImageUrl(imagenUrl))
                .placeholder(R.drawable.ic_launcher_foreground)
                .error(R.drawable.ic_launcher_foreground)
                .centerCrop()
                .into(binding.ivDetailImage)
        }

        binding.btnBack.setOnClickListener { finish() }

        // Load full detail from API
        if (newsId != -1) {
            loadDetail(newsId)
        }
    }

    private fun loadDetail(id: Int) {
        binding.progressDetail.visible()
        lifecycleScope.launch {
            try {
                val token = session.getBearerToken()
                val response = RetrofitClient.api.getNewsDetail(token, id)
                binding.progressDetail.gone()

                if (response.isSuccessful) {
                    val news = response.body()?.data
                    news?.let {
                        binding.tvDetailTitulo.text = it.titulo ?: "Noticia"
                        binding.tvDetailFuente.text = "// ${(it.fuente ?: "FUENTE").uppercase()}"
                        binding.tvDetailFecha.text = it.fecha ?: ""

                        // Render HTML content
                        val contenido = it.contenido ?: it.resumen ?: ""
                        val spanned = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                            Html.fromHtml(contenido, Html.FROM_HTML_MODE_COMPACT)
                        } else {
                            @Suppress("DEPRECATION")
                            Html.fromHtml(contenido)
                        }
                        binding.tvDetailContenido.text = spanned
                        binding.tvDetailContenido.movementMethod = LinkMovementMethod.getInstance()

                        val imgUrl = it.imagenUrl
                        if (!imgUrl.isNullOrEmpty()) {
                            Glide.with(this@NewsDetailActivity)
                                .load(resolveImageUrl(imgUrl))
                                .placeholder(R.drawable.ic_launcher_foreground)
                                .error(R.drawable.ic_launcher_foreground)
                                .centerCrop()
                                .into(binding.ivDetailImage)
                        }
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
}
