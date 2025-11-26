package com.mangelos.mangelos

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.mangelos.mangelos.databinding.ActivityUserManagementBinding
import com.mangelos.mangelos.models.User
import com.mangelos.mangelos.models.UserStatusRequest
import com.mangelos.mangelos.network.RetrofitClient
import kotlinx.coroutines.launch

class UserManagementActivity : AppCompatActivity() {

    private lateinit var binding: ActivityUserManagementBinding
    private lateinit var adapter: AdminUserAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityUserManagementBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()
        loadUsers()
    }

    private fun setupRecyclerView() {
        adapter = AdminUserAdapter(emptyList()) { user, isChecked ->
            updateUserStatus(user, isChecked)
        }
        binding.rvUsers.layoutManager = LinearLayoutManager(this)
        binding.rvUsers.adapter = adapter
    }

    private fun loadUsers() {
        showLoading(true)
        lifecycleScope.launch {
            try {
                val response = RetrofitClient.getInstance(this@UserManagementActivity).getUsers()
                showLoading(false)
                if (response.isSuccessful && response.body() != null) {
                    val users = response.body()!!
                    if (users.isEmpty()) {
                        showStatus("No hay usuarios registrados")
                    } else {
                        binding.tvStatus.visibility = View.GONE
                        adapter.updateList(users)
                    }
                } else {
                    showStatus("Error al cargar los usuarios")
                }
            } catch (e: Exception) {
                showLoading(false)
                showStatus("Error de red: ${e.message}")
            }
        }
    }

    private fun updateUserStatus(user: User, isChecked: Boolean) {
        val newStatus = if (isChecked) "active" else "blocked"
        lifecycleScope.launch {
            try {
                val response = RetrofitClient.getInstance(this@UserManagementActivity)
                    .updateUserStatus(user.id, UserStatusRequest(newStatus))

                if (response.isSuccessful) {
                    Toast.makeText(this@UserManagementActivity, "Estado de ${user.name} actualizado", Toast.LENGTH_SHORT).show()
                    // No es necesario recargar toda la lista, el adapter ya se actualizó visualmente.
                    // Pero si quisiéramos ser 100% correctos, la recargaríamos para tener el dato más fresco.
                    // loadUsers()
                } else {
                    Toast.makeText(this@UserManagementActivity, "Error al actualizar estado", Toast.LENGTH_SHORT).show()
                    loadUsers() // Revertir el cambio visual
                }
            } catch (e: Exception) {
                Toast.makeText(this@UserManagementActivity, "Error de red: ${e.message}", Toast.LENGTH_SHORT).show()
                loadUsers() // Revertir el cambio visual
            }
        }
    }

    private fun showLoading(isLoading: Boolean) {
        binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        binding.rvUsers.visibility = if (isLoading) View.GONE else View.VISIBLE
        binding.tvStatus.visibility = View.GONE
    }

    private fun showStatus(message: String) {
        binding.tvStatus.text = message
        binding.tvStatus.visibility = View.VISIBLE
        binding.rvUsers.visibility = View.GONE
    }
}
