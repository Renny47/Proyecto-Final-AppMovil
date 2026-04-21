package com.example.vehiculositla.ui.vehicles

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.vehiculositla.data.api.RetrofitClient
import com.example.vehiculositla.data.local.SessionManager
import com.example.vehiculositla.data.models.Vehicle
import com.example.vehiculositla.databinding.FragmentVehiclesBinding
import com.example.vehiculositla.utils.gone
import com.example.vehiculositla.utils.toast
import com.example.vehiculositla.utils.visible
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class VehiclesFragment : Fragment() {

    private var _binding: FragmentVehiclesBinding? = null
    private val binding get() = _binding!!

    private lateinit var session: SessionManager
    private lateinit var adapter: VehicleAdapter

    private var allVehicles: List<Vehicle> = emptyList()
    private var searchJob: Job? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentVehiclesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        session = SessionManager(requireContext())

        setupRecycler()
        setupSearch()
        setupAddButton()
        loadVehicles()
    }

    private fun setupRecycler() {
        adapter = VehicleAdapter { vehicle ->
            vehicle.id?.let { VehicleDetailActivity.launch(requireContext(), it) }
        }

        binding.rvVehicles.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = this@VehiclesFragment.adapter
            addItemDecoration(
                DividerItemDecoration(requireContext(), DividerItemDecoration.VERTICAL).also {
                    // divider styling handled by border color in item layout
                }
            )
        }
    }

    private fun setupSearch() {
        binding.etSearch.addTextChangedListener { text ->
            searchJob?.cancel()
            searchJob = lifecycleScope.launch {
                delay(300)
                val query = text?.toString()?.trim() ?: ""
                filterVehicles(query)
            }
        }
    }

    private fun filterVehicles(query: String) {
        val filtered = if (query.isEmpty()) {
            allVehicles
        } else {
            allVehicles.filter { v ->
                v.marca?.contains(query, ignoreCase = true) == true ||
                v.modelo?.contains(query, ignoreCase = true) == true ||
                v.placa?.contains(query, ignoreCase = true) == true
            }
        }
        adapter.submitList(filtered)
        if (filtered.isEmpty()) {
            binding.layoutEmpty.visible()
            binding.rvVehicles.gone()
        } else {
            binding.layoutEmpty.gone()
            binding.rvVehicles.visible()
        }
    }

    private val addVehicleLauncher = registerForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == android.app.Activity.RESULT_OK) {
            loadVehicles()
        }
    }

    private fun setupAddButton() {
        binding.btnAddVehicle.setOnClickListener {
            addVehicleLauncher.launch(
                android.content.Intent(requireContext(), AddVehicleActivity::class.java)
            )
        }
    }

    private fun loadVehicles() {
        binding.progressVehicles.visible()
        binding.rvVehicles.gone()
        binding.layoutEmpty.gone()

        lifecycleScope.launch {
            try {
                val token = session.getBearerToken()
                val response = RetrofitClient.api.getVehicles(token)
                binding.progressVehicles.gone()

                if (response.isSuccessful) {
                    allVehicles = response.body()?.data ?: emptyList()
                    if (allVehicles.isEmpty()) {
                        binding.layoutEmpty.visible()
                    } else {
                        binding.rvVehicles.visible()
                        adapter.submitList(allVehicles)
                    }
                } else {
                    requireContext().toast("Error al cargar vehículos")
                    binding.layoutEmpty.visible()
                }
            } catch (e: Exception) {
                binding.progressVehicles.gone()
                requireContext().toast("Sin conexión")
                binding.layoutEmpty.visible()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
