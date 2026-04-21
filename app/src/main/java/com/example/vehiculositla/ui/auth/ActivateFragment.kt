package com.example.vehiculositla.ui.auth

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.vehiculositla.data.api.RetrofitClient
import com.example.vehiculositla.data.local.SessionManager
import com.example.vehiculositla.data.models.ActivateRequest
import com.example.vehiculositla.databinding.FragmentActivateBinding
import com.example.vehiculositla.utils.gone
import com.example.vehiculositla.utils.toast
import com.example.vehiculositla.utils.toJson
import com.example.vehiculositla.utils.visible
import kotlinx.coroutines.launch

class ActivateFragment : Fragment() {

    private var _binding: FragmentActivateBinding? = null
    private val binding get() = _binding!!

    companion object {
        private const val ARG_MATRICULA = "matricula"
        fun newInstance(matricula: String) = ActivateFragment().apply {
            arguments = Bundle().apply { putString(ARG_MATRICULA, matricula) }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentActivateBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.btnActivate.setOnClickListener { doActivate() }
    }

    private fun doActivate() {
        val token = binding.etToken.text.toString().trim()
        val password = binding.etPassword.text.toString().trim()

        if (token.isEmpty() || password.isEmpty()) {
            requireContext().toast("Completa todos los campos")
            return
        }
        if (password.length < 6) {
            requireContext().toast("La contraseña debe tener al menos 6 caracteres")
            return
        }

        binding.progressBar.visible()
        binding.btnActivate.isEnabled = false

        lifecycleScope.launch {
            try {
                val body = ActivateRequest(token, password).toJson()
                val response = RetrofitClient.api.activate(body)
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
                        requireContext().toast(apiResponse?.message ?: "Token inválido o expirado")
                    }
                } else {
                    requireContext().toast("Token inválido o expirado")
                }
            } catch (e: Exception) {
                requireContext().toast("Error de conexión")
            } finally {
                binding.progressBar.gone()
                binding.btnActivate.isEnabled = true
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
