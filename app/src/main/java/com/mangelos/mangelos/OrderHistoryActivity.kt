package com.mangelos.mangelos

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.mangelos.mangelos.databinding.ActivityOrderHistoryBinding
import com.mangelos.mangelos.network.RetrofitClient
import com.mangelos.mangelos.utils.SessionManager
import kotlinx.coroutines.launch

class OrderHistoryActivity : AppCompatActivity() {

    private lateinit var binding: ActivityOrderHistoryBinding
    private lateinit var adapter: OrderHistoryAdapter
    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityOrderHistoryBinding.inflate(layoutInflater)
        setContentView(binding.root)

        sessionManager = SessionManager(this)
        setupRecyclerView()
        loadOrderHistory()
    }

    private fun setupRecyclerView() {
        adapter = OrderHistoryAdapter(emptyList())
        binding.rvOrderHistory.layoutManager = LinearLayoutManager(this)
        binding.rvOrderHistory.adapter = adapter
    }

    private fun loadOrderHistory() {
        showLoading(true)
        val userId = sessionManager.getUserId()
        if (userId == null) {
            showError("Error: Sesión no encontrada")
            showLoading(false)
            showEmptyView(true)
            return
        }

        lifecycleScope.launch {
            try {
                val response = RetrofitClient.getInstance(this@OrderHistoryActivity).getMyOrders(userId)
                showLoading(false)
                if (response.isSuccessful && response.body() != null) {
                    val orders = response.body()!!
                    if (orders.isEmpty()) {
                        showEmptyView(true)
                    } else {
                        showEmptyView(false)
                        adapter.updateList(orders)
                    }
                } else {
                    showError("Error al cargar el historial")
                }
            } catch (e: Exception) {
                showLoading(false)
                showError("Error de red: ${e.message}")
            }
        }
    }

    private fun showLoading(isLoading: Boolean) {
        binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        binding.rvOrderHistory.visibility = if (isLoading) View.GONE else View.VISIBLE
        binding.tvEmptyHistory.visibility = View.GONE
    }

    private fun showEmptyView(isEmpty: Boolean) {
        binding.tvEmptyHistory.visibility = if (isEmpty) View.VISIBLE else View.GONE
        binding.rvOrderHistory.visibility = if (isEmpty) View.GONE else View.VISIBLE
    }

    private fun showError(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}
