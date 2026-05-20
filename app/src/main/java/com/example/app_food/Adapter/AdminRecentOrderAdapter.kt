package com.example.app_food.Adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.app_food.Model.ordermodell // Đã nhận diện đúng lớp ordermodell của bạn
import com.example.app_food.databinding.ItemRecentOrderBinding
import java.text.NumberFormat
import java.util.Locale

class AdminRecentOrderAdapter(
    private val context: Context,
    private val orderList: ArrayList<ordermodell> // Truyền đúng danh sách ordermodell
) : RecyclerView.Adapter<AdminRecentOrderAdapter.ViewHolder>() {

    class ViewHolder(val binding: ItemRecentOrderBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemRecentOrderBinding.inflate(LayoutInflater.from(context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val order = orderList[position]

        // Xử lý cắt chuỗi ID hiển thị cho gọn đẹp
        val displayId = if (order.id.isNotEmpty()) {
            if (order.id.length > 6) order.id.takeLast(6).uppercase() else order.id
        } else {
            "N/A"
        }

        holder.binding.orderIdTxt.text = "Mã ĐH: #$displayId"
        holder.binding.orderDateTxt.text = "Trạng thái: ${order.status}"

        // Định dạng hiển thị tiền Việt Nam (VNĐ)
        val formatter = NumberFormat.getNumberInstance(Locale("vi", "VN"))
        holder.binding.orderPriceTxt.text = formatter.format(order.total) + "đ"
    }

    override fun getItemCount(): Int = orderList.size
}