package com.mangelos.mangelos

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.mangelos.mangelos.databinding.ActivityOrderManagementBinding
import com.mangelos.mangelos.models.Order
import com.mangelos.mangelos.models.OrderStatusRequest
import com.mangelos.mangelos.network.RetrofitClient
import kotlinx.coroutines.launch

class OrderManagementActivity : AppCompatActivity() {

    private lateinit var binding: ActivityOrderManagementBinding
    private lateinit var adapter: AdminOrderAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityOrderManagementBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()
        loadOrders()
    }

    private fun setupRecyclerView() {
        adapter = AdminOrderAdapter(emptyList()) { order, newStatus ->
            updateOrderStatus(order, newStatus)
        }
        binding.rvOrders.layoutManager = LinearLayoutManager(this)
        binding.rvOrders.adapter = adapter
    }

    private fun loadOrders() {
        showLoading(true)
        lifecycleScope.launch {
            try {
                val response = RetrofitClient.getInstance(this@OrderManagementActivity).getAllOrders()
                showLoading(false)
                if (response.isSuccessful && response.body() != null) {
                    val activeOrders = response.body()!!
                        .filter { it.status.lowercase() == "pending" || it.status.lowercase() == "approved" }
                    if (activeOrders.isEmpty()) {
                        showStatus("No hay órdenes pendientes para gestionar")
                    } else {
                        binding.tvStatus.visibility = View.GONE
                        adapter.updateList(activeOrders)
                    }
                } else {
                    showStatus("Error al cargar las órdenes")
                }
            } catch (e: Exception) {
                showLoading(false)
                showStatus("Error de red: ${e.message}")
            }
        }
    }

    private fun updateOrderStatus(order: Order, newStatus: String) {
        lifecycleScope.launch {
            try {
                val response = RetrofitClient.getInstance(this@OrderManagementActivity)
                    .updateOrderStatus(order.id, OrderStatusRequest(newStatus))

                if (response.isSuccessful) {
                    Toast.makeText(this@OrderManagementActivity, "Orden #${order.id} actualizada a $newStatus", Toast.LENGTH_SHORT).show()
                    loadOrders() // Recargar la lista para reflejar los cambios
                } else {
                    Toast.makeText(this@OrderManagementActivity, "Error al actualizar la orden", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@OrderManagementActivity, "Error de red: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun showLoading(isLoading: Boolean) {
        binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        binding.rvOrders.visibility = if (isLoading) View.GONE else View.VISIBLE
        binding.tvStatus.visibility = View.GONE
    }

    private fun showStatus(message: String) {
        binding.tvStatus.text = message
        binding.tvStatus.visibility = View.VISIBLE
        binding.rvOrders.visibility = View.GONE
    }
}
