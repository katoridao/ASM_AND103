package fpt.anhdhph.asm_and103_ph64276.services;

import java.util.ArrayList;
import java.util.Map;

import fpt.anhdhph.asm_and103_ph64276.models.Product;
import fpt.anhdhph.asm_and103_ph64276.models.ResponseData;
import fpt.anhdhph.asm_and103_ph64276.models.User;
import fpt.anhdhph.asm_and103_ph64276.models.Cart;
import fpt.anhdhph.asm_and103_ph64276.models.Order;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface ApiService {
    String BASE_URL = "http://192.168.1.101:3000/api/";

    // Get all users
    @GET("user-getall")
    Call<ResponseData<ArrayList<User>>> getAllUsers();

    // Register
    @POST("register")
    Call<ResponseData<User>> register(@Body User user);

    // Login
    @POST("login")
    Call<ResponseData<User>> login(@Body User user);

    // Check phone
    @GET("check-phone")
    Call<ResponseData<User>> checkPhone(@Query("phone") String phone);

    // Recover pass
    @PUT("recover-password")
    Call<ResponseData<User>> recoverPassword(@Query("phone") String phone, @Query("newPassword") String newPassword);

    // Get user by phone
    @GET("user-get/{phone}")
    Call<ResponseData<User>> getUserByPhone(@Path("phone") String phone);

    // Edit profile
    @PUT("user-edit/{phone}")
    Call<ResponseData<User>> updateUserByPhone(@Path("phone") String oldPhone, @Body User user);

    // Delete profile
    @DELETE("user-delete/{phone}")
    Call<ResponseData<Void>> deleteUserByPhone(@Path("phone") String phone);

    // Get all products
    @GET("product-getall")
    Call<ResponseData<ArrayList<Product>>> getAllProducts();

    // Get product by name
    @GET("product-search")
    Call<ResponseData<ArrayList<Product>>> searchProducts(@Query("name") String name);

    // Add new product
    @POST("product-add")
    Call<ResponseData<Product>> addProduct(@Body Product product);

    // Edit product
    @PUT("product-edit/{id}")
    Call<ResponseData<Product>> editProduct(@Path("id") String id, @Body Product product);

    // Delete product
    @DELETE("product-del/{id}")
    Call<ResponseData<Product>> deleteProduct(@Path("id") String id);

    // Add product into cart
    @POST("cart-add")
    Call<ResponseData<Cart>> addToCart(@Body Map<String, Object> body);

    // Remove product from cart
    @DELETE("cart/{userId}/product/{productId}/{size}")
    Call<ResponseData<Cart>> removeFromCart(
            @Path("userId") String userId,
            @Path("productId") String productId,
            @Path("size") String size
    );

    // Add order
    @POST("order-add")
    Call<ResponseData<Order>> createOrder(@Body Map<String, Object> body);
}