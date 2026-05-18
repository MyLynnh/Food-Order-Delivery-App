package com.example.app_food.Adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.app_food.Model.AddressModel
import com.example.app_food.databinding.ViewholderAddressBinding

class AddressAdapter(
    private val items: ArrayList<AddressModel>,
    private val onChoose: (AddressModel) -> Unit,
    private val onEdit: (AddressModel) -> Unit,
    private val onDelete: (AddressModel) -> Unit
) : RecyclerView.Adapter<AddressAdapter.ViewHolder>() {

    class ViewHolder(val binding: ViewholderAddressBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ViewHolder {
        val binding = ViewholderAddressBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ViewHolder(binding)
    }

    override fun getItemCount(): Int = items.size

    override fun onBindViewHolder(
        holder: ViewHolder,
        position: Int
    ) {
        val item = items[position]

        holder.binding.nameTxt.text = item.username
        holder.binding.phoneTxt.text = item.phone
        holder.binding.addressTxt.text = item.address
        holder.binding.radioBtn.isChecked = item.selected

        holder.binding.defaultTxt.visibility =
            if (item.selected) View.VISIBLE else View.GONE

        holder.itemView.setOnClickListener {
            onChoose(item)
        }

        holder.binding.radioBtn.setOnClickListener {
            onChoose(item)
        }

        holder.binding.editBtn.setOnClickListener {
            onEdit(item)
        }

        holder.binding.deleteBtn.setOnClickListener {
            onDelete(item)
        }
    }
}