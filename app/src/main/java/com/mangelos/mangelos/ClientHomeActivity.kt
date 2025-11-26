package com.mangelos.mangelos

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.mangelos.mangelos.databinding.ActivityClientHomeBinding
import com.mangelos.mangelos.models.CartRequest
import com.mangelos.mangelos.models.Product
import com.mangelos.mangelos.network.RetrofitClient
import com.mangelos.mangelos.utils.SessionManager
import kotlinx.coroutines.launch

class ClientHomeActivity : AppCompatActivity() {

    private lateinit var binding: ActivityClientHomeBinding
    private lateinit var adapter: ProductAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityClientHomeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        setupRecyclerView()
    }

    override fun onResume() {
        super.onResume()
        loadProducts()
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.client_home_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.menu_cart -> {
                startActivity(Intent(this, CartActivity::class.java))
                true
            }
            R.id.menu_order_history -> {
                startActivity(Intent(this, OrderHistoryActivity::class.java))
                true
            }
            R.id.menu_logout -> {
                SessionManager(this).logout()
                val intent = Intent(this, LoginActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun setupRecyclerView() {
        adapter = ProductAdapter(emptyList()) { product ->
            addToCart(product)
        }
        binding.rvProducts.layoutManager = LinearLayoutManager(this)
        binding.rvProducts.adapter = adapter
    }

    private fun loadProducts() {
        showLoading(true)
        lifecycleScope.launch {
            try {
                val response = RetrofitClient.getInstance(this@ClientHomeActivity).getProducts()
                showLoading(false)
                if (response.isSuccessful && response.body() != null) {
                    val products = response.body()!!
                    if (products.isEmpty()) {
                        showStatus("No hay productos disponibles por el momento")
                    } else {
                        binding.tvStatus.visibility = View.GONE
                        adapter.updateList(products)
                    }
                } else {
                    showStatus("Error al cargar los productos")
                }
            } catch (e: Exception) {
                showLoading(false)
                showStatus("Error de red: ${e.message}")
            }
        }
    }

    private fun addToCart(product: Product) {
        lifecycleScope.launch {
            try {
                val request = CartRequest(product_id = product.id, quantity = 1)
                val response = RetrofitClient.getInstance(this@ClientHomeActivity).addToCart(request)
                if (response.isSuccessful) {
                    Toast.makeText(this@ClientHomeActivity, "Añadido: ${product.name}", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this@ClientHomeActivity, "Error al añadir al carrito", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                e.printStackTrace()
                Toast.makeText(this@ClientHomeActivity, "Error: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun showLoading(isLoading: Boolean) {
        binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        binding.rvProducts.visibility = if (isLoading) View.GONE else View.VISIBLE
        binding.tvStatus.visibility = View.GONE
    }

    private fun showStatus(message: String) {
        binding.tvStatus.text = message
        binding.tvStatus.visibility = View.VISIBLE
        binding.rvProducts.visibility = View.GONE
    }
}
