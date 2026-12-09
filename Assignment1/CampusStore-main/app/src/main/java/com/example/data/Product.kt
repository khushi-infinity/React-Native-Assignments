package com.example.data

enum class ProductVisualType {
  NOTEBOOK,
  HIGHLIGHTER,
  GEL_PENS,
  STICKY_NOTES,
  COLD_BREW,
  GRANOLA_BAR,
  TRAIL_MIX,
  MATCHA_BITES,
  DESK_LAMP,
  HEADPHONES,
  LAPTOP_STAND,
  USB_HUB,
  WATER_FLASK,
  CERAMIC_MUG,
  DESK_TRAY,
  BOOK_LIGHT,
}

data class Product(
  val id: String,
  val categoryId: String,
  val name: String,
  val price: Int,
  val quantity: String,
  val tag: String,
  val visualType: ProductVisualType,
)
