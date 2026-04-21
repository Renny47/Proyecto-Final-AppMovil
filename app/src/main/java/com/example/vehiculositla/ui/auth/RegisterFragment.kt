package com.example.vehiculositla.ui.auth

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.vehiculositla.data.api.RetrofitClient
import com.example.vehiculositla.data.models.RegisterRequest
import com.example.vehiculositla.databinding.FragmentRegisterBinding
import com.example.vehiculositla.utils.gone
import com.example.vehiculositla.utils.toast
import com.example.vehiculositla.utils.toJson
import com.example.vehiculositla.utils.visible
import kotlinx.coroutines.launch

class RegisterFragment : Fragment() {

    private var _binding: FragmentRegisterBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRegisterBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnRegister.setOnClickListener { doRegister() }
        binding.btnGoLogin.setOnClickListener {
            (activity as? AuthActivity)?.showLogin()
        }
    }

    private fun doRegister() {
        val matricula = binding.etMatricula.text.toString().trim()
        val password = binding.etPassword.text.toString().trim()
        val confirmPassword = binding.etConfirmPassword.text.toString().trim()

        if (matricula.isEmpty()) {
            requireContext().toast("Ingresa tu matrícula")
            return
        }
        if (password.isEmpty() || confirmPassword.isEmpty()) {
            requireContext().toast("Completa los campos de contraseña")
            return
        }
        if (password != confirmPassword) {
            requireContext().toast("Las contraseñas no coinciden")
            return
        }
        if (password.length < 6) {
            requireContext().toast("La contraseña debe tener al menos 6 caracteres")
            return
        }

        binding.progressBar.visible()
        binding.btnRegister.isEnabled = false

        lifecycleScope.launch {
            try {
                // Paso 1: Registro para obtener el token
                val registerBody = RegisterRequest(matricula).toJson()
                val registerResponse = RetrofitClient.api.register(registerBody)

                if (registerResponse.isSuccessful) {
                    val apiResponse = registerResponse.body()
                    val token = apiResponse?.data?.token

                    if (apiResponse?.success == true && !token.isNullOrEmpty()) {
                        // Paso 2: Activación automática usando el token recibido
                        val activateBody = com.example.vehiculositla.data.models.ActivateRequest(token, password).toJson()
                        val activateResponse = RetrofitClient.api.activate(activateBody)

                        if (activateResponse.isSuccessful) {
                            val activeApiResponse = activateResponse.body()
                            if (activeApiResponse?.success == true && activeApiResponse.data != null) {
                                val data = activeApiResponse.data
                                com.example.vehiculositla.data.local.SessionManager(requireContext()).saveSession(
                                    token = data.token ?: "",
                                    refreshToken = data.refreshToken ?: "",
                                    userId = data.id ?: 0,
                                    nombre = data.nombre,
                                    apellido = data.apellido,
                                    matricula = data.matricula,
                                    fotoUrl = data.fotoUrl,
                                    correo = data.correo,
                                    grupo = data.grupo
                                )
                                requireContext().toast("¡Cuenta creada y activada!")
                                (activity as? AuthActivity)?.navigateToMain()
                            } else {
                                requireContext().toast(activeApiResponse?.message ?: "Error al activar cuenta")
                            }
                        } else {
                            requireContext().toast("Error en la activación")
                        }
                    } else {
                        requireContext().toast(apiResponse?.message ?: "Matrícula no encontrada o ya registrada")
                    }
                } else {
                    requireContext().toast("Error de red o matrícula inválida")
                }
            } catch (e: Exception) {
                requireContext().toast("Error de conexión: ${e.message}")
            } finally {
                binding.progressBar.gone()
                binding.btnRegister.isEnabled = true
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
