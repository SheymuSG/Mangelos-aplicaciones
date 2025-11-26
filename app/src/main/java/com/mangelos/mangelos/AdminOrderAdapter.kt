package com.mangelos.mangelos

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.mangelos.mangelos.databinding.ItemAdminOrderBinding
import com.mangelos.mangelos.models.Order
import java.text.SimpleDateFormat
import java.util.*

class AdminOrderAdapter(
    private var orders: List<Order>,
    private val onActionClicked: (Order, String) -> Unit
) : RecyclerView.Adapter<AdminOrderAdapter.OrderViewHolder>() {

    private val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OrderViewHolder {
        val binding = ItemAdminOrderBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return OrderViewHolder(binding)
    }

    override fun onBindViewHolder(holder: OrderViewHolder, position: Int) {
        holder.bind(orders[position])
    }

    override fun getItemCount(): Int = orders.size

    fun updateList(newOrders: List<Order>) {
        orders = newOrders
        notifyDataSetChanged()
    }

    inner class OrderViewHolder(private val binding: ItemAdminOrderBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(order: Order) {
            binding.tvOrderId.text = "Orden #${order.id}"
            binding.tvOrderStatus.text = order.status.uppercase()
            binding.tvOrderTotal.text = "Total: $${order.total}"
            binding.tvOrderDate.text = "Fecha: ${dateFormat.format(Date(order.created_at))}"

            // Gestionar visibilidad de los botones según el estado
            when (order.status.lowercase()) {
                "pending" -> {
                    binding.btnApproveOrder.visibility = View.VISIBLE
                    binding.btnRejectOrder.visibility = View.VISIBLE
                    binding.btnShipOrder.visibility = View.GONE
                }
                "approved" -> {
                    binding.btnApproveOrder.visibility = View.GONE
                    binding.btnRejectOrder.visibility = View.VISIBLE
                    binding.btnShipOrder.visibility = View.VISIBLE
                }
                else -> { // "shipped", "rejected", etc.
                    binding.llOrderActions.visibility = View.GONE
                }
            }

            // Listeners
            binding.btnApproveOrder.setOnClickListener { onActionClicked(order, "approved") }
            binding.btnRejectOrder.setOnClickListener { onActionClicked(order, "rejected") }
            binding.btnShipOrder.setOnClickListener { onActionClicked(order, "shipped") }
        }
    }
}
