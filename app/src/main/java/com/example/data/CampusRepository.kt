package com.example.data

import com.example.data.remote.SupabaseApiService
import com.example.data.remote.SupabaseClient
import com.example.data.remote.SupabaseConfigurationException
import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import org.json.JSONObject
import retrofit2.HttpException

data class CategoryDetailPayload(
  val category: Category?,
  val products: List<Product>,
)

interface CampusRepository {
  suspend fun fetchCategories(): Result<List<Category>>

  suspend fun fetchFeaturedProducts(limit: Int = 6): Result<List<Product>>

  suspend fun fetchCategoryDetail(categoryId: String?): Result<CategoryDetailPayload>
}

class SupabaseCampusRepository(
  private val serviceProvider: () -> Result<SupabaseApiService> = { SupabaseClient.createService() },
) : CampusRepository {

  override suspend fun fetchCategories(): Result<List<Category>> =
    safeApiCall { service ->
      service.getCategories().map { it.toDomain() }
    }

  override suspend fun fetchFeaturedProducts(limit: Int): Result<List<Product>> =
    safeApiCall { service ->
      service.getFeaturedProducts(limit = limit).map { it.toDomain() }
    }

  override suspend fun fetchCategoryDetail(categoryId: String?): Result<CategoryDetailPayload> {
    val numericId = categoryId?.trim()?.toLongOrNull()?.takeIf { it > 0L }
    if (numericId == null) {
      // Non-numeric, negative, zero, or missing route IDs resolve cleanly to Category Not Found without crashing.
      return Result.success(CategoryDetailPayload(category = null, products = emptyList()))
    }

    return safeApiCall { service ->
      coroutineScope {
        val categoryDeferred = async {
          service.getCategoryById(idFilter = "eq.$numericId").firstOrNull()?.toDomain()
        }
        val productsDeferred = async {
          service.getProductsByCategory(categoryIdFilter = "eq.$numericId").map { it.toDomain() }
        }
        val category = categoryDeferred.await()
        val products = productsDeferred.await()
        CategoryDetailPayload(
          category = category,
          products = if (category == null) emptyList() else products,
        )
      }
    }
  }

  private suspend fun <T> safeApiCall(block: suspend (SupabaseApiService) -> T): Result<T> {
    val serviceResult = serviceProvider()
    val service =
      serviceResult.getOrElse { error ->
        return Result.failure(error)
      }

    return try {
      Result.success(block(service))
    } catch (cancel: CancellationException) {
      throw cancel
    } catch (http: HttpException) {
      Result.failure(IllegalStateException(formatHttpErrorMessage(http), http))
    } catch (io: IOException) {
      Result.failure(
        IOException("Unable to reach CampusStore database. Check your network connection and retry.", io),
      )
    } catch (config: SupabaseConfigurationException) {
      Result.failure(config)
    } catch (unexpected: Exception) {
      Result.failure(
        IllegalStateException(unexpected.message ?: "Unexpected error loading catalogue data.", unexpected),
      )
    }
  }

  internal fun formatHttpErrorMessage(http: HttpException): String {
    val rawBody = runCatching { http.response()?.errorBody()?.string() }.getOrNull().orEmpty()
    val (pgCode, pgMessage) = parsePostgrestError(rawBody)

    return when (http.code()) {
      401, 403 ->
        "Access denied by Supabase Data API (${http.code()}). Verify your publishable key and run database/permissions.sql.${detailSuffix(pgCode, pgMessage)}"
      404 ->
        if (pgCode == "PGRST205" || pgMessage.contains("schema cache", ignoreCase = true)) {
          "Supabase table not found in Data API (${pgCode ?: "404"}). Run database/schema.sql and database/permissions.sql in Supabase SQL Editor, then retry."
        } else {
          "Supabase endpoint not found (404). Verify SUPABASE_URL (https://<project-ref>.supabase.co) and that public.category/public.products exist.${detailSuffix(pgCode, pgMessage)}"
        }
      else ->
        "Supabase request failed with HTTP ${http.code()}.${detailSuffix(pgCode, pgMessage)}"
    }
  }

  private fun parsePostgrestError(rawBody: String): Pair<String?, String> {
    if (rawBody.isBlank()) return null to ""
    return runCatching {
      val json = JSONObject(rawBody)
      val code = json.optString("code").takeIf { it.isNotBlank() }
      val message = json.optString("message").takeIf { it.isNotBlank() }.orEmpty()
      code to message
    }.getOrElse { null to "" }
  }

  private fun detailSuffix(code: String?, message: String): String {
    val parts = listOfNotNull(code?.takeIf { it.isNotBlank() }, message.takeIf { it.isNotBlank() })
    return if (parts.isEmpty()) "" else " (${parts.joinToString(": ")})"
  }
}
