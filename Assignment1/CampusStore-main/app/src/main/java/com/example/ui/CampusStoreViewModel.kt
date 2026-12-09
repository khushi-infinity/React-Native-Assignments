package com.example.ui

import androidx.lifecycle.ViewModel
import com.example.data.CampusCatalog
import com.example.data.Category
import com.example.data.Product
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class CampusStoreViewModel : ViewModel() {

  val categories: List<Category> = CampusCatalog.categories
  val allProducts: List<Product> = CampusCatalog.products

  private val _searchQuery = MutableStateFlow("")
  val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

  private val _selectedProductForAlert = MutableStateFlow<Product?>(null)
  val selectedProductForAlert: StateFlow<Product?> = _selectedProductForAlert.asStateFlow()

  fun onSearchQueryChange(query: String) {
    _searchQuery.value = query
  }

  fun clearSearch() {
    _searchQuery.value = ""
  }

  fun onAddProductClick(product: Product) {
    _selectedProductForAlert.value = product
  }

  fun dismissAddAlert() {
    _selectedProductForAlert.value = null
  }
}
