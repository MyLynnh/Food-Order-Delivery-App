package com.example.app_food.Activity

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.app_food.Model.CategoryModel
import com.example.app_food.R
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
            binding.titleTxt.text = "Sửa danh mục"
            binding.saveBtn.text = "Cập nhật danh mục"

            binding.nameEdt.setText(editCategory!!.Name)
            binding.imagePathEdt.setText(editCategory!!.ImagePath)

            showDrawableImage(editCategory!!.ImagePath)
        } else {
            binding.titleTxt.text = "Thêm danh mục"
            binding.saveBtn.text = "Lưu danh mục"
        }
    }

    private fun handleEvents() {
        binding.backBtn.setOnClickListener {
            finish()
        }

        binding.previewBtn.setOnClickListener {
            val imagePath = binding.imagePathEdt.text.toString().trim()
            showDrawableImage(imagePath)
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
            binding.imagePathEdt.error = "Vui lòng nhập tên ảnh trong drawable"
            return
        }

        val imageName = cleanDrawableName(imagePath)

        val imageId = resources.getIdentifier(
            imageName,
            "drawable",
            packageName
        )

        if (imageId == 0) {
            binding.imagePathEdt.error = "Không tìm thấy ảnh trong drawable"
            Toast.makeText(
                this,
                "Tên ảnh phải trùng với file trong drawable",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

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

                for (child in snapshot.children) {
                    val category = child.getValue(CategoryModel::class.java)

                    if (category != null && category.Id > maxId) {
                        maxId = category.Id
                    }
                }

                val newId = maxId + 1
                val key = database.child(categoryNode).push().key

                if (key == null) {
                    Toast.makeText(this, "Không tạo được key", Toast.LENGTH_SHORT).show()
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
                        Toast.makeText(this, "Đã thêm danh mục", Toast.LENGTH_SHORT).show()
                        finish()
                    }
                    .addOnFailureListener {
                        Toast.makeText(this, "Thêm danh mục thất bại", Toast.LENGTH_SHORT).show()
                    }
            }
            .addOnFailureListener {
                Toast.makeText(this, "Không đọc được danh mục", Toast.LENGTH_SHORT).show()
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
                Toast.makeText(this, "Cập nhật thất bại", Toast.LENGTH_SHORT).show()
            }
    }

    private fun showDrawableImage(imagePath: String) {
        val imageName = cleanDrawableName(imagePath)

        val imageId = resources.getIdentifier(
            imageName,
            "drawable",
            packageName
        )

        if (imageId != 0) {
            binding.categoryImg.setImageResource(imageId)
        } else {
            binding.categoryImg.setImageResource(R.drawable.logo)
        }
    }

    private fun cleanDrawableName(imagePath: String): String {
        return imagePath
            .trim()
            .removePrefix("@drawable/")
            .substringBeforeLast(".")
    }
}