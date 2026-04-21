package com.example.vehiculositla.ui.forum

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.tabs.TabLayout
import com.example.vehiculositla.data.api.RetrofitClient
import com.example.vehiculositla.data.local.SessionManager
import com.example.vehiculositla.data.models.ForumTopic
import com.example.vehiculositla.databinding.FragmentForumBinding
import com.example.vehiculositla.utils.gone
import com.example.vehiculositla.utils.toast
import com.example.vehiculositla.utils.visible
import kotlinx.coroutines.launch

class ForumFragment : Fragment() {

    private var _binding: FragmentForumBinding? = null
    private val binding get() = _binding!!

    private lateinit var session: SessionManager
    private lateinit var adapter: ForumAdapter

    private var currentTab = 0

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentForumBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        session = SessionManager(requireContext())

        setupRecycler()
        setupTabs()
        setupNewTopicButton()
        loadTopics()
    }

    private fun setupRecycler() {
        adapter = ForumAdapter { topic ->
            topic.id?.let { id ->
                ForumDetailActivity.launch(
                    requireContext(),
                    id,
                    topic.titulo,
                    topic.descripcion,
                    topic.vehiculo,
                    topic.vehiculoFoto,
                    topic.autor,
                    topic.fecha
                )
            }
        }

        binding.rvForum.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = this@ForumFragment.adapter
        }
    }

    private fun setupTabs() {
        binding.tabLayoutForum.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                currentTab = tab?.position ?: 0
                when (currentTab) {
                    0 -> loadTopics()
                    1 -> loadMyTopics()
                }
            }
            override fun onTabUnselected(tab: TabLayout.Tab?) {}
            override fun onTabReselected(tab: TabLayout.Tab?) {}
        })
    }

    private fun setupNewTopicButton() {
        binding.btnNewTopic.setOnClickListener {
            CreateTopicActivity.launch(requireContext())
        }
    }

    private fun showLoading() {
        binding.progressForum.visible()
        binding.rvForum.gone()
        binding.layoutEmpty.gone()
    }

    private fun showTopics(topics: List<ForumTopic>) {
        binding.progressForum.gone()
        if (topics.isEmpty()) {
            binding.layoutEmpty.visible()
            binding.rvForum.gone()
        } else {
            binding.layoutEmpty.gone()
            binding.rvForum.visible()
            adapter.submitList(topics)
        }
    }

    private fun loadTopics() {
        showLoading()
        lifecycleScope.launch {
            try {
                val token = session.getBearerToken()
                val response = RetrofitClient.api.getForumTopics(token)
                if (response.isSuccessful) {
                    showTopics(response.body()?.data ?: emptyList())
                } else {
                    binding.progressForum.gone()
                    binding.layoutEmpty.visible()
                    requireContext().toast("Error al cargar foro")
                }
            } catch (e: Exception) {
                binding.progressForum.gone()
                binding.layoutEmpty.visible()
                requireContext().toast("Sin conexión")
            }
        }
    }

    private fun loadMyTopics() {
        showLoading()
        lifecycleScope.launch {
            try {
                val token = session.getBearerToken()
                val response = RetrofitClient.api.getMyTopics(token)
                if (response.isSuccessful) {
                    showTopics(response.body()?.data ?: emptyList())
                } else {
                    binding.progressForum.gone()
                    binding.layoutEmpty.visible()
                    requireContext().toast("Error al cargar mis temas")
                }
            } catch (e: Exception) {
                binding.progressForum.gone()
                binding.layoutEmpty.visible()
                requireContext().toast("Sin conexión")
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
