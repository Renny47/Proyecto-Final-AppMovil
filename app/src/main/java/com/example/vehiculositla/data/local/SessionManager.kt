package com.example.vehiculositla.data.local

import android.content.Context
import android.content.SharedPreferences

class SessionManager(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    companion object {
        private const val PREFS_NAME = "itla_session"
        private const val KEY_TOKEN = "token"
        private const val KEY_REFRESH_TOKEN = "refresh_token"
        private const val KEY_USER_ID = "user_id"
        private const val KEY_NOMBRE = "nombre"
        private const val KEY_APELLIDO = "apellido"
        private const val KEY_MATRICULA = "matricula"
        private const val KEY_FOTO_URL = "foto_url"
        private const val KEY_CORREO = "correo"
        private const val KEY_GRUPO = "grupo"
    }

    fun saveSession(
        token: String,
        refreshToken: String,
        userId: Int,
        nombre: String?,
        apellido: String?,
        matricula: String?,
        fotoUrl: String?,
        correo: String?,
        grupo: String?
    ) {
        prefs.edit().apply {
            putString(KEY_TOKEN, token)
            putString(KEY_REFRESH_TOKEN, refreshToken)
            putInt(KEY_USER_ID, userId)
            putString(KEY_NOMBRE, nombre)
            putString(KEY_APELLIDO, apellido)
            putString(KEY_MATRICULA, matricula)
            putString(KEY_FOTO_URL, fotoUrl)
            putString(KEY_CORREO, correo)
            putString(KEY_GRUPO, grupo)
            apply()
        }
    }

    fun getToken(): String? = prefs.getString(KEY_TOKEN, null)
    fun getBearerToken(): String = "Bearer ${getToken()}"
    fun getRefreshToken(): String? = prefs.getString(KEY_REFRESH_TOKEN, null)
    fun getUserId(): Int = prefs.getInt(KEY_USER_ID, -1)
    fun getNombre(): String? = prefs.getString(KEY_NOMBRE, null)
    fun getApellido(): String? = prefs.getString(KEY_APELLIDO, null)
    fun getMatricula(): String? = prefs.getString(KEY_MATRICULA, null)
    fun getFotoUrl(): String? = prefs.getString(KEY_FOTO_URL, null)
    fun getCorreo(): String? = prefs.getString(KEY_CORREO, null)
    fun getGrupo(): String? = prefs.getString(KEY_GRUPO, null)
    fun isLoggedIn(): Boolean = getToken() != null

    fun updateFotoUrl(url: String) {
        prefs.edit().putString(KEY_FOTO_URL, url).apply()
    }

    fun updateToken(token: String, refreshToken: String) {
        prefs.edit()
            .putString(KEY_TOKEN, token)
            .putString(KEY_REFRESH_TOKEN, refreshToken)
            .apply()
    }

    fun clearSession() {
        prefs.edit().clear().apply()
    }
}
