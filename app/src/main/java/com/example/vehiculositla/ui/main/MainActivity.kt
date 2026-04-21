package com.example.vehiculositla.ui.main

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.NavController
import androidx.navigation.NavOptions
import androidx.navigation.fragment.NavHostFragment
import com.example.vehiculositla.R
import com.example.vehiculositla.data.api.SessionExpiredHandler
import com.example.vehiculositla.data.local.SessionManager
import com.example.vehiculositla.databinding.ActivityMainBinding
import com.example.vehiculositla.ui.auth.AuthActivity

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var navController: NavController

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val navHost = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        navController = navHost.navController

        setupBottomNav()
        setupSessionExpiredHandler()
    }

    private fun setupSessionExpiredHandler() {
        SessionExpiredHandler.onSessionExpired = {
            runOnUiThread {
                SessionManager(this).clearSession()
                startActivity(
                    Intent(this, AuthActivity::class.java).apply {
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    }
                )
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        SessionExpiredHandler.onSessionExpired = null
    }

    private fun setupBottomNav() {
        binding.bottomNav.setOnItemSelectedListener { item ->
            val options = NavOptions.Builder()
                .setLaunchSingleTop(true)
                .setRestoreState(true)
                .setPopUpTo(
                    navController.graph.startDestinationId,
                    inclusive = false,
                    saveState = true
                )
                .build()
            try {
                navController.navigate(item.itemId, null, options)
                true
            } catch (e: IllegalArgumentException) {
                false
            }
        }

        navController.addOnDestinationChangedListener { _, destination, _ ->
            val menu = binding.bottomNav.menu
            for (i in 0 until menu.size()) {
                if (menu.getItem(i).itemId == destination.id) {
                    menu.getItem(i).isChecked = true
                    break
                }
            }
        }
    }
}
