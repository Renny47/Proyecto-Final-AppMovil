package com.example.vehiculositla.ui.videos

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.vehiculositla.data.api.RetrofitClient
import com.example.vehiculositla.data.local.SessionManager
import com.example.vehiculositla.databinding.FragmentVideosBinding
import com.example.vehiculositla.utils.gone
import com.example.vehiculositla.utils.toast
import com.example.vehiculositla.utils.visible
import kotlinx.coroutines.launch

class VideosFragment : Fragment() {

    private var _binding: FragmentVideosBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentVideosBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val session = SessionManager(requireContext())
        val adapter = VideoAdapter { video ->
            val url = video.url ?: "https://www.youtube.com/watch?v=${video.youtubeId}"
            try {
                startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
            } catch (e: Exception) {
                requireContext().toast("No se puede abrir el video")
            }
        }

        binding.rvVideos.apply {
            layoutManager = LinearLayoutManager(requireContext())
            this.adapter = adapter
        }

        binding.progressVideos.visible()
        lifecycleScope.launch {
            try {
                val response = RetrofitClient.api.getVideos(session.getBearerToken())
                binding.progressVideos.gone()
                if (response.isSuccessful) {
                    adapter.submitList(response.body()?.data ?: emptyList())
                } else {
                    requireContext().toast("Error al cargar videos")
                }
            } catch (e: Exception) {
                binding.progressVideos.gone()
                requireContext().toast("Sin conexión")
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
