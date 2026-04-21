package com.example.vehiculositla.ui.vehicles
import com.example.vehiculositla.utils.resolveImageUrl

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.vehiculositla.R
import com.example.vehiculositla.data.models.Vehicle
import com.example.vehiculositla.databinding.ItemVehicleBinding
import com.example.vehiculositla.utils.formatMoney

class VehicleAdapter(
    private val onClick: (Vehicle) -> Unit
) : ListAdapter<Vehicle, VehicleAdapter.VehicleVH>(DIFF) {

    companion object {

        private val DIFF = object : DiffUtil.ItemCallback<Vehicle>() {
            override fun areItemsTheSame(a: Vehicle, b: Vehicle) = a.id == b.id
            override fun areContentsTheSame(a: Vehicle, b: Vehicle) = a == b
        }
    }

    inner class VehicleVH(val binding: ItemVehicleBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VehicleVH {
        val binding = ItemVehicleBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return VehicleVH(binding)
    }

    override fun onBindViewHolder(holder: VehicleVH, position: Int) {
        val vehicle = getItem(position)
        with(holder.binding) {

            tvPlaca.text = vehicle.placa ?: "---"
            tvMarcaModelo.text = buildString {
                append(vehicle.marca ?: "")
                if (!vehicle.modelo.isNullOrEmpty()) append(" ${vehicle.modelo}")
            }
            tvAnio.text = vehicle.anio?.toString() ?: "---"
            tvRuedas.text = "${vehicle.cantidadRuedas ?: 4} ruedas"

            // Load vehicle photo
            val fotoUrl = vehicle.fotoUrl
            if (!fotoUrl.isNullOrEmpty()) {
                Glide.with(root.context)
                    .load(resolveImageUrl(fotoUrl))
                    .placeholder(R.drawable.ic_launcher_foreground)
                    .error(R.drawable.ic_launcher_foreground)
                    .centerCrop()
                    .into(ivVehiclePhoto)
            } else {
                ivVehiclePhoto.setImageResource(R.drawable.ic_launcher_foreground)
            }

            root.setOnClickListener { onClick(vehicle) }
        }
    }
}
