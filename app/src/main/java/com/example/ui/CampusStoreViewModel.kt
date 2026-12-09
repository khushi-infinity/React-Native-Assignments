package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CampusRepository
import com.example.data.Category
import com.example.data.Product
import com.example.data.SupabaseCampusRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface CategoriesUiState {
  data object Loading : CategoriesUiState

  data class Success(val categories: List<Category>) : CategoriesUiState

  data object Empty : CategoriesUiState

  data class Error(val message: String) : CategoriesUiState
}

sealed interface FeaturedProductsUiState {
  data object Loading : FeaturedProductsUiState

  data class Success(val products: List<Product>) : FeaturedProductsUiState

  data object Empty : FeaturedProductsUiState

  data class Error(val message: String) : FeaturedProductsUiState
}

sealed interface CategoryDetailUiState {
  data object Loading : CategoryDetailUiState

  data class Success(val category: Category, val products: List<Product>) : CategoryDetailUiState

  data class Empty(val category: Category) : CategoryDetailUiState

  data class NotFound(val requestedId: String?) : CategoryDetailUiState

  data class Error(val message: String) : CategoryDetailUiState
}

class CampusStoreViewModel(
  private val repository: CampusRepository,
  loadOnInit: Boolean = true,
) : ViewModel() {

  constructor() : this(repository = SupabaseCampusRepository(), loadOnInit = true)

  private val _categoriesState = MutableStateFlow<CategoriesUiState>(CategoriesUiState.Loading)
  val categoriesState: StateFlow<CategoriesUiState> = _categoriesState.asStateFlow()

  private val _featuredProductsState =
    MutableStateFlow<FeaturedProductsUiState>(FeaturedProductsUiState.Loading)
  val featuredProductsState: StateFlow<FeaturedProductsUiState> = _featuredProductsState.asStateFlow()

  private val _categoryDetailState =
    MutableStateFlow<CategoryDetailUiState>(CategoryDetailUiState.Loading)
  val categoryDetailState: StateFlow<CategoryDetailUiState> = _categoryDetailState.asStateFlow()

  private val _searchQuery = MutableStateFlow("")
  val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

  private val _selectedProductForAlert = MutableStateFlow<Product?>(null)
  val selectedProductForAlert: StateFlow<Product?> = _selectedProductForAlert.asStateFlow()

  private var categoriesJob: Job? = null
  private var featuredJob: Job? = null
  private var categoryDetailJob: Job? = null
  private var categoryRequestToken: Long = 0L

  init {
    if (loadOnInit) {
      refreshCatalogue()
    }
  }

  fun refreshCatalogue() {
    loadCategories()
    loadFeaturedProducts()
  }

  fun loadCategories() {
    categoriesJob?.cancel()
    _categoriesState.value = CategoriesUiState.Loading
    categoriesJob =
      viewModelScope.launch {
        repository
          .fetchCategories()
          .onSuccess { categories ->
            _categoriesState.value =
              if (categories.isEmpty()) {
                CategoriesUiState.Empty
              } else {
                CategoriesUiState.Success(categories)
              }
          }
          .onFailure { error ->
            _categoriesState.value =
              CategoriesUiState.Error(error.message ?: "Failed to load categories from Supabase.")
          }
      }
  }

  fun loadFeaturedProducts() {
    featuredJob?.cancel()
    _featuredProductsState.value = FeaturedProductsUiState.Loading
    featuredJob =
      viewModelScope.launch {
        repository
          .fetchFeaturedProducts()
          .onSuccess { products ->
            _featuredProductsState.value =
              if (products.isEmpty()) {
                FeaturedProductsUiState.Empty
              } else {
                FeaturedProductsUiState.Success(products)
              }
          }
          .onFailure { error ->
            _featuredProductsState.value =
              FeaturedProductsUiState.Error(
                error.message ?: "Failed to load featured products from Supabase.",
              )
          }
      }
  }

  fun loadCategoryDetail(categoryId: String?) {
    categoryDetailJob?.cancel()
    val requestToken = ++categoryRequestToken
    _categoryDetailState.value = CategoryDetailUiState.Loading

    categoryDetailJob =
      viewModelScope.launch {
        val result = repository.fetchCategoryDetail(categoryId)
        if (requestToken != categoryRequestToken) return@launch

        result
          .onSuccess { payload ->
            _categoryDetailState.value =
              when {
                payload.category == null -> CategoryDetailUiState.NotFound(categoryId)
                payload.products.isEmpty() -> CategoryDetailUiState.Empty(payload.category)
                else -> CategoryDetailUiState.Success(payload.category, payload.products)
              }
          }
          .onFailure { error ->
            _categoryDetailState.value =
              CategoryDetailUiState.Error(
                error.message ?: "Unable to load aisle products from Supabase.",
              )
          }
      }
  }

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
