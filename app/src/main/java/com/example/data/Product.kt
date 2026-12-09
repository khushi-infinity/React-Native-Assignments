package com.example.data

import java.util.Locale

data class Product(
  val id: String,
  val category_id: String,
  val name: String,
  val image: String,
  val quantity: String,
  val price: Double,
  val tag: String = "Campus Pick",
) {
  fun formattedPrice(): String {
    val whole = price.toLong()
    return if (price == whole.toDouble()) {
      "₹$whole"
    } else {
      String.format(Locale.US, "₹%.2f", price)
    }
  }
}
