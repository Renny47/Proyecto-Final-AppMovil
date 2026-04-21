package com.example.vehiculositla.ui.expenses

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.vehiculositla.data.api.RetrofitClient
import com.example.vehiculositla.data.local.SessionManager
import com.example.vehiculositla.data.models.ExpenseCategory
import com.example.vehiculositla.data.models.ExpenseRequest
import com.example.vehiculositla.databinding.ActivityAddExpenseBinding
import com.example.vehiculositla.utils.gone
import com.example.vehiculositla.utils.toast
import com.example.vehiculositla.utils.toJson
import com.example.vehiculositla.utils.visible
import kotlinx.coroutines.launch

class AddExpenseActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddExpenseBinding
    private lateinit var session: SessionManager

    private var vehicleId: Int = -1
    private var categories: List<ExpenseCategory> = emptyList()
    private var selectedCategoryId: Int = -1

    companion object {
        private const val EXTRA_VEHICLE_ID = "vehicle_id"

        fun launch(context: Context, vehicleId: Int) {
            context.startActivity(
                Intent(context, AddExpenseActivity::class.java)
                    .putExtra(EXTRA_VEHICLE_ID, vehicleId)
            )
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddExpenseBinding.inflate(layoutInflater)
        setContentView(binding.root)

        session = SessionManager(this)
        vehicleId = intent.getIntExtra(EXTRA_VEHICLE_ID, -1)

        setupListeners()
        loadCategories()
    }

    private fun setupListeners() {
        binding.btnBack.setOnClickListener { finish() }
        binding.btnGuardar.setOnClickListener { submit() }

        binding.spinnerCategoria.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                if (position < categories.size) {
                    selectedCategoryId = categories[position].id ?: -1
                }
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }

    private fun loadCategories() {
        lifecycleScope.launch {
            try {
                val token = session.getBearerToken()
                val response = RetrofitClient.api.getExpenseCategories(token)
                if (response.isSuccessful) {
                    categories = response.body()?.data ?: emptyList()
                    val names = categories.map { it.nombre ?: "---" }
                    val adapter = ArrayAdapter(this@AddExpenseActivity, android.R.layout.simple_spinner_item, names)
                    adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                    binding.spinnerCategoria.adapter = adapter
                } else {
                    toast("Error al cargar categorías")
                }
            } catch (e: Exception) {
                toast("Sin conexión")
            }
        }
    }

    private fun submit() {
        val montoStr = binding.etMonto.text?.toString()?.trim() ?: ""
        val descripcion = binding.etDescripcion.text?.toString()?.trim() ?: ""

        if (montoStr.isEmpty() || selectedCategoryId == -1) {
            toast("Completa los campos obligatorios")
            return
        }

        val monto = montoStr.toDoubleOrNull() ?: run {
            toast("Monto inválido")
            return
        }

        val request = ExpenseRequest(
            vehiculoId = vehicleId,
            categoriaId = selectedCategoryId,
            monto = monto,
            descripcion = descripcion
        )

        binding.progressSave.visible()
        binding.btnGuardar.isEnabled = false

        lifecycleScope.launch {
            try {
                val token = session.getBearerToken()
                val response = RetrofitClient.api.createExpense(token, request.toJson())
                binding.progressSave.gone()
                binding.btnGuardar.isEnabled = true

                if (response.isSuccessful) {
                    toast("Gasto guardado")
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
