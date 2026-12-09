-- =============================================================================
-- CampusStore — Assignment 7: Seed Original Campus Catalogue
-- =============================================================================
-- Resolves generated category IDs dynamically by category name instead of
-- hardcoding sequential IDs.
-- Image URLs use temporary Unsplash HTTPS photography URLs as placeholders
-- for campus store inventory until custom product photography is hosted.
-- =============================================================================

-- 1. Seed 5 original campus categories (4 populated + 1 empty aisle for edge testing)
--    If you inserted one category manually in Table Editor, ON CONFLICT avoids duplicates.
INSERT INTO public.category (name, image, subtitle, tone)
VALUES
    (
        'Stationery & Notes',
        'https://images.unsplash.com/photo-1517842645767-c639042777db?auto=format&fit=crop&w=800&q=80',
        'Grid books, pens & markers',
        'NAVY'
    ),
    (
        'Midnight Snacks',
        'https://images.unsplash.com/photo-1509042239860-f550ce710b93?auto=format&fit=crop&w=800&q=80',
        'Cold brew, bars & trail fuel',
        'AMBER'
    ),
    (
        'Study Gear',
        'https://images.unsplash.com/photo-1505740420928-5e560c06d30e?auto=format&fit=crop&w=800&q=80',
        'Headphones, lamps & risers',
        'SAGE'
    ),
    (
        'Bottles & Room',
        'https://images.unsplash.com/photo-1602143407151-7111542de6e8?auto=format&fit=crop&w=800&q=80',
        'Flasks, mugs & desk trays',
        'TERRACOTTA'
    ),
    (
        'Semester Drops',
        'https://images.unsplash.com/photo-1456735190827-d1262f71b8a3?auto=format&fit=crop&w=800&q=80',
        'Restocking for finals week',
        'SLATE'
    )
ON CONFLICT (name) DO NOTHING;

-- 2. Seed 16 distinct products across the 4 populated categories:
--    - Stationery & Notes: 5 products (odd count for 2-column grid padding test)
--    - Midnight Snacks:    4 products (even count)
--    - Study Gear:         4 products (even count)
--    - Bottles & Room:     3 products (odd count for 2-column grid padding test)
--    - Semester Drops:     0 products (valid empty category)
--    Note: Includes items priced below ₹100 for Assignment 7 SQL filter exercises.

INSERT INTO public.products (name, image, quantity, price, tag, is_available, stock_count, category_id)
SELECT v.name, v.image, v.quantity, v.price, v.tag, TRUE, v.stock_count, c.id
FROM (
    VALUES
        -- Stationery & Notes (5 products — odd count)
        (
            'Stationery & Notes',
            'Hardcover Grid Spiral Notebook A5',
            'https://images.unsplash.com/photo-1531346878377-a5be20888e57?auto=format&fit=crop&w=800&q=80',
            '200 pages',
            149.00,
            'Bestseller',
            40
        ),
        (
            'Stationery & Notes',
            'Pastel Chisel-Tip Highlighters',
            'https://images.unsplash.com/photo-1513542789411-b6a5d4f31634?auto=format&fit=crop&w=800&q=80',
            'Pack of 4',
            179.00,
            'Soft Ink',
            28
        ),
        (
            'Stationery & Notes',
            'Smooth Glide Gel Pens 0.5mm',
            'https://images.unsplash.com/photo-1583485088034-697b5bc54ccd?auto=format&fit=crop&w=800&q=80',
            'Pack of 5',
            199.00,
            'Quick Dry',
            35
        ),
        (
            'Stationery & Notes',
            'Color-Coded Index Sticky Tabs',
            'https://images.unsplash.com/photo-1586281380349-632531db7ed4?auto=format&fit=crop&w=800&q=80',
            '120 sheets',
            79.00,
            'Exam Prep',
            60
        ),
        (
            'Stationery & Notes',
            'Ruled Pocket Flashcards Ring Set',
            'https://images.unsplash.com/photo-1455390582262-044cdead277a?auto=format&fit=crop&w=800&q=80',
            '100 cards',
            65.00,
            'Quick Review',
            50
        ),

        -- Midnight Snacks (4 products)
        (
            'Midnight Snacks',
            'Quad House Cold Brew Can',
            'https://images.unsplash.com/photo-1461023058943-07fcbe16d735?auto=format&fit=crop&w=800&q=80',
            '250 ml',
            120.00,
            'Chilled',
            30
        ),
        (
            'Midnight Snacks',
            'Roasted Honey Oat Granola Bars',
            'https://images.unsplash.com/photo-1590080875515-8a3a8dc5735e?auto=format&fit=crop&w=800&q=80',
            'Box of 4',
            160.00,
            'High Fiber',
            24
        ),
        (
            'Midnight Snacks',
            'Almond & Blueberry Trail Mix',
            'https://images.unsplash.com/photo-1536591375315-196000ea3678?auto=format&fit=crop&w=800&q=80',
            '150 g pouch',
            95.00,
            'Brain Fuel',
            45
        ),
        (
            'Midnight Snacks',
            'Matcha Almond Energy Bites',
            'https://images.unsplash.com/photo-1515823064-d6e0c04616a7?auto=format&fit=crop&w=800&q=80',
            '120 g pack',
            145.00,
            'No Added Sugar',
            22
        ),

        -- Study Gear (4 products)
        (
            'Study Gear',
            'Foldable LED Desk Task Lamp',
            'https://images.unsplash.com/photo-1507473885765-e6ed057f782c?auto=format&fit=crop&w=800&q=80',
            'USB-C • 3 Modes',
            899.00,
            'Eye Care',
            18
        ),
        (
            'Study Gear',
            'QuietStudy Wireless Headphones',
            'https://images.unsplash.com/photo-1505740420928-5e560c06d30e?auto=format&fit=crop&w=800&q=80',
            '30h battery',
            2499.00,
            'Library Fit',
            12
        ),
        (
            'Study Gear',
            'Aluminum Ergonomic Laptop Stand',
            'https://images.unsplash.com/photo-1527443224154-c4a3942d3acf?auto=format&fit=crop&w=800&q=80',
            '6-angle fold',
            1149.00,
            'Posture+',
            15
        ),
        (
            'Study Gear',
            'Braided 4-in-1 USB-C Hub',
            'https://images.unsplash.com/photo-1593642632559-0c6d3fc62b89?auto=format&fit=crop&w=800&q=80',
            '100W PD',
            699.00,
            'Lab Ready',
            20
        ),

        -- Bottles & Room (3 products — odd count)
        (
            'Bottles & Room',
            'Insulated Varsity Steel Flask',
            'https://images.unsplash.com/photo-1602143407151-7111542de6e8?auto=format&fit=crop&w=800&q=80',
            '750 ml',
            649.00,
            '24h Cold',
            25
        ),
        (
            'Bottles & Room',
            'Speckled Ceramic Campus Mug',
            'https://images.unsplash.com/photo-1514228742587-6b1558fcca3d?auto=format&fit=crop&w=800&q=80',
            '350 ml',
            299.00,
            'Crest Print',
            32
        ),
        (
            'Bottles & Room',
            'Modular Felt Desk Organizer Tray',
            'https://images.unsplash.com/photo-1544816155-12df9643f363?auto=format&fit=crop&w=800&q=80',
            '3-slot tray',
            449.00,
            'Dorm Tidy',
            19
        )
) AS v(category_name, name, image, quantity, price, tag, stock_count)
JOIN public.category c ON c.name = v.category_name
WHERE NOT EXISTS (
    SELECT 1
    FROM public.products p
    WHERE p.name = v.name AND p.category_id = c.id
);
