package com.example.vehiculositla.ui.expenses

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.vehiculositla.data.api.RetrofitClient
import com.example.vehiculositla.data.local.SessionManager
import com.example.vehiculositla.data.models.IncomeRequest
import com.example.vehiculositla.databinding.ActivityAddIncomeBinding
import com.example.vehiculositla.utils.gone
import com.example.vehiculositla.utils.toast
import com.example.vehiculositla.utils.toJson
import com.example.vehiculositla.utils.visible
import kotlinx.coroutines.launch

class AddIncomeActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddIncomeBinding
    private lateinit var session: SessionManager

    private var vehicleId: Int = -1

    companion object {
        private const val EXTRA_VEHICLE_ID = "vehicle_id"

        fun launch(context: Context, vehicleId: Int) {
            context.startActivity(
                Intent(context, AddIncomeActivity::class.java)
                    .putExtra(EXTRA_VEHICLE_ID, vehicleId)
            )
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddIncomeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        session = SessionManager(this)
        vehicleId = intent.getIntExtra(EXTRA_VEHICLE_ID, -1)

        setupListeners()
    }

    private fun setupListeners() {
        binding.btnBack.setOnClickListener { finish() }
        binding.btnGuardar.setOnClickListener { submit() }
    }

    private fun submit() {
        val concepto = binding.etConcepto.text?.toString()?.trim() ?: ""
        val montoStr = binding.etMonto.text?.toString()?.trim() ?: ""

        if (concepto.isEmpty() || montoStr.isEmpty()) {
            toast("Completa todos los campos")
            return
        }

        val monto = montoStr.toDoubleOrNull() ?: run {
            toast("Monto inválido")
            return
        }

        val request = IncomeRequest(
            vehiculoId = vehicleId,
            monto = monto,
            concepto = concepto
        )

        binding.progressSave.visible()
        binding.btnGuardar.isEnabled = false

        lifecycleScope.launch {
            try {
                val token = session.getBearerToken()
                val response = RetrofitClient.api.createIncome(token, request.toJson())
                binding.progressSave.gone()
                binding.btnGuardar.isEnabled = true

                if (response.isSuccessful) {
                    toast("Ingreso guardado")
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
