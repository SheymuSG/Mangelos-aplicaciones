package com.mangelos.mangelos

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.mangelos.mangelos.databinding.ActivityCartBinding
import com.mangelos.mangelos.models.CartItem
import com.mangelos.mangelos.models.UpdateCartQuantityRequest
import com.mangelos.mangelos.network.RetrofitClient
import com.mangelos.mangelos.utils.SessionManager
import kotlinx.coroutines.launch

class CartActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCartBinding
    private lateinit var adapter: CartAdapter
    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCartBinding.inflate(layoutInflater)
        setContentView(binding.root)

        sessionManager = SessionManager(this)
        setupRecyclerView()
        setupListeners()
    }

    override fun onResume() {
        super.onResume()
        loadCartContents()
    }

    private fun setupRecyclerView() {
        adapter = CartAdapter(
            cartItems = emptyList(),
            onRemoveClicked = { cartItem -> removeItem(cartItem) },
            onQuantityChanged = { cartItem, newQuantity -> updateQuantity(cartItem, newQuantity) }
        )
        binding.rvCartItems.layoutManager = LinearLayoutManager(this)
        binding.rvCartItems.adapter = adapter
    }

    private fun setupListeners() {
        binding.btnCheckout.setOnClickListener { performCheckout() }
    }

    private fun loadCartContents() {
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
                val response = RetrofitClient.getInstance(this@CartActivity).getCartContents(userId)
                showLoading(false)
                if (response.isSuccessful && response.body() != null) {
                    val cartItems = response.body()!!
                    if (cartItems.isEmpty()) {
                        showEmptyView(true)
                    } else {
                        showEmptyView(false)
                        adapter.updateList(cartItems)
                        updateTotal(cartItems)
                    }
                } else {
                    showError("Error al cargar el carrito: ${response.message()}")
                }
            } catch (e: Exception) {
                showLoading(false)
                showError("Error de red: ${e.message}")
            }
        }
    }

    private fun removeItem(cartItem: CartItem) {
        lifecycleScope.launch {
            try {
                val response = RetrofitClient.getInstance(this@CartActivity).removeFromCart(cartItem.id)
                if (response.isSuccessful) {
                    Toast.makeText(this@CartActivity, "Producto eliminado", Toast.LENGTH_SHORT).show()
                    loadCartContents() // Recargar
                } else {
                    showError("Error al eliminar el producto")
                }
            } catch (e: Exception) {
                showError("Error de red: ${e.message}")
            }
        }
    }

    private fun updateQuantity(cartItem: CartItem, newQuantity: Int) {
        lifecycleScope.launch {
            try {
                val request = UpdateCartQuantityRequest(newQuantity)
                val response = RetrofitClient.getInstance(this@CartActivity).updateCartItemQuantity(cartItem.id, request)
                if (response.isSuccessful) {
                    loadCartContents() // Recargar para actualizar precios y total
                } else {
                    showError("Error al actualizar la cantidad")
                }
            } catch (e: Exception) {
                showError("Error de red: ${e.message}")
            }
        }
    }

    private fun performCheckout() {
        if (adapter.itemCount == 0) {
            showError("El carrito está vacío")
            return
        }
        lifecycleScope.launch {
            try {
                val response = RetrofitClient.getInstance(this@CartActivity).createOrder()
                if(response.isSuccessful) {
                    Toast.makeText(this@CartActivity, "¡Compra realizada con éxito!", Toast.LENGTH_LONG).show()
                    finish()
                } else {
                    showError("No se pudo procesar la compra")
                }
            } catch (e: Exception) {
                showError("Error de red: ${e.message}")
            }
        }
    }

    private fun updateTotal(items: List<CartItem>) {
        val total = items.sumOf { (it._product?.price ?: 0.0) * it.quantity }
        binding.tvTotalAmount.text = "$${String.format("%.2f", total)}"
    }

    private fun showLoading(isLoading: Boolean) {
        binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        binding.rvCartItems.visibility = if (isLoading) View.GONE else View.VISIBLE
        binding.tvEmptyCart.visibility = View.GONE
    }

    private fun showEmptyView(isEmpty: Boolean) {
        binding.tvEmptyCart.visibility = if (isEmpty) View.VISIBLE else View.GONE
        binding.rvCartItems.visibility = if (isEmpty) View.GONE else View.VISIBLE
        binding.bottomCard.visibility = if (isEmpty) View.GONE else View.VISIBLE
    }

    private fun showError(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }
}
