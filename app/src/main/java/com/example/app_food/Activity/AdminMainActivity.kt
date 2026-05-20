package com.example.app_food.Activity

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.app_food.Adapter.AdminRecentOrderAdapter
import com.example.app_food.Model.ordermodell
import com.example.app_food.databinding.ActivityAdminMainBinding
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import java.text.NumberFormat
import java.util.Locale

class AdminMainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAdminMainBinding

    // BỔ SUNG: Khởi tạo Adapter và List để hứng dữ liệu đơn hàng đổ về từ giỏ hàng
    private lateinit var recentOrderAdapter: AdminRecentOrderAdapter
    private val recentOrderList = ArrayList<ordermodell>()

    private val database by lazy {
        FirebaseDatabase.getInstance().reference
    }

    private var revenue = 0.0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityAdminMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupBottomMenu()
        setupRecentOrdersRecyclerView() // BỔ SUNG: Thiết lập hiển thị danh sách
        loadStatistics()
    }

    private fun setupBottomMenu() {

        binding.navAdminHome.setOnClickListener {
            loadStatistics()
        }

        binding.navAdminCategory.setOnClickListener {
            openPage(AdminCategoryActivity::class.java)
        }

        binding.navAdminProduct.setOnClickListener {
            openPage(AdminProductActivity::class.java)
        }

        binding.navAdminOrder.setOnClickListener {
            openPage(AdminOrderActivity::class.java)
        }

        binding.navAdminAccount.setOnClickListener {
            openPage(AdminAccountActivity::class.java)
        }

        // BỔ SUNG: Lắng nghe sự kiện click nút xem tất cả đơn hàng (nếu có)
        binding.viewAllOrdersTxt?.setOnClickListener {
            openPage(AdminOrderActivity::class.java)
        }
    }

    private fun openPage(target: Class<*>) {
        startActivity(Intent(this, target))
        overridePendingTransition(0, 0)
    }

    // BỔ SUNG: Cấu hình hiển thị danh sách đơn hàng lên màn hình chính
    private fun setupRecentOrdersRecyclerView() {
        binding.recentOrderView.layoutManager = LinearLayoutManager(this)
        recentOrderAdapter = AdminRecentOrderAdapter(this, recentOrderList)
        binding.recentOrderView.adapter = recentOrderAdapter
    }

    private fun loadStatistics() {

        database.child("Foods")
            .get()
            .addOnSuccessListener { snapshot ->
                binding.productCountTxt.text =
                    snapshot.childrenCount.toString()
            }

        database.child("Category")
            .get()
            .addOnSuccessListener { snapshot ->
                binding.categoryCountTxt.text =
                    snapshot.childrenCount.toString()
            }

        // THAY ĐỔI: Chuyển từ .get() sang .addValueEventListener để lắng nghe giỏ hàng đặt lệnh realtime
        database.child("Orders")
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    revenue = 0.0

                    binding.orderCountTxt.text =
                        snapshot.childrenCount.toString()

                    val tempList = ArrayList<ordermodell>()

                    for (order in snapshot.children) {

                        val total =
                            order.child("Total")
                                .value
                                ?.toString()
                                ?.toDoubleOrNull()

                                ?:

                                order.child("total")
                                    .value
                                    ?.toString()
                                    ?.toDoubleOrNull()

                                ?: 0.0

                        revenue += total

                        // CHỨC NĂNG GIỎ HÀNG: Lấy thông tin chi tiết đơn hàng vừa đặt gửi vào danh sách hiển thị
                        val orderItem = order.getValue(ordermodell::class.java)
                        if (orderItem != null) {
                            if (orderItem.id.isEmpty()) {
                                orderItem.id = order.key ?: ""
                            }
                            tempList.add(orderItem)
                        }
                    }

                    binding.revenueTxt.text = formatMoney(revenue)

                    // Sắp xếp đơn hàng mới nhất lên trên đầu
                    tempList.reverse()

                    // Giới hạn hiển thị tối đa 5 đơn hàng mới nhất trên Dashboard
                    recentOrderList.clear()
                    val maxDisplay = if (tempList.size > 5) 5 else tempList.size
                    for (i in 0 until maxDisplay) {
                        recentOrderList.add(tempList[i])
                    }

                    // Làm mới giao diện danh sách đơn hàng
                    recentOrderAdapter.notifyDataSetChanged()
                }

                override fun onCancelled(error: DatabaseError) {
                    Toast.makeText(
                        this@AdminMainActivity,
                        "Không tải được dữ liệu: ${error.message}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            })
    }

    private fun formatMoney(value: Double): String {

        val formatter =
            NumberFormat.getNumberInstance(
                Locale("vi", "VN")
            )

        return formatter.format(value) + "đ"
    }
}