package com.example.vehiculositla.ui.vehicles

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.vehiculositla.data.api.RetrofitClient
import com.example.vehiculositla.data.local.SessionManager
import com.example.vehiculositla.data.models.VehicleRequest
import com.example.vehiculositla.databinding.ActivityAddVehicleBinding
import com.example.vehiculositla.utils.gone
import com.example.vehiculositla.utils.toast
import com.example.vehiculositla.utils.toJson
import com.example.vehiculositla.utils.visible
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File
import java.io.FileOutputStream

class AddVehicleActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddVehicleBinding
    private lateinit var session: SessionManager

    private var selectedImageUri: Uri? = null

    private val pickImage = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            selectedImageUri = uri
            binding.ivPhoto.setImageURI(uri)
            binding.ivPhoto.visible()
            binding.layoutPhotoPlaceholder.gone()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddVehicleBinding.inflate(layoutInflater)
        setContentView(binding.root)

        session = SessionManager(this)

        setupSpinner()
        setupListeners()
    }

    private fun setupSpinner() {
        val ruedas = listOf("4", "6", "8", "10", "12", "18")
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, ruedas)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerRuedas.adapter = adapter
    }

    private fun setupListeners() {
        binding.btnBack.setOnClickListener { finish() }
        binding.btnSelectPhoto.setOnClickListener { pickImage.launch("image/*") }
        binding.btnGuardar.setOnClickListener { submitVehicle() }
    }

    private fun submitVehicle() {
        val placa = binding.etPlaca.text?.toString()?.trim() ?: ""
        val chasis = binding.etChasis.text?.toString()?.trim() ?: ""
        val marca = binding.etMarca.text?.toString()?.trim() ?: ""
        val modelo = binding.etModelo.text?.toString()?.trim() ?: ""
        val anioStr = binding.etAnio.text?.toString()?.trim() ?: ""

        if (placa.isEmpty() || chasis.isEmpty() || marca.isEmpty() || modelo.isEmpty() || anioStr.isEmpty()) {
            toast("Completa los campos obligatorios")
            return
        }

        val anio = anioStr.toIntOrNull() ?: run {
            toast("Año inválido")
            return
        }

        val cantidadRuedas = binding.spinnerRuedas.selectedItem.toString().toInt()

        val request = VehicleRequest(
            placa = placa,
            chasis = chasis,
            marca = marca,
            modelo = modelo,
            anio = anio,
            cantidadRuedas = cantidadRuedas
        )

        binding.progressSave.visible()
        binding.btnGuardar.isEnabled = false

        lifecycleScope.launch {
            try {
                val token = session.getBearerToken()
                val dataxBody = request.toJson().toRequestBody(null)

                val fotoPart = selectedImageUri?.let { uri ->
                    val file = uriToFile(uri) ?: return@let null
                    val reqBody = file.asRequestBody("image/*".toMediaTypeOrNull())
                    MultipartBody.Part.createFormData("foto", file.name, reqBody)
                }

                val response = RetrofitClient.api.createVehicle(token, dataxBody, fotoPart)
                binding.progressSave.gone()
                binding.btnGuardar.isEnabled = true

                if (response.isSuccessful) {
                    toast("Vehículo guardado")
                    setResult(Activity.RESULT_OK)
                    finish()
                } else {
                    val errBody = try { response.errorBody()?.string() } catch (ex: Exception) { null }
                    val code = response.code()
                    when {
                        errBody?.contains("placa") == true -> toast("La placa ya existe")
                        code == 401 -> toast("Sesión expirada, inicia sesión de nuevo")
                        else -> toast("Error $code al guardar vehículo")
                    }
                }
            } catch (e: Exception) {
                binding.progressSave.gone()
                binding.btnGuardar.isEnabled = true
                toast("Sin conexión")
            }
        }
    }

    private fun uriToFile(uri: Uri): File? {
        return try {
            val inputStream = contentResolver.openInputStream(uri) ?: return null
            val file = File(cacheDir, "vehicle_photo_${System.currentTimeMillis()}.jpg")
            FileOutputStream(file).use { out -> inputStream.copyTo(out) }
            file
        } catch (e: Exception) {
            null
        }
    }
}
