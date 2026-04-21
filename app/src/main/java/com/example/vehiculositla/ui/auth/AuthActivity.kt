package com.example.vehiculositla.ui.auth

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.vehiculositla.R
import com.example.vehiculositla.data.local.SessionManager

class AuthActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_auth)

        val session = SessionManager(this)
        if (session.isLoggedIn()) {
            navigateToMain()
            return
        }

        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction()
                .replace(R.id.auth_container, LoginFragment())
                .commit()
        }
    }

    fun showRegister() {
        supportFragmentManager.beginTransaction()
            .replace(R.id.auth_container, RegisterFragment())
            .addToBackStack(null)
            .commit()
    }

    fun showActivate(matricula: String) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.auth_container, ActivateFragment.newInstance(matricula))
            .addToBackStack(null)
            .commit()
    }

    fun showLogin() {
        supportFragmentManager.popBackStack(null,
            androidx.fragment.app.FragmentManager.POP_BACK_STACK_INCLUSIVE)
    }

    fun navigateToMain() {
        val intent = android.content.Intent(this,
            com.example.vehiculositla.ui.main.MainActivity::class.java)
        startActivity(intent)
        finish()
    }
}
