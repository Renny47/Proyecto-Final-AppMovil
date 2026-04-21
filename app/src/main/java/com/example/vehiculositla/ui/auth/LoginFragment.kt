package com.example.vehiculositla.ui.auth

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.vehiculositla.data.api.RetrofitClient
import com.example.vehiculositla.data.local.SessionManager
import com.example.vehiculositla.data.models.LoginRequest
import com.example.vehiculositla.databinding.FragmentLoginBinding
import com.example.vehiculositla.utils.gone
import com.example.vehiculositla.utils.toast
import com.example.vehiculositla.utils.toJson
import com.example.vehiculositla.utils.visible
import kotlinx.coroutines.launch

class LoginFragment : Fragment() {

    private var _binding: FragmentLoginBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentLoginBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnLogin.setOnClickListener { doLogin() }
        binding.btnGoRegister.setOnClickListener {
            (activity as? AuthActivity)?.showRegister()
        }
        binding.tvForgotPassword.setOnClickListener { doForgot() }
    }

    private fun doLogin() {
        val matricula = binding.etMatricula.text.toString().trim()
        val password = binding.etPassword.text.toString().trim()

        if (matricula.isEmpty() || password.isEmpty()) {
            requireContext().toast("Completa todos los campos")
            return
        }

        binding.progressBar.visible()
        binding.btnLogin.isEnabled = false

        lifecycleScope.launch {
            try {
                val body = LoginRequest(matricula, password).toJson()
                val response = RetrofitClient.api.login(body)
                if (response.isSuccessful) {
                    val apiResponse = response.body()
                    if (apiResponse?.success == true && apiResponse.data != null) {
                        val data = apiResponse.data
                        SessionManager(requireContext()).saveSession(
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
                        (activity as? AuthActivity)?.navigateToMain()
                    } else {
                        requireContext().toast(apiResponse?.message ?: "Credenciales incorrectas")
                    }
                } else {
                    requireContext().toast("Credenciales incorrectas")
                }
            } catch (e: Exception) {
                requireContext().toast("Error de conexión")
            } finally {
                binding.progressBar.gone()
                binding.btnLogin.isEnabled = true
            }
        }
    }

    private fun doForgot() {
        val matricula = binding.etMatricula.text.toString().trim()
        if (matricula.isEmpty()) {
            requireContext().toast("Ingresa tu matrícula primero")
            return
        }
        lifecycleScope.launch {
            try {
                val body = com.example.vehiculositla.data.models.ForgotRequest(matricula).toJson()
                val response = RetrofitClient.api.forgotPassword(body)
                if (response.isSuccessful) {
                    requireContext().toast("Se envió un token temporal. Ve a activar tu cuenta.")
                    (activity as? AuthActivity)?.showActivate(matricula)
                } else {
                    requireContext().toast("Matrícula no encontrada")
                }
            } catch (e: Exception) {
                requireContext().toast("Error de conexión")
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
