package com.example.app_food.Activity

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.example.app_food.Helper.ManagmentCart
import com.example.app_food.Model.FoodModel
import com.example.app_food.Model.OrderModel
import com.example.app_food.R
import com.example.app_food.databinding.ActivityCheckoutBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import java.text.NumberFormat
import java.util.Locale

class CheckoutActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCheckoutBinding

    private val database = FirebaseDatabase.getInstance().reference
    private val auth = FirebaseAuth.getInstance()

    private val delivery = 15000.0
    private val taxPercent = 0.02

    private var subtotal = 0.0
    private var tax = 0.0
    private var total = 0.0

    private var customerName = ""
    private var customerPhone = ""
    private var customerAddress = ""

    private val addressLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == RESULT_OK) {
                loadUserInfo()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityCheckoutBinding.inflate(layoutInflater)
        setContentView(binding.root)

        if (ManagmentCart.getListCart().isEmpty()) {
            Toast.makeText(this, "Giỏ hàng đang trống", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        binding.backBtn.setOnClickListener {
            finish()
        }

        binding.editAddressBtn.setOnClickListener {
            addressLauncher.launch(
                Intent(this, AddressActivity::class.java)
            )
        }

        binding.confirmBtn.setOnClickListener {
            confirmOrder()
        }

        loadUserInfo()
        showOrderDetail()
    }

    override fun onResume() {
        super.onResume()
        loadUserInfo()
        showOrderDetail()
    }

    private fun loadUserInfo() {
        val user = auth.currentUser

        if (user == null) {
            Toast.makeText(this, "Bạn chưa đăng nhập", Toast.LENGTH_SHORT).show()

            val intent = Intent(this, LoginActivity::class.java)
            intent.flags =
                Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK

            startActivity(intent)
            finish()
            return
        }

        database.child("Users")
            .child(user.uid)
            .get()
            .addOnSuccessListener { snapshot ->

                customerName =
                    snapshot.child("username").value?.toString()
                        ?: snapshot.child("name").value?.toString()
                                ?: ""

                customerPhone =
                    snapshot.child("phone").value?.toString() ?: ""

                customerAddress =
                    snapshot.child("address").value?.toString() ?: ""

                if (customerName.isEmpty()) {
                    customerName = user.email?.substringBefore("@") ?: "Người dùng"
                }

                binding.customerNameTxt.text = customerName

                binding.customerPhoneTxt.text =
                    if (customerPhone.isNotEmpty()) {
                        customerPhone
                    } else {
                        "Chưa có số điện thoại"
                    }

                binding.customerAddressTxt.text =
                    if (customerAddress.isNotEmpty()) {
                        customerAddress
                    } else {
                        "Chưa có địa chỉ giao hàng"
                    }
            }
            .addOnFailureListener {
                Toast.makeText(
                    this,
                    "Không tải được thông tin giao hàng",
                    Toast.LENGTH_SHORT
                ).show()
            }
    }

    private fun showOrderDetail() {
        subtotal = ManagmentCart.getTotalFee()
        tax = subtotal * taxPercent
        total = subtotal + tax + delivery

        binding.orderItemsLayout.removeAllViews()

        val cartList: ArrayList<FoodModel> = ManagmentCart.getListCart()

        for (item: FoodModel in cartList) {
            val view = layoutInflater.inflate(
                R.layout.item_checkout_food,
                binding.orderItemsLayout,
                false
            )

            val img = view.findViewById<ImageView>(R.id.foodImg)
            val title = view.findViewById<TextView>(R.id.titleTxt)
            val quantity = view.findViewById<TextView>(R.id.quantityTxt)
            val price = view.findViewById<TextView>(R.id.priceTxt)

            val quantityValue =
                if (item.numberInCart <= 0) {
                    1
                } else {
                    item.numberInCart
                }

            title.text = item.Title
            quantity.text = "Số lượng: $quantityValue"
            price.text = formatVND(item.Price * quantityValue)

            val imageId = resources.getIdentifier(
                item.ImagePath,
                "drawable",
                packageName
            )

            if (imageId != 0) {
                img.setImageResource(imageId)
            } else {
                img.setImageResource(R.drawable.logo)
            }

            binding.orderItemsLayout.addView(view)
        }

        binding.subtotalTxt.text = "Tạm tính: ${formatVND(subtotal)}"
        binding.deliveryTxt.text = "Phí giao hàng: ${formatVND(delivery)}"
        binding.taxTxt.text = "Thuế: ${formatVND(tax)}"
        binding.totalTxt.text = "Tổng tiền: ${formatVND(total)}"
        binding.bottomTotalTxt.text = formatVND(total)
    }

    private fun confirmOrder() {
        if (customerName.isEmpty() || customerPhone.isEmpty() || customerAddress.isEmpty()) {
            Toast.makeText(
                this,
                "Vui lòng cập nhật đầy đủ thông tin giao hàng",
                Toast.LENGTH_SHORT
            ).show()

            addressLauncher.launch(
                Intent(this, AddressActivity::class.java)
            )
            return
        }

        if (ManagmentCart.getListCart().isEmpty()) {
            Toast.makeText(this, "Giỏ hàng đang trống", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        val paymentMethod =
            if (binding.codRadio.isChecked) {
                "Thanh toán khi nhận hàng"
            } else {
                "Chuyển khoản ngân hàng"
            }

        val orderId =
            database.child("Orders").push().key
                ?: System.currentTimeMillis().toString()

        val uid = auth.currentUser?.uid ?: ""
        val now = System.currentTimeMillis()

        val order = OrderModel(
            OrderId = orderId,
            UserId = uid,
            CustomerName = customerName,
            Phone = customerPhone,
            Address = customerAddress,
            PaymentMethod = paymentMethod,
            Total = total,
            Status = "Chờ duyệt",
            CreatedAt = now,
            UpdatedAt = now,
            ConfirmedAt = 0L,
            ShippingAt = 0L,
            CompletedAt = 0L,
            CancelledAt = 0L,
            Items = ArrayList(ManagmentCart.getListCart())
        )

        binding.confirmBtn.isEnabled = false
        binding.confirmBtn.text = "Đang xử lý..."

        database.child("Orders")
            .child(orderId)
            .setValue(order)
            .addOnSuccessListener {
                ManagmentCart.clearCart()

                Toast.makeText(
                    this,
                    "Đặt hàng thành công",
                    Toast.LENGTH_LONG
                ).show()

                val intent = Intent(this, OrderHistoryActivity::class.java)
                intent.flags =
                    Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK

                startActivity(intent)
                finish()
            }
            .addOnFailureListener { error ->
                binding.confirmBtn.isEnabled = true
                binding.confirmBtn.text = "Thanh toán"

                Toast.makeText(
                    this,
                    "Lỗi đặt hàng: ${error.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
    }

    private fun formatVND(price: Double): String {
        val formatter = NumberFormat.getNumberInstance(Locale("vi", "VN"))
        return formatter.format(price) + "đ"
    }
}