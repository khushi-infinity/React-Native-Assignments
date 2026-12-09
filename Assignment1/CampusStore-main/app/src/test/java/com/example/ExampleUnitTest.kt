package com.example

import com.example.data.CampusCatalog
import com.example.ui.CampusStoreViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

  @Test
  fun catalogCategoriesAndProductRelationshipsAreValid() {
    val categoryIds = CampusCatalog.categories.map { it.id }.toSet()
    assertTrue(CampusCatalog.categories.size >= 4)
    assertTrue(CampusCatalog.products.size >= 8)
    assertTrue(CampusCatalog.products.all { it.categoryId in categoryIds })

    val stationeryItems = CampusCatalog.productsForCategory("stationery")
    assertTrue(stationeryItems.size >= 2)
    assertTrue(stationeryItems.all { it.categoryId == "stationery" })

    assertNotNull(CampusCatalog.findCategory("semester-drops"))
    assertTrue(CampusCatalog.productsForCategory("semester-drops").isEmpty())

    assertNull(CampusCatalog.findCategory("999"))
    assertTrue(CampusCatalog.productsForCategory("999").isEmpty())
  }

  @Test
  fun viewModelManagesControlledSearchAndAlertProductState() {
    val viewModel = CampusStoreViewModel()
    assertEquals("", viewModel.searchQuery.value)

    viewModel.onSearchQueryChange("notebook")
    assertEquals("notebook", viewModel.searchQuery.value)

    viewModel.clearSearch()
    assertEquals("", viewModel.searchQuery.value)

    val sampleProduct = CampusCatalog.products.first()
    viewModel.onAddProductClick(sampleProduct)
    assertEquals(sampleProduct, viewModel.selectedProductForAlert.value)

    viewModel.dismissAddAlert()
    assertNull(viewModel.selectedProductForAlert.value)
  }
}
