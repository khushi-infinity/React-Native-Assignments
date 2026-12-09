package com.example

import com.example.data.CampusRepository
import com.example.data.Category
import com.example.data.CategoryDetailPayload
import com.example.data.CategoryTone
import com.example.data.Product
import com.example.data.SupabaseCampusRepository
import com.example.data.remote.CategoryDto
import com.example.data.remote.ProductDto
import com.example.data.remote.SupabaseApiService
import com.example.data.remote.SupabaseClient
import com.example.data.remote.SupabaseConfigurationException
import com.example.ui.CampusStoreViewModel
import com.example.ui.CategoriesUiState
import com.example.ui.CategoryDetailUiState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ExampleUnitTest {

  private val testDispatcher = StandardTestDispatcher()

  @Before
  fun setUp() {
    Dispatchers.setMain(testDispatcher)
  }

  @After
  fun tearDown() {
    Dispatchers.resetMain()
  }

  @Test
  fun supabaseClientRejectsMissingOrInsecureConfigGracefully() {
    val missingResult = SupabaseClient.createService(rawUrl = "", rawKey = "")
    assertTrue(missingResult.isFailure)
    assertTrue(missingResult.exceptionOrNull() is SupabaseConfigurationException)

    val placeholderResult =
      SupabaseClient.createService(
        rawUrl = "SUPABASE_URL_DEFAULT_VALUE",
        rawKey = "SUPABASE_KEY_DEFAULT_VALUE",
      )
    assertTrue(placeholderResult.isFailure)
    assertTrue(placeholderResult.exceptionOrNull() is SupabaseConfigurationException)

    val httpResult =
      SupabaseClient.createService(rawUrl = "http://demo.supabase.co", rawKey = "anon_key")
    assertTrue(httpResult.isFailure)
    assertTrue(httpResult.exceptionOrNull() is SupabaseConfigurationException)

    val dashboardResult =
      SupabaseClient.createService(
        rawUrl = "https://supabase.com/dashboard/project/abc123",
        rawKey = "anon_key",
      )
    assertTrue(dashboardResult.isFailure)
    assertTrue(dashboardResult.exceptionOrNull() is SupabaseConfigurationException)

    assertEquals(
      "https://demo.supabase.co",
      SupabaseClient.normalizeBaseUrl(" \"https://demo.supabase.co/rest/v1/\" "),
    )
    assertTrue(
      SupabaseClient.createService(
        rawUrl = "https://demo.supabase.co/rest/v1/",
        rawKey = "anon_key",
      ).isSuccess,
    )
  }

  @Test
  fun dtoNormalizationMapsNumericIdsToStringsAndFormatsPrices() {
    val category =
      CategoryDto(
        id = 42L,
        name = " Stationery & Notes ",
        image = "https://example.com/cat.jpg",
        subtitle = "Grid books & pens",
        tone = "AMBER",
      ).toDomain()

    assertEquals("42", category.id)
    assertEquals("Stationery & Notes", category.name)
    assertEquals(CategoryTone.AMBER, category.tone)

    val wholePriceProduct =
      ProductDto(
        id = 101L,
        name = "Grid Notebook",
        image = "https://example.com/notebook.jpg",
        category_id = 42L,
        quantity = "200 pages",
        price = 149.0,
        tag = null,
      ).toDomain()

    assertEquals("101", wholePriceProduct.id)
    assertEquals("42", wholePriceProduct.category_id)
    assertEquals("Campus Pick", wholePriceProduct.tag)
    assertEquals("₹149", wholePriceProduct.formattedPrice())

    val decimalPriceProduct = wholePriceProduct.copy(price = 99.5)
    assertEquals("₹99.50", decimalPriceProduct.formattedPrice())

    val unsafeProduct =
      ProductDto(
        id = 102L,
        name = "Unsafe Host Test",
        image = "http://insecure.example.com/p.jpg",
        category_id = 42L,
        quantity = "1 pc",
        price = -25.0,
        tag = "",
      ).toDomain()
    assertEquals("", unsafeProduct.image)
    assertEquals(0.0, unsafeProduct.price, 0.001)
    assertEquals("Campus Pick", unsafeProduct.tag)

    val jsSchemeCategory =
      CategoryDto(
        id = 7L,
        name = "Test",
        image = "javascript:alert(1)",
      ).toDomain()
    assertEquals("", jsSchemeCategory.image)
  }

  @Test
  fun repositoryHandlesValidEmptyAndInvalidCategoryRoutes() = runTest(testDispatcher) {
    val fakeService =
      object : SupabaseApiService {
        private val categories =
          listOf(
            CategoryDto(1L, "Stationery & Notes", "https://example.com/s.jpg", "Books", "NAVY"),
            CategoryDto(5L, "Semester Drops", "https://example.com/d.jpg", "Restocking", "SLATE"),
          )
        private val products =
          listOf(
            ProductDto(10L, "Notebook", "https://example.com/n.jpg", 1L, "200 pages", 149.0, "Top"),
          )

        override suspend fun getCategories(select: String, order: String): List<CategoryDto> =
          categories

        override suspend fun getCategoryById(
          select: String,
          idFilter: String,
          limit: Int,
        ): List<CategoryDto> = categories.filter { "eq.${it.id}" == idFilter }.take(limit)

        override suspend fun getProductsByCategory(
          select: String,
          categoryIdFilter: String,
          order: String,
        ): List<ProductDto> = products.filter { "eq.${it.category_id}" == categoryIdFilter }

        override suspend fun getFeaturedProducts(
          select: String,
          order: String,
          limit: Int,
        ): List<ProductDto> = products.take(limit)
      }

    val repository = SupabaseCampusRepository(serviceProvider = { Result.success(fakeService) })

    val populated = repository.fetchCategoryDetail("1").getOrThrow()
    assertEquals("Stationery & Notes", populated.category?.name)
    assertEquals(1, populated.products.size)

    val emptyValid = repository.fetchCategoryDetail("5").getOrThrow()
    assertEquals("Semester Drops", emptyValid.category?.name)
    assertTrue(emptyValid.products.isEmpty())

    val unknownNumeric = repository.fetchCategoryDetail("999").getOrThrow()
    assertNull(unknownNumeric.category)
    assertTrue(unknownNumeric.products.isEmpty())

    val nonNumeric = repository.fetchCategoryDetail("invalid-id").getOrThrow()
    assertNull(nonNumeric.category)
    assertTrue(nonNumeric.products.isEmpty())

    val zeroId = repository.fetchCategoryDetail("0").getOrThrow()
    assertNull(zeroId.category)
    assertTrue(zeroId.products.isEmpty())

    val negativeId = repository.fetchCategoryDetail("-4").getOrThrow()
    assertNull(negativeId.category)
    assertTrue(negativeId.products.isEmpty())
  }

  @Test
  fun viewModelManagesLiveStatesSearchAndAddAlert() = runTest(testDispatcher) {
    val sampleCategory = Category("1", "Midnight Snacks", "https://example.com/sn.jpg", "Fuel")
    val emptyCategory = Category("5", "Semester Drops", "https://example.com/sd.jpg", "Soon")
    val sampleProduct =
      Product("11", "1", "Cold Brew Can", "https://example.com/cb.jpg", "250 ml", 120.0, "Chilled")

    val fakeRepo =
      object : CampusRepository {
        override suspend fun fetchCategories(): Result<List<Category>> =
          Result.success(listOf(sampleCategory, emptyCategory))

        override suspend fun fetchFeaturedProducts(limit: Int): Result<List<Product>> =
          Result.success(listOf(sampleProduct))

        override suspend fun fetchCategoryDetail(categoryId: String?): Result<CategoryDetailPayload> =
          when (categoryId) {
            "1" -> Result.success(CategoryDetailPayload(sampleCategory, listOf(sampleProduct)))
            "5" -> Result.success(CategoryDetailPayload(emptyCategory, emptyList()))
            else -> Result.success(CategoryDetailPayload(null, emptyList()))
          }
      }

    val viewModel = CampusStoreViewModel(repository = fakeRepo, loadOnInit = true)
    advanceUntilIdle()

    val categoriesState = viewModel.categoriesState.value
    assertTrue(categoriesState is CategoriesUiState.Success)
    assertEquals(2, (categoriesState as CategoriesUiState.Success).categories.size)

    viewModel.loadCategoryDetail("1")
    advanceUntilIdle()
    assertTrue(viewModel.categoryDetailState.value is CategoryDetailUiState.Success)

    viewModel.loadCategoryDetail("5")
    advanceUntilIdle()
    assertTrue(viewModel.categoryDetailState.value is CategoryDetailUiState.Empty)

    viewModel.loadCategoryDetail("999")
    advanceUntilIdle()
    assertTrue(viewModel.categoryDetailState.value is CategoryDetailUiState.NotFound)

    viewModel.onSearchQueryChange("notebook")
    assertEquals("notebook", viewModel.searchQuery.value)
    viewModel.clearSearch()
    assertEquals("", viewModel.searchQuery.value)

    viewModel.onAddProductClick(sampleProduct)
    assertEquals(sampleProduct, viewModel.selectedProductForAlert.value)
    viewModel.dismissAddAlert()
    assertNull(viewModel.selectedProductForAlert.value)
  }

  @Test
  fun viewModelExposesNoArgConstructorForViewModelProvider() = runTest(testDispatcher) {
    val instance = CampusStoreViewModel::class.java.getConstructor().newInstance()
    advanceUntilIdle()
    assertTrue(
      instance.categoriesState.value is CategoriesUiState.Error ||
        instance.categoriesState.value is CategoriesUiState.Success ||
        instance.categoriesState.value is CategoriesUiState.Empty,
    )
  }
}
