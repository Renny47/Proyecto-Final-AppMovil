package com.example.vehiculositla.ui.profile
import com.example.vehiculositla.utils.resolveImageUrl

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.bumptech.glide.Glide
import com.example.vehiculositla.R
import com.example.vehiculositla.data.api.RetrofitClient
import com.example.vehiculositla.data.local.SessionManager
import com.example.vehiculositla.data.models.ChangePasswordRequest
import com.example.vehiculositla.databinding.DialogChangePasswordBinding
import com.example.vehiculositla.databinding.FragmentProfileBinding
import com.example.vehiculositla.ui.auth.AuthActivity
import com.example.vehiculositla.utils.gone
import com.example.vehiculositla.utils.toast
import com.example.vehiculositla.utils.toJson
import com.example.vehiculositla.utils.visible
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    private lateinit var session: SessionManager

    companion object {
    }

    private val galleryLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            result.data?.data?.let { uri ->
                uploadPhoto(uri)
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        session = SessionManager(requireContext())

        loadProfile()
        setupButtons()
        loadVehiclesCount()
    }

    private fun loadProfile() {
        val nombre = session.getNombre() ?: ""
        val apellido = session.getApellido() ?: ""
        binding.tvName.text = "${nombre.uppercase()} ${apellido.uppercase()}".trim()
        binding.tvMatricula.text = session.getMatricula() ?: "---"
        binding.tvGrupo.text = "GRUPO: ${session.getGrupo() ?: "---"}"
        binding.tvCorreo.text = session.getCorreo() ?: ""

        val fotoUrl = session.getFotoUrl()
        if (!fotoUrl.isNullOrEmpty()) {
            Glide.with(this)
                .load(resolveImageUrl(fotoUrl))
                .placeholder(R.drawable.ic_launcher_foreground)
                .error(R.drawable.ic_launcher_foreground)
                .into(binding.ivProfilePhoto)
        }
    }

    private fun setupButtons() {
        binding.ivProfilePhoto.setOnClickListener {
            showPhotoPickerDialog()
        }

        binding.btnChangePassword.setOnClickListener {
            showChangePasswordDialog()
        }

        binding.btnAbout.setOnClickListener {
            findNavController().navigate(R.id.aboutFragment)
        }

        binding.btnLogout.setOnClickListener {
            showLogoutDialog()
        }
    }

    private fun loadVehiclesCount() {
        lifecycleScope.launch {
            try {
                val token = session.getBearerToken()
                val response = RetrofitClient.api.getVehicles(token)
                if (response.isSuccessful) {
                    val count = response.body()?.total ?: 0
                    binding.tvVehiclesCount.text = count.toString()
                }
            } catch (e: Exception) {
                // keep default 0
            }
        }
    }

    private fun showPhotoPickerDialog() {
        val options = arrayOf("Galería", "Cámara")
        AlertDialog.Builder(requireContext())
            .setTitle("CAMBIAR FOTO")
            .setItems(options) { _, which ->
                when (which) {
                    0 -> openGallery()
                    1 -> openCamera()
                }
            }
            .show()
    }

    private fun openGallery() {
        val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
        galleryLauncher.launch(intent)
    }

    private fun openCamera() {
        val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
        galleryLauncher.launch(intent)
    }

    private fun uploadPhoto(uri: Uri) {
        lifecycleScope.launch {
            try {
                val context = requireContext()
                val inputStream = context.contentResolver.openInputStream(uri) ?: return@launch
                val tempFile = File.createTempFile("profile_", ".jpg", context.cacheDir)
                tempFile.outputStream().use { out -> inputStream.copyTo(out) }

                val requestBody = tempFile.asRequestBody("image/jpeg".toMediaTypeOrNull())
                val part = MultipartBody.Part.createFormData("foto", tempFile.name, requestBody)

                val token = session.getBearerToken()
                val response = RetrofitClient.api.uploadProfilePhoto(token, part)

                if (response.isSuccessful) {
                    val newUrl = response.body()?.data?.fotoUrl
                    if (!newUrl.isNullOrEmpty()) {
                        session.updateFotoUrl(newUrl)
                        Glide.with(this@ProfileFragment)
                            .load(resolveImageUrl(newUrl))
                            .placeholder(R.drawable.ic_launcher_foreground)
                            .error(R.drawable.ic_launcher_foreground)
                            .into(binding.ivProfilePhoto)
                    }
                    requireContext().toast("Foto actualizada")
                } else {
                    requireContext().toast("Error al subir foto")
                }
            } catch (e: Exception) {
                requireContext().toast("Sin conexión")
            }
        }
    }

    private fun showChangePasswordDialog() {
        val dialogBinding = DialogChangePasswordBinding.inflate(layoutInflater)

        AlertDialog.Builder(requireContext())
            .setTitle("CAMBIAR CONTRASEÑA")
            .setView(dialogBinding.root)
            .setPositiveButton("CAMBIAR") { dialog, _ ->
                val actual = dialogBinding.etActual.text?.toString()?.trim() ?: ""
                val nueva = dialogBinding.etNueva.text?.toString()?.trim() ?: ""
                val confirmar = dialogBinding.etConfirmar.text?.toString()?.trim() ?: ""

                if (actual.isEmpty() || nueva.isEmpty()) {
                    requireContext().toast("Completa todos los campos")
                    return@setPositiveButton
                }
                if (nueva != confirmar) {
                    requireContext().toast("Las contraseñas no coinciden")
                    return@setPositiveButton
                }
                changePassword(actual, nueva)
                dialog.dismiss()
            }
            .setNegativeButton("CANCELAR", null)
            .show()
    }

    private fun changePassword(actual: String, nueva: String) {
        lifecycleScope.launch {
            try {
                val token = session.getBearerToken()
                val body = ChangePasswordRequest(actual = actual, nueva = nueva).toJson()
                val response = RetrofitClient.api.changePassword(token, body)

                if (response.isSuccessful) {
                    requireContext().toast("Contraseña cambiada exitosamente")
                } else {
                    requireContext().toast("Error: contraseña incorrecta")
                }
            } catch (e: Exception) {
                requireContext().toast("Sin conexión")
            }
        }
    }

    private fun showLogoutDialog() {
        AlertDialog.Builder(requireContext())
            .setTitle("CERRAR SESIÓN")
            .setMessage("¿Estás seguro que deseas cerrar sesión?")
            .setPositiveButton("SALIR") { _, _ ->
                session.clearSession()
                val intent = Intent(requireContext(), AuthActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                }
                startActivity(intent)
            }
            .setNegativeButton("CANCELAR", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
