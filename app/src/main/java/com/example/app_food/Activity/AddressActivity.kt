package com.example.app_food.Activity

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.app_food.Adapter.AddressAdapter
import com.example.app_food.Model.AddressModel
import com.example.app_food.databinding.ActivityAddressBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

class AddressActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddressBinding
    private lateinit var adapter: AddressAdapter

    private val auth = FirebaseAuth.getInstance()
    private val database = FirebaseDatabase.getInstance().reference

    private val addressList = ArrayList<AddressModel>()
    private var selectedAddress: AddressModel? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityAddressBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initRecyclerView()
        setListeners()
        loadAddresses()
    }

    override fun onResume() {
        super.onResume()
        loadAddresses()
    }

    private fun initRecyclerView() {
        adapter = AddressAdapter(
            addressList,
            onChoose = { address ->
                selectAddress(address)
            },
            onEdit = { address ->
                openEditAddress(address)
            },
            onDelete = { address ->
                deleteAddress(address)
            }
        )

        binding.addressRecyclerView.layoutManager = LinearLayoutManager(this)
        binding.addressRecyclerView.adapter = adapter
    }

    private fun setListeners() {
        binding.backBtn.setOnClickListener {
            finish()
        }

        binding.addAddressBtn.setOnClickListener {
            startActivity(Intent(this, AddAddressActivity::class.java))
        }

        binding.saveBtn.setOnClickListener {
            saveSelectedAddress()
        }
    }

    private fun loadAddresses() {
        val user = auth.currentUser

        if (user == null) {
            Toast.makeText(this, "Bạn chưa đăng nhập", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        database.child("Users")
            .child(user.uid)
            .child("addresses")
            .get()
            .addOnSuccessListener { snapshot ->
                addressList.clear()
                selectedAddress = null

                for (child in snapshot.children) {
                    val item = child.getValue(AddressModel::class.java)

                    if (item != null) {
                        if (item.id.isEmpty()) {
                            item.id = child.key ?: ""
                        }

                        addressList.add(item)

                        if (item.selected) {
                            selectedAddress = item
                        }
                    }
                }

                if (addressList.isEmpty()) {
                    createFirstAddressFromUser()
                } else {
                    if (selectedAddress == null) {
                        addressList[0].selected = true
                        selectedAddress = addressList[0]
                    }

                    adapter.notifyDataSetChanged()
                }
            }
            .addOnFailureListener {
                Toast.makeText(this, "Không tải được địa chỉ", Toast.LENGTH_SHORT).show()
            }
    }

    private fun createFirstAddressFromUser() {
        val user = auth.currentUser ?: return

        database.child("Users").child(user.uid)
            .get()
            .addOnSuccessListener { snapshot ->
                val name = snapshot.child("username").value?.toString() ?: ""
                val phone = snapshot.child("phone").value?.toString() ?: ""
                val address = snapshot.child("address").value?.toString() ?: ""

                if (name.isNotEmpty() && phone.isNotEmpty() && address.isNotEmpty()) {
                    val addressId = database.child("Users")
                        .child(user.uid)
                        .child("addresses")
                        .push()
                        .key ?: System.currentTimeMillis().toString()

                    val firstAddress = AddressModel(
                        id = addressId,
                        username = name,
                        phone = phone,
                        address = address,
                        selected = true
                    )

                    database.child("Users")
                        .child(user.uid)
                        .child("addresses")
                        .child(addressId)
                        .setValue(firstAddress)
                        .addOnSuccessListener {
                            loadAddresses()
                        }
                } else {
                    adapter.notifyDataSetChanged()
                    Toast.makeText(
                        this,
                        "Bạn chưa có địa chỉ, hãy thêm địa chỉ mới",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
    }

    private fun selectAddress(address: AddressModel) {
        for (item in addressList) {
            item.selected = item.id == address.id
        }

        selectedAddress = address
        selectedAddress?.selected = true

        adapter.notifyDataSetChanged()
    }

    private fun openEditAddress(address: AddressModel) {
        val intent = Intent(this, AddAddressActivity::class.java)

        intent.putExtra("editMode", true)
        intent.putExtra("addressId", address.id)
        intent.putExtra("username", address.username)
        intent.putExtra("phone", address.phone)
        intent.putExtra("address", address.address)
        intent.putExtra("selected", address.selected)

        startActivity(intent)
    }

    private fun deleteAddress(address: AddressModel) {
        val user = auth.currentUser ?: return

        if (address.id.isEmpty()) {
            Toast.makeText(this, "Không tìm thấy địa chỉ", Toast.LENGTH_SHORT).show()
            return
        }

        database.child("Users")
            .child(user.uid)
            .child("addresses")
            .child(address.id)
            .removeValue()
            .addOnSuccessListener {
                Toast.makeText(this, "Đã xóa địa chỉ", Toast.LENGTH_SHORT).show()

                if (selectedAddress?.id == address.id) {
                    selectedAddress = null
                }

                loadAddresses()
            }
            .addOnFailureListener {
                Toast.makeText(this, "Xóa địa chỉ thất bại", Toast.LENGTH_SHORT).show()
            }
    }

    private fun saveSelectedAddress() {
        val user = auth.currentUser

        if (user == null) {
            Toast.makeText(this, "Bạn chưa đăng nhập", Toast.LENGTH_SHORT).show()
            return
        }

        val selected = selectedAddress

        if (selected == null) {
            Toast.makeText(this, "Vui lòng chọn địa chỉ giao hàng", Toast.LENGTH_SHORT).show()
            return
        }

        val addressRef = database.child("Users")
            .child(user.uid)
            .child("addresses")

        for (item in addressList) {
            if (item.id.isNotEmpty()) {
                addressRef.child(item.id).child("selected")
                    .setValue(item.id == selected.id)
            }
        }

        val userMap = hashMapOf<String, Any>(
            "uid" to user.uid,
            "email" to (user.email ?: ""),
            "username" to selected.username,
            "phone" to selected.phone,
            "address" to selected.address
        )

        database.child("Users")
            .child(user.uid)
            .updateChildren(userMap)
            .addOnSuccessListener {
                Toast.makeText(this, "Đã chọn địa chỉ giao hàng", Toast.LENGTH_SHORT).show()

                val intent = Intent()
                intent.putExtra("name", selected.username)
                intent.putExtra("phone", selected.phone)
                intent.putExtra("address", selected.address)

                setResult(RESULT_OK, intent)
                finish()
            }
            .addOnFailureListener {
                Toast.makeText(this, "Lưu địa chỉ thất bại", Toast.LENGTH_SHORT).show()
            }
    }
}