# CampusStore

**CampusStore** is a native Android application built with **Kotlin**, **Jetpack Compose**, **Material Design 3**, **Navigation Compose**, and a live **Supabase / PostgreSQL Data API** backend. Students can browse centrally managed campus categories and products—stationery, midnight snacks, study gear, bottles, and dorm room staples—across an adaptive mobile and tablet interface.

> **Scope Note:** CampusStore is intentionally a read-only live catalogue browsing app (no authentication, persistent cart state, or checkout). Tapping **ADD** on any product displays a product-specific *"Cart coming soon"* placeholder dialog without mutating database state.

---

## Table of Contents

- [Week 3 Architecture & Live Data Flow](#week-3-architecture--live-data-flow)
- [Relational Database Schema (1:N)](#relational-database-schema-1n)
- [Security Model (Grants, RLS & Publishable Key)](#security-model-grants-rls--publishable-key)
- [Project Structure](#project-structure)
- [Supabase & Environment Setup](#supabase--environment-setup)
- [Build & Verification](#build--verification)
- [Known Limitations](#known-limitations)

---

## Week 3 Architecture & Live Data Flow

1. **Database Layer (`database/`)**:
   - PostgreSQL tables `public.category` and `public.products` with identity primary keys, non-negative price/stock constraints, `ON DELETE RESTRICT` foreign key protection, and Row Level Security (RLS) enabled.
2. **Data API Client (`data/remote/`)**:
   - `SupabaseClient` reads `BuildConfig.SUPABASE_URL` and `BuildConfig.SUPABASE_KEY` (injected from AI Studio Secrets or local `.env`) and validates HTTPS configuration before making requests—failing gracefully with a readable configuration error UI rather than crashing.
   - `SupabaseApiService` (Retrofit + OkHttp + Moshi) queries `/rest/v1/category` and `/rest/v1/products` with explicit `select` projections, PostgREST `eq` filters, and `limit=1` (`maybeSingle` semantics).
   - `SupabaseCampusRepository` runs category detail and category products queries concurrently (`coroutineScope` + `async`/`await`) and normalizes numeric PostgreSQL `BIGINT` IDs to `String` for Navigation Compose.
3. **UI & State Layer (`ui/`)**:
   - `CampusStoreViewModel` exposes immutable `StateFlow` states (`CategoriesUiState`, `FeaturedProductsUiState`, `CategoryDetailUiState`) with stale-response cancellation/token guarding when switching routes quickly.
   - `HomeScreen`, `ExploreScreen`, and `CategoryDetailScreen` distinguish **Loading**, **Error** (with Retry), **Empty Catalogue**, **Category Not Found**, and **Success** states.
   - Odd-count product grids append layout-only empty grid cells in the UI so card widths remain uniform while keeping item counts accurate.

---

## Relational Database Schema (1:N)

```text
public.category (1) ────────< public.products (N)
  id (BIGINT IDENTITY PK)       id (BIGINT IDENTITY PK)
  name (TEXT UNIQUE NOT NULL)   name (TEXT NOT NULL)
  image (TEXT NOT NULL)         image (TEXT NOT NULL)
  subtitle (TEXT)               quantity (TEXT NOT NULL)
  tone (TEXT)                   price (NUMERIC(10,2) CHECK >= 0)
  created_at (TIMESTAMPTZ)      tag (TEXT)
                                is_available (BOOLEAN DEFAULT TRUE)
                                stock_count (INTEGER CHECK >= 0)
                                category_id (BIGINT FK -> category.id ON DELETE RESTRICT)
                                created_at (TIMESTAMPTZ)
```

- **One-to-Many Relationship:** Each row in `public.category` can own zero, one, or many rows in `public.products`.
- **Referential Integrity:** `products.category_id` references `category.id` with `ON DELETE RESTRICT`, preventing orphaned products or accidental deletion of populated aisles.

---

## Security Model (Grants, RLS & Publishable Key)

CampusStore enforces defense-in-depth across three independent layers (`database/permissions.sql`):

1. **Table Exposure:** Only `public.category` and `public.products` are exposed on the Supabase Data API.
2. **Role Privileges (`GRANT` / `REVOKE`):** `anon` and `authenticated` roles receive `SELECT` privileges only—`INSERT`, `UPDATE`, and `DELETE` are explicitly revoked.
3. **Row Level Security (RLS):** Enabled on both tables with read-only `SELECT` policies (`USING (true)` on `category`, `USING (is_available = true)` on `products`). Any client write/PATCH attempt using the publishable key is rejected (`401`/`403` permission error).
4. **Client Key Boundary:** Only the Supabase **publishable (`anon`) key** is supplied to the Android client via `BuildConfig`. Database passwords and `service_role`/secret keys are never committed or shipped in client code.

---

## Project Structure

```text
├── .env.example                                  # Empty SUPABASE_URL / SUPABASE_KEY placeholders
├── database/
│   ├── schema.sql                                # Assignment 6: Tables, constraints, FK, RLS enabled
│   ├── seed.sql                                  # Assignment 7: 5 campus categories & 16 products
│   ├── queries.sql                               # Assignment 7: SELECT, ILIKE, JOIN, GROUP BY, UPDATE
│   └── permissions.sql                           # Assignment 8: SELECT-only grants & RLS policies
└── app/src/main/java/com/example/
    ├── MainActivity.kt                           # Edge-to-edge activity host
    ├── data/
    │   ├── Category.kt                           # Normalized Category model
    │   ├── Product.kt                            # Normalized Product model (category_id, Double price)
    │   ├── CampusRepository.kt                   # Concurrent Supabase repository & error mapping
    │   └── remote/
    │       ├── SupabaseApiService.kt             # PostgREST endpoints (/rest/v1/category, /products)
    │       ├── SupabaseClient.kt                 # BuildConfig config validation & Retrofit builder
    │       └── SupabaseDtos.kt                   # DTOs & numeric-to-string ID normalization
    └── ui/
        ├── CampusStoreViewModel.kt               # Async StateFlows & stale-request guarding
        ├── components/
        │   ├── CartComingSoonDialog.kt           # Product-specific ADD placeholder dialog
        │   ├── CategoryCard.kt                   # Remote category card with Coil + fallback artwork
        │   └── ProductCard.kt                    # Remote product card with Coil + ADD button
        ├── navigation/
        │   └── CampusNavHost.kt                  # Adaptive NavigationBar / NavigationRail + NavHost
        └── screens/
            ├── HomeScreen.kt                     # Live categories, controlled search & states
            ├── ExploreScreen.kt                  # Live quick-aisle chips, featured picks & edge tests
            └── CategoryDetailScreen.kt           # Concurrent category+products fetch & odd-grid padding
```

---

## Supabase & Environment Setup

1. Create a Supabase project and run the SQL scripts in order via the **Supabase SQL Editor**:
   1. `database/schema.sql`
   2. `database/seed.sql`
   3. `database/permissions.sql`
   4. (Optional verification) `database/queries.sql`
2. Configure your credentials in the **AI Studio Secrets panel** (or a gitignored local `.env` file based on `.env.example`):
   ```properties
   SUPABASE_URL=https://your-project-ref.supabase.co
   SUPABASE_KEY=your-publishable-anon-key
   ```
   > **Note:** Never commit `.env` or use `service_role` keys in client configuration.

---

## Build & Verification

```bash
# Build debug APK
./gradlew assembleDebug

# Run JVM unit tests (config validation, DTO normalization, repository, ViewModel)
./gradlew :app:testDebugUnitTest --tests com.example.ExampleUnitTest
```

### Verified Scenarios

1. **Missing Config Handling:** Launching with blank `SUPABASE_URL`/`SUPABASE_KEY` renders a readable configuration error card with **Retry** instead of crashing.
2. **Live Home Categories & Search Preview:** `HomeScreen` loads categories from `public.category`, preserves controlled search input, clear button, and live search preview banner.
3. **Concurrent Category Detail (`category/{id}`):** Navigating to a category fetches category metadata (`limit=1`) and filtered products (`category_id=eq.{id}`) concurrently; switching categories cancels/guards stale responses.
4. **Empty & Invalid Routes:** A populated category with 0 available products displays *"Nothing stocked here yet"*; an unknown numeric ID (`999999`) or non-numeric ID displays *"Category not found"*.
5. **Odd-Count Grid Uniformity:** Categories with odd product counts (e.g., 5 or 3 items) append layout-only empty spacer cells in the UI without altering the header count or inserting fake products.
6. **Read-Only ADD Placeholder:** Tapping **ADD** shows the product-specific *"Cart coming soon"* dialog without writing to Supabase.

---

## Known Limitations

- Seeded product/category image URLs use external HTTPS photography hosts; if the device is offline or an external image host is unreachable, Coil gracefully renders the built-in Material icon artwork fallback.
- Search on `HomeScreen` remains a controlled query preview banner (client/server search filtering and shopping cart persistence are out of scope for Week 3).
