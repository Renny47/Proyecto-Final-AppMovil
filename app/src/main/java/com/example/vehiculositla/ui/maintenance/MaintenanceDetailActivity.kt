package com.example.vehiculositla.ui.maintenance
import com.example.vehiculositla.utils.resolveImageUrl

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.vehiculositla.R
import com.example.vehiculositla.data.api.RetrofitClient
import com.example.vehiculositla.data.local.SessionManager
import com.example.vehiculositla.databinding.ActivityMaintenanceDetailBinding
import com.example.vehiculositla.utils.formatMoney
import com.example.vehiculositla.utils.gone
import com.example.vehiculositla.utils.toast
import com.example.vehiculositla.utils.visible
import kotlinx.coroutines.launch
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

class MaintenanceDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMaintenanceDetailBinding
    private lateinit var session: SessionManager

    companion object {
        private const val EXTRA_ID = "maintenance_id"

        fun launch(context: Context, maintenanceId: Int) {
            context.startActivity(
                Intent(context, MaintenanceDetailActivity::class.java)
                    .putExtra(EXTRA_ID, maintenanceId)
            )
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMaintenanceDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        session = SessionManager(this)
        val id = intent.getIntExtra(EXTRA_ID, -1)

        binding.btnBack.setOnClickListener { finish() }

        if (id == -1) {
            toast("No encontrado")
            finish()
            return
        }

        loadDetail(id)
    }

    private fun loadDetail(id: Int) {
        binding.progressDetail.visible()

        lifecycleScope.launch {
            try {
                val token = session.getBearerToken()
                val response = RetrofitClient.api.getMaintenanceDetail(token, id)
                binding.progressDetail.gone()

                if (response.isSuccessful) {
                    val m = response.body()?.data ?: return@launch
                    binding.tvTipo.text = m.tipo?.uppercase() ?: "---"
                    binding.tvCosto.text = formatMoney(m.costo)
                    binding.tvPiezas.text = m.piezas?.takeIf { it.isNotBlank() } ?: "Sin piezas registradas"
                    binding.tvFecha.text = m.fecha ?: "---"

                    val fotos = m.fotos ?: emptyList()
                    if (fotos.isNotEmpty()) {
                        val adapter = FotosAdapter(fotos)
                        binding.rvFotos.apply {
                            layoutManager = LinearLayoutManager(
                                this@MaintenanceDetailActivity,
                                LinearLayoutManager.HORIZONTAL,
                                false
                            )
                            this.adapter = adapter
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

    inner class FotosAdapter(private val fotos: List<String>) :
        RecyclerView.Adapter<FotosAdapter.FotoVH>() {

        inner class FotoVH(val iv: ImageView) : RecyclerView.ViewHolder(iv)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FotoVH {
            val dp120 = (120 * resources.displayMetrics.density).toInt()
            val iv = ImageView(parent.context).apply {
                layoutParams = ViewGroup.MarginLayoutParams(dp120, dp120).also {
                    it.marginEnd = (8 * resources.displayMetrics.density).toInt()
                }
                scaleType = ImageView.ScaleType.CENTER_CROP
            }
            return FotoVH(iv)
        }

        override fun onBindViewHolder(holder: FotoVH, position: Int) {
            val fotoUrl = fotos[position]
            val encoded = try {
                URLEncoder.encode(fotoUrl, StandardCharsets.UTF_8.name())
            } catch (e: Exception) { fotoUrl }
            Glide.with(holder.iv.context)
                .load(resolveImageUrl(encoded))
                .placeholder(R.drawable.ic_launcher_foreground)
                .error(R.drawable.ic_launcher_foreground)
                .centerCrop()
                .into(holder.iv)
        }

        override fun getItemCount() = fotos.size
    }
}
