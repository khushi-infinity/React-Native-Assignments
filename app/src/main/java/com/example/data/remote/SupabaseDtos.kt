package com.example.data.remote

import com.example.data.Category
import com.example.data.CategoryTone
import com.example.data.Product
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull

internal fun sanitizeHttpsImageUrl(rawUrl: String?): String {
  val candidate = rawUrl?.trim().orEmpty()
  if (candidate.isEmpty()) return ""
  val parsed = candidate.toHttpUrlOrNull() ?: return ""
  return if (parsed.scheme == "https" && parsed.host.isNotBlank()) parsed.toString() else ""
}

data class CategoryDto(
  val id: Long,
  val name: String,
  val image: String,
  val subtitle: String? = null,
  val tone: String? = null,
) {
  fun toDomain(): Category =
    Category(
      id = id.toString(),
      name = name.trim(),
      image = sanitizeHttpsImageUrl(image),
      subtitle = subtitle?.trim().orEmpty(),
      tone = CategoryTone.fromString(tone),
    )
}

data class ProductDto(
  val id: Long,
  val name: String,
  val image: String,
  val category_id: Long,
  val quantity: String,
  val price: Double,
  val tag: String? = null,
) {
  fun toDomain(): Product =
    Product(
      id = id.toString(),
      category_id = category_id.toString(),
      name = name.trim(),
      image = sanitizeHttpsImageUrl(image),
      quantity = quantity.trim(),
      price = price.takeIf { it.isFinite() && it >= 0.0 } ?: 0.0,
      tag = tag?.trim()?.takeIf { it.isNotEmpty() } ?: "Campus Pick",
    )
}
