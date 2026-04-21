package com.example.vehiculositla.ui.fuel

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
import com.google.android.material.tabs.TabLayout
import com.example.vehiculositla.data.api.RetrofitClient
import com.example.vehiculositla.data.local.SessionManager
import com.example.vehiculositla.data.models.FuelRecord
import com.example.vehiculositla.databinding.ActivityFuelBinding
import com.example.vehiculositla.databinding.ItemFuelBinding
import com.example.vehiculositla.utils.formatMoney
import com.example.vehiculositla.utils.gone
import com.example.vehiculositla.utils.toast
import com.example.vehiculositla.utils.visible
import kotlinx.coroutines.launch

class FuelActivity : AppCompatActivity() {

    private lateinit var binding: ActivityFuelBinding
    private lateinit var session: SessionManager
    private lateinit var adapter: FuelAdapter

    private var vehicleId: Int = -1
    private var currentTab = "combustible"

    companion object {
        private const val EXTRA_VEHICLE_ID = "vehicle_id"

        fun launch(context: Context, vehicleId: Int) {
            context.startActivity(
                Intent(context, FuelActivity::class.java)
                    .putExtra(EXTRA_VEHICLE_ID, vehicleId)
            )
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityFuelBinding.inflate(layoutInflater)
        setContentView(binding.root)

        session = SessionManager(this)
        vehicleId = intent.getIntExtra(EXTRA_VEHICLE_ID, -1)

        setupRecycler()
        setupTabs()
        setupListeners()
        loadFuelRecords()
    }

    private fun setupRecycler() {
        adapter = FuelAdapter()
        binding.rvFuel.apply {
            layoutManager = LinearLayoutManager(this@FuelActivity)
            adapter = this@FuelActivity.adapter
        }
    }

    private fun setupTabs() {
        binding.tabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                currentTab = if (tab?.position == 0) "combustible" else "aceite"
                loadFuelRecords()
            }
            override fun onTabUnselected(tab: TabLayout.Tab?) {}
            override fun onTabReselected(tab: TabLayout.Tab?) {}
        })
    }

    private fun setupListeners() {
        binding.btnBack.setOnClickListener { finish() }
        binding.btnAdd.setOnClickListener {
            AddFuelActivity.launch(this, vehicleId)
        }
    }

    override fun onResume() {
        super.onResume()
        loadFuelRecords()
    }

    private fun loadFuelRecords() {
        if (vehicleId == -1) return
        binding.progressFuel.visible()
        binding.rvFuel.gone()
        binding.layoutEmpty.gone()

        lifecycleScope.launch {
            try {
                val token = session.getBearerToken()
                val response = RetrofitClient.api.getFuelRecords(token, vehicleId, currentTab)
                binding.progressFuel.gone()

                if (response.isSuccessful) {
                    val list = response.body()?.data ?: emptyList()
                    if (list.isEmpty()) {
                        binding.layoutEmpty.visible()
                    } else {
                        binding.rvFuel.visible()
                        adapter.submitList(list)
                    }
                } else {
                    toast("Error al cargar registros")
                    binding.layoutEmpty.visible()
                }
            } catch (e: Exception) {
                binding.progressFuel.gone()
                toast("Sin conexión")
                binding.layoutEmpty.visible()
            }
        }
    }
}

class FuelAdapter : ListAdapter<FuelRecord, FuelAdapter.VH>(DIFF) {

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<FuelRecord>() {
            override fun areItemsTheSame(a: FuelRecord, b: FuelRecord) = a.id == b.id
            override fun areContentsTheSame(a: FuelRecord, b: FuelRecord) = a == b
        }
    }

    inner class VH(val binding: ItemFuelBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        return VH(ItemFuelBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val r = getItem(position)
        with(holder.binding) {
            tvTipo.text = r.tipo?.uppercase() ?: "---"
            tvMonto.text = formatMoney(r.monto)
            tvCantidad.text = "${r.cantidad ?: 0.0} ${r.unidad ?: ""}"
            tvFecha.text = r.fecha ?: "---"
        }
    }
}
