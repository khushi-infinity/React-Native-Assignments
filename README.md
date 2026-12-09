# CampusStore

**CampusStore** is a native Android application built with **Kotlin**, **Jetpack Compose**, **Material Design 3**, **Navigation Compose**, and a live **Supabase / PostgreSQL Data API** backend. Students can browse centrally managed campus categories and products—stationery, midnight snacks, study gear, bottles, and dorm room essentials—across an adaptive phone and tablet layout.

> **Scope Note:** CampusStore is intentionally a read-only live catalogue browsing interface (no authentication, REST writes, persistent cart state, or checkout). Tapping **+ ADD** on any product opens a product-specific *"Cart coming soon"* dialog without modifying database state.

---

## Table of Contents

- [Live App Screenshots](#live-app-screenshots)
- [Progressive Assignment Roadmap (Assignments 1–10)](#progressive-assignment-roadmap-assignments-110)
  - [Assignments 1–5: Compose UI, State, Navigation & Grids](#assignments-15-compose-ui-state-navigation--grids)
  - [Assignments 6–10: Supabase Relational Backend, Security & Live Integration](#assignments-610-supabase-relational-backend-security--live-integration)
- [Relational Database Schema (1:N)](#relational-database-schema-1n)
- [Security Model (Table Exposure, Grants & RLS)](#security-model-table-exposure-grants--rls)
- [Navigation Routes & Adaptive Layout](#navigation-routes--adaptive-layout)
- [Data Models & Type Normalization](#data-models--type-normalization)
- [Project Structure](#project-structure)
- [Supabase & Environment Setup](#supabase--environment-setup)
- [Build, Testing & Verification](#build-testing--verification)
- [Viva & Concept Quick Reference](#viva--concept-quick-reference)

---

## Live App Screenshots

Verified end-to-end on the Android emulator connected to a live Supabase project:

| Home — Live Categories (A1, A2, A9) | Home — Search Input Active (A2) |
| :---: | :---: |
| <img src="public/assets/aistudio/screenshot_2_805041dd.png" alt="CampusStore Home Screen showing live Supabase categories" width="280" /> | <img src="public/assets/aistudio/screenshot_6_e3d2bd8a.png" alt="CampusStore Home Screen with search input focused and keyboard open" width="280" /> |
| *Header (`CampusStore`, `Ready for your next class`, `Open 11 PM`, `North Quad Hub • Main Campus`), search bar, and 5 live categories (`Aisle #1`–`Aisle #5`).* | *Controlled search bar active with soft keyboard open; typing reveals the conditional Clear icon and `"Searching for: ..."` preview banner.* |

| Category Detail — Odd Count 5 Items (A4, A5, A10) | Category Detail — 4 Items & Fallback Art (A4, A10) | Explore Tab — Quick Aisles & Picks (A3, A4, A10) |
| :---: | :---: | :---: |
| <img src="public/assets/aistudio/screenshot_3_6707368d.png" alt="Stationery & Notes category detail with 5 items in a uniform 2-column grid" width="250" /> | <img src="public/assets/aistudio/screenshot_4_b579d338.png" alt="Midnight Snacks category detail with image fallback artwork" width="250" /> | <img src="public/assets/aistudio/screenshot_5_a1a8cec7.png" alt="Explore Campus Aisles tab with quick chips and popular products" width="250" /> |
| *`Stationery & Notes` displays `"5 items available"` and keeps the 5th product aligned at half width using a layout-only empty spacer cell.* | *`Midnight Snacks` displays `"4 items available"` and renders built-in vector fallback artwork when an external image fails (`Almond & Blueberry Trail Mix`).* | *`Explore` tab surfaces live horizontal aisle chips and featured products across campus.* |

---

## Progressive Assignment Roadmap (Assignments 1–10)

Every milestone builds incrementally inside this single repository without creating separate proof-of-concept apps.

### Assignments 1–5: Compose UI, State, Navigation & Grids

| Milestone | Core Focus | Implementation in CampusStore |
| :--- | :--- | :--- |
| **Assignment 1**<br>*Foundation: CampusStore Home* | Edge-to-edge layout, safe areas, typography, structured styling, static home shell | `HomeScreen` renders `CampusHeaderCard` (app name **CampusStore**, tagline **Ready for your next class**, **Open 11 PM** badge, and **North Quad Hub • Main Campus** location pill), search bar placeholder, and **Shop by Category** header + intro text inside `MaterialTheme` (`ui/theme/`). |
| **Assignment 2**<br>*Interactive Home + Categories* | Controlled input state, conditional UI, reusable card + callbacks, typed category model | `CampusStoreViewModel` manages `searchQuery`. Typing displays the conditional Clear icon (`clear_search_button`) and an animated `"Searching for: \"...\""` preview banner without filtering the grid yet. `Category` + `CategoryCard` render responsive 2- or 3-column category cards with click callbacks. |
| **Assignment 3**<br>*Category Navigation* | Root navigation host, persistent tabs, dynamic route parameters, invalid-route fallback | `CampusNavHost` wires `home` and `explore` top-level tabs via adaptive `NavigationBar` (`< 600.dp`) or `NavigationRail` (`>= 600.dp`) alongside the dynamic detail route `category/{categoryId}` (`ARG_CATEGORY_ID`) with `TopAppBar` back navigation and `InvalidCategoryView`. |
| **Assignment 4**<br>*Typed Products & Filtering* | Typed `Product` model with `category_id`, reusable `ProductCard`, product-specific alert | `Product` models `id`, `category_id`, `name`, `image`, `quantity`, `price`, `tag`, and `formattedPrice()`. `CategoryDetailScreen` filters products by category and `ProductCard` triggers `CartComingSoonDialog` (`"Cart coming soon"`) displaying the selected product's name, pack size, and formatted price. |
| **Assignment 5**<br>*Grid Polish & Edge States* | `LazyVerticalGrid`, stable keys, accurate item counts, distinct empty vs. invalid states | Uses `LazyVerticalGrid` with `key = { it.id }`, adaptive 2/3 columns via `BoxWithConstraints`, `CategoryDetailHeader` count badge, distinct **Empty Aisle** (`"Nothing stocked here yet"`) vs. **Invalid ID** (`"Category not found"` for `999999` or non-numeric IDs), and `ExploreScreen` edge-state test shortcuts. |

### Assignments 6–10: Supabase Relational Backend, Security & Live Integration

| Milestone | Core Focus | Implementation & Deliverables |
| :--- | :--- | :--- |
| **Assignment 6**<br>*Relational Schema Design* | 1:N relational modeling, constraints, indexes, RLS enabled | `database/schema.sql` defines `public.category` and `public.products` with `BIGINT GENERATED BY DEFAULT AS IDENTITY` PKs, `CHECK (price >= 0)`, `CHECK (stock_count >= 0)`, `ON DELETE RESTRICT` foreign key protection, `idx_products_category_id`, and `ENABLE ROW LEVEL SECURITY`. Includes negative-price (`23514`) and orphan-FK (`23503`) verification tests. |
| **Assignment 7**<br>*Seeding & SQL Exercises* | Campus catalogue seed data, odd/empty test cases, 7 SQL query drills | `database/seed.sql` inserts 5 categories and 16 products (5 in *Stationery & Notes*, 4 in *Midnight Snacks*, 4 in *Study Gear*, 3 in *Bottles & Room*, and 0 in *Semester Drops*) resolving `category_id` dynamically via `JOIN public.category`. `database/queries.sql` implements all 7 required SQL exercises. |
| **Assignment 8**<br>*Data API Security & Postman* | Least-privilege SQL grants, RLS `SELECT` policies, key hygiene, API testing | `database/permissions.sql` revokes mutations and grants `SELECT`-only to `anon` and `authenticated`, plus read-only RLS policies (`is_available = true` on `products`). `database/api_verification.md` documents redacted Postman `GET` checks and the denied guest `PATCH` (`401`/`403`) verification test. |
| **Assignment 9**<br>*Live Categories on Home* | Supabase client, BuildConfig secrets, numeric-to-string ID normalization, live UI states | `SupabaseClient` validates `BuildConfig.SUPABASE_URL` / `SUPABASE_KEY` (from AI Studio Secrets or `.env`), `SupabaseApiService` fetches `/rest/v1/category`, `CategoryDto` normalizes numeric `BIGINT` IDs to `String`, and `HomeScreen` displays **Loading**, **Error + Retry**, **Empty**, or **Success** with zero silent mock fallbacks. |
| **Assignment 10**<br>*Concurrent Detail & Final Polish* | Concurrent category + product fetches, stale-response guard, odd-grid spacers, image fallbacks | `SupabaseCampusRepository.fetchCategoryDetail` queries category (`limit=1`) and filtered products (`category_id=eq.{id}`) concurrently via `coroutineScope` + `async`/`await`. `CampusStoreViewModel` cancels superseded jobs with a request token and `CategoryDetailScreen` prevents 1-frame stale category flashes. Odd-count grids add layout-only spacer cells without altering header counts. |

---

## Relational Database Schema (1:N)

```text
public.category (1) ──────────────────< public.products (N)
  id BIGINT GENERATED IDENTITY (PK)       id BIGINT GENERATED IDENTITY (PK)
  name TEXT UNIQUE NOT NULL               name TEXT NOT NULL
  image TEXT NOT NULL                     image TEXT NOT NULL
  subtitle TEXT NOT NULL DEFAULT ''       quantity TEXT NOT NULL
  tone TEXT NOT NULL DEFAULT 'NAVY'       price NUMERIC(10,2) CHECK (price >= 0)
  created_at TIMESTAMPTZ                  tag TEXT NOT NULL DEFAULT 'Campus Pick'
                                          is_available BOOLEAN NOT NULL DEFAULT TRUE
                                          stock_count INTEGER CHECK (stock_count >= 0)
                                          category_id BIGINT NOT NULL FK -> category.id
                                            (ON UPDATE CASCADE ON DELETE RESTRICT)
                                          created_at TIMESTAMPTZ
```

- **One-to-Many Relationship:** One category can contain 0, 1, or many products (`products.category_id -> category.id`).
- **Referential Integrity:** `ON DELETE RESTRICT` prevents deleting a category while products still belong to it, eliminating orphaned product rows.
- **Query Exercises (`database/queries.sql`):**
  1. List all categories and all products ordered by `id`.
  2. Filter products belonging to one selected category (`JOIN public.category` by name).
  3. Case-insensitive partial name search (`WHERE name ILIKE '%notebook%'`).
  4. Price filter & sort (`WHERE price < 100 ORDER BY price ASC`).
  5. Join products to category names (`INNER JOIN`).
  6. Count products per category including empty aisles (`LEFT JOIN` + `COUNT(p.id)` + `GROUP BY`).
  7. Targeted `UPDATE public.products ... WHERE ...` with `RETURNING` and post-update `SELECT`.

---

## Security Model (Table Exposure, Grants & RLS)

CampusStore enforces defense-in-depth across three distinct database layers (`database/permissions.sql`):

| Security Layer | Responsibility | CampusStore Configuration |
| :--- | :--- | :--- |
| **1. Table Exposure** | Controls which schemas/tables are reachable on Supabase PostgREST (`/rest/v1/`). | Only `public.category` and `public.products` in `public`. |
| **2. Role Privileges (`GRANT` / `REVOKE`)** | Controls which SQL verbs (`SELECT`, `INSERT`, `UPDATE`, `DELETE`) API roles may execute. | `REVOKE ALL` followed by `GRANT SELECT` only for `anon` and `authenticated`. |
| **3. Row Level Security (`RLS`)** | Controls *which rows* are visible or writable per row predicate. | `category`: `FOR SELECT USING (true)`; `products`: `FOR SELECT USING (is_available = true)`. |

- **Key Boundary:** The Android app reads only the **publishable (`anon`) key** via `BuildConfig`. Because `anon` holds `SELECT` privileges only and no write RLS policies exist, any `POST`/`PATCH`/`DELETE` request with the publishable key fails (`401`/`403`, SQLSTATE `42501`). Database passwords and `service_role` keys must never be committed or shipped in client code.

---

## Navigation Routes & Adaptive Layout

| Route Pattern | Destination Composable | Behavior |
| :--- | :--- | :--- |
| `home` | `HomeScreen` | Live categories from `public.category`, controlled search preview, refresh & retry actions |
| `explore` | `ExploreScreen` | Horizontal live category chips, featured products (`limit = 6`), and edge-state test buttons (*Empty Aisle*, *Invalid ID `/999999`*) |
| `category/{categoryId}` | `CategoryDetailScreen` | Concurrent fetch of category metadata + filtered products; distinguishes **Loading**, **Success**, **Empty** (*"Nothing stocked here yet"*), **NotFound** (*"Category not found"*), and **Error** (*Retry*) |

- **Responsive Breakpoint (`600.dp`):** Uses bottom `NavigationBar` + 2-column grids on compact phones, switching automatically to a left `NavigationRail` + 3-column centered grids (`widthIn(max = 900.dp)`) on foldables and tablets.

---

## Data Models & Type Normalization

PostgreSQL stores numeric `BIGINT` identity keys and `NUMERIC(10, 2)` prices, while Navigation Compose routes pass string arguments. `SupabaseDtos.kt` normalizes responses cleanly at the network boundary:

- **`Category` (`data/Category.kt`)**:
  - `id: String` (normalized from PostgreSQL `BIGINT`)
  - `name: String`, `image: String` (HTTPS-only validated), `subtitle: String`, `tone: CategoryTone` (`NAVY`, `AMBER`, `SAGE`, `TERRACOTTA`, `SLATE`)
- **`Product` (`data/Product.kt`)**:
  - `id: String`, `category_id: String` (normalized from PostgreSQL `BIGINT`)
  - `name: String`, `image: String` (HTTPS-only validated), `quantity: String`, `price: Double` (clamped `>= 0.0`), `tag: String`
  - `formattedPrice()`: formats whole rupee values as `₹149` and decimals as `₹99.50`
- **Image Fallback Handling:** `CategoryCard`, `ProductCard`, and `CategoryDetailHeader` load remote HTTPS images with Coil `SubcomposeAsyncImage` and automatically display built-in Material vector artwork if an external host fails or the device is offline.

---

## Project Structure

```text
├── .env.example                                  # Placeholders for SUPABASE_URL & SUPABASE_KEY
├── build.gradle.kts                              # Root Gradle configuration & Secrets Gradle Plugin
├── settings.gradle.kts                           # Gradle module setup (:app)
├── metadata.json                                 # AI Studio app metadata
├── public/assets/aistudio/                       # Emulator verification screenshots
├── database/
│   ├── schema.sql                                # Assignment 6: Tables, PK/FK constraints, index & RLS
│   ├── seed.sql                                  # Assignment 7: 5 categories & 16 campus products
│   ├── queries.sql                               # Assignment 7: 7 SQL query exercises
│   ├── permissions.sql                           # Assignment 8: SELECT-only grants & RLS policies
│   └── api_verification.md                       # Assignment 8: Redacted Postman GET & denied PATCH tests
└── app/src/
    ├── main/
    │   ├── AndroidManifest.xml                   # INTERNET & ACCESS_NETWORK_STATE permissions
    │   ├── res/values/strings.xml                # App name, campus copy & localized UI strings
    │   └── java/com/example/
    │       ├── MainActivity.kt                   # Edge-to-edge activity host
    │       ├── data/
    │       │   ├── Category.kt                   # Normalized Category & CategoryTone models
    │       │   ├── Product.kt                    # Normalized Product model & formattedPrice()
    │       │   ├── CampusRepository.kt           # Concurrent Supabase repository & error mapping
    │       │   └── remote/
    │       │       ├── SupabaseApiService.kt     # PostgREST GET endpoints (/rest/v1/category, /products)
    │       │       ├── SupabaseClient.kt         # BuildConfig URL/key validation & Retrofit/OkHttp setup
    │       │       └── SupabaseDtos.kt           # DTO mapping, HTTPS sanitization & ID normalization
    │       └── ui/
    │           ├── CampusStoreViewModel.kt       # Sealed UI states, job cancellation & search/alert state
    │           ├── theme/                        # Material 3 color schemes, typography & shapes
    │           ├── components/
    │           │   ├── CartComingSoonDialog.kt   # Product-specific ADD placeholder AlertDialog
    │           │   ├── CategoryCard.kt           # Aisle card with Coil async image + fallback icon
    │           │   └── ProductCard.kt            # Product card with badge, price, Coil image & ADD button
    │           ├── navigation/
    │           │   └── CampusNavHost.kt          # Adaptive NavigationBar / NavigationRail + NavHost
    │           └── screens/
    │               ├── HomeScreen.kt             # Campus header, controlled search & live category grid
    │               ├── ExploreScreen.kt          # Quick-aisle chips, popular picks & edge test buttons
    │               └── CategoryDetailScreen.kt   # Concurrent aisle detail, empty/invalid states & spacers
    └── test/java/com/example/
        └── ExampleUnitTest.kt                    # JVM unit tests (config, DTOs, repository, ViewModel)
```

---

## Supabase & Environment Setup

### 1. Provision Database Schema, Seed & Permissions

Open the **Supabase SQL Editor** for your project and execute the scripts in order:

1. `database/schema.sql` — creates `public.category` and `public.products`, constraints, index, and enables RLS.
2. `database/seed.sql` — seeds 5 campus categories and 16 products (4 populated aisles + 1 empty aisle).
3. `database/permissions.sql` — applies `SELECT`-only grants for `anon`/`authenticated` and verifies active RLS policies.
4. *(Optional)* `database/queries.sql` — runs the 7 Assignment 7 SQL verification queries.

### 2. Configure Client Credentials

Set these two variables in the **AI Studio Secrets panel** (or in a gitignored local `.env` copied from `.env.example`):

```properties
SUPABASE_URL=https://<your-project-ref>.supabase.co
SUPABASE_KEY=<your-publishable-anon-key>
```

> **Important:**
> - Use your project's API base URL (`https://<your-project-ref>.supabase.co`), not the Supabase dashboard URL.
> - Use only the **publishable (`anon`) key**. Never put database passwords or `service_role` keys in `.env`, source files, or version control.

---

## Build, Testing & Verification

```bash
# Build the debug APK
./gradlew assembleDebug

# Run JVM unit tests (SupabaseClient config validation, DTO HTTPS/ID normalization,
# repository concurrent/empty/invalid handling, and ViewModel state transitions)
./gradlew :app:testDebugUnitTest --tests com.example.ExampleUnitTest
```

### Verified End-to-End Scenarios

1. **Missing / Invalid Config Guard:** Launching with blank or placeholder `SUPABASE_URL`/`SUPABASE_KEY` displays a readable configuration error card with **Retry** instead of crashing.
2. **Live Home Categories & Search Preview:** `HomeScreen` loads all 5 categories from `public.category`; typing into the search bar toggles the Clear button and shows `"Searching for: \"...\""` without hiding categories.
3. **Concurrent Category Detail (`category/{id}`):** Tapping any category concurrently fetches its metadata (`limit=1`) and filtered products (`category_id=eq.{id}`); rapid navigation cancels older requests and prevents 1-frame stale headers.
4. **Odd-Count Grid Alignment:** `Stationery & Notes` (5 items) and `Bottles & Room` (3 items) keep final-row product cards at half width using layout-only empty grid cells while the header badge reports exact item counts (`5 items available`, `3 items available`).
5. **Empty vs. Invalid Category Routes:** Navigating to `Semester Drops` shows *"Nothing stocked here yet"*, while `/category/999999` or a non-numeric ID shows *"Category not found"*.
6. **Read-Only `ADD` Action:** Tapping **+ ADD** opens `CartComingSoonDialog` with the product's name, quantity, and price without making any write API calls.

---

## Viva & Concept Quick Reference

- **Why keep `ADD` as an alert instead of mutating state or the DB?** Assignments 1–10 scope CampusStore strictly to read-only browsing and relational data fetching; persistent cart state, auth, and write endpoints are intentionally out of scope.
- **Why resolve `category_id` dynamically in `seed.sql` instead of hardcoding `1`, `2`, `3`?** Identity columns can skip sequence numbers if rows are manually inserted or rolled back; joining `public.category` by name guarantees accurate foreign keys.
- **What is the difference between table exposure, `GRANT SELECT`, and RLS policies?** Exposure publishes tables on `/rest/v1/`; `GRANT` controls allowed SQL commands (`SELECT` vs. `UPDATE`); RLS filters individual rows (`is_available = true`). All three work together in `database/permissions.sql`.
- **Why normalize PostgreSQL `BIGINT` IDs to `String` on the client?** Navigation routes (`category/{categoryId}`) carry string arguments, and `String` comparisons keep route matching, Compose `LazyVerticalGrid` keys, and repository lookups consistent.
- **How are odd-count grids kept aligned without inflating product counts?** `HomeScreen`, `ExploreScreen`, and `CategoryDetailScreen` emit invisible `Box(Modifier.fillMaxWidth())` layout spacers for the remaining grid slots without adding placeholder `Product` entries to the data list.
