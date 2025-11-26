package com.mangelos.mangelos.network

import com.mangelos.mangelos.models.*
import okhttp3.MultipartBody
import retrofit2.Response
import retrofit2.http.*

interface ApiService {

    // --- AUTENTICACIÓN Y PRODUCTOS ---
    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>

    @GET("product")
    suspend fun getProducts(): Response<List<Product>>

    @GET("product/{id}")
    suspend fun getProductDetails(@Path("id") productId: Int): Response<Product>

    // --- CARRITO ---
    @GET("cart/{user_id}")
    suspend fun getCartContents(@Path("user_id") userId: Int): Response<List<CartItem>>

    @POST("cart/add")
    suspend fun addToCart(@Body request: CartRequest): Response<Any>

    @PATCH("cart/{cart_id}")
    suspend fun updateCartItemQuantity(@Path("cart_id") cartItemId: Int, @Body request: UpdateCartQuantityRequest): Response<CartItem>

    @DELETE("cart/{cart_id}")
    suspend fun removeFromCart(@Path("cart_id") cartItemId: Int): Response<Any>

    // --- GESTIÓN DE ÓRDENES ---
    @POST("orders/create")
    suspend fun createOrder(): Response<Order>

    @GET("orders") // Para el Admin
    suspend fun getAllOrders(): Response<List<Order>>

    @GET("orders/{user_id}") // Para el Cliente
    suspend fun getMyOrders(@Path("user_id") userId: Int): Response<List<Order>>

    @PATCH("order/{order_id}")
    suspend fun updateOrderStatus(@Path("order_id") orderId: Int, @Body status: OrderStatusRequest): Response<Order>

    // --- GESTIÓN DE PRODUCTOS (CRUD) ---
    @Multipart
    @POST("Upload_Product_Images")
    suspend fun uploadImages(@Part imageParts: List<MultipartBody.Part>): Response<UploadResponse>

    @POST("product")
    suspend fun createProduct(@Body request: CreateProductRequest): Response<Product>

    @PATCH("product/{id}")
    suspend fun updateProduct(@Path("id") productId: Int, @Body request: CreateProductRequest): Response<Product>

    @PATCH("Associate_Product_Images")
    suspend fun associateImages(@Body request: AssociateImagesRequest): Response<Any>

    @DELETE("product/{id}")
    suspend fun deleteProduct(@Path("id") productId: Int): Response<Any>

    // --- GESTIÓN DE USUARIOS ---
    @GET("users")
    suspend fun getUsers(): Response<List<User>>

    @PATCH("user/{id}")
    suspend fun updateUserStatus(@Path("id") userId: Int, @Body status: UserStatusRequest): Response<User>
}
