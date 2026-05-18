package com.example.app_food.Activity

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.app_food.Model.AddressModel
import com.example.app_food.databinding.ActivityAddAddressBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

class AddAddressActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddAddressBinding

    private val auth = FirebaseAuth.getInstance()
    private val database = FirebaseDatabase.getInstance().reference

    private var editMode = false
    private var addressId = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityAddAddressBinding.inflate(layoutInflater)
        setContentView(binding.root)

        getIntentData()
        setListeners()
    }

    private fun getIntentData() {
        editMode = intent.getBooleanExtra("editMode", false)

        if (editMode) {
            addressId = intent.getStringExtra("addressId") ?: ""

            binding.nameEdt.setText(intent.getStringExtra("username") ?: "")
            binding.phoneEdt.setText(intent.getStringExtra("phone") ?: "")
            binding.addressEdt.setText(intent.getStringExtra("address") ?: "")
            binding.defaultSwitch.isChecked = intent.getBooleanExtra("selected", false)

            binding.completeBtn.text = "Cập nhật địa chỉ"
            binding.deleteBtn.visibility = View.VISIBLE
        } else {
            binding.completeBtn.text = "Lưu địa chỉ"
            binding.deleteBtn.visibility = View.GONE
        }
    }

    private fun setListeners() {
        binding.backBtn.setOnClickListener {
            finish()
        }

        binding.completeBtn.setOnClickListener {
            saveAddress()
        }

        binding.deleteBtn.setOnClickListener {
            confirmDeleteAddress()
        }
    }

    private fun saveAddress() {
        val user = auth.currentUser

        if (user == null) {
            Toast.makeText(this, "Bạn chưa đăng nhập", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        val name = binding.nameEdt.text.toString().trim()
        val phone = binding.phoneEdt.text.toString().trim()
        val address = binding.addressEdt.text.toString().trim()

        if (name.isEmpty()) {
            binding.nameEdt.error = "Vui lòng nhập họ tên"
            binding.nameEdt.requestFocus()
            return
        }

        if (phone.isEmpty() || phone.length < 9 || phone.length > 11) {
            binding.phoneEdt.error = "Số điện thoại không hợp lệ"
            binding.phoneEdt.requestFocus()
            return
        }

        if (address.isEmpty()) {
            binding.addressEdt.error = "Vui lòng nhập địa chỉ"
            binding.addressEdt.requestFocus()
            return
        }

        binding.completeBtn.isEnabled = false
        binding.completeBtn.text = "Đang lưu..."

        val uid = user.uid

        if (addressId.isEmpty()) {
            addressId = database.child("Users")
                .child(uid)
                .child("addresses")
                .push()
                .key ?: System.currentTimeMillis().toString()
        }

        val addressModel = AddressModel(
            id = addressId,
            username = name,
            phone = phone,
            address = address,
            selected = binding.defaultSwitch.isChecked
        )

        val addressRef = database.child("Users")
            .child(uid)
            .child("addresses")

        if (addressModel.selected) {
            addressRef.get().addOnSuccessListener { snapshot ->
                for (child in snapshot.children) {
                    child.ref.child("selected").setValue(false)
                }
                saveAddressToFirebase(uid, user.email ?: "", addressModel)
            }
        } else {
            saveAddressToFirebase(uid, user.email ?: "", addressModel)
        }
    }

    private fun saveAddressToFirebase(
        uid: String,
        email: String,
        addressModel: AddressModel
    ) {
        database.child("Users")
            .child(uid)
            .child("addresses")
            .child(addressModel.id)
            .setValue(addressModel)
            .addOnSuccessListener {
                if (addressModel.selected) {
                    val userMap = hashMapOf<String, Any>(
                        "uid" to uid,
                        "email" to email,
                        "username" to addressModel.username,
                        "phone" to addressModel.phone,
                        "address" to addressModel.address
                    )

                    database.child("Users").child(uid).updateChildren(userMap)
                }

                Toast.makeText(
                    this,
                    if (editMode) "Đã cập nhật địa chỉ" else "Đã thêm địa chỉ mới",
                    Toast.LENGTH_SHORT
                ).show()

                setResult(RESULT_OK)
                finish()
            }
            .addOnFailureListener { error ->
                binding.completeBtn.isEnabled = true
                binding.completeBtn.text =
                    if (editMode) "Cập nhật địa chỉ" else "Lưu địa chỉ"

                Toast.makeText(
                    this,
                    "Lưu thất bại: ${error.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
    }

    private fun confirmDeleteAddress() {
        AlertDialog.Builder(this)
            .setTitle("Xóa địa chỉ")
            .setMessage("Bạn có chắc muốn xóa địa chỉ này không?")
            .setNegativeButton("Hủy", null)
            .setPositiveButton("Xóa") { _, _ ->
                deleteAddress()
            }
            .show()
    }

    private fun deleteAddress() {
        val user = auth.currentUser ?: return

        if (addressId.isEmpty()) {
            finish()
            return
        }

        database.child("Users")
            .child(user.uid)
            .child("addresses")
            .child(addressId)
            .removeValue()
            .addOnSuccessListener {
                Toast.makeText(this, "Đã xóa địa chỉ", Toast.LENGTH_SHORT).show()
                setResult(RESULT_OK)
                finish()
            }
            .addOnFailureListener {
                Toast.makeText(this, "Xóa địa chỉ thất bại", Toast.LENGTH_SHORT).show()
            }
    }
}