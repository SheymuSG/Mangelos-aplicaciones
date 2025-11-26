package com.mangelos.mangelos

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.mangelos.mangelos.databinding.ItemAdminUserBinding
import com.mangelos.mangelos.models.User

class AdminUserAdapter(
    private var users: List<User>,
    private val onStatusChanged: (User, Boolean) -> Unit
) : RecyclerView.Adapter<AdminUserAdapter.UserViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): UserViewHolder {
        val binding = ItemAdminUserBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return UserViewHolder(binding)
    }

    override fun onBindViewHolder(holder: UserViewHolder, position: Int) {
        holder.bind(users[position])
    }

    override fun getItemCount(): Int = users.size

    fun updateList(newUsers: List<User>) {
        users = newUsers
        notifyDataSetChanged()
    }

    inner class UserViewHolder(private val binding: ItemAdminUserBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(user: User) {
            binding.tvUserName.text = user.name
            binding.tvUserEmail.text = user.email
            binding.tvUserRole.text = user.role

            // Configurar el switch sin activar el listener
            binding.swUserStatus.setOnCheckedChangeListener(null)
            val isActive = user.status == "active"
            binding.swUserStatus.isChecked = isActive
            binding.swUserStatus.text = if (isActive) "Activo" else "Bloqueado"

            // Ahora sí, añadir el listener para futuras interacciones
            binding.swUserStatus.setOnCheckedChangeListener { _, isChecked ->
                onStatusChanged(user, isChecked)
            }
        }
    }
}
