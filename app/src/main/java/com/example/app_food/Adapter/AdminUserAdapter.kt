package com.example.app_food.Adapter

import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.app_food.Model.AdminUserModel
import com.example.app_food.R

class AdminUserAdapter(
    private val userList: ArrayList<AdminUserModel>,
    private val onEditClick: (AdminUserModel) -> Unit,
    private val onDeleteClick: (AdminUserModel) -> Unit
) : RecyclerView.Adapter<AdminUserAdapter.UserViewHolder>() {

    class UserViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val avatarImg: ImageView = itemView.findViewById(R.id.avatarImg)
        val usernameTxt: TextView = itemView.findViewById(R.id.usernameTxt)
        val emailTxt: TextView = itemView.findViewById(R.id.emailTxt)
        val phoneTxt: TextView = itemView.findViewById(R.id.phoneTxt)
        val addressTxt: TextView = itemView.findViewById(R.id.addressTxt)
        val roleTxt: TextView = itemView.findViewById(R.id.roleTxt)
        val editBtn: TextView = itemView.findViewById(R.id.editBtn)
        val deleteBtn: TextView = itemView.findViewById(R.id.deleteBtn)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): UserViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.viewholder_admin_user, parent, false)

        return UserViewHolder(view)
    }

    override fun getItemCount(): Int = userList.size

    override fun onBindViewHolder(holder: UserViewHolder, position: Int) {
        val user = userList[position]

        holder.usernameTxt.text =
            if (user.username.isNotEmpty()) {
                user.username
            } else {
                "Người dùng"
            }

        holder.emailTxt.text =
            if (user.email.isNotEmpty()) {
                user.email
            } else {
                "Chưa có email"
            }

        holder.phoneTxt.text =
            if (user.phone.isNotEmpty()) {
                "SĐT: ${user.phone}"
            } else {
                "SĐT: Chưa cập nhật"
            }

        holder.addressTxt.text =
            if (user.address.isNotEmpty()) {
                "Địa chỉ: ${user.address}"
            } else {
                "Địa chỉ: Chưa cập nhật"
            }

        val isAdmin =
            user.id_role == 1 || user.role.equals("admin", ignoreCase = true)

        if (isAdmin) {
            holder.roleTxt.text = "Admin"
            holder.roleTxt.setTextColor(holder.itemView.context.getColor(R.color.admin_green))
        } else {
            holder.roleTxt.text = "User"
            holder.roleTxt.setTextColor(holder.itemView.context.getColor(R.color.admin_orange))
        }

        if (user.avatarUri.isNotEmpty()) {
            try {
                holder.avatarImg.setImageURI(Uri.parse(user.avatarUri))
            } catch (_: Exception) {
                holder.avatarImg.setImageResource(R.drawable.ic_person)
            }
        } else {
            holder.avatarImg.setImageResource(R.drawable.ic_person)
        }

        holder.editBtn.setOnClickListener {
            onEditClick(user)
        }

        holder.deleteBtn.setOnClickListener {
            onDeleteClick(user)
        }
    }
}