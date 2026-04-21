package com.example.vehiculositla.ui.maintenance

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.ImageView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.vehiculositla.data.api.RetrofitClient
import com.example.vehiculositla.data.local.SessionManager
import com.example.vehiculositla.data.models.MaintenanceRequest
import com.example.vehiculositla.databinding.ActivityAddMaintenanceBinding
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

import android.app.DatePickerDialog
import java.util.Calendar

class AddMaintenanceActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddMaintenanceBinding
    private lateinit var session: SessionManager

    private val selectedPhotos = mutableListOf<Uri>()
    private var vehicleId: Int = -1

    companion object {
        private const val EXTRA_VEHICLE_ID = "vehicle_id"

        fun launch(context: Context, vehicleId: Int) {
            context.startActivity(
                Intent(context, AddMaintenanceActivity::class.java)
                    .putExtra(EXTRA_VEHICLE_ID, vehicleId)
            )
        }
    }

    private val pickImage = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null && selectedPhotos.size < 5) {
            selectedPhotos.add(uri)
            addPhotoThumb(uri)
        } else if (selectedPhotos.size >= 5) {
            toast("Máximo 5 fotos")
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddMaintenanceBinding.inflate(layoutInflater)
        setContentView(binding.root)

        session = SessionManager(this)
        vehicleId = intent.getIntExtra(EXTRA_VEHICLE_ID, -1)

        setupSpinner()
        setupListeners()
    }

    private fun setupSpinner() {
        val tipos = listOf(
            "Cambio de aceite",
            "Filtros",
            "Frenos",
            "Gomas / Alineación",
            "Batería",
            "Suspensión",
            "Transmisión",
            "Motor",
            "Eléctrico",
            "Carrocería",
            "Lavado / Limpieza",
            "Otro"
        )
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, tipos)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerTipo.adapter = adapter
    }

    private fun setupListeners() {
        binding.btnBack.setOnClickListener { finish() }
        binding.btnAddPhoto.setOnClickListener { pickImage.launch("image/*") }
        binding.btnGuardar.setOnClickListener { submit() }

        binding.etFecha.setOnClickListener { showDatePicker() }
        binding.etFecha.isFocusable = false
        binding.etFecha.isClickable = true
    }

    private fun showDatePicker() {
        val cal = Calendar.getInstance()
        DatePickerDialog(
            this,
            { _, year, month, day ->
                val date = "%04d-%02d-%02d".format(year, month + 1, day)
                binding.etFecha.setText(date)
            },
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH),
            cal.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    private fun addPhotoThumb(uri: Uri) {
        val dp80 = (80 * resources.displayMetrics.density).toInt()
        val iv = ImageView(this).apply {
            layoutParams = android.widget.LinearLayout.LayoutParams(dp80, dp80).also {
                it.marginEnd = (8 * resources.displayMetrics.density).toInt()
            }
            scaleType = ImageView.ScaleType.CENTER_CROP
            setImageURI(uri)
        }
        binding.layoutPhotos.addView(iv, binding.layoutPhotos.childCount - 1)
    }

    private fun submit() {
        val tipo = binding.spinnerTipo.selectedItem.toString()
        val costoStr = binding.etCosto.text?.toString()?.trim() ?: ""
        val piezas = binding.etPiezas.text?.toString()?.trim()
        val fecha = binding.etFecha.text?.toString()?.trim()

        if (costoStr.isEmpty()) {
            toast("Ingresa el costo")
            return
        }

        val costo = costoStr.toDoubleOrNull() ?: run {
            toast("Costo inválido")
            return
        }

        val request = MaintenanceRequest(
            vehiculoId = vehicleId,
            tipo = tipo,
            costo = costo,
            piezas = piezas,
            fecha = fecha?.ifEmpty { null }
        )

        binding.progressSave.visible()
        binding.btnGuardar.isEnabled = false

        lifecycleScope.launch {
            try {
                val token = session.getBearerToken()
                val dataxBody = request.toJson().toRequestBody("text/plain".toMediaTypeOrNull())

                val fotoParts = selectedPhotos.mapIndexedNotNull { idx, uri ->
                    val file = uriToFile(uri, idx) ?: return@mapIndexedNotNull null
                    val reqBody = file.asRequestBody("image/*".toMediaTypeOrNull())
                    MultipartBody.Part.createFormData("fotos[]", file.name, reqBody)
                }

                val response = RetrofitClient.api.createMaintenance(token, dataxBody, fotoParts.ifEmpty { null })
                binding.progressSave.gone()
                binding.btnGuardar.isEnabled = true

                if (response.isSuccessful) {
                    toast("Mantenimiento guardado")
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

    private fun uriToFile(uri: Uri, idx: Int): File? {
        return try {
            val inputStream = contentResolver.openInputStream(uri) ?: return null
            val file = File(cacheDir, "maint_photo_${idx}_${System.currentTimeMillis()}.jpg")
            FileOutputStream(file).use { out -> inputStream.copyTo(out) }
            file
        } catch (e: Exception) {
            null
        }
    }
}
