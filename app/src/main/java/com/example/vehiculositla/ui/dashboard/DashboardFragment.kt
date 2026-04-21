package com.example.vehiculositla.ui.dashboard
import com.example.vehiculositla.utils.resolveImageUrl

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.viewpager2.widget.ViewPager2
import com.bumptech.glide.Glide
import com.example.vehiculositla.R
import com.example.vehiculositla.data.api.RetrofitClient
import com.example.vehiculositla.data.local.SessionManager
import com.example.vehiculositla.databinding.FragmentDashboardBinding
import com.example.vehiculositla.ui.news.NewsDetailActivity
import com.example.vehiculositla.utils.gone
import com.example.vehiculositla.utils.toast
import com.example.vehiculositla.utils.visible
import kotlinx.coroutines.launch

class DashboardFragment : Fragment() {

    private var _binding: FragmentDashboardBinding? = null
    private val binding get() = _binding!!

    private lateinit var session: SessionManager
    private lateinit var sliderAdapter: NewsSliderAdapter

    companion object {
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDashboardBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        session = SessionManager(requireContext())

        setupWelcome()
        setupProfilePhoto()
        setupSlider()
        setupQuickAccess()
        loadNews()
    }

    private fun setupWelcome() {
        val nombre = session.getNombre() ?: "USUARIO"
        binding.tvWelcome.text = "HOLA, ${nombre.uppercase()}"
    }

    private fun setupProfilePhoto() {
        val fotoUrl = session.getFotoUrl()
        if (!fotoUrl.isNullOrEmpty()) {
            Glide.with(this)
                .load(resolveImageUrl(fotoUrl))
                .placeholder(R.drawable.ic_launcher_foreground)
                .error(R.drawable.ic_launcher_foreground)
                .into(binding.ivProfilePhoto)
        }

        binding.ivProfilePhoto.setOnClickListener {
            requireActivity().findViewById<com.google.android.material.bottomnavigation.BottomNavigationView>(
                R.id.bottomNav
            )?.selectedItemId = R.id.profileFragment
        }
    }

    private fun setupSlider() {
        sliderAdapter = NewsSliderAdapter { newsItem ->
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

        binding.vpNewsSlider.adapter = sliderAdapter
        binding.vpNewsSlider.offscreenPageLimit = 1

        binding.vpNewsSlider.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                updateDots(position)
            }
        })

        binding.tvVerNoticias.setOnClickListener {
            findNavController().navigate(R.id.newsFragment)
        }
    }

    private fun updateDots(selected: Int) {
        val container = binding.dotsContainer
        container.removeAllViews()
        val count = sliderAdapter.itemCount
        if (count <= 1) return

        val density = resources.displayMetrics.density
        for (i in 0 until count) {
            val sizeDp = if (i == selected) 10 else 6
            val sizePx = (sizeDp * density).toInt()
            val marginPx = (4 * density).toInt()

            val dot = ImageView(requireContext())
            val params = ViewGroup.MarginLayoutParams(sizePx, sizePx)
            params.marginStart = marginPx
            params.marginEnd = marginPx
            dot.layoutParams = params
            dot.setBackgroundColor(
                if (i == selected)
                    resources.getColor(R.color.lima, null)
                else
                    resources.getColor(R.color.border, null)
            )
            container.addView(dot)
        }
    }

    private fun setupQuickAccess() {
        // Destinos del BottomNav: seleccionar el tab directamente
        binding.cardVehiculos.setOnClickListener { selectTab(R.id.vehiclesFragment) }
        binding.cardForo.setOnClickListener { selectTab(R.id.forumFragment) }

        // Destinos fuera del BottomNav: navegar limpiando el back stack
        binding.cardCatalogo.setOnClickListener { navigateSafe(R.id.catalogFragment) }
        binding.cardVideos.setOnClickListener { navigateSafe(R.id.videosFragment) }
    }

    private fun selectTab(itemId: Int) {
        requireActivity()
            .findViewById<com.google.android.material.bottomnavigation.BottomNavigationView>(R.id.bottomNav)
            ?.selectedItemId = itemId
    }

    private fun navigateSafe(destId: Int) {
        val options = androidx.navigation.NavOptions.Builder()
            .setLaunchSingleTop(true)
            .setRestoreState(true)
            .setPopUpTo(R.id.dashboardFragment, inclusive = false, saveState = true)
            .build()
        findNavController().navigate(destId, null, options)
    }

    private fun loadNews() {
        binding.progressSlider.visible()
        lifecycleScope.launch {
            try {
                val token = session.getBearerToken()
                val response = RetrofitClient.api.getNews(token)
                binding.progressSlider.gone()

                if (response.isSuccessful) {
                    val news = response.body()?.data ?: emptyList()
                    val sliderNews = news.take(3)
                    sliderAdapter.submitList(sliderNews)
                    if (sliderNews.isNotEmpty()) updateDots(0)
                } else {
                    requireContext().toast("Error al cargar noticias")
                }
            } catch (e: Exception) {
                binding.progressSlider.gone()
                requireContext().toast("Sin conexión")
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
