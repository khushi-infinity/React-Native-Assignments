package com.example.data.remote

import retrofit2.http.GET
import retrofit2.http.Query

interface SupabaseApiService {

  @GET("rest/v1/category")
  suspend fun getCategories(
    @Query("select") select: String = "id,name,image,subtitle,tone",
    @Query("order") order: String = "id.asc",
  ): List<CategoryDto>

  @GET("rest/v1/category")
  suspend fun getCategoryById(
    @Query("select") select: String = "id,name,image,subtitle,tone",
    @Query("id") idFilter: String,
    @Query("limit") limit: Int = 1,
  ): List<CategoryDto>

  @GET("rest/v1/products")
  suspend fun getProductsByCategory(
    @Query("select") select: String = "id,name,image,category_id,quantity,price,tag",
    @Query("category_id") categoryIdFilter: String,
    @Query("order") order: String = "id.asc",
  ): List<ProductDto>

  @GET("rest/v1/products")
  suspend fun getFeaturedProducts(
    @Query("select") select: String = "id,name,image,category_id,quantity,price,tag",
    @Query("order") order: String = "id.asc",
    @Query("limit") limit: Int = 6,
  ): List<ProductDto>
}
