package com.mangelos.mangelos

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.mangelos.mangelos.databinding.ActivityLoginBinding
import com.mangelos.mangelos.models.LoginRequest
import com.mangelos.mangelos.network.RetrofitClient
import com.mangelos.mangelos.utils.SessionManager
import kotlinx.coroutines.launch

class LoginActivity : AppCompatActivity() {
    private lateinit var binding: ActivityLoginBinding
    private lateinit var session: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)
        session = SessionManager(this)

        // Si ya hay sesión, saltar a la pantalla correspondiente
        if (session.getToken() != null) {
            redirectBasedOnRole(session.getRole())
        }

        binding.btnLogin.setOnClickListener {
            val email = binding.etEmail.text.toString()
            val pass = binding.etPassword.text.toString()
            if (email.isNotEmpty() && pass.isNotEmpty()) {
                performLogin(email, pass)
            } else {
                Toast.makeText(this, "Faltan datos", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun performLogin(email: String, pass: String) {
        lifecycleScope.launch {
            try {
                val api = RetrofitClient.getInstance(this@LoginActivity)
                val response = api.login(LoginRequest(email, pass))

                if (response.isSuccessful && response.body() != null) {
                    val loginData = response.body()!!
                    // Guardar sesión
                    session.saveSession(loginData.authToken, loginData.user.role, loginData.user.id)

                    Toast.makeText(this@LoginActivity, "Bienvenido ${loginData.user.name}", Toast.LENGTH_SHORT).show()
                    redirectBasedOnRole(loginData.user.role)
                } else {
                    Toast.makeText(this@LoginActivity, "Error: Email o contraseña incorrectos", Toast.LENGTH_LONG).show()
                }

            } catch (e: Exception) {
                // Esto nos mostrará el error real técnico en la pantalla
                Toast.makeText(this@LoginActivity, "Error de red: ${e.message}", Toast.LENGTH_LONG).show()
                e.printStackTrace() // Esto lo imprime en la consola de abajo (Logcat)
            }
        }
    }

    private fun redirectBasedOnRole(role: String?) {
        if (role.equals("administrator", ignoreCase = true)) {
            startActivity(Intent(this, AdminMainActivity::class.java))
        } else {
            startActivity(Intent(this, ClientHomeActivity::class.java))
        }
        finish()
    }
}