package com.example.vehiculositla

import android.app.Application
import com.example.vehiculositla.data.local.SessionManager

class VehiculosApp : Application() {

    companion object {
        lateinit var instance: VehiculosApp
            private set
        
        val session: SessionManager by lazy {
            SessionManager(instance)
        }
    }

    override fun onCreate() {
        super.onCreate()
        instance = this
    }
}
