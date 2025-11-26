package com.mangelos.mangelos

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.mangelos.mangelos.databinding.ItemAdminProductBinding
import com.mangelos.mangelos.models.Product

class AdminProductAdapter(
    private var products: List<Product>,
    private val onEditClicked: (Product) -> Unit,
    private val onDeleteClicked: (Product) -> Unit
) : RecyclerView.Adapter<AdminProductAdapter.ProductViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductViewHolder {
        val binding = ItemAdminProductBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ProductViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ProductViewHolder, position: Int) {
        val product = products[position]
        holder.bind(product)
    }

    override fun getItemCount(): Int = products.size

    fun updateList(newProducts: List<Product>) {
        products = newProducts
        notifyDataSetChanged() // Se notifica al adapter para que se redibuje
    }

    inner class ProductViewHolder(private val binding: ItemAdminProductBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(product: Product) {
            binding.tvProductName.text = product.name
            binding.tvProductPrice.text = "$${product.price}"

            // Cargar imagen con Glide
            product.image?.firstOrNull()?.url?.let {
                Glide.with(itemView.context)
                    .load(it)
                    .into(binding.ivProductImage)
            }

            // Listeners para los botones
            binding.btnEditProduct.setOnClickListener { onEditClicked(product) }
            binding.btnDeleteProduct.setOnClickListener { onDeleteClicked(product) }
        }
    }
}
