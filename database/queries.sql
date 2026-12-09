-- =============================================================================
-- CampusStore — Assignment 7: SQL Query Exercises
-- =============================================================================

-- 1. List all categories and all products
SELECT id, name, image, subtitle, tone, created_at
FROM public.category
ORDER BY id ASC;

SELECT id, name, image, quantity, price, tag, is_available, stock_count, category_id, created_at
FROM public.products
ORDER BY id ASC;

-- 2. List products belonging to one selected category (resolved by category name)
SELECT p.id, p.name, p.quantity, p.price, p.tag
FROM public.products p
JOIN public.category c ON c.id = p.category_id
WHERE c.name = 'Stationery & Notes'
ORDER BY p.id ASC;

-- 3. Find products by a case-insensitive partial name
SELECT id, name, quantity, price, category_id
FROM public.products
WHERE name ILIKE '%notebook%'
ORDER BY name ASC;

-- 4. List products priced below ₹100 and sort products by ascending price
SELECT id, name, quantity, price, category_id
FROM public.products
WHERE price < 100
ORDER BY price ASC;

-- 5. Join products to category names
SELECT
    p.id AS product_id,
    p.name AS product_name,
    c.name AS category_name,
    p.quantity,
    p.price
FROM public.products p
INNER JOIN public.category c ON c.id = p.category_id
ORDER BY c.name ASC, p.price ASC;

-- 6. Count products per category, including categories without products
SELECT
    c.id AS category_id,
    c.name AS category_name,
    COUNT(p.id) AS product_count
FROM public.category c
LEFT JOIN public.products p ON p.category_id = c.id
GROUP BY c.id, c.name
ORDER BY c.id ASC;

-- 7. Update one product's image URL using a targeted WHERE clause and verify
UPDATE public.products
SET image = 'https://images.unsplash.com/photo-1544716278-ca5e3f4abd8c?auto=format&fit=crop&w=800&q=80'
WHERE name = 'Hardcover Grid Spiral Notebook A5'
RETURNING id, name, image, price;

SELECT id, name, image, price
FROM public.products
WHERE name = 'Hardcover Grid Spiral Notebook A5';
