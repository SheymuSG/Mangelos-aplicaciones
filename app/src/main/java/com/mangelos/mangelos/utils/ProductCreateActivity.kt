package com.mangelos.mangelos.utils

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.mangelos.mangelos.databinding.ActivityProductCreateBinding
import com.mangelos.mangelos.models.AssociateImagesRequest
import com.mangelos.mangelos.models.CreateProductRequest
import com.mangelos.mangelos.models.Product
import com.mangelos.mangelos.models.ProductImage
import com.mangelos.mangelos.network.RetrofitClient
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody

class ProductCreateActivity : AppCompatActivity() {

    private lateinit var binding: ActivityProductCreateBinding
    private lateinit var imagePickerLauncher: ActivityResultLauncher<Intent>
    private val selectedImageUris: MutableList<Uri> = mutableListOf()

    private var productId: Int? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProductCreateBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupImagePicker()
        setupListeners()

        productId = intent.getIntExtra("PRODUCT_ID", -1).takeIf { it != -1 }
        if (productId != null) {
            loadProductDetails(productId!!)
            binding.btnSaveProduct.text = "Actualizar Producto"
        }
    }

    private fun loadProductDetails(id: Int) {
        lifecycleScope.launch {
            try {
                val response = RetrofitClient.getInstance(this@ProductCreateActivity).getProductDetails(id)
                if (response.isSuccessful && response.body() != null) {
                    populateFields(response.body()!!)
                } else {
                    Toast.makeText(this@ProductCreateActivity, "Error al cargar el producto", Toast.LENGTH_SHORT).show()
                    finish()
                }
            } catch (e: Exception) {
                Toast.makeText(this@ProductCreateActivity, "Error de red: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun populateFields(product: Product) {
        binding.etProductName.setText(product.name)
        binding.etProductDescription.setText(product.description)
        binding.etProductPrice.setText(product.price.toString())
        binding.etProductStock.setText(product.stock.toString())
    }

    private fun setupImagePicker() {
        imagePickerLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == RESULT_OK) {
                selectedImageUris.clear()
                result.data?.clipData?.let { clipData ->
                    for (i in 0 until clipData.itemCount) {
                        selectedImageUris.add(clipData.getItemAt(i).uri)
                    }
                } ?: result.data?.data?.let {
                    selectedImageUris.add(it)
                }
                Toast.makeText(this, "${selectedImageUris.size} imágenes seleccionadas", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun setupListeners() {
        binding.btnSelectImages.setOnClickListener {
            val intent = Intent(Intent.ACTION_GET_CONTENT).apply {
                type = "image/*"
                putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true)
            }
            imagePickerLauncher.launch(intent)
        }
        binding.btnSaveProduct.setOnClickListener { performSave() }
    }

    private fun getFileName(uri: Uri): String {
        var name = "upload_file.jpg"
        contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                name = cursor.getString(nameIndex)
            }
        }
        return name
    }

    private fun prepareMultipartParts(uris: List<Uri>): List<MultipartBody.Part> {
        return uris.mapNotNull { uri ->
            try {
                contentResolver.openInputStream(uri)?.use { inputStream ->
                    val fileBytes = inputStream.readBytes()
                    val fileName = getFileName(uri)
                    val requestBody = fileBytes.toRequestBody("image/*".toMediaTypeOrNull(), 0, fileBytes.size)
                    MultipartBody.Part.createFormData("content", fileName, requestBody)
                }
            } catch (e: Exception) {
                Log.e("UPLOAD", "Error al leer URI: $uri", e)
                null
            }
        }
    }

    private fun performSave() {
        val name = binding.etProductName.text.toString()
        val description = binding.etProductDescription.text.toString()
        val price = binding.etProductPrice.text.toString().toDoubleOrNull()
        val stock = binding.etProductStock.text.toString().toIntOrNull()

        if (name.isEmpty() || price == null || stock == null) {
            Toast.makeText(this, "Completa todos los campos.", Toast.LENGTH_LONG).show()
            return
        }

        lifecycleScope.launch {
            binding.progressBar.visibility = View.VISIBLE
            try {
                val imageParts = prepareMultipartParts(selectedImageUris)
                var uploadedImageMetadata: List<ProductImage>? = null

                if (imageParts.isNotEmpty()) {
                    val uploadResponse = RetrofitClient.getInstance(this@ProductCreateActivity).uploadImages(imageParts)
                    if (uploadResponse.isSuccessful && uploadResponse.body() != null) {
                        uploadedImageMetadata = uploadResponse.body()!!.images
                    } else {
                        Toast.makeText(this@ProductCreateActivity, "Error al subir imágenes.", Toast.LENGTH_LONG).show()
                        return@launch
                    }
                }

                val createRequest = CreateProductRequest(name, description, price, stock)
                val isEditMode = productId != null

                val productResponse = if (isEditMode) {
                    RetrofitClient.getInstance(this@ProductCreateActivity).updateProduct(productId!!, createRequest)
                } else {
                    RetrofitClient.getInstance(this@ProductCreateActivity).createProduct(createRequest)
                }

                if (!productResponse.isSuccessful || productResponse.body() == null) {
                    Toast.makeText(this@ProductCreateActivity, "Error al guardar el producto.", Toast.LENGTH_LONG).show()
                    return@launch
                }

                val savedProduct = productResponse.body()!!

                if (uploadedImageMetadata != null) {
                    val associateRequest = AssociateImagesRequest(product_id = savedProduct.id, images = uploadedImageMetadata)
                    RetrofitClient.getInstance(this@ProductCreateActivity).associateImages(associateRequest)
                }

                Toast.makeText(this@ProductCreateActivity, if (isEditMode) "Producto actualizado" else "Producto creado", Toast.LENGTH_LONG).show()
                finish()

            } catch (e: Exception) {
                Log.e("CRUD_ERROR", "Error al guardar producto", e)
                Toast.makeText(this@ProductCreateActivity, "Error de red: ${e.message}", Toast.LENGTH_LONG).show()
            } finally {
                binding.progressBar.visibility = View.GONE
            }
        }
    }
}