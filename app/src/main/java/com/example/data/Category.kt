package com.example.data

enum class CategoryTone {
  NAVY,
  AMBER,
  SAGE,
  TERRACOTTA,
  SLATE;

  companion object {
    fun fromString(value: String?): CategoryTone {
      val normalized = value?.trim()?.uppercase().orEmpty()
      return entries.firstOrNull { it.name == normalized } ?: NAVY
    }
  }
}

data class Category(
  val id: String,
  val name: String,
  val image: String,
  val subtitle: String = "",
  val tone: CategoryTone = CategoryTone.NAVY,
)
