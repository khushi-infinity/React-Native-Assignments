# CampusStore

**CampusStore** is a native Android application built with **Kotlin**, **Jetpack Compose**, **Material Design 3**, and **Navigation Compose**. It provides a campus-essentials browsing experience where students can explore stationery, midnight snacks, study gear, bottles, and dorm room staples across an adaptive, responsive mobile interface.

> **Scope Note:** CampusStore is intentionally designed as a local-catalog browsing interface (no backend, authentication, persistent cart state, or checkout). Tapping **ADD** on any product displays a product-specific *"Cart coming soon"* confirmation dialog.

---

## Table of Contents

- [Screenshots](#screenshots)
- [Features & Milestone Progression](#features--milestone-progression)
- [Architecture & Project Structure](#architecture--project-structure)
- [Navigation Flow & Routes](#navigation-flow--routes)
- [Data Models & Catalog Inventory](#data-models--catalog-inventory)
- [State Management](#state-management)
- [Design System, Typography & Accessibility](#design-system-typography--accessibility)
- [Build & Testing](#build--testing)
- [Verification Checklist](#verification-checklist)

---

## Screenshots

| Home | Explore |
| :---: | :---: |
| ![CampusStore Home Screen](public/assets/aistudio/Screenshot_2026-11-30_at_6.22.07_PM_8d88170e.png) | ![CampusStore Explore Screen](public/assets/aistudio/Screenshot_2026-11-30_at_6.22.23_PM_c5bdb1d6.png) |
| *Home header, controlled search bar, and 2-column category grid* | *Explore tab with quick aisle chips and popular campus picks* |

| Category Detail (`Midnight Snacks`) | Home Search Focused |
| :---: | :---: |
| ![CampusStore Category Detail Screen](public/assets/aistudio/Screenshot_2026-11-30_at_6.22.37_PM_e01f2968.png) | ![CampusStore Home Search Input](public/assets/aistudio/Screenshot_2026-11-30_at_6.23.00_PM_facd39b9.png) |
| *Dynamic category header banner and 2-column product grid* | *Controlled search input active with on-screen keyboard* |

---

## Features & Milestone Progression

CampusStore integrates all five progressive browsing milestones into one cohesive Android codebase:

1. **CampusStore Home Shell**
   - Collegiate hero header featuring the app title (**CampusStore**), tagline (*"Ready for your next class"*), operating hours badge (*"Open 11 PM"*), and campus hub row (*"North Quad Hub • Main Campus"*).
   - Edge-to-edge layout with safe status-bar and navigation-bar inset handling.
2. **Controlled Search & Data-Driven Category Grid**
   - Controlled `OutlinedTextField` backed by `CampusStoreViewModel.searchQuery`.
   - Conditional clear button (`Icons.Rounded.Clear`) shown only when `searchQuery.isNotEmpty()`.
   - Animated live preview banner (`"Searching for: \"...\""`) displayed whenever `searchQuery.trim().isNotEmpty()`, keeping the category grid intact.
   - Reusable `CategoryCard` components rendered from `CampusCatalog.categories` in a responsive 2-column (or 3-column on tablets `>= 600.dp`) grid.
3. **Adaptive Tab + Stack Navigation & Dynamic Category Route**
   - Bottom `NavigationBar` on compact screens (`< 600.dp`) and side `NavigationRail` on medium/expanded screens (`>= 600.dp`) switching between **Home** and **Explore**.
   - Root stack route `category/{categoryId}` opens `CategoryDetailScreen` outside the bottom tab bar with a Material 3 `TopAppBar` and back navigation.
   - Dynamic lookup via `CampusCatalog.findCategory(categoryId)` with fallback title `"Category"` for unknown IDs.
4. **Typed Products, Reusable `ProductCard` & Product-Specific Alerts**
   - Strongly typed `Product` records linked to `Category` via `categoryId`.
   - Reusable `ProductCard` displaying layered custom artwork (`ProductArtwork`), category tag badge, 2-line ellipsized product name, pack size/quantity, formatted price in Indian Rupees (`₹`), and an accessible **ADD** button.
   - Tapping **ADD** triggers `CartComingSoonDialog`, displaying the selected product's name, quantity, and `₹` price without mutating any cart counter or storage.
5. **Responsive Product Grid, Empty Catalog & Invalid Route Handling**
   - `CategoryDetailScreen` renders filtered items inside a `LazyVerticalGrid` keyed by `product.id` (`2` columns on phones, `3` columns on wide screens) with a full-span `CategoryDetailHeader` banner showing item availability count.
   - **Valid empty category (`semester-drops`)** renders a dedicated `EmptyCategoryState` (*"Nothing stocked here yet"*).
   - **Invalid category ID (e.g., `999`)** renders a distinct `InvalidCategoryView` (*"Category not found"*) with the requested ID and a return-to-store button—never crashing.
   - **Explore** tab includes horizontal quick-aisle `AssistChip`s, featured student picks, and direct one-tap edge-state triggers (`Empty Aisle` and `Invalid ID (/999)`).

---

## Architecture & Project Structure

The app follows a clean **MVVM** layout with unidirectional data flow (`ViewModel` + `StateFlow` -> Stateless Composables) and a centralized static catalog in `data/`.

```text
CampusStore/
├── README.md
├── metadata.json
├── settings.gradle.kts
├── gradle/
│   └── libs.versions.toml
└── app/
    ├── build.gradle.kts
    └── src/
        ├── main/
        │   ├── AndroidManifest.xml
        │   ├── java/com/example/
        │   │   ├── MainActivity.kt                  # Edge-to-edge activity host
        │   │   ├── data/
        │   │   │   ├── CampusCatalog.kt             # Static categories, products & lookup helpers
        │   │   │   ├── Category.kt                  # Category & CategoryTone models
        │   │   │   └── Product.kt                   # Product & ProductVisualType models
        │   │   └── ui/
        │   │       ├── CampusStoreViewModel.kt      # Search query & alert dialog state
        │   │       ├── components/
        │   │       │   ├── CartComingSoonDialog.kt  # Product-specific ADD alert dialog
        │   │       │   ├── CategoryCard.kt          # Reusable aisle card with count pill
        │   │       │   └── ProductCard.kt           # Reusable product card & ProductArtwork
        │   │       ├── navigation/
        │   │       │   └── CampusNavHost.kt         # Adaptive NavigationBar/Rail + NavHost
        │   │       ├── screens/
        │   │       │   ├── CategoryDetailScreen.kt  # Dynamic aisle grid + empty/invalid states
        │   │       │   ├── ExploreScreen.kt         # Quick chips, featured items & edge checks
        │   │       │   └── HomeScreen.kt            # Header, controlled search & category grid
        │   │       └── theme/
        │   │           ├── Color.kt                 # Collegiate Co-op light & dark palette
        │   │           ├── Theme.kt                 # CampusStoreTheme & CampusShapes
        │   │           └── Type.kt                  # Outfit + Plus Jakarta Sans typography
        │   └── res/
        │       ├── drawable/
        │       │   ├── ic_campus_store_fg.png       # Custom launcher foreground bitmap
        │       │   ├── ic_launcher_background.xml   # Solid #132F54 adaptive background
        │       │   ├── ic_launcher_foreground.xml   # 66dp safe-zone layered launcher icon
        │       │   ├── img_cat_bottles.jpg          # Bottles & Room illustration
        │       │   ├── img_cat_snacks.jpg           # Midnight Snacks illustration
        │       │   ├── img_cat_stationery.jpg       # Stationery & Notes illustration
        │       │   └── img_cat_study_gear.jpg       # Study Gear illustration
        │       ├── font/
        │       │   ├── outfit.ttf                   # Display & headline font
        │       │   └── plus_jakarta_sans.ttf        # Body & label font
        │       ├── mipmap-*/                        # Legacy square & round launcher PNGs
        │       └── values/
        │           └── strings.xml                  # Externalized UI strings
        └── test/java/com/example/
            ├── ExampleRobolectricTest.kt            # Robolectric app_name check
            └── ExampleUnitTest.kt                   # JVM tests for catalog & ViewModel
```

---

## Navigation Flow & Routes

Defined in `com.example.ui.navigation.CampusRoutes`:

| Route Constant | Pattern | Destination | Chrome / Behavior |
| :--- | :--- | :--- | :--- |
| `ROUTE_HOME` | `"home"` | `HomeScreen` | Shown in `NavigationBar` / `NavigationRail`; preserves tab state |
| `ROUTE_EXPLORE` | `"explore"` | `ExploreScreen` | Shown in `NavigationBar` / `NavigationRail`; preserves tab state |
| `ROUTE_CATEGORY_DETAIL` | `"category/{categoryId}"` | `CategoryDetailScreen` | Pushed on root `NavHost` (hides bottom tab bar); shows `TopAppBar` back arrow |

```text
[Home ("home")] ──(tap CategoryCard)──────────▶ [CategoryDetail ("category/{categoryId}")]
       ▲                                                │
       │ (Bottom NavigationBar / NavigationRail)        ├── category != null & products.isNotEmpty() → 2/3-col ProductCard Grid
       ▼                                                ├── category != null & products.isEmpty()    → EmptyCategoryState
[Explore ("explore")] ──(tap Chip / Edge Link)─────────▶└── category == null                         → InvalidCategoryView
```

---

## Data Models & Catalog Inventory

### Kotlin Models

```kotlin
enum class CategoryTone { NAVY, AMBER, SAGE, TERRACOTTA, SLATE }

data class Category(
  val id: String,
  val name: String,
  val subtitle: String,
  @DrawableRes val imageRes: Int?,
  val tone: CategoryTone,
)

data class Product(
  val id: String,
  val categoryId: String,
  val name: String,
  val price: Int,
  val quantity: String,
  val tag: String,
  val visualType: ProductVisualType,
)
```

### Lookup Helpers (`CampusCatalog`)

- `CampusCatalog.findCategory(categoryId: String?): Category?` — Returns the matching `Category` or `null` when unknown.
- `CampusCatalog.productsForCategory(categoryId: String?): List<Product>` — Filters `CampusCatalog.products` by `categoryId` (returns an empty list for `null`, empty, or unknown IDs).

### Catalog Summary (5 Categories, 16 Products)

| Category ID | Category Name | Products |
| :--- | :--- | :--- |
| `stationery` | Stationery & Notes | `Hardcover Grid Spiral Notebook A5` (₹149), `Pastel Chisel-Tip Highlighters` (₹179), `Smooth Glide Gel Pens 0.5mm` (₹199), `Color-Coded Index Sticky Tabs` (₹99) |
| `snacks` | Midnight Snacks | `Quad House Cold Brew Can` (₹120), `Roasted Honey Oat Granola Bars` (₹160), `Almond & Blueberry Trail Mix` (₹135), `Matcha Almond Energy Bites` (₹145) |
| `study-gear` | Study Gear | `Foldable LED Desk Task Lamp` (₹899), `QuietStudy Wireless Headphones` (₹2499), `Aluminum Ergonomic Laptop Stand` (₹1149), `Braided 4-in-1 USB-C Hub` (₹699) |
| `bottles-room` | Bottles & Room | `Insulated Varsity Steel Flask` (₹649), `Speckled Ceramic Dorm Mug` (₹299), `Modular Felt Desk Organizer Tray` (₹449), `Clip-On Warm Bedside Book Light` (₹349) |
| `semester-drops` | Semester Drops | *0 items (valid empty category for verifying restocking / empty state)* |

---

## State Management

`CampusStoreViewModel` exposes immutable `StateFlow` streams consumed via `collectAsStateWithLifecycle()`:

- `searchQuery: StateFlow<String>` — Controlled text value for the Home search input (`onSearchQueryChange`, `clearSearch`).
- `selectedProductForAlert: StateFlow<Product?>` — Holds the product tapped via **ADD** to drive `CartComingSoonDialog` (`onAddProductClick`, `dismissAddAlert`).

---

## Design System, Typography & Accessibility

- **Color Palette (`Color.kt` & `Theme.kt`)**:
  - **Primary:** Deep Campus Navy (`#132F54`) / Light Navy (`#A4C8F7` in dark mode)
  - **Secondary:** Warm Amber (`#B56A0E` / `#E08E26`)
  - **Tertiary:** Quad Sage Green (`#2E7D5B`)
  - **Surfaces:** Warm Ivory (`#FAF7F2`) & Crisp White (`#FFFFFF`) in light theme; Deep Slate (`#0E1621` / `#172231`) in dark theme.
- **Typography (`Type.kt`)**:
  - **Display & Headings:** `Outfit` (`res/font/outfit.ttf`)
  - **Body & Labels:** `Plus Jakarta Sans` (`res/font/plus_jakarta_sans.ttf`)
- **Accessibility & Testing Hooks**:
  - Interactive cards, chips, icon buttons, and `ADD` buttons enforce `minimumInteractiveComponentSize()` (48dp minimum touch target).
  - Non-decorative images and icons declare descriptive `contentDescription` values.
  - Primary interactive elements expose `Modifier.testTag(...)` identifiers (`home_search_input`, `clear_search_button`, `search_preview_banner`, `category_card_<id>`, `product_card_<id>`, `add_product_<id>`, `category_back_button`, `alert_dismiss_button`, etc.).

---

## Build & Testing

### Configuration

- **Package / Application ID:** `com.aistudio.campusstore.kmtwqz` (`namespace = "com.example"`)
- **SDK:** `minSdk = 24`, `targetSdk = 36`, `compileSdk = 36`
- **Key Dependencies:** Jetpack Compose BOM, Material 3, Material Icons Extended, Navigation Compose (`2.8.9`), Lifecycle ViewModel & Runtime Compose (`2.8.7`).

### Commands

```bash
# Build debug APK
gradle assembleDebug

# Run pure-JVM unit tests (catalog relationships, filtering, ViewModel state)
gradle :app:testDebugUnitTest --tests com.example.ExampleUnitTest
```

### Automated Unit Test Coverage (`ExampleUnitTest.kt`)

- Verifies at least 4 categories and 8 products exist and every `Product.categoryId` maps to a valid `Category.id`.
- Confirms `CampusCatalog.productsForCategory("stationery")` returns only stationery items (`>= 2`).
- Confirms `CampusCatalog.findCategory("semester-drops")` is non-null with `0` products.
- Confirms `CampusCatalog.findCategory("999")` returns `null` with `0` products.
- Verifies `CampusStoreViewModel` search query updates/clearing and `ADD` alert product selection/dismissal.

---

## Verification Checklist

1. **Controlled Search (Home):** Type `"notebook"` in the search field -> clear button appears and `"Searching for: \"notebook\""` banner renders; tap **Clear** -> input and banner reset.
2. **Category Routing:** Tap **Midnight Snacks** -> navigates to `category/snacks`, TopAppBar reads **Midnight Snacks**, and only the 4 snack products appear in a 2-column grid.
3. **Product ADD Alert:** Tap **ADD** on any product card -> `"Cart coming soon"` dialog displays that exact product's name, quantity, and `₹` price.
4. **Valid Empty Category:** From **Home** (or **Explore** -> **Empty Aisle**), open **Semester Drops** (`semester-drops`) -> TopAppBar reads **Semester Drops** and displays *"Nothing stocked here yet"*.
5. **Invalid Category ID:** From **Explore** -> **Invalid ID (/999)** -> TopAppBar reads **Category** and displays *"Category not found"* with a **Back to CampusStore** button.
