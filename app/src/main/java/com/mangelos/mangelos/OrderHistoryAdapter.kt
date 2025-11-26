package com.mangelos.mangelos

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.mangelos.mangelos.databinding.ItemOrderHistoryBinding
import com.mangelos.mangelos.models.Order
import java.text.SimpleDateFormat
import java.util.*

class OrderHistoryAdapter(
    private var orders: List<Order>
) : RecyclerView.Adapter<OrderHistoryAdapter.OrderHistoryViewHolder>() {

    private val dateFormat = SimpleDateFormat("dd MMMM yyyy", Locale.getDefault())

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OrderHistoryViewHolder {
        val binding = ItemOrderHistoryBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return OrderHistoryViewHolder(binding)
    }

    override fun onBindViewHolder(holder: OrderHistoryViewHolder, position: Int) {
        holder.bind(orders[position])
    }

    override fun getItemCount(): Int = orders.size

    fun updateList(newOrders: List<Order>) {
        orders = newOrders
        notifyDataSetChanged()
    }

    inner class OrderHistoryViewHolder(private val binding: ItemOrderHistoryBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(order: Order) {
            binding.tvOrderId.text = "Orden #${order.id}"
            binding.tvOrderDate.text = dateFormat.format(Date(order.created_at))
            binding.tvOrderTotal.text = "Total: $${String.format("%.2f", order.total)}"
            binding.tvOrderStatus.text = order.status.uppercase()

            // Cambiar color del estado para que sea más visual
            val statusColor = when (order.status.lowercase()) {
                "shipped" -> "#4CAF50" // Verde
                "approved" -> "#2196F3" // Azul
                "pending" -> "#FF9800" // Naranja
                "rejected" -> "#F44336" // Rojo
                else -> "#9E9E9E" // Gris
            }
            binding.tvOrderStatus.setBackgroundColor(Color.parseColor(statusColor))
        }
    }
}
