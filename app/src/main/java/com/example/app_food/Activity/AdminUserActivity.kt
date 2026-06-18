package com.example.app_food.Activity

import android.app.Dialog
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.widget.EditText
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.app_food.Adapter.AdminUserAdapter
import com.example.app_food.Model.AdminUserModel
import com.example.app_food.R
import com.example.app_food.databinding.ActivityAdminUserBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*

class AdminUserActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAdminUserBinding
    private lateinit var adapter: AdminUserAdapter

    private val auth = FirebaseAuth.getInstance()
    private val database = FirebaseDatabase.getInstance().reference

    private val userList = ArrayList<AdminUserModel>()
    private val fullUserList = ArrayList<AdminUserModel>()
    private val adminUidSet = HashSet<String>()

    private var usersListener: ValueEventListener? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityAdminUserBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()
        setupClick()
        loadAdminsThenUsers()
    }

    override fun onResume() {
        super.onResume()
        loadAdminsThenUsers()
    }

    override fun onDestroy() {
        super.onDestroy()

        usersListener?.let {
            database.child("Users").removeEventListener(it)
        }
    }

    private fun setupRecyclerView() {
        adapter = AdminUserAdapter(
            userList = userList,
            onEditClick = { user ->
                showEditUserDialog(user)
            },
            onDeleteClick = { user ->
                showDeleteDialog(user)
            }
        )

        binding.userRecyclerView.layoutManager = LinearLayoutManager(this)
        binding.userRecyclerView.adapter = adapter
        binding.userRecyclerView.setHasFixedSize(false)
        binding.userRecyclerView.isNestedScrollingEnabled = false
    }

    private fun setupClick() {
        binding.backBtn.setOnClickListener {
            finish()
        }

        binding.reloadBtn.setOnClickListener {
            binding.searchEdt.setText("")
            loadAdminsThenUsers()
        }

        binding.searchBtn.setOnClickListener {
            filterUsers(binding.searchEdt.text.toString().trim())
        }

        binding.searchEdt.setOnEditorActionListener { _, _, _ ->
            filterUsers(binding.searchEdt.text.toString().trim())
            true
        }
    }

    private fun loadAdminsThenUsers() {
        binding.progressBar.visibility = View.VISIBLE

        database.child("Admins")
            .get()
            .addOnSuccessListener { snapshot ->
                adminUidSet.clear()

                for (child in snapshot.children) {
                    val uid = child.key ?: ""
                    val isAdmin = child.value == true

                    if (uid.isNotEmpty() && isAdmin) {
                        adminUidSet.add(uid)
                    }
                }

                loadUsersRealtime()
            }
            .addOnFailureListener {
                adminUidSet.clear()
                loadUsersRealtime()
            }
    }

    private fun loadUsersRealtime() {
        usersListener?.let {
            database.child("Users").removeEventListener(it)
        }

        usersListener = object : ValueEventListener {

            override fun onDataChange(snapshot: DataSnapshot) {
                val uniqueMap = LinkedHashMap<String, AdminUserModel>()

                for (child in snapshot.children) {
                    val user = buildUserFromSnapshot(child)

                    if (user.uid.isEmpty() && user.email.isEmpty()) {
                        continue
                    }

                    val uniqueKey =
                        if (user.uid.isNotEmpty()) {
                            "uid_${user.uid}"
                        } else {
                            "email_${user.email.lowercase()}"
                        }

                    val oldUser = uniqueMap[uniqueKey]

                    if (oldUser == null) {
                        uniqueMap[uniqueKey] = user
                    } else {
                        uniqueMap[uniqueKey] = mergeUser(oldUser, user)
                    }

                    syncMissingUserFields(child, user)
                }

                fullUserList.clear()
                fullUserList.addAll(uniqueMap.values)

                fullUserList.sortWith(
                    compareByDescending<AdminUserModel> { it.createdAt }
                        .thenBy { it.username.lowercase() }
                )

                userList.clear()
                userList.addAll(fullUserList)

                updateCount()
                adapter.notifyDataSetChanged()

                binding.progressBar.visibility = View.GONE
                updateEmptyView()
            }

            override fun onCancelled(error: DatabaseError) {
                binding.progressBar.visibility = View.GONE

                Toast.makeText(
                    this@AdminUserActivity,
                    error.message,
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        database.child("Users")
            .addValueEventListener(usersListener as ValueEventListener)
    }

    private fun buildUserFromSnapshot(child: DataSnapshot): AdminUserModel {
        val keyId = child.key ?: ""

        val uidFromData = getStringValue(child, "uid")
        val uid = if (uidFromData.isNotEmpty()) uidFromData else keyId

        val email = getStringValue(child, "email", "userEmail")
        val usernameValue = getStringValue(child, "username", "name", "customerName")
        val username =
            if (usernameValue.isNotEmpty()) {
                usernameValue
            } else {
                getNameFromEmail(email)
            }

        val phone = getStringValue(child, "phone", "phoneNumber")
        val address = getAddressValue(child)
        val avatarUri = getStringValue(child, "avatarUri", "avatar", "imageUri")
        val roleFromDb = getStringValue(child, "role")
        val idRoleFromDb = getIntValue(child, "id_role", "idRole")
        val status = getStringValue(child, "status").ifEmpty { "active" }
        val createdAt = getLongValue(child, "createdAt")

        val isAdmin =
            adminUidSet.contains(uid) ||
                    idRoleFromDb == 1 ||
                    roleFromDb.equals("admin", ignoreCase = true)

        return AdminUserModel(
            keyId = keyId,
            uid = uid,
            username = username,
            name = username,
            email = email,
            phone = phone,
            address = address,
            avatarUri = avatarUri,
            role = if (isAdmin) "admin" else "user",
            id_role = if (isAdmin) 1 else 0,
            status = status,
            createdAt = createdAt
        )
    }

    private fun mergeUser(
        oldUser: AdminUserModel,
        newUser: AdminUserModel
    ): AdminUserModel {
        val result = oldUser.copy()

        if (result.keyId.isEmpty()) result.keyId = newUser.keyId
        if (result.uid.isEmpty()) result.uid = newUser.uid
        if (result.username.isEmpty() || result.username == "Người dùng") result.username = newUser.username
        if (result.name.isEmpty()) result.name = newUser.name
        if (result.email.isEmpty()) result.email = newUser.email
        if (result.phone.isEmpty()) result.phone = newUser.phone
        if (result.address.isEmpty()) result.address = newUser.address
        if (result.avatarUri.isEmpty()) result.avatarUri = newUser.avatarUri
        if (result.status.isEmpty()) result.status = newUser.status

        if (newUser.createdAt > result.createdAt) {
            result.createdAt = newUser.createdAt
        }

        if (newUser.id_role == 1 || newUser.role.equals("admin", ignoreCase = true)) {
            result.role = "admin"
            result.id_role = 1
        }

        if (result.keyId != result.uid && newUser.keyId == newUser.uid) {
            result.keyId = newUser.keyId
        }

        return result
    }

    private fun getStringValue(
        snapshot: DataSnapshot,
        vararg keys: String
    ): String {
        for (key in keys) {
            val value = snapshot.child(key).value?.toString()

            if (!value.isNullOrEmpty()) {
                return value
            }
        }

        return ""
    }

    private fun getIntValue(
        snapshot: DataSnapshot,
        vararg keys: String
    ): Int {
        for (key in keys) {
            val value = snapshot.child(key).value
            val intValue = value?.toString()?.toIntOrNull()

            if (intValue != null) {
                return intValue
            }
        }

        return 0
    }

    private fun getLongValue(
        snapshot: DataSnapshot,
        vararg keys: String
    ): Long {
        for (key in keys) {
            val value = snapshot.child(key).value
            val longValue = value?.toString()?.toLongOrNull()

            if (longValue != null) {
                return longValue
            }
        }

        return 0L
    }

    private fun getAddressValue(snapshot: DataSnapshot): String {
        val address = getStringValue(
            snapshot,
            "address",
            "userAddress"
        )

        if (address.isNotEmpty()) {
            return address
        }

        val addressesSnapshot = snapshot.child("addresses")

        if (addressesSnapshot.exists()) {
            for (addressChild in addressesSnapshot.children) {
                val detailAddress = getStringValue(
                    addressChild,
                    "address",
                    "detail",
                    "fullAddress"
                )

                if (detailAddress.isNotEmpty()) {
                    return detailAddress
                }
            }
        }

        return ""
    }

    private fun getNameFromEmail(email: String): String {
        return if (email.contains("@")) {
            email.substringBefore("@")
        } else {
            "Người dùng"
        }
    }

    private fun syncMissingUserFields(
        snapshot: DataSnapshot,
        user: AdminUserModel
    ) {
        val keyToUpdate =
            if (user.keyId.isNotEmpty()) {
                user.keyId
            } else {
                user.uid
            }

        if (keyToUpdate.isEmpty()) {
            return
        }

        val updateMap = hashMapOf<String, Any>()

        if (!snapshot.child("uid").exists()) updateMap["uid"] = user.uid
        if (!snapshot.child("username").exists()) updateMap["username"] = user.username
        if (!snapshot.child("name").exists()) updateMap["name"] = user.username
        if (!snapshot.child("email").exists()) updateMap["email"] = user.email
        if (!snapshot.child("phone").exists()) updateMap["phone"] = user.phone
        if (!snapshot.child("address").exists()) updateMap["address"] = user.address
        if (!snapshot.child("avatarUri").exists()) updateMap["avatarUri"] = user.avatarUri
        if (!snapshot.child("role").exists()) updateMap["role"] = user.role
        if (!snapshot.child("id_role").exists()) updateMap["id_role"] = user.id_role
        if (!snapshot.child("status").exists()) updateMap["status"] = "active"

        if (updateMap.isNotEmpty()) {
            database.child("Users")
                .child(keyToUpdate)
                .updateChildren(updateMap)
        }
    }

    private fun updateCount() {
        var adminCount = 0
        var normalUserCount = 0

        for (user in fullUserList) {
            if (user.id_role == 1 || user.role.equals("admin", ignoreCase = true)) {
                adminCount++
            } else {
                normalUserCount++
            }
        }

        binding.totalUserTxt.text = fullUserList.size.toString()
        binding.adminCountTxt.text = adminCount.toString()
        binding.normalUserCountTxt.text = normalUserCount.toString()
    }

    private fun filterUsers(keyword: String) {
        val searchText = keyword.lowercase()

        userList.clear()

        if (searchText.isEmpty()) {
            userList.addAll(fullUserList)
        } else {
            for (user in fullUserList) {
                val matchName = user.username.lowercase().contains(searchText)
                val matchEmail = user.email.lowercase().contains(searchText)
                val matchPhone = user.phone.lowercase().contains(searchText)
                val matchAddress = user.address.lowercase().contains(searchText)
                val matchRole = user.role.lowercase().contains(searchText)

                if (matchName || matchEmail || matchPhone || matchAddress || matchRole) {
                    userList.add(user)
                }
            }
        }

        adapter.notifyDataSetChanged()
        updateEmptyView()
    }

    private fun updateEmptyView() {
        binding.emptyTxt.visibility =
            if (userList.isEmpty()) {
                View.VISIBLE
            } else {
                View.GONE
            }
    }

    private fun showEditUserDialog(user: AdminUserModel) {
        val dialog = Dialog(this)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setContentView(R.layout.dialog_admin_edit_user)
        dialog.setCancelable(true)
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        val usernameEdt = dialog.findViewById<EditText>(R.id.usernameEdt)
        val emailTxt = dialog.findViewById<TextView>(R.id.emailTxt)
        val phoneEdt = dialog.findViewById<EditText>(R.id.phoneEdt)
        val addressEdt = dialog.findViewById<EditText>(R.id.addressEdt)
        val roleGroup = dialog.findViewById<RadioGroup>(R.id.roleGroup)
        val userRadio = dialog.findViewById<RadioButton>(R.id.userRadio)
        val adminRadio = dialog.findViewById<RadioButton>(R.id.adminRadio)
        val cancelBtn = dialog.findViewById<TextView>(R.id.cancelBtn)
        val saveBtn = dialog.findViewById<TextView>(R.id.saveBtn)

        usernameEdt.setText(user.username)
        emailTxt.text =
            if (user.email.isNotEmpty()) {
                user.email
            } else {
                "Chưa có email"
            }

        phoneEdt.setText(user.phone)
        addressEdt.setText(user.address)

        if (user.id_role == 1 || user.role.equals("admin", ignoreCase = true)) {
            adminRadio.isChecked = true
        } else {
            userRadio.isChecked = true
        }

        updateRoleRadioTextColor(userRadio, adminRadio)

        roleGroup.setOnCheckedChangeListener { _, _ ->
            updateRoleRadioTextColor(userRadio, adminRadio)
        }

        cancelBtn.setOnClickListener {
            dialog.dismiss()
        }

        saveBtn.setOnClickListener {
            val username = usernameEdt.text.toString().trim()
            val phone = phoneEdt.text.toString().trim()
            val address = addressEdt.text.toString().trim()

            if (username.isEmpty()) {
                usernameEdt.error = "Nhập tên tài khoản"
                usernameEdt.requestFocus()
                return@setOnClickListener
            }

            if (phone.isNotEmpty() && (phone.length < 9 || phone.length > 11)) {
                phoneEdt.error = "Số điện thoại không hợp lệ"
                phoneEdt.requestFocus()
                return@setOnClickListener
            }

            val isAdmin = roleGroup.checkedRadioButtonId == R.id.adminRadio

            updateUserInfo(
                user = user,
                username = username,
                phone = phone,
                address = address,
                isAdmin = isAdmin,
                dialog = dialog
            )
        }

        dialog.show()

        dialog.window?.setLayout(
            (resources.displayMetrics.widthPixels * 0.9).toInt(),
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
    }

    private fun updateRoleRadioTextColor(
        userRadio: RadioButton,
        adminRadio: RadioButton
    ) {
        if (userRadio.isChecked) {
            userRadio.setTextColor(Color.WHITE)
            adminRadio.setTextColor(Color.parseColor("#333333"))
        } else {
            userRadio.setTextColor(Color.parseColor("#333333"))
            adminRadio.setTextColor(Color.WHITE)
        }
    }

    private fun updateUserInfo(
        user: AdminUserModel,
        username: String,
        phone: String,
        address: String,
        isAdmin: Boolean,
        dialog: Dialog
    ) {
        val keyToUpdate =
            if (user.keyId.isNotEmpty()) {
                user.keyId
            } else {
                user.uid
            }

        val uidForAdmin =
            if (user.uid.isNotEmpty()) {
                user.uid
            } else {
                keyToUpdate
            }

        if (keyToUpdate.isEmpty()) {
            Toast.makeText(
                this,
                "Không tìm thấy tài khoản cần cập nhật",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val updateMap = hashMapOf<String, Any>(
            "uid" to uidForAdmin,
            "username" to username,
            "name" to username,
            "email" to user.email,
            "phone" to phone,
            "address" to address,
            "avatarUri" to user.avatarUri,
            "role" to if (isAdmin) "admin" else "user",
            "id_role" to if (isAdmin) 1 else 0,
            "status" to "active"
        )

        database.child("Users")
            .child(keyToUpdate)
            .updateChildren(updateMap)
            .addOnSuccessListener {
                if (isAdmin) {
                    database.child("Admins")
                        .child(uidForAdmin)
                        .setValue(true)
                } else {
                    database.child("Admins")
                        .child(uidForAdmin)
                        .removeValue()
                }

                Toast.makeText(
                    this,
                    "Đã cập nhật tài khoản",
                    Toast.LENGTH_SHORT
                ).show()

                dialog.dismiss()
            }
            .addOnFailureListener {
                Toast.makeText(
                    this,
                    "Cập nhật thất bại",
                    Toast.LENGTH_SHORT
                ).show()
            }
    }

    private fun showDeleteDialog(user: AdminUserModel) {
        val currentUid = auth.currentUser?.uid ?: ""

        if (user.uid == currentUid || user.keyId == currentUid) {
            Toast.makeText(
                this,
                "Không thể xóa tài khoản đang đăng nhập",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        AlertDialog.Builder(this)
            .setTitle("Xóa tài khoản")
            .setMessage("Bạn có chắc muốn xóa tài khoản:\n${user.email.ifEmpty { user.username }} ?")
            .setNegativeButton("Hủy", null)
            .setPositiveButton("Xóa") { _, _ ->
                deleteUser(user)
            }
            .show()
    }

    private fun deleteUser(user: AdminUserModel) {
        val keyToDelete =
            if (user.keyId.isNotEmpty()) {
                user.keyId
            } else {
                user.uid
            }

        val uidForAdmin =
            if (user.uid.isNotEmpty()) {
                user.uid
            } else {
                keyToDelete
            }

        if (keyToDelete.isEmpty()) {
            Toast.makeText(
                this,
                "Không tìm thấy tài khoản cần xóa",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        database.child("Users")
            .child(keyToDelete)
            .removeValue()
            .addOnSuccessListener {
                database.child("Admins")
                    .child(uidForAdmin)
                    .removeValue()

                Toast.makeText(
                    this,
                    "Đã xóa tài khoản khỏi danh sách người dùng",
                    Toast.LENGTH_SHORT
                ).show()
            }
            .addOnFailureListener {
                Toast.makeText(
                    this,
                    "Xóa tài khoản thất bại",
                    Toast.LENGTH_SHORT
                ).show()
            }
    }
}