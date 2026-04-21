package com.example.vehiculositla.ui.forum

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.vehiculositla.data.api.RetrofitClient
import com.example.vehiculositla.data.local.SessionManager
import com.example.vehiculositla.data.models.ForumTopicRequest
import com.example.vehiculositla.data.models.Vehicle
import com.example.vehiculositla.databinding.ActivityCreateTopicBinding
import com.example.vehiculositla.utils.gone
import com.example.vehiculositla.utils.toast
import com.example.vehiculositla.utils.toJson
import com.example.vehiculositla.utils.visible
import kotlinx.coroutines.launch

class CreateTopicActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCreateTopicBinding
    private lateinit var session: SessionManager
    private var vehicles: List<Vehicle> = emptyList()

    companion object {
        fun launch(context: Context) =
            context.startActivity(Intent(context, CreateTopicActivity::class.java))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCreateTopicBinding.inflate(layoutInflater)
        setContentView(binding.root)

        session = SessionManager(this)
        binding.btnBack.setOnClickListener { finish() }
        binding.btnPublish.setOnClickListener { publish() }

        loadVehicles()
    }

    private fun loadVehicles() {
        lifecycleScope.launch {
            try {
                val response = RetrofitClient.api.getVehicles(session.getBearerToken())
                if (response.isSuccessful) {
                    val all = response.body()?.data ?: emptyList()
                    vehicles = all.filter { !it.fotoUrl.isNullOrEmpty() }
                    if (vehicles.isEmpty()) {
                        binding.spinnerVehicle.isEnabled = false
                        binding.btnPublish.isEnabled = false
                        toast("Tus vehículos no tienen foto — agrega una foto primero")
                        return@launch
                    }
                    val names = vehicles.map { "${it.marca} ${it.modelo} — ${it.placa}" }
                    val adapter = ArrayAdapter(
                        this@CreateTopicActivity,
                        android.R.layout.simple_spinner_item,
                        names
                    ).apply { setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item) }
                    binding.spinnerVehicle.adapter = adapter
                } else {
                    toast("No se pudieron cargar los vehículos")
                }
            } catch (e: Exception) {
                toast("Error de conexión")
            }
        }
    }

    private fun publish() {
        val titulo = binding.etTitulo.text?.toString()?.trim() ?: ""
        val descripcion = binding.etDescripcion.text?.toString()?.trim() ?: ""
        val vehicleIndex = binding.spinnerVehicle.selectedItemPosition

        if (titulo.isEmpty() || descripcion.isEmpty()) {
            toast("Completa todos los campos")
            return
        }
        if (vehicles.isEmpty() || vehicleIndex < 0) {
            toast("Selecciona un vehículo")
            return
        }

        val vehiculoId = vehicles[vehicleIndex].id ?: return

        binding.progressPublish.visible()
        binding.btnPublish.isEnabled = false

        lifecycleScope.launch {
            try {
                val body = ForumTopicRequest(vehiculoId, titulo, descripcion).toJson()
                val response = RetrofitClient.api.createForumTopic(session.getBearerToken(), body)
                if (response.isSuccessful) {
                    toast("Tema publicado")
                    setResult(RESULT_OK)
                    finish()
                } else {
                    toast("Error: asegúrate de que el vehículo tiene foto")
                }
            } catch (e: Exception) {
                toast("Sin conexión")
            } finally {
                binding.progressPublish.gone()
                binding.btnPublish.isEnabled = true
            }
        }
    }
}
