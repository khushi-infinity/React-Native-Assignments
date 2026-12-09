-- =============================================================================
-- CampusStore — Assignment 8: Secure Read-Only Data API Grants & RLS Policies
-- =============================================================================
-- Defense-in-depth configuration:
--   1. Table exposure: only public.category and public.products in public schema
--   2. Role privileges (GRANT/REVOKE): SELECT-only for anon & authenticated
--   3. Row Level Security (RLS): enabled + explicit SELECT policies
-- =============================================================================

-- 1. Ensure RLS remains enabled on both catalogue tables
ALTER TABLE public.category ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.products ENABLE ROW LEVEL SECURITY;

-- 2. Configure least-privilege SQL grants for client Data API roles
GRANT USAGE ON SCHEMA public TO anon, authenticated;

REVOKE ALL ON TABLE public.category FROM anon, authenticated;
REVOKE ALL ON TABLE public.products FROM anon, authenticated;

GRANT SELECT ON TABLE public.category TO anon, authenticated;
GRANT SELECT ON TABLE public.products TO anon, authenticated;

-- 3. Create idempotent SELECT RLS policies (drop old if re-running to avoid duplicates)
DROP POLICY IF EXISTS "Allow public read access on category" ON public.category;
CREATE POLICY "Allow public read access on category"
    ON public.category
    FOR SELECT
    TO anon, authenticated
    USING (true);

DROP POLICY IF EXISTS "Allow public read of available products" ON public.products;
CREATE POLICY "Allow public read of available products"
    ON public.products
    FOR SELECT
    TO anon, authenticated
    USING (is_available = true);

-- =============================================================================
-- Verification Queries (inspect actual database privileges & RLS policies)
-- =============================================================================

-- Verify table-level grants for anon and authenticated (should show SELECT only)
SELECT grantee, table_schema, table_name, privilege_type
FROM information_schema.role_table_grants
WHERE table_schema = 'public'
  AND table_name IN ('category', 'products')
  AND grantee IN ('anon', 'authenticated')
ORDER BY table_name, grantee, privilege_type;

-- Verify RLS status on public tables
SELECT schemaname, tablename, rowsecurity
FROM pg_tables
WHERE schemaname = 'public'
  AND tablename IN ('category', 'products');

-- Verify active RLS policies without duplicates
SELECT schemaname, tablename, policyname, permissive, roles, cmd, qual
FROM pg_policies
WHERE schemaname = 'public'
  AND tablename IN ('category', 'products')
ORDER BY tablename, policyname;

-- =============================================================================
-- Optional Controlled Availability Verification (run and restore after check)
-- =============================================================================
-- Temporarily disable one product so public Data API hides it:
--   UPDATE public.products SET is_available = false WHERE name = 'Quad House Cold Brew Can';
-- Verify via GET /rest/v1/products -> item is hidden from anon reads.
-- Restore availability:
--   UPDATE public.products SET is_available = true WHERE name = 'Quad House Cold Brew Can';
