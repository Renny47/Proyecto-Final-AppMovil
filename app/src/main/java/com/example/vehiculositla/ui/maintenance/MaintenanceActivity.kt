package com.example.vehiculositla.ui.maintenance

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.vehiculositla.data.api.RetrofitClient
import com.example.vehiculositla.data.local.SessionManager
import com.example.vehiculositla.data.models.Maintenance
import com.example.vehiculositla.databinding.ActivityMaintenanceBinding
import com.example.vehiculositla.databinding.ItemMaintenanceBinding
import com.example.vehiculositla.utils.formatMoney
import com.example.vehiculositla.utils.gone
import com.example.vehiculositla.utils.toast
import com.example.vehiculositla.utils.visible
import kotlinx.coroutines.launch

class MaintenanceActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMaintenanceBinding
    private lateinit var session: SessionManager
    private lateinit var adapter: MaintenanceAdapter

    private var vehicleId: Int = -1

    companion object {
        private const val EXTRA_VEHICLE_ID = "vehicle_id"

        fun launch(context: Context, vehicleId: Int) {
            context.startActivity(
                Intent(context, MaintenanceActivity::class.java)
                    .putExtra(EXTRA_VEHICLE_ID, vehicleId)
            )
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMaintenanceBinding.inflate(layoutInflater)
        setContentView(binding.root)

        session = SessionManager(this)
        vehicleId = intent.getIntExtra(EXTRA_VEHICLE_ID, -1)

        setupRecycler()
        setupListeners()
        loadMaintenances()
    }

    private fun setupRecycler() {
        adapter = MaintenanceAdapter { maintenance ->
            maintenance.id?.let { MaintenanceDetailActivity.launch(this, it) }
        }
        binding.rvMaintenances.apply {
            layoutManager = LinearLayoutManager(this@MaintenanceActivity)
            adapter = this@MaintenanceActivity.adapter
        }
    }

    private fun setupListeners() {
        binding.btnBack.setOnClickListener { finish() }
        binding.btnAdd.setOnClickListener {
            AddMaintenanceActivity.launch(this, vehicleId)
        }
    }

    override fun onResume() {
        super.onResume()
        loadMaintenances()
    }

    private fun loadMaintenances() {
        if (vehicleId == -1) return
        binding.progressMaint.visible()
        binding.rvMaintenances.gone()
        binding.layoutEmpty.gone()

        lifecycleScope.launch {
            try {
                val token = session.getBearerToken()
                val response = RetrofitClient.api.getMaintenances(token, vehicleId)
                binding.progressMaint.gone()

                if (response.isSuccessful) {
                    val list = response.body()?.data ?: emptyList()
                    if (list.isEmpty()) {
                        binding.layoutEmpty.visible()
                    } else {
                        binding.rvMaintenances.visible()
                        adapter.submitList(list)
                    }
                } else {
                    toast("Error al cargar mantenimientos")
                    binding.layoutEmpty.visible()
                }
            } catch (e: Exception) {
                binding.progressMaint.gone()
                toast("Sin conexión")
                binding.layoutEmpty.visible()
            }
        }
    }
}

class MaintenanceAdapter(
    private val onClick: (Maintenance) -> Unit
) : ListAdapter<Maintenance, MaintenanceAdapter.VH>(DIFF) {

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<Maintenance>() {
            override fun areItemsTheSame(a: Maintenance, b: Maintenance) = a.id == b.id
            override fun areContentsTheSame(a: Maintenance, b: Maintenance) = a == b
        }
    }

    inner class VH(val binding: ItemMaintenanceBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        return VH(ItemMaintenanceBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val m = getItem(position)
        with(holder.binding) {
            tvTipo.text = m.tipo?.uppercase() ?: "---"
            tvCosto.text = formatMoney(m.costo)
            tvPiezas.text = m.piezas?.takeIf { it.isNotBlank() } ?: "Sin piezas registradas"
            tvFecha.text = m.fecha ?: "---"
            val count = m.fotos?.size ?: 0
            tvFotosCount.text = "$count foto${if (count != 1) "s" else ""}"
            root.setOnClickListener { onClick(m) }
        }
    }
}
