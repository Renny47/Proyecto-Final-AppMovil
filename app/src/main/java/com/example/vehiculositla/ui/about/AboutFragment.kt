package com.example.vehiculositla.ui.about

import android.view.LayoutInflater
import android.view.ViewGroup
import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.vehiculositla.databinding.FragmentAboutBinding
import com.example.vehiculositla.databinding.ItemTeamMemberBinding

data class TeamMember(
    val nombre: String,
    val matricula: String,
    val telefono: String,
    val email: String,
    val fotoUrl: String? = null
)

class AboutFragment : Fragment() {

    private var _binding: FragmentAboutBinding? = null
    private val binding get() = _binding!!

    // TODO: reemplazar con los datos reales del equipo
    private val team = listOf(
        TeamMember(
            nombre = "Ashlee Estefani Hernández Linares",
            matricula = "2024-0168",
            telefono = "809-000-0000",
            email = "2024-0168@itla.edu.do",
            fotoUrl = "file:///android_asset/team/ashlee.jpg"
        ),
        TeamMember(
            nombre = "Renny Joel Baez Lopez",
            matricula = "2021-0441",
            telefono = "809-000-0000",
            email = "2021-0441@itla.edu.do",
            fotoUrl = "file:///android_asset/team/renny.png"
        )
    )

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAboutBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.rvTeam.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = TeamAdapter(team)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    inner class TeamAdapter(private val members: List<TeamMember>) :
        RecyclerView.Adapter<TeamAdapter.VH>() {

        inner class VH(val binding: ItemTeamMemberBinding) :
            RecyclerView.ViewHolder(binding.root)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
            VH(ItemTeamMemberBinding.inflate(LayoutInflater.from(parent.context), parent, false))

        override fun getItemCount() = members.size

        override fun onBindViewHolder(holder: VH, position: Int) {
            val m = members[position]
            with(holder.binding) {
                tvNombre.text = m.nombre
                tvMatricula.text = m.matricula
                tvTelefono.text = "📞 ${m.telefono}"
                tvEmail.text = "✉ ${m.email}"

                if (!m.fotoUrl.isNullOrEmpty()) {
                    Glide.with(ivMemberPhoto.context)
                        .load(com.example.vehiculositla.utils.resolveImageUrl(m.fotoUrl))
                        .circleCrop()
                        .into(ivMemberPhoto)
                }
            }
        }
    }
}
