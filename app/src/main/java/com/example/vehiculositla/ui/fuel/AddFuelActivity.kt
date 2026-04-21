package com.example.vehiculositla.ui.fuel

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.vehiculositla.data.api.RetrofitClient
import com.example.vehiculositla.data.local.SessionManager
import com.example.vehiculositla.data.models.FuelRequest
import com.example.vehiculositla.databinding.ActivityAddFuelBinding
import com.example.vehiculositla.utils.gone
import com.example.vehiculositla.utils.toast
import com.example.vehiculositla.utils.toJson
import com.example.vehiculositla.utils.visible
import kotlinx.coroutines.launch

class AddFuelActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddFuelBinding
    private lateinit var session: SessionManager

    private var vehicleId: Int = -1

    companion object {
        private const val EXTRA_VEHICLE_ID = "vehicle_id"

        fun launch(context: Context, vehicleId: Int) {
            context.startActivity(
                Intent(context, AddFuelActivity::class.java)
                    .putExtra(EXTRA_VEHICLE_ID, vehicleId)
            )
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddFuelBinding.inflate(layoutInflater)
        setContentView(binding.root)

        session = SessionManager(this)
        vehicleId = intent.getIntExtra(EXTRA_VEHICLE_ID, -1)

        setupSpinner()
        setupListeners()
    }

    private fun setupSpinner() {
        val unidades = listOf("Litros", "Galones", "Cuartos")
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, unidades)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerUnidad.adapter = adapter
    }

    private fun setupListeners() {
        binding.btnBack.setOnClickListener { finish() }
        binding.btnGuardar.setOnClickListener { submit() }
    }

    private fun submit() {
        val tipo = if (binding.rbCombustible.isChecked) "combustible" else "aceite"
        val cantidadStr = binding.etCantidad.text?.toString()?.trim() ?: ""
        val montoStr = binding.etMonto.text?.toString()?.trim() ?: ""
        val unidad = binding.spinnerUnidad.selectedItem.toString()

        if (cantidadStr.isEmpty() || montoStr.isEmpty()) {
            toast("Completa todos los campos")
            return
        }

        val cantidad = cantidadStr.toDoubleOrNull() ?: run {
            toast("Cantidad inválida")
            return
        }
        val monto = montoStr.toDoubleOrNull() ?: run {
            toast("Monto inválido")
            return
        }

        val request = FuelRequest(
            vehiculoId = vehicleId,
            tipo = tipo,
            cantidad = cantidad,
            unidad = unidad,
            monto = monto
        )

        binding.progressSave.visible()
        binding.btnGuardar.isEnabled = false

        lifecycleScope.launch {
            try {
                val token = session.getBearerToken()
                val response = RetrofitClient.api.createFuelRecord(token, request.toJson())
                binding.progressSave.gone()
                binding.btnGuardar.isEnabled = true

                if (response.isSuccessful) {
                    toast("Registro guardado")
                    setResult(Activity.RESULT_OK)
                    finish()
                } else {
                    toast("Error al guardar")
                }
            } catch (e: Exception) {
                binding.progressSave.gone()
                binding.btnGuardar.isEnabled = true
                toast("Sin conexión")
            }
        }
    }
}
