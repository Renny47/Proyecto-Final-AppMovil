package com.example.vehiculositla.ui.expenses

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.tabs.TabLayout
import com.example.vehiculositla.data.api.RetrofitClient
import com.example.vehiculositla.data.local.SessionManager
import com.example.vehiculositla.data.models.Expense
import com.example.vehiculositla.data.models.Income
import com.example.vehiculositla.databinding.ActivityExpensesBinding
import com.example.vehiculositla.databinding.ItemExpenseBinding
import com.example.vehiculositla.databinding.ItemIncomeBinding
import com.example.vehiculositla.utils.formatMoney
import com.example.vehiculositla.utils.gone
import com.example.vehiculositla.utils.toast
import com.example.vehiculositla.utils.visible
import kotlinx.coroutines.launch

class ExpensesActivity : AppCompatActivity() {

    private lateinit var binding: ActivityExpensesBinding
    private lateinit var session: SessionManager

    private val expenseAdapter = ExpenseAdapter()
    private val incomeAdapter = IncomeAdapter()

    private var vehicleId: Int = -1
    private var currentTab = 0

    companion object {
        private const val EXTRA_VEHICLE_ID = "vehicle_id"

        fun launch(context: Context, vehicleId: Int) {
            context.startActivity(
                Intent(context, ExpensesActivity::class.java)
                    .putExtra(EXTRA_VEHICLE_ID, vehicleId)
            )
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityExpensesBinding.inflate(layoutInflater)
        setContentView(binding.root)

        session = SessionManager(this)
        vehicleId = intent.getIntExtra(EXTRA_VEHICLE_ID, -1)

        setupRecycler()
        setupTabs()
        setupListeners()
        loadExpenses()
    }

    private fun setupRecycler() {
        binding.rvExpenses.apply {
            layoutManager = LinearLayoutManager(this@ExpensesActivity)
            adapter = expenseAdapter
        }
    }

    private fun setupTabs() {
        binding.tabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                currentTab = tab?.position ?: 0
                if (currentTab == 0) {
                    binding.rvExpenses.adapter = expenseAdapter
                    loadExpenses()
                } else {
                    binding.rvExpenses.adapter = incomeAdapter
                    loadIncome()
                }
            }
            override fun onTabUnselected(tab: TabLayout.Tab?) {}
            override fun onTabReselected(tab: TabLayout.Tab?) {}
        })
    }

    private fun setupListeners() {
        binding.btnBack.setOnClickListener { finish() }
        binding.btnAdd.setOnClickListener {
            if (currentTab == 0) {
                AddExpenseActivity.launch(this, vehicleId)
            } else {
                AddIncomeActivity.launch(this, vehicleId)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        if (currentTab == 0) loadExpenses() else loadIncome()
    }

    private fun loadExpenses() {
        if (vehicleId == -1) return
        binding.progressExpenses.visible()
        binding.rvExpenses.gone()
        binding.layoutEmpty.gone()

        lifecycleScope.launch {
            try {
                val token = session.getBearerToken()
                val response = RetrofitClient.api.getExpenses(token, vehicleId)
                binding.progressExpenses.gone()

                if (response.isSuccessful) {
                    val list = response.body()?.data ?: emptyList()
                    if (list.isEmpty()) binding.layoutEmpty.visible()
                    else {
                        binding.rvExpenses.visible()
                        expenseAdapter.submitList(list)
                    }
                } else {
                    toast("Error al cargar gastos")
                    binding.layoutEmpty.visible()
                }
            } catch (e: Exception) {
                binding.progressExpenses.gone()
                toast("Sin conexión")
                binding.layoutEmpty.visible()
            }
        }
    }

    private fun loadIncome() {
        if (vehicleId == -1) return
        binding.progressExpenses.visible()
        binding.rvExpenses.gone()
        binding.layoutEmpty.gone()

        lifecycleScope.launch {
            try {
                val token = session.getBearerToken()
                val response = RetrofitClient.api.getIncome(token, vehicleId)
                binding.progressExpenses.gone()

                if (response.isSuccessful) {
                    val list = response.body()?.data ?: emptyList()
                    if (list.isEmpty()) binding.layoutEmpty.visible()
                    else {
                        binding.rvExpenses.visible()
                        incomeAdapter.submitList(list)
                    }
                } else {
                    toast("Error al cargar ingresos")
                    binding.layoutEmpty.visible()
                }
            } catch (e: Exception) {
                binding.progressExpenses.gone()
                toast("Sin conexión")
                binding.layoutEmpty.visible()
            }
        }
    }
}

class ExpenseAdapter : ListAdapter<Expense, ExpenseAdapter.VH>(DIFF) {
    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<Expense>() {
            override fun areItemsTheSame(a: Expense, b: Expense) = a.id == b.id
            override fun areContentsTheSame(a: Expense, b: Expense) = a == b
        }
    }
    inner class VH(val binding: ItemExpenseBinding) : RecyclerView.ViewHolder(binding.root)
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        VH(ItemExpenseBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    override fun onBindViewHolder(holder: VH, position: Int) {
        val e = getItem(position)
        with(holder.binding) {
            tvCategoria.text = e.categoriaNombre ?: "---"
            tvMonto.text = formatMoney(e.monto)
            tvDescripcion.text = e.descripcion?.takeIf { it.isNotBlank() } ?: "Sin descripción"
            tvFecha.text = e.fecha ?: "---"
        }
    }
}

class IncomeAdapter : ListAdapter<Income, IncomeAdapter.VH>(DIFF) {
    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<Income>() {
            override fun areItemsTheSame(a: Income, b: Income) = a.id == b.id
            override fun areContentsTheSame(a: Income, b: Income) = a == b
        }
    }
    inner class VH(val binding: ItemIncomeBinding) : RecyclerView.ViewHolder(binding.root)
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        VH(ItemIncomeBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    override fun onBindViewHolder(holder: VH, position: Int) {
        val i = getItem(position)
        with(holder.binding) {
            tvConcepto.text = i.concepto ?: "---"
            tvMonto.text = formatMoney(i.monto)
            tvFecha.text = i.fecha ?: "---"
        }
    }
}
