package com.example.vehiculositla.ui.vehicles
import com.example.vehiculositla.utils.resolveImageUrl

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.example.vehiculositla.R
import com.example.vehiculositla.data.api.RetrofitClient
import com.example.vehiculositla.data.local.SessionManager
import com.example.vehiculositla.databinding.ActivityVehicleDetailBinding
import com.example.vehiculositla.ui.expenses.ExpensesActivity
import com.example.vehiculositla.ui.fuel.FuelActivity
import com.example.vehiculositla.ui.maintenance.MaintenanceActivity
import com.example.vehiculositla.ui.tires.TiresActivity
import com.example.vehiculositla.utils.formatMoney
import com.example.vehiculositla.utils.toast
import kotlinx.coroutines.launch

class VehicleDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityVehicleDetailBinding
    private lateinit var session: SessionManager

    private var vehicleId: Int = -1

    companion object {
        private const val EXTRA_VEHICLE_ID = "vehicle_id"

        fun launch(context: Context, vehicleId: Int) {
            context.startActivity(
                Intent(context, VehicleDetailActivity::class.java)
                    .putExtra(EXTRA_VEHICLE_ID, vehicleId)
            )
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityVehicleDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        session = SessionManager(this)
        vehicleId = intent.getIntExtra(EXTRA_VEHICLE_ID, -1)

        if (vehicleId == -1) {
            toast("Vehículo no encontrado")
            finish()
            return
        }

        setupButtons()
        loadVehicleDetail()
    }

    private fun setupButtons() {
        binding.btnBack.setOnClickListener { finish() }

        binding.btnMantenimientos.setOnClickListener {
            MaintenanceActivity.launch(this, vehicleId)
        }

        binding.btnCombustible.setOnClickListener {
            FuelActivity.launch(this, vehicleId)
        }

        binding.btnGomas.setOnClickListener {
            TiresActivity.launch(this, vehicleId)
        }

        binding.btnGastos.setOnClickListener {
            ExpensesActivity.launch(this, vehicleId)
        }
    }

    private fun loadVehicleDetail() {
        lifecycleScope.launch {
            try {
                val token = session.getBearerToken()
                val response = RetrofitClient.api.getVehicleDetail(token, vehicleId)

                if (response.isSuccessful) {
                    val detail = response.body()?.data ?: return@launch
                    val name = "${detail.marca ?: ""} ${detail.modelo ?: ""}".trim()
                    binding.tvVehicleName.text = name.ifEmpty { "VEHÍCULO" }
                    binding.tvPlaca.text = detail.placa ?: "---"
                    binding.tvAnio.text = detail.anio?.toString() ?: "---"
                    binding.tvRuedas.text = "${detail.cantidadRuedas ?: 4} ruedas"

                    val fotoUrl = detail.fotoUrl
                    if (!fotoUrl.isNullOrEmpty()) {
                        Glide.with(this@VehicleDetailActivity)
                            .load(resolveImageUrl(fotoUrl))
                            .placeholder(R.drawable.ic_launcher_foreground)
                            .error(R.drawable.ic_launcher_foreground)
                            .centerCrop()
                            .into(binding.ivVehiclePhoto)
                    }

                    val resumen = detail.resumen
                    binding.tvTotalMantenimientos.text = formatMoney(resumen?.totalMantenimientos)
                    binding.tvTotalCombustible.text = formatMoney(resumen?.totalCombustible)
                    binding.tvTotalGastos.text = formatMoney(resumen?.totalGastos)
                    binding.tvTotalIngresos.text = formatMoney(resumen?.totalIngresos)
                    binding.tvTotalInvertido.text = formatMoney(resumen?.totalInvertido)

                    val balance = resumen?.balance ?: 0.0
                    binding.tvBalance.text = formatMoney(balance)
                    binding.tvBalance.setTextColor(
                        ContextCompat.getColor(
                            this@VehicleDetailActivity,
                            if (balance >= 0) R.color.success else R.color.error
                        )
                    )

                    loadTiresSummary()
                } else {
                    toast("Error al cargar vehículo")
                }
            } catch (e: Exception) {
                toast("Sin conexión")
            }
        }
    }

    private fun loadTiresSummary() {
        lifecycleScope.launch {
            try {
                val token = session.getBearerToken()
                val response = RetrofitClient.api.getTires(token, vehicleId)
                if (response.isSuccessful) {
                    val tires = response.body()?.data?.gomas ?: emptyList()
                    val malaCount = tires.count { it.estado?.lowercase() == "mala" }
                    val regularCount = tires.count { it.estado?.lowercase() == "regular" }

                    when {
                        malaCount > 0 -> {
                            binding.tvTireStatus.text = if (malaCount == 1) "1 GOMA EN MAL ESTADO" else "$malaCount GOMAS EN MAL ESTADO"
                            binding.tvTireStatus.setTextColor(ContextCompat.getColor(this@VehicleDetailActivity, R.color.error))
                        }
                        regularCount > 0 -> {
                            binding.tvTireStatus.text = if (regularCount == 1) "1 GOMA DESGASTADA" else "$regularCount GOMAS DESGASTADAS"
                            binding.tvTireStatus.setTextColor(ContextCompat.getColor(this@VehicleDetailActivity, R.color.warning))
                        }
                        tires.isEmpty() -> {
                            binding.tvTireStatus.text = "SIN REGISTROS"
                            binding.tvTireStatus.setTextColor(ContextCompat.getColor(this@VehicleDetailActivity, R.color.text_secondary))
                        }
                        else -> {
                            binding.tvTireStatus.text = "ESTADO ÓPTIMO"
                            binding.tvTireStatus.setTextColor(ContextCompat.getColor(this@VehicleDetailActivity, R.color.success))
                        }
                    }
                } else {
                    binding.tvTireStatus.text = "ERROR"
                }
            } catch (e: Exception) {
                binding.tvTireStatus.text = "---"
            }
        }
    }
}
