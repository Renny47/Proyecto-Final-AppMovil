package com.example.vehiculositla.ui.news

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.vehiculositla.data.api.RetrofitClient
import com.example.vehiculositla.data.local.SessionManager
import com.example.vehiculositla.databinding.FragmentNewsBinding
import com.example.vehiculositla.utils.gone
import com.example.vehiculositla.utils.toast
import com.example.vehiculositla.utils.visible
import kotlinx.coroutines.launch

class NewsFragment : Fragment() {

    private var _binding: FragmentNewsBinding? = null
    private val binding get() = _binding!!

    private lateinit var session: SessionManager
    private lateinit var adapter: NewsAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentNewsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        session = SessionManager(requireContext())

        setupRecycler()
        loadNews()
    }

    private fun setupRecycler() {
        adapter = NewsAdapter { newsItem ->
            newsItem.id?.let { id ->
                NewsDetailActivity.launch(
                    requireContext(),
                    id,
                    newsItem.titulo,
                    newsItem.resumen,
                    newsItem.imagenUrl,
                    newsItem.fuente,
                    newsItem.fecha
                )
            }
        }

        binding.rvNews.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = this@NewsFragment.adapter
        }
    }

    private fun loadNews() {
        binding.progressNews.visible()
        binding.rvNews.gone()
        binding.layoutEmpty.gone()

        lifecycleScope.launch {
            try {
                val token = session.getBearerToken()
                val response = RetrofitClient.api.getNews(token)
                binding.progressNews.gone()

                if (response.isSuccessful) {
                    val news = response.body()?.data ?: emptyList()
                    if (news.isEmpty()) {
                        binding.layoutEmpty.visible()
                    } else {
                        binding.rvNews.visible()
                        adapter.submitList(news)
                    }
                } else {
                    binding.layoutEmpty.visible()
                    requireContext().toast("Error al cargar noticias")
                }
            } catch (e: Exception) {
                binding.progressNews.gone()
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
