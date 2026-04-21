package com.example.vehiculositla.ui.forum
import com.example.vehiculositla.utils.resolveImageUrl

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
import com.bumptech.glide.Glide
import com.example.vehiculositla.R
import com.example.vehiculositla.data.api.RetrofitClient
import com.example.vehiculositla.data.local.SessionManager
import com.example.vehiculositla.data.models.ForumReply
import com.example.vehiculositla.data.models.ForumReplyRequest
import com.example.vehiculositla.databinding.ActivityForumDetailBinding
import com.example.vehiculositla.databinding.ItemForumReplyBinding
import com.example.vehiculositla.utils.gone
import com.example.vehiculositla.utils.toast
import com.example.vehiculositla.utils.toJson
import com.example.vehiculositla.utils.visible
import kotlinx.coroutines.launch

class ForumDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityForumDetailBinding
    private lateinit var session: SessionManager
    private lateinit var repliesAdapter: ReplyAdapter

    private var topicId: Int = -1

    companion object {
        private const val EXTRA_ID = "topic_id"
        private const val EXTRA_TITULO = "topic_titulo"
        private const val EXTRA_DESC = "topic_desc"
        private const val EXTRA_VEHICULO = "topic_vehiculo"
        private const val EXTRA_VEHICULO_FOTO = "topic_vehiculo_foto"
        private const val EXTRA_AUTOR = "topic_autor"
        private const val EXTRA_FECHA = "topic_fecha"

        fun launch(
            context: Context,
            id: Int,
            titulo: String?,
            descripcion: String?,
            vehiculo: String?,
            vehiculoFoto: String?,
            autor: String?,
            fecha: String?
        ) {
            val intent = Intent(context, ForumDetailActivity::class.java).apply {
                putExtra(EXTRA_ID, id)
                putExtra(EXTRA_TITULO, titulo)
                putExtra(EXTRA_DESC, descripcion)
                putExtra(EXTRA_VEHICULO, vehiculo)
                putExtra(EXTRA_VEHICULO_FOTO, vehiculoFoto)
                putExtra(EXTRA_AUTOR, autor)
                putExtra(EXTRA_FECHA, fecha)
            }
            context.startActivity(intent)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityForumDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        session = SessionManager(this)

        topicId = intent.getIntExtra(EXTRA_ID, -1)
        val titulo = intent.getStringExtra(EXTRA_TITULO)
        val desc = intent.getStringExtra(EXTRA_DESC)
        val vehiculo = intent.getStringExtra(EXTRA_VEHICULO)
        val vehiculoFoto = intent.getStringExtra(EXTRA_VEHICULO_FOTO)
        val autor = intent.getStringExtra(EXTRA_AUTOR)
        val fecha = intent.getStringExtra(EXTRA_FECHA)

        // Pre-fill header with extras
        binding.tvTopicTitle.text = titulo ?: "Tema"
        binding.tvTopicDesc.text = desc ?: ""
        binding.tvVehiculo.text = vehiculo ?: "VEHÍCULO"
        binding.tvAuthor.text = "Por: ${autor ?: "Usuario"}"
        binding.tvDate.text = fecha ?: ""

        if (!vehiculoFoto.isNullOrEmpty()) {
            Glide.with(this)
                .load(resolveImageUrl(vehiculoFoto))
                .placeholder(R.drawable.ic_launcher_foreground)
                .error(R.drawable.ic_launcher_foreground)
                .into(binding.ivVehiclePhoto)
        }

        binding.btnBack.setOnClickListener { finish() }

        setupReplies()
        setupSendReply()

        if (topicId != -1) loadDetail()
    }

    private fun setupReplies() {
        repliesAdapter = ReplyAdapter()
        binding.rvReplies.apply {
            layoutManager = LinearLayoutManager(this@ForumDetailActivity)
            adapter = repliesAdapter
        }
    }

    private fun setupSendReply() {
        binding.btnSendReply.setOnClickListener {
            val text = binding.etReply.text?.toString()?.trim() ?: ""
            if (text.isEmpty()) {
                toast("Escribe una respuesta")
                return@setOnClickListener
            }
            sendReply(text)
        }
    }

    private fun loadDetail() {
        binding.progressDetail.visible()
        lifecycleScope.launch {
            try {
                val token = session.getBearerToken()
                val response = RetrofitClient.api.getForumDetail(token, topicId)
                binding.progressDetail.gone()

                if (response.isSuccessful) {
                    val topic = response.body()?.data
                    topic?.let {
                        binding.tvTopicTitle.text = it.titulo ?: "Tema"
                        binding.tvTopicDesc.text = it.descripcion ?: ""
                        binding.tvVehiculo.text = it.vehiculo ?: "VEHÍCULO"
                        binding.tvAuthor.text = "Por: ${it.autor ?: "Usuario"}"
                        binding.tvDate.text = it.fecha ?: ""
                        binding.tvRepliesLabel.text = "// RESPUESTAS (${it.respuestas?.size ?: 0})"

                        val fotoUrl = it.vehiculoFoto
                        if (!fotoUrl.isNullOrEmpty()) {
                            Glide.with(this@ForumDetailActivity)
                                .load(resolveImageUrl(fotoUrl))
                                .placeholder(R.drawable.ic_launcher_foreground)
                                .error(R.drawable.ic_launcher_foreground)
                                .into(binding.ivVehiclePhoto)
                        }

                        repliesAdapter.submitList(it.respuestas ?: emptyList())
                    }
                } else {
                    toast("Error al cargar el tema")
                }
            } catch (e: Exception) {
                binding.progressDetail.gone()
                toast("Sin conexión")
            }
        }
    }

    private fun sendReply(contenido: String) {
        lifecycleScope.launch {
            try {
                binding.btnSendReply.isEnabled = false
                val token = session.getBearerToken()
                val body = ForumReplyRequest(temaId = topicId, contenido = contenido).toJson()
                val response = RetrofitClient.api.replyToTopic(token, body)

                if (response.isSuccessful) {
                    binding.etReply.text?.clear()
                    toast("Respuesta enviada")
                    loadDetail()
                } else {
                    toast("Error al enviar respuesta")
                }
            } catch (e: Exception) {
                toast("Sin conexión")
            } finally {
                binding.btnSendReply.isEnabled = true
            }
        }
    }

    // ─── Reply Adapter (inner, simple) ───────────────────────────────────────

    inner class ReplyAdapter : ListAdapter<ForumReply, ReplyAdapter.ReplyVH>(
        object : DiffUtil.ItemCallback<ForumReply>() {
            override fun areItemsTheSame(a: ForumReply, b: ForumReply) = a.id == b.id
            override fun areContentsTheSame(a: ForumReply, b: ForumReply) = a == b
        }
    ) {
        inner class ReplyVH(val binding: ItemForumReplyBinding) :
            RecyclerView.ViewHolder(binding.root)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ReplyVH {
            val binding = ItemForumReplyBinding.inflate(
                LayoutInflater.from(parent.context), parent, false
            )
            return ReplyVH(binding)
        }

        override fun onBindViewHolder(holder: ReplyVH, position: Int) {
            val reply = getItem(position)
            with(holder.binding) {
                tvReplyContent.text = reply.contenido ?: ""
                tvReplyAuthor.text = "// ${(reply.autor ?: "USUARIO").uppercase()}"
                tvReplyDate.text = reply.fecha ?: ""
            }
        }
    }
}
