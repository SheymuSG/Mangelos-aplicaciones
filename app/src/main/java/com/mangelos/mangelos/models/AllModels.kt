package com.mangelos.mangelos.models

// --- AUTENTICACIÓN ---
data class LoginRequest(val email: String, val password: String)
data class LoginResponse(val authToken: String, val user: UserData)
data class UserData(
    val id: Int?,
    val name: String?,
    val email: String?,
    val role: String?
)

// --- USUARIOS ---
data class User(
    val id: Int,
    val name: String,
    val email: String,
    val role: String,
    val status: String
)

data class UserStatusRequest(val status: String)


// --- PRODUCTOS (Soporta múltiples imágenes) ---
data class Product(
    val id: Int,
    val name: String,
    val description: String?,
    val price: Double,
    val stock: Int,
    val image: List<ProductImage>? // Xano devuelve una lista en el campo image
)

data class ProductImage(
    val url: String
)

data class UploadResponse(val images: List<ProductImage>)

data class AssociateImagesRequest(val product_id: Int, val images: List<ProductImage>)


// --- CARRITO ---
data class CartRequest( // Para POST /cart/add
    val product_id: Int,
    val quantity: Int
)

data class CartItem( // Para la respuesta de GET /cart
    val id: Int, // ID del item del carrito
    var quantity: Int,
    val _product: Product? // El producto puede ser nulo
)

data class UpdateCartQuantityRequest(val quantity: Int)


// --- ORDENES (Para recibir el historial con Addons anidados) ---
data class Order(
    val id: Int,
    val created_at: Long,
    val total: Double,
    val status: String,
    val _order_products: List<OrderDetail>?
)

data class OrderDetail(
    val id: Int,
    val quantity: Int,
    val price_at_purchase: Double,
    val _product: Product
)

data class OrderStatusRequest(val status: String)


data class CreateProductRequest(
    val name: String,
    val description: String,
    val price: Double,
    val stock: Int
)
