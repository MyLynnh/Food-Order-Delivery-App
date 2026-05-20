package com.example.app_food.Adapter

import android.content.Intent
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.example.app_food.Activity.OrderDetailActivity
import com.example.app_food.Model.OrderModel
import com.example.app_food.databinding.ViewholderOrderBinding
import com.google.firebase.database.FirebaseDatabase
import java.text.NumberFormat
import java.util.Locale

class OrderAdapter(
    private val items: ArrayList<OrderModel>,
    private val isAdmin: Boolean = false
) : RecyclerView.Adapter<OrderAdapter.ViewHolder>() {

    class ViewHolder(val binding: ViewholderOrderBinding) :
        RecyclerView.ViewHolder(binding.root)

    private val database = FirebaseDatabase.getInstance().reference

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

        holder.binding.orderIdTxt.text = "Mã đơn: #${item.OrderId.takeLast(6)}"
        holder.binding.customerTxt.text = "Khách hàng: ${item.CustomerName}"
        holder.binding.phoneTxt.text = "SĐT: ${item.Phone}"
        holder.binding.addressTxt.text = "Địa chỉ: ${item.Address}"
        holder.binding.paymentTxt.text = "Thanh toán: ${item.PaymentMethod}"
        holder.binding.totalTxt.text = "Tổng tiền: ${formatVND(item.Total)}"
        holder.binding.statusTxt.text = item.Status

        setStatusColor(holder, item.Status)
        setupAdminButtons(holder, item)

        holder.itemView.setOnClickListener {
            val intent = Intent(holder.itemView.context, OrderDetailActivity::class.java)
            intent.putExtra("orderId", item.OrderId)
            intent.putExtra("customerName", item.CustomerName)
            intent.putExtra("phone", item.Phone)
            intent.putExtra("address", item.Address)
            intent.putExtra("paymentMethod", item.PaymentMethod)
            intent.putExtra("status", item.Status)
            intent.putExtra("total", item.Total)
            intent.putExtra("items", item.Items)
            holder.itemView.context.startActivity(intent)
        }
    }

    private fun setupAdminButtons(holder: ViewHolder, item: OrderModel) {
        holder.binding.adminActionBox.visibility =
            if (isAdmin) View.VISIBLE else View.GONE

        holder.binding.confirmOrderBtn.visibility = View.GONE
        holder.binding.shipOrderBtn.visibility = View.GONE
        holder.binding.doneOrderBtn.visibility = View.GONE
        holder.binding.cancelOrderBtn.visibility = View.GONE

        if (!isAdmin) return

        when (item.Status) {
            "Chờ duyệt" -> {
                holder.binding.confirmOrderBtn.visibility = View.VISIBLE
                holder.binding.cancelOrderBtn.visibility = View.VISIBLE
                holder.binding.confirmOrderBtn.text = "Xác nhận"
                holder.binding.cancelOrderBtn.text = "Hủy"
            }

            "Đã xác nhận" -> {
                holder.binding.shipOrderBtn.visibility = View.VISIBLE
                holder.binding.cancelOrderBtn.visibility = View.VISIBLE
                holder.binding.shipOrderBtn.text = "Giao"
            }

            "Đang giao" -> {
                holder.binding.doneOrderBtn.visibility = View.VISIBLE
                holder.binding.doneOrderBtn.text = "Hoàn thành"
            }

            else -> {
                holder.binding.adminActionBox.visibility = View.GONE
            }
        }

        holder.binding.confirmOrderBtn.setOnClickListener {
            updateStatus(holder, item, "Đã xác nhận")
        }

        holder.binding.shipOrderBtn.setOnClickListener {
            updateStatus(holder, item, "Đang giao")
        }

        holder.binding.doneOrderBtn.setOnClickListener {
            updateStatus(holder, item, "Hoàn thành")
        }

        holder.binding.cancelOrderBtn.setOnClickListener {
            updateStatus(holder, item, "Đã hủy")
        }
    }

    private fun updateStatus(holder: ViewHolder, item: OrderModel, status: String) {
        if (item.OrderId.isEmpty()) {
            Toast.makeText(holder.itemView.context, "Không tìm thấy mã đơn", Toast.LENGTH_SHORT).show()
            return
        }

        val updates = hashMapOf<String, Any>(
            "Status" to status,
            "status" to status
        )

        database.child("Orders")
            .child(item.OrderId)
            .updateChildren(updates)
            .addOnSuccessListener {
                item.Status = status
                notifyItemChanged(holder.adapterPosition)
                Toast.makeText(holder.itemView.context, "Đã cập nhật trạng thái", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener {
                Toast.makeText(holder.itemView.context, "Cập nhật thất bại", Toast.LENGTH_SHORT).show()
            }
    }

    private fun setStatusColor(holder: ViewHolder, status: String) {
        val color = when (status) {
            "Chờ duyệt" -> "#FF9800"
            "Đã xác nhận" -> "#2196F3"
            "Đang giao" -> "#7E57C2"
            "Hoàn thành", "Đã nhận" -> "#4CAF50"
            "Đã hủy" -> "#F44336"
            else -> "#FF6B00"
        }

        holder.binding.statusTxt.setTextColor(Color.parseColor(color))
    }

    private fun formatVND(price: Double): String {
        return NumberFormat.getNumberInstance(Locale("vi", "VN")).format(price) + "đ"
    }
}