package com.mangelos.mangelos

import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.mangelos.mangelos.databinding.ItemCartBinding
import com.mangelos.mangelos.models.CartItem

class CartAdapter(
    private var cartItems: List<CartItem>,
    private val onRemoveClicked: (CartItem) -> Unit,
    private val onQuantityChanged: (CartItem, Int) -> Unit
) : RecyclerView.Adapter<CartAdapter.CartViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CartViewHolder {
        val binding = ItemCartBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return CartViewHolder(binding)
    }

    override fun onBindViewHolder(holder: CartViewHolder, position: Int) {
        holder.bind(cartItems[position])
    }

    override fun getItemCount(): Int = cartItems.size

    fun updateList(newCartItems: List<CartItem>) {
        cartItems = newCartItems
        notifyDataSetChanged()
    }

    inner class CartViewHolder(private val binding: ItemCartBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(cartItem: CartItem) {
            cartItem._product?.let { product ->
                // Si el producto existe, mostramos sus datos
                binding.tvProductName.text = product.name
                binding.tvProductPrice.text = "$${String.format("%.2f", product.price * cartItem.quantity)}"
                binding.tvQuantity.text = cartItem.quantity.toString()

                product.image?.firstOrNull()?.url?.let {
                    Glide.with(itemView.context).load(it).into(binding.ivProductImage)
                }

                val atMaxStock = cartItem.quantity >= product.stock
                binding.btnIncreaseQuantity.isEnabled = !atMaxStock
                binding.btnDecreaseQuantity.isEnabled = true
                binding.btnRemoveItem.isEnabled = true

                binding.btnRemoveItem.setOnClickListener {
                    onRemoveClicked(cartItem)
                }
                binding.btnIncreaseQuantity.setOnClickListener {
                    if (!atMaxStock) {
                        onQuantityChanged(cartItem, cartItem.quantity + 1)
                    } else {
                        Toast.makeText(itemView.context, "No hay más stock disponible", Toast.LENGTH_SHORT).show()
                    }
                }
                binding.btnDecreaseQuantity.setOnClickListener {
                    if (cartItem.quantity > 1) {
                        onQuantityChanged(cartItem, cartItem.quantity - 1)
                    } else {
                        onRemoveClicked(cartItem)
                    }
                }
            } ?: run {
                // Si el producto es nulo, mostramos un estado de error
                binding.tvProductName.text = "Producto no disponible"
                binding.tvProductPrice.text = ""
                binding.tvQuantity.text = ""
                binding.btnIncreaseQuantity.isEnabled = false
                binding.btnDecreaseQuantity.isEnabled = false
                binding.btnRemoveItem.isEnabled = true // Permitir eliminarlo
                binding.btnRemoveItem.setOnClickListener {
                    onRemoveClicked(cartItem)
                }
            }
        }
    }
}
