package com.example.vehiculositla.utils

import android.content.Context
import android.view.View
import android.widget.Toast
import com.google.gson.Gson

fun View.visible() { visibility = View.VISIBLE }
fun View.gone() { visibility = View.GONE }
fun View.invisible() { visibility = View.INVISIBLE }

fun Context.toast(msg: String) = Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()

fun Any.toJson(): String = Gson().toJson(this)

fun formatMoney(amount: Double?): String =
    if (amount == null) "RD\$0.00"
    else "RD\$%.2f".format(amount)

/**
 * Resuelve la URL de una imagen del API.
 * Si ya es una URL completa (http/https) la devuelve tal cual.
 * Si es un path relativo, construye la URL del proxy.
 */
fun resolveImageUrl(path: String?): String? {
    if (path.isNullOrEmpty()) return null
    // Si ya es una URL completa o un path de assets/file, lo devolvemos tal cual
    if (path.startsWith("http://") || 
        path.startsWith("https://") || 
        path.startsWith("file://") || 
        path.startsWith("content://")) {
        return path
    }
    // De lo contrario, usamos el proxy del API codificando el path
    return try {
        val encodedPath = java.net.URLEncoder.encode(path, "UTF-8")
        "https://taller-itla.ia3x.com/api/imagen?path=$encodedPath"
    } catch (e: Exception) {
        "https://taller-itla.ia3x.com/api/imagen?path=$path"
    }
}
