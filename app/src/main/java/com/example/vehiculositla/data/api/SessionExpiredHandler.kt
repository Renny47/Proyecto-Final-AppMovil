package com.example.vehiculositla.data.api

object SessionExpiredHandler {
    var onSessionExpired: (() -> Unit)? = null

    fun notifyExpired() {
        onSessionExpired?.invoke()
    }
}
