package com.example.vehiculositla.ui.tires

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.LinearLayout
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.vehiculositla.R
import com.example.vehiculositla.data.api.RetrofitClient
import com.example.vehiculositla.data.local.SessionManager
import com.example.vehiculositla.data.models.PunctureRequest
import com.example.vehiculositla.data.models.Tire
import com.example.vehiculositla.data.models.TireUpdateRequest
import com.example.vehiculositla.databinding.ActivityTiresBinding
import com.example.vehiculositla.databinding.ItemTireBinding
import com.example.vehiculositla.utils.gone
import com.example.vehiculositla.utils.toast
import com.example.vehiculositla.utils.toJson
import com.example.vehiculositla.utils.visible
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class TiresActivity : AppCompatActivity() {

    private lateinit var binding: ActivityTiresBinding
    private lateinit var session: SessionManager
    private lateinit var adapter: TireAdapter

    private var vehicleId: Int = -1

    companion object {
        private const val EXTRA_VEHICLE_ID = "vehicle_id"

        fun launch(context: Context, vehicleId: Int) {
            context.startActivity(
                Intent(context, TiresActivity::class.java)
                    .putExtra(EXTRA_VEHICLE_ID, vehicleId)
            )
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTiresBinding.inflate(layoutInflater)
        setContentView(binding.root)

        session = SessionManager(this)
        vehicleId = intent.getIntExtra(EXTRA_VEHICLE_ID, -1)

        setupRecycler()
        binding.btnBack.setOnClickListener { finish() }
        loadTires()
    }

    private fun setupRecycler() {
        adapter = TireAdapter(
            onActualizar = { tire -> showUpdateEstadoDialog(tire) },
            onPinchazo = { tire -> showPinchazoBDialog(tire) }
        )
        binding.rvTires.apply {
            layoutManager = LinearLayoutManager(this@TiresActivity)
            adapter = this@TiresActivity.adapter
        }
    }

    private fun loadTires() {
        if (vehicleId == -1) return
        binding.progressTires.visible()

        lifecycleScope.launch {
            try {
                val token = session.getBearerToken()
                val response = RetrofitClient.api.getTires(token, vehicleId)
                binding.progressTires.gone()

                if (response.isSuccessful) {
                    val body = response.body()?.data
                    val tires = body?.gomas ?: emptyList()
                    adapter.submitList(tires)
                    buildDiagram(tires)
                    binding.cardDiagram.visible()
                } else {
                    toast("Error al cargar gomas")
                }
            } catch (e: Exception) {
                binding.progressTires.gone()
                toast("Sin conexión")
            }
        }
    }

    private fun buildDiagram(tires: List<Tire>) {
        binding.layoutDiagram.removeAllViews()
        val dp = resources.displayMetrics.density
        val size = (40 * dp).toInt()
        val margin = (6 * dp).toInt()

        val grouped = tires.groupBy { it.eje ?: 0 }.toSortedMap()
        grouped.forEach { (eje, axisTires) ->
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = android.view.Gravity.CENTER
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).also { it.bottomMargin = margin }
            }

            axisTires.forEach { tire ->
                val colorRes = estadoColorRes(tire.estado)
                val box = View(this).apply {
                    layoutParams = LinearLayout.LayoutParams(size, size).also {
                        it.marginEnd = margin
                    }
                    setBackgroundColor(ContextCompat.getColor(this@TiresActivity, colorRes))
                }
                row.addView(box)
            }
            binding.layoutDiagram.addView(row)
        }
    }

    private fun estadoColorRes(estado: String?): Int = when (estado?.lowercase()) {
        "buena" -> R.color.tire_buena
        "regular" -> R.color.tire_regular
        "mala" -> R.color.tire_mala
        "reemplazada" -> R.color.tire_reemplazada
        else -> R.color.border
    }

    private fun showUpdateEstadoDialog(tire: Tire) {
        val estados = arrayOf("buena", "regular", "mala", "reemplazada")
        AlertDialog.Builder(this)
            .setTitle("Actualizar Estado — Goma (${tire.posicion})")
            .setItems(estados) { _, which ->
                updateTireEstado(tire, estados[which])
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun updateTireEstado(tire: Tire, nuevoEstado: String) {
        val id = tire.id ?: return
        lifecycleScope.launch {
            try {
                val token = session.getBearerToken()
                val request = TireUpdateRequest(gomaId = id, estado = nuevoEstado)
                val response = RetrofitClient.api.updateTire(token, request.toJson())
                if (response.isSuccessful) {
                    toast("Estado actualizado")
                    loadTires()
                } else {
                    toast("Error al actualizar")
                }
            } catch (e: Exception) {
                toast("Sin conexión")
            }
        }
    }

    private fun showPinchazoBDialog(tire: Tire) {
        val id = tire.id ?: return
        val etDesc = EditText(this).apply {
            hint = "Descripción del pinchazo"
            setTextColor(ContextCompat.getColor(this@TiresActivity, R.color.text_primary))
            setHintTextColor(ContextCompat.getColor(this@TiresActivity, R.color.text_hint))
        }
        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 16, 48, 8)
            addView(etDesc)
        }
        AlertDialog.Builder(this)
            .setTitle("Registrar Pinchazo — Goma (${tire.posicion})")
            .setView(container)
            .setPositiveButton("Registrar") { _, _ ->
                val desc = etDesc.text.toString().trim()
                registerPuncture(id, desc)
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun registerPuncture(gomaId: Int, descripcion: String) {
        val fecha = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        lifecycleScope.launch {
            try {
                val token = session.getBearerToken()
                val request = PunctureRequest(gomaId = gomaId, descripcion = descripcion, fecha = fecha)
                val response = RetrofitClient.api.registerPuncture(token, request.toJson())
                if (response.isSuccessful) {
                    toast("Pinchazo registrado")
                    loadTires()
                } else {
                    toast("Error al registrar")
                }
            } catch (e: Exception) {
                toast("Sin conexión")
            }
        }
    }
}

class TireAdapter(
    private val onActualizar: (Tire) -> Unit,
    private val onPinchazo: (Tire) -> Unit
) : ListAdapter<Tire, TireAdapter.VH>(DIFF) {

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<Tire>() {
            override fun areItemsTheSame(a: Tire, b: Tire) = a.id == b.id
            override fun areContentsTheSame(a: Tire, b: Tire) = a == b
        }
    }

    inner class VH(val binding: ItemTireBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        return VH(ItemTireBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val tire = getItem(position)
        with(holder.binding) {
            tvPosicion.text = tire.posicion ?: "-"
            tvEje.text = if (tire.eje != null) "Eje ${tire.eje}" else "---"
            tvPinchazos.text = tire.totalPinchazos?.toString() ?: "0"

            val estado = tire.estado ?: "desconocido"
            tvEstado.text = estado.uppercase()

            val colorRes = when (estado.lowercase()) {
                "buena" -> R.color.tire_buena
                "regular" -> R.color.tire_regular
                "mala" -> R.color.tire_mala
                "reemplazada" -> R.color.tire_reemplazada
                else -> R.color.text_secondary
            }
            tvEstado.setTextColor(
                androidx.core.content.ContextCompat.getColor(root.context, colorRes)
            )

            btnActualizarEstado.setOnClickListener { onActualizar(tire) }
            btnPinchazo.setOnClickListener { onPinchazo(tire) }
        }
    }
}
