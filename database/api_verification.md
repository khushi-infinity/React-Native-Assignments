# CampusStore — Assignment 8 Data API Verification Guide

> **Redacted Template:** Replace `<YOUR_PROJECT_REF>` and `<YOUR_PUBLISHABLE_KEY>` locally in Postman. Never commit actual project keys, database passwords, or `service_role` tokens.

## 1. Security Layer Distinction

| Layer | Purpose in CampusStore | Configuration (`database/permissions.sql`) |
| :--- | :--- | :--- |
| **Table Exposure** | Controls which schemas/tables PostgREST exposes over HTTPS. | Only `public.category` and `public.products` exposed in `public`. |
| **Role Privileges (`GRANT`)** | Controls SQL operations (`SELECT`, `INSERT`, `UPDATE`, `DELETE`) allowed for `anon` and `authenticated`. | `REVOKE ALL` followed by `GRANT SELECT` only on `category` and `products`. |
| **Row Level Security (`RLS`)** | Filters *which rows* are visible or modifiable per row condition. | `category`: `USING (true)`; `products`: `USING (is_available = true)`. |

Why the **publishable (`anon`) key** is safe in client apps while **secret (`service_role`) keys** and DB passwords are not:
- The publishable key only identifies the client role (`anon`), which is strictly constrained by PostgreSQL `GRANT SELECT` and RLS policies.
- The `service_role` key bypasses RLS entirely and has full read/write administrative access, so it must never be shipped in mobile binaries or repositories.

---

## 2. Postman Read-Only Verification Requests

Set headers on all requests:
- `apikey: <YOUR_PUBLISHABLE_KEY>`
- `Authorization: Bearer <YOUR_PUBLISHABLE_KEY>`
- `Accept: application/json`

### A. GET All Categories
```http
GET https://<YOUR_PROJECT_REF>.supabase.co/rest/v1/category?select=id,name,image,subtitle,tone&order=id.asc
```
Expected status: `200 OK` returning JSON array of categories.

### B. GET All Available Products
```http
GET https://<YOUR_PROJECT_REF>.supabase.co/rest/v1/products?select=id,name,image,category_id,quantity,price,tag&order=id.asc
```
Expected status: `200 OK` returning only rows where `is_available = true`.

### C. GET Products Filtered by Category ID
```http
GET https://<YOUR_PROJECT_REF>.supabase.co/rest/v1/products?select=id,name,image,category_id,quantity,price,tag&category_id=eq.1&order=id.asc
```
Expected status: `200 OK` returning only products belonging to `category_id = 1`.

### D. GET Products Filtered & Sorted by Price
```http
GET https://<YOUR_PROJECT_REF>.supabase.co/rest/v1/products?select=id,name,price,quantity&price=lt.100&order=price.asc
```
Expected status: `200 OK` returning items under ₹100 sorted lowest-to-highest.

---

## 3. Denied Guest Write Test (No-Op Price PATCH)

```http
PATCH https://<YOUR_PROJECT_REF>.supabase.co/rest/v1/products?id=eq.1
Content-Type: application/json
apikey: <YOUR_PUBLISHABLE_KEY>
Authorization: Bearer <YOUR_PUBLISHABLE_KEY>

{ "price": 1.00 }
```

Expected response: **`401 Unauthorized` / `403 Forbidden`** (`permission denied for table products`, SQLSTATE `42501`) because `anon` has no `UPDATE` privilege and no `UPDATE` RLS policy. Re-running `GET /rest/v1/products?id=eq.1` confirms the product price is unchanged.
