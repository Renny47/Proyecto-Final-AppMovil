package com.example.vehiculositla.ui.catalog

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.vehiculositla.data.api.RetrofitClient
import com.example.vehiculositla.data.local.SessionManager
import com.example.vehiculositla.databinding.FragmentCatalogBinding
import com.example.vehiculositla.utils.gone
import com.example.vehiculositla.utils.toast
import com.example.vehiculositla.utils.visible
import kotlinx.coroutines.launch

class CatalogFragment : Fragment() {

    private var _binding: FragmentCatalogBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCatalogBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val session = SessionManager(requireContext())
        val adapter = CatalogAdapter { item ->
            item.id?.let { CatalogDetailActivity.launch(requireContext(), it) }
        }

        binding.rvCatalog.apply {
            layoutManager = LinearLayoutManager(requireContext())
            this.adapter = adapter
        }

        fun load() {
            val marca = binding.etMarca.text?.toString()?.trim()?.ifEmpty { null }
            val modelo = binding.etModelo.text?.toString()?.trim()?.ifEmpty { null }

            binding.progressCatalog.visible()
            lifecycleScope.launch {
                try {
                    val response = RetrofitClient.api.getCatalog(
                        token = session.getBearerToken(),
                        marca = marca,
                        modelo = modelo
                    )
                    binding.progressCatalog.gone()
                    if (response.isSuccessful) {
                        adapter.submitList(response.body()?.data ?: emptyList())
                    } else {
                        requireContext().toast("Error al cargar catálogo")
                    }
                } catch (e: Exception) {
                    binding.progressCatalog.gone()
                    requireContext().toast("Sin conexión")
                }
            }
        }

        binding.btnSearch.setOnClickListener { load() }
        load()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
