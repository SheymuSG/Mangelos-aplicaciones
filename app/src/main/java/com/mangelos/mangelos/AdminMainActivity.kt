package com.mangelos.mangelos

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.mangelos.mangelos.databinding.ActivityAdminMainBinding
import com.mangelos.mangelos.models.Product
import com.mangelos.mangelos.network.RetrofitClient
import com.mangelos.mangelos.utils.SessionManager
import kotlinx.coroutines.launch

class AdminMainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAdminMainBinding
    private lateinit var adapter: AdminProductAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAdminMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar) // Configurar la Toolbar

        setupRecyclerView()
        setupListeners()
    }

    override fun onResume() {
        super.onResume()
        loadProducts()
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.admin_main_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.menu_manage_users -> {
                startActivity(Intent(this, UserManagementActivity::class.java))
                true
            }
            R.id.menu_manage_orders -> {
                startActivity(Intent(this, OrderManagementActivity::class.java))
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
        adapter = AdminProductAdapter(
            products = emptyList(),
            onEditClicked = { product ->
                val intent = Intent(this, ProductCreateActivity::class.java).apply {
                    putExtra("PRODUCT_ID", product.id)
                }
                startActivity(intent)
            },
            onDeleteClicked = { product ->
                showDeleteConfirmationDialog(product)
            }
        )
        binding.rvAdminProducts.layoutManager = LinearLayoutManager(this)
        binding.rvAdminProducts.adapter = adapter
    }

    private fun setupListeners() {
        binding.fabAddProduct.setOnClickListener {
            val intent = Intent(this, ProductCreateActivity::class.java)
            startActivity(intent)
        }
    }

    private fun loadProducts() {
        showLoading(true)
        lifecycleScope.launch {
            try {
                val response = RetrofitClient.getInstance(this@AdminMainActivity).getProducts()
                showLoading(false)
                if (response.isSuccessful && response.body() != null) {
                    val products = response.body()!!
                    if (products.isEmpty()) {
                        showStatus("No hay productos. ¡Añade uno nuevo!")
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

    private fun showDeleteConfirmationDialog(product: Product) {
        AlertDialog.Builder(this)
            .setTitle("Confirmar Borrado")
            .setMessage("¿Estás seguro de que quieres eliminar el producto '${product.name}'? Esta acción no se puede deshacer.")
            .setPositiveButton("Eliminar") { _, _ -> deleteProduct(product) }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun deleteProduct(product: Product) {
        lifecycleScope.launch {
            try {
                val response = RetrofitClient.getInstance(this@AdminMainActivity).deleteProduct(product.id)
                if (response.isSuccessful) {
                    Toast.makeText(this@AdminMainActivity, "Producto eliminado", Toast.LENGTH_SHORT).show()
                    loadProducts() // Recargar
                } else {
                    Toast.makeText(this@AdminMainActivity, "Error al eliminar el producto", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@AdminMainActivity, "Error de red: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun showLoading(isLoading: Boolean) {
        binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        binding.rvAdminProducts.visibility = if (isLoading) View.GONE else View.VISIBLE
        binding.tvStatus.visibility = View.GONE
    }

    private fun showStatus(message: String) {
        binding.tvStatus.text = message
        binding.tvStatus.visibility = View.VISIBLE
        binding.rvAdminProducts.visibility = View.GONE
    }
}
