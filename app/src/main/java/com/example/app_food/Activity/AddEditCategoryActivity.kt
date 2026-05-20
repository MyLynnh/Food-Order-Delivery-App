package com.example.app_food.Activity

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.app_food.Model.CategoryModel
import com.example.app_food.databinding.ActivityAddEditCategoryBinding
import com.google.firebase.database.FirebaseDatabase

class AddEditCategoryActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddEditCategoryBinding

    private val database = FirebaseDatabase.getInstance().reference
    private val categoryNode = "Category"

    private var editCategory: CategoryModel? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddEditCategoryBinding.inflate(layoutInflater)
        setContentView(binding.root)

        getOldData()
        handleEvents()
    }

    @Suppress("DEPRECATION")
    private fun getOldData() {
        editCategory = intent.getSerializableExtra("category") as? CategoryModel

        if (editCategory != null) {
            // Chế độ Sửa danh mục
            binding.titleTxt.text = "Sửa danh mục"
            binding.saveBtn.text = "Cập nhật danh mục"

            binding.nameEdt.setText(editCategory!!.Name)
            binding.imagePathEdt.setText(editCategory!!.ImagePath)
        } else {
            // Chế độ Thêm danh mục mới
            binding.titleTxt.text = "Thêm danh mục"
            binding.saveBtn.text = "Lưu danh mục"
        }
    }

    private fun handleEvents() {
        binding.backBtn.setOnClickListener {
            finish()
        }

        binding.saveBtn.setOnClickListener {
            validateAndSave()
        }
    }

    private fun validateAndSave() {
        val name = binding.nameEdt.text.toString().trim()
        val imagePath = binding.imagePathEdt.text.toString().trim()

        if (name.isEmpty()) {
            binding.nameEdt.error = "Vui lòng nhập tên danh mục"
            return
        }

        if (imagePath.isEmpty()) {
            binding.imagePathEdt.error = "Vui lòng nhập tên ảnh"
            return
        }

        // Kiểm tra xem tên ảnh nhập vào có tồn tại trong drawable không
        val imageName = cleanDrawableName(imagePath)
        val imageId = resources.getIdentifier(
            imageName,
            "drawable",
            packageName
        )

        if (imageId == 0) {
            binding.imagePathEdt.error = "Không tìm thấy ảnh"
            Toast.makeText(
                this,
                "Tên ảnh phải trùng với file có sẵn trong thư mục drawable (VD: logo, cat_1)",
                Toast.LENGTH_LONG
            ).show()
            return
        }

        // Lưu hoặc cập nhật dữ liệu lên Firebase
        if (editCategory == null) {
            addCategory(name, imageName)
        } else {
            updateCategory(name, imageName)
        }
    }

    private fun addCategory(name: String, imagePath: String) {
        database.child(categoryNode)
            .get()
            .addOnSuccessListener { snapshot ->
                var maxId = 0

                // Tìm ID lớn nhất để tự động tăng cấp ID mới
                for (child in snapshot.children) {
                    val category = child.getValue(CategoryModel::class.java)
                    if (category != null && category.Id > maxId) {
                        maxId = category.Id
                    }
                }

                val newId = maxId + 1
                val key = database.child(categoryNode).push().key

                if (key == null) {
                    Toast.makeText(this, "Lỗi hệ thống: Không tạo được mã tự động", Toast.LENGTH_SHORT).show()
                    return@addOnSuccessListener
                }

                val category = CategoryModel(
                    keyId = key,
                    Id = newId,
                    Name = name,
                    ImagePath = imagePath
                )

                database.child(categoryNode)
                    .child(key)
                    .setValue(category)
                    .addOnSuccessListener {
                        Toast.makeText(this, "Đã thêm danh mục thành công", Toast.LENGTH_SHORT).show()
                        finish()
                    }
                    .addOnFailureListener {
                        Toast.makeText(this, "Lỗi khi lưu danh mục", Toast.LENGTH_SHORT).show()
                    }
            }
            .addOnFailureListener {
                Toast.makeText(this, "Lỗi kết nối Firebase", Toast.LENGTH_SHORT).show()
            }
    }

    private fun updateCategory(name: String, imagePath: String) {
        val oldCategory = editCategory ?: return

        val key = if (oldCategory.keyId.isNotEmpty()) {
            oldCategory.keyId
        } else {
            oldCategory.Id.toString()
        }

        val updatedCategory = CategoryModel(
            keyId = key,
            Id = oldCategory.Id,
            Name = name,
            ImagePath = imagePath
        )

        database.child(categoryNode)
            .child(key)
            .setValue(updatedCategory)
            .addOnSuccessListener {
                Toast.makeText(this, "Đã cập nhật danh mục", Toast.LENGTH_SHORT).show()
                finish()
            }
            .addOnFailureListener {
                Toast.makeText(this, "Lỗi khi cập nhật danh mục", Toast.LENGTH_SHORT).show()
            }
    }

    // Hàm dọn dẹp chuỗi người dùng nhập (phòng trường hợp người dùng nhập thừa đuôi .png, .jpg hoặc ký tự @drawable)
    private fun cleanDrawableName(imagePath: String): String {
        return imagePath
            .trim()
            .removePrefix("@drawable/")
            .substringBeforeLast(".")
    }
}