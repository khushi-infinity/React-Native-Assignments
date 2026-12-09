package com.example.data

import com.example.R

object CampusCatalog {

  val categories: List<Category> =
    listOf(
      Category(
        id = "stationery",
        name = "Stationery & Notes",
        subtitle = "Grid books, pens & markers",
        imageRes = R.drawable.img_cat_stationery,
        tone = CategoryTone.NAVY,
      ),
      Category(
        id = "snacks",
        name = "Midnight Snacks",
        subtitle = "Cold brew, bars & trail fuel",
        imageRes = R.drawable.img_cat_snacks,
        tone = CategoryTone.AMBER,
      ),
      Category(
        id = "study-gear",
        name = "Study Gear",
        subtitle = "Headphones, lamps & risers",
        imageRes = R.drawable.img_cat_study_gear,
        tone = CategoryTone.SAGE,
      ),
      Category(
        id = "bottles-room",
        name = "Bottles & Room",
        subtitle = "Flasks, mugs & desk trays",
        imageRes = R.drawable.img_cat_bottles,
        tone = CategoryTone.TERRACOTTA,
      ),
      Category(
        id = "semester-drops",
        name = "Semester Drops",
        subtitle = "Restocking for finals week",
        imageRes = null,
        tone = CategoryTone.SLATE,
      ),
    )

  val products: List<Product> =
    listOf(
      // Stationery & Notes
      Product(
        id = "prod-st-1",
        categoryId = "stationery",
        name = "Hardcover Grid Spiral Notebook A5",
        price = 149,
        quantity = "200 pages",
        tag = "Bestseller",
        visualType = ProductVisualType.NOTEBOOK,
      ),
      Product(
        id = "prod-st-2",
        categoryId = "stationery",
        name = "Pastel Chisel-Tip Highlighters",
        price = 179,
        quantity = "Pack of 4",
        tag = "Soft Ink",
        visualType = ProductVisualType.HIGHLIGHTER,
      ),
      Product(
        id = "prod-st-3",
        categoryId = "stationery",
        name = "Smooth Glide Gel Pens 0.5mm",
        price = 199,
        quantity = "Pack of 5",
        tag = "Quick Dry",
        visualType = ProductVisualType.GEL_PENS,
      ),
      Product(
        id = "prod-st-4",
        categoryId = "stationery",
        name = "Color-Coded Index Sticky Tabs",
        price = 99,
        quantity = "120 sheets",
        tag = "Exam Prep",
        visualType = ProductVisualType.STICKY_NOTES,
      ),
      // Midnight Snacks
      Product(
        id = "prod-sn-1",
        categoryId = "snacks",
        name = "Quad House Cold Brew Can",
        price = 120,
        quantity = "250 ml",
        tag = "Chilled",
        visualType = ProductVisualType.COLD_BREW,
      ),
      Product(
        id = "prod-sn-2",
        categoryId = "snacks",
        name = "Roasted Honey Oat Granola Bars",
        price = 160,
        quantity = "Box of 4",
        tag = "High Fiber",
        visualType = ProductVisualType.GRANOLA_BAR,
      ),
      Product(
        id = "prod-sn-3",
        categoryId = "snacks",
        name = "Almond & Blueberry Trail Mix",
        price = 135,
        quantity = "150 g pouch",
        tag = "Brain Fuel",
        visualType = ProductVisualType.TRAIL_MIX,
      ),
      Product(
        id = "prod-sn-4",
        categoryId = "snacks",
        name = "Matcha Almond Energy Bites",
        price = 145,
        quantity = "120 g pack",
        tag = "No Added Sugar",
        visualType = ProductVisualType.MATCHA_BITES,
      ),
      // Study Gear
      Product(
        id = "prod-sg-1",
        categoryId = "study-gear",
        name = "Foldable LED Desk Task Lamp",
        price = 899,
        quantity = "USB-C • 3 Modes",
        tag = "Eye Care",
        visualType = ProductVisualType.DESK_LAMP,
      ),
      Product(
        id = "prod-sg-2",
        categoryId = "study-gear",
        name = "QuietStudy Wireless Headphones",
        price = 2499,
        quantity = "30h battery",
        tag = "Library Fit",
        visualType = ProductVisualType.HEADPHONES,
      ),
      Product(
        id = "prod-sg-3",
        categoryId = "study-gear",
        name = "Aluminum Ergonomic Laptop Stand",
        price = 1149,
        quantity = "6-angle fold",
        tag = "Posture+",
        visualType = ProductVisualType.LAPTOP_STAND,
      ),
      Product(
        id = "prod-sg-4",
        categoryId = "study-gear",
        name = "Braided 4-in-1 USB-C Hub",
        price = 699,
        quantity = "100W PD",
        tag = "Lab Ready",
        visualType = ProductVisualType.USB_HUB,
      ),
      // Bottles & Room
      Product(
        id = "prod-br-1",
        categoryId = "bottles-room",
        name = "Insulated Varsity Steel Flask",
        price = 649,
        quantity = "750 ml",
        tag = "24h Cold",
        visualType = ProductVisualType.WATER_FLASK,
      ),
      Product(
        id = "prod-br-2",
        categoryId = "bottles-room",
        name = "Speckled Ceramic Campus Mug",
        price = 299,
        quantity = "350 ml",
        tag = "Crest Print",
        visualType = ProductVisualType.CERAMIC_MUG,
      ),
      Product(
        id = "prod-br-3",
        categoryId = "bottles-room",
        name = "Modular Felt Desk Organizer Tray",
        price = 449,
        quantity = "3-slot tray",
        tag = "Dorm Tidy",
        visualType = ProductVisualType.DESK_TRAY,
      ),
      Product(
        id = "prod-br-4",
        categoryId = "bottles-room",
        name = "Clip-On Warm Bedside Book Light",
        price = 349,
        quantity = "Rechargeable",
        tag = "Dorm Night",
        visualType = ProductVisualType.BOOK_LIGHT,
      ),
    )

  fun findCategory(categoryId: String?): Category? =
    categories.find { it.id == categoryId }

  fun productsForCategory(categoryId: String?): List<Product> =
    if (categoryId == null) emptyList() else products.filter { it.categoryId == categoryId }
}
