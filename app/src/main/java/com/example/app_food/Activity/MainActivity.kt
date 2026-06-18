package com.example.app_food.Activity

import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.GravityCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.app_food.Adapter.BestFoodAdapter
import com.example.app_food.Adapter.CategoryAdapter
import com.example.app_food.Helper.ManagmentCart
import com.example.app_food.Model.CategoryModel
import com.example.app_food.Model.FoodModel
import com.example.app_food.Model.LocationModel
import com.example.app_food.Model.PriceModel
import com.example.app_food.Model.TimeModel
import com.example.app_food.R
import com.example.app_food.databinding.ActivityMainBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var auth: FirebaseAuth
    private lateinit var database: DatabaseReference

    private lateinit var categoryAdapter: CategoryAdapter
    private lateinit var bestFoodAdapter: BestFoodAdapter

    private val categoryList = ArrayList<CategoryModel>()
    private val bestFoodList = ArrayList<FoodModel>()
    private val allFoodList = ArrayList<FoodModel>()

    private val locationList = ArrayList<LocationModel>()
    private val priceList = ArrayList<PriceModel>()
    private val timeList = ArrayList<TimeModel>()

    private var selectedLocationId = 0
    private var selectedPriceId = 0
    private var selectedTimeId = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        auth = FirebaseAuth.getInstance()
        database = FirebaseDatabase.getInstance().reference

        if (auth.currentUser == null) {
            goToLogin()
            return
        }

        handleBackPressed()
        initRecyclerView()
        setListeners()
        setupSearchRealtime()

        loadUserInfo()
        loadCategoryFromFirebase()
        loadBestFoodFromFirebase()
        loadLocationFromFirebase()
        loadPriceFromFirebase()
        loadTimeFromFirebase()

        updateCartCount()
    }

    override fun onResume() {
        super.onResume()
        updateCartCount()
        loadUserInfo()
    }

    private fun setListeners() {
        binding.filterBtn.setOnClickListener {
            binding.drawerLayout.openDrawer(GravityCompat.START)
        }

        setupDrawerMenu()

        binding.logoutBtn.setOnClickListener {
            showLogoutDialog()
        }

        binding.cartBtn.setOnClickListener {
            startActivity(Intent(this, CartActivity::class.java))
        }

        binding.navCart.setOnClickListener {
            startActivity(Intent(this, CartActivity::class.java))
        }

        binding.navProfile.setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
        }

        binding.navOrder.setOnClickListener {
            startActivity(Intent(this, OrderHistoryActivity::class.java))
        }

        binding.navFavorite.setOnClickListener {
            startActivity(Intent(this, FavoriteActivity::class.java))
        }

        binding.navHome.setOnClickListener {
            resetSearch()
        }

        binding.viewAllFood.setOnClickListener {
            startActivity(Intent(this, AllFoodActivity::class.java))
        }

        binding.viewAllCategory.setOnClickListener {
            startActivity(Intent(this, AllFoodActivity::class.java))
        }

        binding.searchBtn.setOnClickListener {
            val keyword = binding.searchText.text.toString().trim()

            if (keyword.isEmpty()) {
                Toast.makeText(
                    this,
                    "Vui lòng nhập món cần tìm",
                    Toast.LENGTH_SHORT
                ).show()
            } else {
                val intent = Intent(this, SearchFoodActivity::class.java)
                intent.putExtra("keyword", keyword)
                startActivity(intent)
            }
        }

        binding.orderNowBtn.setOnClickListener {
            Toast.makeText(
                this,
                "Khuyến mãi hôm nay 🔥",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private fun setupDrawerMenu() {
        binding.navigationView.setCheckedItem(R.id.menu_home)

        binding.navigationView.setNavigationItemSelectedListener { item ->
            when (item.itemId) {

                R.id.menu_home -> {
                    resetSearch()
                    binding.navigationView.setCheckedItem(R.id.menu_home)
                    binding.drawerLayout.closeDrawer(GravityCompat.START)
                    true
                }

                R.id.menu_order -> {
                    startActivity(Intent(this, OrderHistoryActivity::class.java))
                    binding.drawerLayout.closeDrawer(GravityCompat.START)
                    true
                }

                R.id.menu_favorite -> {
                    startActivity(Intent(this, FavoriteActivity::class.java))
                    binding.drawerLayout.closeDrawer(GravityCompat.START)
                    true
                }

                R.id.menu_cart -> {
                    startActivity(Intent(this, CartActivity::class.java))
                    binding.drawerLayout.closeDrawer(GravityCompat.START)
                    true
                }

                R.id.menu_profile -> {
                    startActivity(Intent(this, ProfileActivity::class.java))
                    binding.drawerLayout.closeDrawer(GravityCompat.START)
                    true
                }



                R.id.menu_logout -> {
                    binding.drawerLayout.closeDrawer(GravityCompat.START)
                    showLogoutDialog()
                    true
                }

                else -> {
                    binding.drawerLayout.closeDrawer(GravityCompat.START)
                    false
                }
            }
        }
    }

    private fun createSpinnerAdapter(list: ArrayList<String>): ArrayAdapter<String> {
        return object : ArrayAdapter<String>(
            this,
            android.R.layout.simple_spinner_item,
            list
        ) {
            override fun getView(
                position: Int,
                convertView: View?,
                parent: ViewGroup
            ): View {
                val view = super.getView(position, convertView, parent) as TextView
                view.setTextColor(Color.parseColor("#000000"))
                view.textSize = 13f
                view.setSingleLine(true)
                view.setPadding(4, 0, 4, 0)
                return view
            }

            override fun getDropDownView(
                position: Int,
                convertView: View?,
                parent: ViewGroup
            ): View {
                val view = super.getDropDownView(position, convertView, parent) as TextView
                view.setTextColor(Color.BLACK)
                view.textSize = 15f
                view.setPadding(24, 18, 24, 18)
                return view
            }
        }
    }

    private fun handleBackPressed() {
        onBackPressedDispatcher.addCallback(
            this,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    if (binding.drawerLayout.isDrawerOpen(GravityCompat.START)) {
                        binding.drawerLayout.closeDrawer(GravityCompat.START)
                    } else {
                        finish()
                    }
                }
            }
        )
    }

    private fun loadUserInfo() {
        val user = auth.currentUser

        if (user == null) {
            binding.userNameTxt.text = "Người dùng"
            updateDrawerHeader(
                name = "Người dùng",
                email = "Chào mừng bạn quay lại",
                avatarUri = ""
            )
            return
        }

        database.child("Users")
            .child(user.uid)
            .addListenerForSingleValueEvent(object : ValueEventListener {

                override fun onDataChange(snapshot: DataSnapshot) {
                    val username = snapshot.child("username").value?.toString()
                    val emailFromDb = snapshot.child("email").value?.toString()
                    val avatarUri = snapshot.child("avatarUri").value?.toString() ?: ""

                    val email = when {
                        !emailFromDb.isNullOrEmpty() -> emailFromDb
                        !user.email.isNullOrEmpty() -> user.email ?: ""
                        else -> ""
                    }

                    val displayName = when {
                        !username.isNullOrEmpty() -> username
                        email.isNotEmpty() -> email.substringBefore("@")
                        else -> "Người dùng"
                    }

                    binding.userNameTxt.text = displayName

                    updateDrawerHeader(
                        name = displayName,
                        email = if (email.isNotEmpty()) email else "Chào mừng bạn quay lại",
                        avatarUri = avatarUri
                    )
                }

                override fun onCancelled(error: DatabaseError) {
                    val email = user.email ?: ""
                    val displayName =
                        if (email.isNotEmpty()) email.substringBefore("@") else "Người dùng"

                    binding.userNameTxt.text = displayName

                    updateDrawerHeader(
                        name = displayName,
                        email = if (email.isNotEmpty()) email else "Chào mừng bạn quay lại",
                        avatarUri = ""
                    )
                }
            })
    }

    private fun updateDrawerHeader(
        name: String,
        email: String,
        avatarUri: String
    ) {
        try {
            val headerView = binding.navigationView.getHeaderView(0)

            val nameTxt = findHeaderTextView(
                headerView,
                "navNameTxt",
                "userNameTxt",
                "drawerNameTxt"
            )

            val emailTxt = findHeaderTextView(
                headerView,
                "navEmailTxt",
                "emailTxt",
                "drawerEmailTxt"
            )

            val avatarImg = findHeaderImageView(
                headerView,
                "navAvatarImg",
                "navLogoImg",
                "avatarImg"
            )

            nameTxt?.text = name
            emailTxt?.text = email

            if (avatarImg != null) {
                if (avatarUri.isNotEmpty()) {
                    try {
                        avatarImg.setImageURI(Uri.parse(avatarUri))
                    } catch (_: Exception) {
                        avatarImg.setImageResource(R.drawable.ic_person)
                    }
                } else {
                    avatarImg.setImageResource(R.drawable.ic_person)
                }
            }
        } catch (_: Exception) {
        }
    }

    private fun findHeaderTextView(
        headerView: View,
        vararg idNames: String
    ): TextView? {
        for (idName in idNames) {
            val id = resources.getIdentifier(idName, "id", packageName)
            if (id != 0) {
                val view = headerView.findViewById<View>(id)
                if (view is TextView) return view
            }
        }

        return null
    }

    private fun findHeaderImageView(
        headerView: View,
        vararg idNames: String
    ): ImageView? {
        for (idName in idNames) {
            val id = resources.getIdentifier(idName, "id", packageName)
            if (id != 0) {
                val view = headerView.findViewById<View>(id)
                if (view is ImageView) return view
            }
        }

        return null
    }

    private fun sendResetPasswordEmail() {
        val email = auth.currentUser?.email

        if (email.isNullOrEmpty()) {
            Toast.makeText(
                this,
                "Không tìm thấy email tài khoản",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        auth.sendPasswordResetEmail(email)
            .addOnSuccessListener {
                Toast.makeText(
                    this,
                    "Đã gửi email đổi mật khẩu",
                    Toast.LENGTH_SHORT
                ).show()
            }
            .addOnFailureListener {
                Toast.makeText(
                    this,
                    "Gửi email thất bại",
                    Toast.LENGTH_SHORT
                ).show()
            }
    }

    private fun showLogoutDialog() {
        AlertDialog.Builder(this)
            .setTitle("Đăng xuất")
            .setMessage("Bạn có chắc muốn đăng xuất không?")
            .setNegativeButton("Hủy", null)
            .setPositiveButton("Đăng xuất") { _, _ ->
                logout()
            }
            .show()
    }

    private fun logout() {
        auth.signOut()

        Toast.makeText(
            this,
            "Đã đăng xuất",
            Toast.LENGTH_SHORT
        ).show()

        goToLogin()
    }

    private fun goToLogin() {
        val intent = Intent(this, LoginActivity::class.java)
        intent.flags =
            Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK

        startActivity(intent)
        finish()
    }

    private fun setupSearchRealtime() {
        binding.searchText.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(
                s: CharSequence?,
                start: Int,
                count: Int,
                after: Int
            ) {
            }

            override fun onTextChanged(
                s: CharSequence?,
                start: Int,
                before: Int,
                count: Int
            ) {
                filterFoodRealtime()
            }

            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun updateCartCount() {
        val count = ManagmentCart.getTotalQuantity()

        if (count > 0) {
            binding.cartCountTxt.visibility = View.VISIBLE
            binding.cartCountTxt.text = count.toString()

            binding.bottomCartCountTxt.visibility = View.VISIBLE
            binding.bottomCartCountTxt.text = count.toString()
        } else {
            binding.cartCountTxt.visibility = View.GONE
            binding.bottomCartCountTxt.visibility = View.GONE
        }
    }

    private fun initRecyclerView() {
        categoryAdapter = CategoryAdapter(this, categoryList) { category ->
            val intent = Intent(this, ListFoodActivity::class.java)
            intent.putExtra("categoryId", category.Id)
            intent.putExtra("categoryName", category.Name)
            startActivity(intent)
        }

        binding.categoryView.layoutManager =
            LinearLayoutManager(
                this,
                LinearLayoutManager.HORIZONTAL,
                false
            )

        binding.categoryView.adapter = categoryAdapter

        bestFoodAdapter = BestFoodAdapter(this, bestFoodList) {
            updateCartCount()
        }

        binding.BestFoodView.layoutManager =
            LinearLayoutManager(
                this,
                LinearLayoutManager.HORIZONTAL,
                false
            )

        binding.BestFoodView.adapter = bestFoodAdapter
    }

    private fun loadCategoryFromFirebase() {
        binding.progressBar.visibility = View.VISIBLE

        database.child("Category")
            .addValueEventListener(object : ValueEventListener {

                override fun onDataChange(snapshot: DataSnapshot) {
                    categoryList.clear()

                    for (child in snapshot.children) {
                        val item = child.getValue(CategoryModel::class.java)
                        if (item != null) categoryList.add(item)
                    }

                    categoryAdapter.notifyDataSetChanged()
                    binding.progressBar.visibility = View.GONE
                }

                override fun onCancelled(error: DatabaseError) {
                    binding.progressBar.visibility = View.GONE
                    Toast.makeText(
                        this@MainActivity,
                        error.message,
                        Toast.LENGTH_SHORT
                    ).show()
                }
            })
    }

    private fun loadBestFoodFromFirebase() {
        database.child("Foods")
            .addValueEventListener(object : ValueEventListener {

                override fun onDataChange(snapshot: DataSnapshot) {
                    bestFoodList.clear()
                    allFoodList.clear()

                    for (child in snapshot.children) {
                        val item = child.getValue(FoodModel::class.java)

                        if (item != null) {
                            allFoodList.add(item)

                            if (item.BestFood) {
                                bestFoodList.add(item)
                            }
                        }
                    }

                    bestFoodAdapter.notifyDataSetChanged()
                    Log.d("BESTFOOD", bestFoodList.size.toString())
                }

                override fun onCancelled(error: DatabaseError) {
                    Toast.makeText(
                        this@MainActivity,
                        error.message,
                        Toast.LENGTH_SHORT
                    ).show()
                }
            })
    }

    private fun loadLocationFromFirebase() {
        database.child("Location")
            .addValueEventListener(object : ValueEventListener {

                override fun onDataChange(snapshot: DataSnapshot) {
                    locationList.clear()

                    val spinnerList = ArrayList<String>()
                    spinnerList.add("Tất cả địa chỉ")

                    for (child in snapshot.children) {
                        val item = child.getValue(LocationModel::class.java)

                        if (item != null) {
                            locationList.add(item)
                            spinnerList.add(item.loc)
                        }
                    }

                    val adapter = createSpinnerAdapter(spinnerList)
                    adapter.setDropDownViewResource(
                        android.R.layout.simple_spinner_dropdown_item
                    )

                    binding.locationSp.adapter = adapter

                    binding.locationSp.onItemSelectedListener =
                        object : AdapterView.OnItemSelectedListener {

                            override fun onItemSelected(
                                parent: AdapterView<*>?,
                                view: View?,
                                position: Int,
                                id: Long
                            ) {
                                selectedLocationId =
                                    if (position == 0) 0 else locationList[position - 1].Id

                                filterFoodRealtime()
                            }

                            override fun onNothingSelected(parent: AdapterView<*>?) {
                            }
                        }
                }

                override fun onCancelled(error: DatabaseError) {
                }
            })
    }

    private fun loadPriceFromFirebase() {
        database.child("Price")
            .addValueEventListener(object : ValueEventListener {

                override fun onDataChange(snapshot: DataSnapshot) {
                    priceList.clear()

                    val spinnerList = ArrayList<String>()
                    spinnerList.add("Tất cả giá")

                    for (child in snapshot.children) {
                        val item = child.getValue(PriceModel::class.java)

                        if (item != null) {
                            priceList.add(item)
                            spinnerList.add(item.Value)
                        }
                    }

                    val adapter = createSpinnerAdapter(spinnerList)
                    adapter.setDropDownViewResource(
                        android.R.layout.simple_spinner_dropdown_item
                    )

                    binding.priceSp.adapter = adapter

                    binding.priceSp.onItemSelectedListener =
                        object : AdapterView.OnItemSelectedListener {

                            override fun onItemSelected(
                                parent: AdapterView<*>?,
                                view: View?,
                                position: Int,
                                id: Long
                            ) {
                                selectedPriceId =
                                    if (position == 0) 0 else priceList[position - 1].Id

                                filterFoodRealtime()
                            }

                            override fun onNothingSelected(parent: AdapterView<*>?) {
                            }
                        }
                }

                override fun onCancelled(error: DatabaseError) {
                }
            })
    }

    private fun loadTimeFromFirebase() {
        database.child("Time")
            .addValueEventListener(object : ValueEventListener {

                override fun onDataChange(snapshot: DataSnapshot) {
                    timeList.clear()

                    val spinnerList = ArrayList<String>()
                    spinnerList.add("Tất cả thời gian")

                    for (child in snapshot.children) {
                        val item = child.getValue(TimeModel::class.java)

                        if (item != null) {
                            timeList.add(item)
                            spinnerList.add(item.Value)
                        }
                    }

                    val adapter = createSpinnerAdapter(spinnerList)
                    adapter.setDropDownViewResource(
                        android.R.layout.simple_spinner_dropdown_item
                    )

                    binding.timeSp.adapter = adapter

                    binding.timeSp.onItemSelectedListener =
                        object : AdapterView.OnItemSelectedListener {

                            override fun onItemSelected(
                                parent: AdapterView<*>?,
                                view: View?,
                                position: Int,
                                id: Long
                            ) {
                                selectedTimeId =
                                    if (position == 0) 0 else timeList[position - 1].Id

                                filterFoodRealtime()
                            }

                            override fun onNothingSelected(parent: AdapterView<*>?) {
                            }
                        }
                }

                override fun onCancelled(error: DatabaseError) {
                }
            })
    }

    private fun filterFoodRealtime() {
        val keyword =
            binding.searchText.text.toString().trim().lowercase()

        val filteredList = ArrayList<FoodModel>()

        for (food in allFoodList) {
            val matchName =
                keyword.isEmpty() || food.Title.lowercase().contains(keyword)

            val matchLocation =
                selectedLocationId == 0 || food.LocationId == selectedLocationId

            val matchPrice =
                selectedPriceId == 0 || food.PriceId == selectedPriceId

            val matchTime =
                selectedTimeId == 0 || food.TimeId == selectedTimeId

            if (matchName && matchLocation && matchPrice && matchTime) {
                filteredList.add(food)
            }
        }

        bestFoodList.clear()

        if (
            keyword.isEmpty() &&
            selectedLocationId == 0 &&
            selectedPriceId == 0 &&
            selectedTimeId == 0
        ) {
            for (food in allFoodList) {
                if (food.BestFood) bestFoodList.add(food)
            }
        } else {
            bestFoodList.addAll(filteredList)
        }

        bestFoodAdapter.notifyDataSetChanged()
    }

    private fun resetSearch() {
        binding.searchText.setText("")

        selectedLocationId = 0
        selectedPriceId = 0
        selectedTimeId = 0

        if (binding.locationSp.adapter != null) {
            binding.locationSp.setSelection(0)
        }

        if (binding.priceSp.adapter != null) {
            binding.priceSp.setSelection(0)
        }

        if (binding.timeSp.adapter != null) {
            binding.timeSp.setSelection(0)
        }

        showBestFood()
    }

    private fun showBestFood() {
        bestFoodList.clear()

        for (food in allFoodList) {
            if (food.BestFood) {
                bestFoodList.add(food)
            }
        }

        bestFoodAdapter.notifyDataSetChanged()
    }
}