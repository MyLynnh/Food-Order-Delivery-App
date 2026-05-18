package com.example.app_food.Adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.app_food.Model.OrderModel
import com.example.app_food.databinding.ViewholderOrderBinding
import java.text.NumberFormat
import java.util.Locale

class OrderAdapter(
    private val items: ArrayList<OrderModel>
) : RecyclerView.Adapter<OrderAdapter.ViewHolder>() {

    class ViewHolder(val binding: ViewholderOrderBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ViewholderOrderBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ViewHolder(binding)
    }

    override fun getItemCount(): Int = items.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]

        holder.binding.orderIdTxt.text = "Mã đơn: ${item.OrderId}"
        holder.binding.customerTxt.text = "Khách hàng: ${item.CustomerName}"
        holder.binding.phoneTxt.text = "SĐT: ${item.Phone}"
        holder.binding.addressTxt.text = "Địa chỉ: ${item.Address}"
        holder.binding.paymentTxt.text = "Thanh toán: ${item.PaymentMethod}"
        holder.binding.statusTxt.text = "Trạng thái: ${item.Status}"
        holder.binding.totalTxt.text = "Tổng tiền: ${formatVND(item.Total)}"
    }

    private fun formatVND(price: Double): String {
        val formatter = NumberFormat.getNumberInstance(Locale("vi", "VN"))
        return formatter.format(price) + "đ"
    }
}