package com.example.data

import androidx.annotation.DrawableRes

enum class CategoryTone {
  NAVY,
  AMBER,
  SAGE,
  TERRACOTTA,
  SLATE,
}

data class Category(
  val id: String,
  val name: String,
  val subtitle: String,
  @DrawableRes val imageRes: Int?,
  val tone: CategoryTone,
)
