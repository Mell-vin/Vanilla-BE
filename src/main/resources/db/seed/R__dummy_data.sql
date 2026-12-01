-- DUMMY DATA for local development only: invented stores, products and reviews.
-- Only application-local.yml loads this folder. Flyway runs this file again when it changes;
-- rows that already exist are left alone.

INSERT INTO app_user (auth_subject, email, display_name) VALUES ('seed-karoo-kettle', 'karoo-kettle@seed.turaco.local', 'Dummy seller') ON CONFLICT DO NOTHING;
INSERT INTO store (owner_id, slug, name, tagline, status, primary_colour, secondary_colour, tertiary_colour, heading_font, body_font, heading_size, body_size,
    collection_street, collection_suburb, collection_city, collection_postal_code, contact_name, contact_mobile, contact_email,
    food_certificate_status, food_certificate_number, food_municipality, food_confirmed_by, food_confirmed_on)
SELECT id, 'karoo-kettle', 'Karoo Kettle', 'Teas and herb blends', 'ACTIVE', '#5A3418', '#F6EBDD', '#A3123A', 'Instrument Serif', 'Manrope', 40, 16,
    '1 Example Street', 'Sample Suburb', 'Cape Town', '8000', 'Dummy Contact', '000 000 0000', 'karoo-kettle@seed.turaco.local',
    'VERIFIED', 'DUMMY-0001', 'Dummy municipality', 'Dummy data', DATE '2026-01-15'
FROM app_user WHERE auth_subject = 'seed-karoo-kettle' ON CONFLICT DO NOTHING;
INSERT INTO category (store_id, slug, name, position) SELECT id, 'teas', 'Teas', 0 FROM store WHERE slug = 'karoo-kettle' AND owner_id IN (SELECT id FROM app_user WHERE auth_subject = 'seed-karoo-kettle') ON CONFLICT DO NOTHING;
INSERT INTO category (store_id, parent_id, slug, name, position) SELECT store_id, id, 'rooibos', 'Rooibos', 0 FROM category WHERE store_id = (SELECT id FROM store WHERE slug = 'karoo-kettle') AND parent_id IS NULL AND slug = 'teas' ON CONFLICT DO NOTHING;
INSERT INTO category (store_id, parent_id, slug, name, position) SELECT store_id, id, 'honeybush', 'Honeybush', 1 FROM category WHERE store_id = (SELECT id FROM store WHERE slug = 'karoo-kettle') AND parent_id IS NULL AND slug = 'teas' ON CONFLICT DO NOTHING;
INSERT INTO category (store_id, parent_id, slug, name, position) SELECT store_id, id, 'herbal-blends', 'Herbal blends', 2 FROM category WHERE store_id = (SELECT id FROM store WHERE slug = 'karoo-kettle') AND parent_id IS NULL AND slug = 'teas' ON CONFLICT DO NOTHING;
INSERT INTO category (store_id, slug, name, position) SELECT id, 'herb-mixes', 'Herb mixes', 1 FROM store WHERE slug = 'karoo-kettle' AND owner_id IN (SELECT id FROM app_user WHERE auth_subject = 'seed-karoo-kettle') ON CONFLICT DO NOTHING;
INSERT INTO category (store_id, slug, name, position) SELECT id, 'gift-boxes', 'Gift boxes', 2 FROM store WHERE slug = 'karoo-kettle' AND owner_id IN (SELECT id FROM app_user WHERE auth_subject = 'seed-karoo-kettle') ON CONFLICT DO NOTHING;
INSERT INTO category (store_id, slug, name, position) SELECT id, 'accessories', 'Accessories', 3 FROM store WHERE slug = 'karoo-kettle' AND owner_id IN (SELECT id FROM app_user WHERE auth_subject = 'seed-karoo-kettle') ON CONFLICT DO NOTHING;

INSERT INTO app_user (auth_subject, email, display_name) VALUES ('seed-grain-and-joinery', 'grain-and-joinery@seed.turaco.local', 'Dummy seller') ON CONFLICT DO NOTHING;
INSERT INTO store (owner_id, slug, name, tagline, status, primary_colour, secondary_colour, tertiary_colour, heading_font, body_font, heading_size, body_size,
    collection_street, collection_suburb, collection_city, collection_postal_code, contact_name, contact_mobile, contact_email,
    food_certificate_status, food_certificate_number, food_municipality, food_confirmed_by, food_confirmed_on)
SELECT id, 'grain-and-joinery', 'Grain and Joinery', 'Handmade wooden furniture', 'ACTIVE', '#14503A', '#E6EEE6', '#8E1033', 'Fraunces', 'Manrope', 40, 16,
    '1 Example Street', 'Sample Suburb', 'Cape Town', '8000', 'Dummy Contact', '000 000 0000', 'grain-and-joinery@seed.turaco.local',
    'NONE', NULL, NULL, NULL, NULL
FROM app_user WHERE auth_subject = 'seed-grain-and-joinery' ON CONFLICT DO NOTHING;
INSERT INTO category (store_id, slug, name, position) SELECT id, 'tables', 'Tables', 0 FROM store WHERE slug = 'grain-and-joinery' AND owner_id IN (SELECT id FROM app_user WHERE auth_subject = 'seed-grain-and-joinery') ON CONFLICT DO NOTHING;
INSERT INTO category (store_id, slug, name, position) SELECT id, 'seating', 'Seating', 1 FROM store WHERE slug = 'grain-and-joinery' AND owner_id IN (SELECT id FROM app_user WHERE auth_subject = 'seed-grain-and-joinery') ON CONFLICT DO NOTHING;
INSERT INTO category (store_id, slug, name, position) SELECT id, 'kitchen', 'Kitchen', 2 FROM store WHERE slug = 'grain-and-joinery' AND owner_id IN (SELECT id FROM app_user WHERE auth_subject = 'seed-grain-and-joinery') ON CONFLICT DO NOTHING;

INSERT INTO app_user (auth_subject, email, display_name) VALUES ('seed-clay-yard', 'clay-yard@seed.turaco.local', 'Dummy seller') ON CONFLICT DO NOTHING;
INSERT INTO store (owner_id, slug, name, tagline, status, primary_colour, secondary_colour, tertiary_colour, heading_font, body_font, heading_size, body_size,
    collection_street, collection_suburb, collection_city, collection_postal_code, contact_name, contact_mobile, contact_email,
    food_certificate_status, food_certificate_number, food_municipality, food_confirmed_by, food_confirmed_on)
SELECT id, 'clay-yard', 'Clay Yard', 'Hand-thrown pottery', 'ACTIVE', '#263F73', '#E9ECF6', '#6B2C83', 'Lora', 'Manrope', 40, 16,
    '1 Example Street', 'Sample Suburb', 'Cape Town', '8000', 'Dummy Contact', '000 000 0000', 'clay-yard@seed.turaco.local',
    'NONE', NULL, NULL, NULL, NULL
FROM app_user WHERE auth_subject = 'seed-clay-yard' ON CONFLICT DO NOTHING;
INSERT INTO category (store_id, slug, name, position) SELECT id, 'bowls', 'Bowls', 0 FROM store WHERE slug = 'clay-yard' AND owner_id IN (SELECT id FROM app_user WHERE auth_subject = 'seed-clay-yard') ON CONFLICT DO NOTHING;
INSERT INTO category (store_id, slug, name, position) SELECT id, 'mugs', 'Mugs', 1 FROM store WHERE slug = 'clay-yard' AND owner_id IN (SELECT id FROM app_user WHERE auth_subject = 'seed-clay-yard') ON CONFLICT DO NOTHING;
INSERT INTO category (store_id, slug, name, position) SELECT id, 'planters', 'Planters', 2 FROM store WHERE slug = 'clay-yard' AND owner_id IN (SELECT id FROM app_user WHERE auth_subject = 'seed-clay-yard') ON CONFLICT DO NOTHING;

INSERT INTO app_user (auth_subject, email, display_name) VALUES ('seed-fynbos-pantry', 'fynbos-pantry@seed.turaco.local', 'Dummy seller') ON CONFLICT DO NOTHING;
INSERT INTO store (owner_id, slug, name, tagline, status, primary_colour, secondary_colour, tertiary_colour, heading_font, body_font, heading_size, body_size,
    collection_street, collection_suburb, collection_city, collection_postal_code, contact_name, contact_mobile, contact_email,
    food_certificate_status, food_certificate_number, food_municipality, food_confirmed_by, food_confirmed_on)
SELECT id, 'fynbos-pantry', 'Fynbos Pantry', 'Syrups, preserves and spice rubs', 'ACTIVE', '#14503A', '#E6EEE6', '#8E1033', 'Instrument Serif', 'Manrope', 40, 16,
    '1 Example Street', 'Sample Suburb', 'Cape Town', '8000', 'Dummy Contact', '000 000 0000', 'fynbos-pantry@seed.turaco.local',
    'VERIFIED', 'DUMMY-0001', 'Dummy municipality', 'Dummy data', DATE '2026-01-15'
FROM app_user WHERE auth_subject = 'seed-fynbos-pantry' ON CONFLICT DO NOTHING;
INSERT INTO category (store_id, slug, name, position) SELECT id, 'syrups', 'Syrups', 0 FROM store WHERE slug = 'fynbos-pantry' AND owner_id IN (SELECT id FROM app_user WHERE auth_subject = 'seed-fynbos-pantry') ON CONFLICT DO NOTHING;
INSERT INTO category (store_id, slug, name, position) SELECT id, 'preserves', 'Preserves', 1 FROM store WHERE slug = 'fynbos-pantry' AND owner_id IN (SELECT id FROM app_user WHERE auth_subject = 'seed-fynbos-pantry') ON CONFLICT DO NOTHING;
INSERT INTO category (store_id, slug, name, position) SELECT id, 'spice-rubs', 'Spice rubs', 2 FROM store WHERE slug = 'fynbos-pantry' AND owner_id IN (SELECT id FROM app_user WHERE auth_subject = 'seed-fynbos-pantry') ON CONFLICT DO NOTHING;

INSERT INTO app_user (auth_subject, email, display_name) VALUES ('seed-thread-and-reed', 'thread-and-reed@seed.turaco.local', 'Dummy seller') ON CONFLICT DO NOTHING;
INSERT INTO store (owner_id, slug, name, tagline, status, primary_colour, secondary_colour, tertiary_colour, heading_font, body_font, heading_size, body_size,
    collection_street, collection_suburb, collection_city, collection_postal_code, contact_name, contact_mobile, contact_email,
    food_certificate_status, food_certificate_number, food_municipality, food_confirmed_by, food_confirmed_on)
SELECT id, 'thread-and-reed', 'Thread and Reed', 'Woven baskets and textiles', 'ACTIVE', '#7A1F2B', '#F7E9E4', '#14503A', 'Fraunces', 'Manrope', 40, 16,
    '1 Example Street', 'Sample Suburb', 'Cape Town', '8000', 'Dummy Contact', '000 000 0000', 'thread-and-reed@seed.turaco.local',
    'NONE', NULL, NULL, NULL, NULL
FROM app_user WHERE auth_subject = 'seed-thread-and-reed' ON CONFLICT DO NOTHING;
INSERT INTO category (store_id, slug, name, position) SELECT id, 'baskets', 'Baskets', 0 FROM store WHERE slug = 'thread-and-reed' AND owner_id IN (SELECT id FROM app_user WHERE auth_subject = 'seed-thread-and-reed') ON CONFLICT DO NOTHING;
INSERT INTO category (store_id, slug, name, position) SELECT id, 'textiles', 'Textiles', 1 FROM store WHERE slug = 'thread-and-reed' AND owner_id IN (SELECT id FROM app_user WHERE auth_subject = 'seed-thread-and-reed') ON CONFLICT DO NOTHING;

INSERT INTO product (store_id, category_id, slug, name, description, in_the_box, ingredients, option_name, price_cents, special_price_cents, special_ends_on, stock, length_cm, width_cm, height_cm, weight_kg, food, published, created_at)
SELECT c.store_id, c.id, 'honeybush-blend', 'Honeybush blend', 'A loose-leaf honeybush blended with dried orange peel, packed by hand in small batches.', '1 x resealable pouch', 'Honeybush, dried orange peel.', 'Pack size', 10000, 8500, DATE '2027-12-31', 24, 20, 15, 5, 0.15, true, true, now() - interval '0 minutes'
FROM category c WHERE c.store_id = (SELECT id FROM store WHERE slug = 'karoo-kettle') AND c.slug = 'honeybush' AND c.parent_id IS NOT NULL ON CONFLICT DO NOTHING;
INSERT INTO product_option (product_id, position, label, price_cents, special_price_cents) SELECT id, 0, '100g', 10000, 8500 FROM product WHERE store_id = (SELECT id FROM store WHERE slug = 'karoo-kettle') AND slug = 'honeybush-blend' ON CONFLICT DO NOTHING;
INSERT INTO product_option (product_id, position, label, price_cents, special_price_cents) SELECT id, 1, '250g', 22000, NULL FROM product WHERE store_id = (SELECT id FROM store WHERE slug = 'karoo-kettle') AND slug = 'honeybush-blend' ON CONFLICT DO NOTHING;
INSERT INTO product_option (product_id, position, label, price_cents, special_price_cents) SELECT id, 2, '500g', 40000, NULL FROM product WHERE store_id = (SELECT id FROM store WHERE slug = 'karoo-kettle') AND slug = 'honeybush-blend' ON CONFLICT DO NOTHING;
INSERT INTO product (store_id, category_id, slug, name, description, in_the_box, ingredients, option_name, price_cents, special_price_cents, special_ends_on, stock, length_cm, width_cm, height_cm, weight_kg, food, published, created_at)
SELECT c.store_id, c.id, 'honeybush-and-buchu-50g', 'Honeybush and buchu, 50g', 'Honey-sweet honeybush with a little buchu.', '1 x resealable pouch', 'Honeybush, buchu.', NULL, 9000, NULL, NULL, 10, 20, 15, 5, 0.15, true, true, now() - interval '11 minutes'
FROM category c WHERE c.store_id = (SELECT id FROM store WHERE slug = 'karoo-kettle') AND c.slug = 'honeybush' AND c.parent_id IS NOT NULL ON CONFLICT DO NOTHING;
INSERT INTO product (store_id, category_id, slug, name, description, in_the_box, ingredients, option_name, price_cents, special_price_cents, special_ends_on, stock, length_cm, width_cm, height_cm, weight_kg, food, published, created_at)
SELECT c.store_id, c.id, 'buchu-leaf-tea-50g', 'Buchu leaf tea, 50g', 'Dried buchu leaves with a sharp, minty smell.', '1 x resealable pouch', 'Buchu leaves.', NULL, 9000, NULL, NULL, 10, 20, 15, 5, 0.15, true, true, now() - interval '12 minutes'
FROM category c WHERE c.store_id = (SELECT id FROM store WHERE slug = 'karoo-kettle') AND c.slug = 'herbal-blends' AND c.parent_id IS NOT NULL ON CONFLICT DO NOTHING;
INSERT INTO product (store_id, category_id, slug, name, description, in_the_box, ingredients, option_name, price_cents, special_price_cents, special_ends_on, stock, length_cm, width_cm, height_cm, weight_kg, food, published, created_at)
SELECT c.store_id, c.id, 'classic-rooibos', 'Classic rooibos', 'Loose-leaf rooibos, blended in small batches.', '1 x resealable pouch', 'Rooibos.', NULL, 6000, NULL, NULL, 10, 20, 15, 5, 0.15, true, true, now() - interval '13 minutes'
FROM category c WHERE c.store_id = (SELECT id FROM store WHERE slug = 'karoo-kettle') AND c.slug = 'rooibos' AND c.parent_id IS NOT NULL ON CONFLICT DO NOTHING;
INSERT INTO product (store_id, category_id, slug, name, description, in_the_box, ingredients, option_name, price_cents, special_price_cents, special_ends_on, stock, length_cm, width_cm, height_cm, weight_kg, food, published, created_at)
SELECT c.store_id, c.id, 'vanilla-rooibos', 'Vanilla rooibos', 'Loose-leaf rooibos, blended in small batches.', '1 x resealable pouch', 'Rooibos, vanilla pod.', NULL, 7000, NULL, NULL, 10, 20, 15, 5, 0.15, true, true, now() - interval '14 minutes'
FROM category c WHERE c.store_id = (SELECT id FROM store WHERE slug = 'karoo-kettle') AND c.slug = 'rooibos' AND c.parent_id IS NOT NULL ON CONFLICT DO NOTHING;
INSERT INTO product (store_id, category_id, slug, name, description, in_the_box, ingredients, option_name, price_cents, special_price_cents, special_ends_on, stock, length_cm, width_cm, height_cm, weight_kg, food, published, created_at)
SELECT c.store_id, c.id, 'green-rooibos', 'Green rooibos', 'Loose-leaf rooibos, blended in small batches.', '1 x resealable pouch', 'Rooibos.', NULL, 8000, NULL, NULL, 10, 20, 15, 5, 0.15, true, true, now() - interval '15 minutes'
FROM category c WHERE c.store_id = (SELECT id FROM store WHERE slug = 'karoo-kettle') AND c.slug = 'rooibos' AND c.parent_id IS NOT NULL ON CONFLICT DO NOTHING;
INSERT INTO product (store_id, category_id, slug, name, description, in_the_box, ingredients, option_name, price_cents, special_price_cents, special_ends_on, stock, length_cm, width_cm, height_cm, weight_kg, food, published, created_at)
SELECT c.store_id, c.id, 'rooibos-and-mint', 'Rooibos and mint', 'Loose-leaf rooibos, blended in small batches.', '1 x resealable pouch', 'Rooibos, spearmint.', NULL, 7500, NULL, NULL, 10, 20, 15, 5, 0.15, true, true, now() - interval '16 minutes'
FROM category c WHERE c.store_id = (SELECT id FROM store WHERE slug = 'karoo-kettle') AND c.slug = 'rooibos' AND c.parent_id IS NOT NULL ON CONFLICT DO NOTHING;
INSERT INTO product (store_id, category_id, slug, name, description, in_the_box, ingredients, option_name, price_cents, special_price_cents, special_ends_on, stock, length_cm, width_cm, height_cm, weight_kg, food, published, created_at)
SELECT c.store_id, c.id, 'smoked-rooibos', 'Smoked rooibos', 'Loose-leaf rooibos, blended in small batches.', '1 x resealable pouch', 'Rooibos.', NULL, 9000, NULL, NULL, 10, 20, 15, 5, 0.15, true, true, now() - interval '17 minutes'
FROM category c WHERE c.store_id = (SELECT id FROM store WHERE slug = 'karoo-kettle') AND c.slug = 'rooibos' AND c.parent_id IS NOT NULL ON CONFLICT DO NOTHING;
INSERT INTO product (store_id, category_id, slug, name, description, in_the_box, ingredients, option_name, price_cents, special_price_cents, special_ends_on, stock, length_cm, width_cm, height_cm, weight_kg, food, published, created_at)
SELECT c.store_id, c.id, 'rooibos-sampler', 'Rooibos sampler', 'Loose-leaf rooibos, blended in small batches.', '1 x resealable pouch', 'Rooibos, vanilla pod, spearmint.', NULL, 15000, NULL, NULL, 10, 20, 15, 5, 0.15, true, true, now() - interval '18 minutes'
FROM category c WHERE c.store_id = (SELECT id FROM store WHERE slug = 'karoo-kettle') AND c.slug = 'rooibos' AND c.parent_id IS NOT NULL ON CONFLICT DO NOTHING;
INSERT INTO product (store_id, category_id, slug, name, description, in_the_box, ingredients, option_name, price_cents, special_price_cents, special_ends_on, stock, length_cm, width_cm, height_cm, weight_kg, food, published, created_at)
SELECT c.store_id, c.id, 'ginger-rooibos', 'Ginger rooibos', 'Loose-leaf rooibos, blended in small batches.', '1 x resealable pouch', 'Rooibos, dried ginger.', NULL, 7500, NULL, NULL, 10, 20, 15, 5, 0.15, true, true, now() - interval '19 minutes'
FROM category c WHERE c.store_id = (SELECT id FROM store WHERE slug = 'karoo-kettle') AND c.slug = 'rooibos' AND c.parent_id IS NOT NULL ON CONFLICT DO NOTHING;
INSERT INTO product (store_id, category_id, slug, name, description, in_the_box, ingredients, option_name, price_cents, special_price_cents, special_ends_on, stock, length_cm, width_cm, height_cm, weight_kg, food, published, created_at)
SELECT c.store_id, c.id, 'rooibos-chai', 'Rooibos chai', 'Loose-leaf rooibos, blended in small batches.', '1 x resealable pouch', 'Rooibos, cinnamon, cardamom, cloves.', NULL, 8500, NULL, NULL, 10, 20, 15, 5, 0.15, true, true, now() - interval '20 minutes'
FROM category c WHERE c.store_id = (SELECT id FROM store WHERE slug = 'karoo-kettle') AND c.slug = 'rooibos' AND c.parent_id IS NOT NULL ON CONFLICT DO NOTHING;
INSERT INTO product (store_id, category_id, slug, name, description, in_the_box, ingredients, option_name, price_cents, special_price_cents, special_ends_on, stock, length_cm, width_cm, height_cm, weight_kg, food, published, created_at)
SELECT c.store_id, c.id, 'garden-herb-mix', 'Garden herb mix', 'Dried garden herbs for roasts and stews.', '1 x jar', 'Parsley, thyme, oregano, rosemary.', NULL, 6000, NULL, NULL, 3, 8, 8, 12, 0.25, true, true, now() - interval '2 minutes'
FROM category c WHERE c.store_id = (SELECT id FROM store WHERE slug = 'karoo-kettle') AND c.slug = 'herb-mixes' AND c.parent_id IS NULL ON CONFLICT DO NOTHING;
INSERT INTO product (store_id, category_id, slug, name, description, in_the_box, ingredients, option_name, price_cents, special_price_cents, special_ends_on, stock, length_cm, width_cm, height_cm, weight_kg, food, published, created_at)
SELECT c.store_id, c.id, 'braai-herb-salt', 'Braai herb salt', 'Coarse salt with garden herbs.', '1 x jar', 'Salt, rosemary, thyme, garlic.', NULL, 5500, NULL, NULL, 10, 8, 8, 12, 0.3, true, true, now() - interval '22 minutes'
FROM category c WHERE c.store_id = (SELECT id FROM store WHERE slug = 'karoo-kettle') AND c.slug = 'herb-mixes' AND c.parent_id IS NULL ON CONFLICT DO NOTHING;
INSERT INTO product (store_id, category_id, slug, name, description, in_the_box, ingredients, option_name, price_cents, special_price_cents, special_ends_on, stock, length_cm, width_cm, height_cm, weight_kg, food, published, created_at)
SELECT c.store_id, c.id, 'tasting-gift-box', 'Tasting gift box', 'Four small pouches in a printed box.', '4 x pouches, 1 x brewing card', 'See each pouch.', NULL, 25000, NULL, NULL, 2, 25, 20, 10, 0.6, true, true, now() - interval '23 minutes'
FROM category c WHERE c.store_id = (SELECT id FROM store WHERE slug = 'karoo-kettle') AND c.slug = 'gift-boxes' AND c.parent_id IS NULL ON CONFLICT DO NOTHING;
INSERT INTO product (store_id, category_id, slug, name, description, in_the_box, ingredients, option_name, price_cents, special_price_cents, special_ends_on, stock, length_cm, width_cm, height_cm, weight_kg, food, published, created_at)
SELECT c.store_id, c.id, 'wooden-tea-scoop', 'Wooden tea scoop', 'A hand-sanded scoop that holds about one cup of leaves.', '1 x scoop', NULL, NULL, 4500, NULL, NULL, 10, 15, 5, 3, 0.05, false, true, now() - interval '24 minutes'
FROM category c WHERE c.store_id = (SELECT id FROM store WHERE slug = 'karoo-kettle') AND c.slug = 'accessories' AND c.parent_id IS NULL ON CONFLICT DO NOTHING;
INSERT INTO product (store_id, category_id, slug, name, description, in_the_box, ingredients, option_name, price_cents, special_price_cents, special_ends_on, stock, length_cm, width_cm, height_cm, weight_kg, food, published, created_at)
SELECT c.store_id, c.id, 'yellowwood-side-table', 'Yellowwood side table', 'A small side table with an oiled finish.', '1 x table, fully assembled', NULL, NULL, 150000, NULL, NULL, 2, 50, 50, 55, 7.5, false, true, now() - interval '1 minutes'
FROM category c WHERE c.store_id = (SELECT id FROM store WHERE slug = 'grain-and-joinery') AND c.slug = 'tables' AND c.parent_id IS NULL ON CONFLICT DO NOTHING;
INSERT INTO product (store_id, category_id, slug, name, description, in_the_box, ingredients, option_name, price_cents, special_price_cents, special_ends_on, stock, length_cm, width_cm, height_cm, weight_kg, food, published, created_at)
SELECT c.store_id, c.id, 'blackwood-coffee-table', 'Blackwood coffee table', 'A low table with rounded corners.', '1 x table, 4 x legs, fitting bolts', NULL, NULL, 320000, 280000, DATE '2027-12-31', 1, 110, 60, 20, 18, false, true, now() - interval '26 minutes'
FROM category c WHERE c.store_id = (SELECT id FROM store WHERE slug = 'grain-and-joinery') AND c.slug = 'tables' AND c.parent_id IS NULL ON CONFLICT DO NOTHING;
INSERT INTO product (store_id, category_id, slug, name, description, in_the_box, ingredients, option_name, price_cents, special_price_cents, special_ends_on, stock, length_cm, width_cm, height_cm, weight_kg, food, published, created_at)
SELECT c.store_id, c.id, 'riempie-bench', 'Riempie bench', 'A two-seat bench with a woven leather-strip seat.', '1 x bench', NULL, NULL, 240000, NULL, NULL, 2, 110, 45, 85, 14, false, true, now() - interval '27 minutes'
FROM category c WHERE c.store_id = (SELECT id FROM store WHERE slug = 'grain-and-joinery') AND c.slug = 'seating' AND c.parent_id IS NULL ON CONFLICT DO NOTHING;
INSERT INTO product (store_id, category_id, slug, name, description, in_the_box, ingredients, option_name, price_cents, special_price_cents, special_ends_on, stock, length_cm, width_cm, height_cm, weight_kg, food, published, created_at)
SELECT c.store_id, c.id, 'three-leg-stool', 'Three-leg stool', 'A sturdy stool for the kitchen or workshop.', '1 x stool', NULL, NULL, 65000, NULL, NULL, 6, 35, 35, 47, 3.2, false, true, now() - interval '28 minutes'
FROM category c WHERE c.store_id = (SELECT id FROM store WHERE slug = 'grain-and-joinery') AND c.slug = 'seating' AND c.parent_id IS NULL ON CONFLICT DO NOTHING;
INSERT INTO product (store_id, category_id, slug, name, description, in_the_box, ingredients, option_name, price_cents, special_price_cents, special_ends_on, stock, length_cm, width_cm, height_cm, weight_kg, food, published, created_at)
SELECT c.store_id, c.id, 'olive-wood-board', 'Olive wood board', 'A serving board; each one has its own grain.', '1 x board', NULL, 'Size', 38000, NULL, NULL, 12, 40, 22, 3, 1.1, false, true, now() - interval '29 minutes'
FROM category c WHERE c.store_id = (SELECT id FROM store WHERE slug = 'grain-and-joinery') AND c.slug = 'kitchen' AND c.parent_id IS NULL ON CONFLICT DO NOTHING;
INSERT INTO product_option (product_id, position, label, price_cents, special_price_cents) SELECT id, 0, 'Small', 38000, NULL FROM product WHERE store_id = (SELECT id FROM store WHERE slug = 'grain-and-joinery') AND slug = 'olive-wood-board' ON CONFLICT DO NOTHING;
INSERT INTO product_option (product_id, position, label, price_cents, special_price_cents) SELECT id, 1, 'Large', 56000, NULL FROM product WHERE store_id = (SELECT id FROM store WHERE slug = 'grain-and-joinery') AND slug = 'olive-wood-board' ON CONFLICT DO NOTHING;
INSERT INTO product (store_id, category_id, slug, name, description, in_the_box, ingredients, option_name, price_cents, special_price_cents, special_ends_on, stock, length_cm, width_cm, height_cm, weight_kg, food, published, created_at)
SELECT c.store_id, c.id, 'hand-thrown-bowl', 'Hand-thrown bowl', 'A stoneware bowl glazed inside.', '1 x bowl', NULL, NULL, 25000, NULL, NULL, 8, 22, 22, 12, 0.9, false, true, now() - interval '3 minutes'
FROM category c WHERE c.store_id = (SELECT id FROM store WHERE slug = 'clay-yard') AND c.slug = 'bowls' AND c.parent_id IS NULL ON CONFLICT DO NOTHING;
INSERT INTO product (store_id, category_id, slug, name, description, in_the_box, ingredients, option_name, price_cents, special_price_cents, special_ends_on, stock, length_cm, width_cm, height_cm, weight_kg, food, published, created_at)
SELECT c.store_id, c.id, 'nesting-bowl-set', 'Nesting bowl set', 'Three bowls that stack together.', '3 x bowls', NULL, NULL, 62000, 54000, DATE '2027-12-31', 4, 28, 28, 20, 2.4, false, true, now() - interval '31 minutes'
FROM category c WHERE c.store_id = (SELECT id FROM store WHERE slug = 'clay-yard') AND c.slug = 'bowls' AND c.parent_id IS NULL ON CONFLICT DO NOTHING;
INSERT INTO product (store_id, category_id, slug, name, description, in_the_box, ingredients, option_name, price_cents, special_price_cents, special_ends_on, stock, length_cm, width_cm, height_cm, weight_kg, food, published, created_at)
SELECT c.store_id, c.id, 'speckled-mug', 'Speckled mug', 'A roomy mug with a wide handle.', '1 x mug', NULL, 'Glaze', 16000, NULL, NULL, 20, 14, 11, 12, 0.4, false, true, now() - interval '32 minutes'
FROM category c WHERE c.store_id = (SELECT id FROM store WHERE slug = 'clay-yard') AND c.slug = 'mugs' AND c.parent_id IS NULL ON CONFLICT DO NOTHING;
INSERT INTO product_option (product_id, position, label, price_cents, special_price_cents) SELECT id, 0, 'Sand', 16000, NULL FROM product WHERE store_id = (SELECT id FROM store WHERE slug = 'clay-yard') AND slug = 'speckled-mug' ON CONFLICT DO NOTHING;
INSERT INTO product_option (product_id, position, label, price_cents, special_price_cents) SELECT id, 1, 'Indigo', 17500, NULL FROM product WHERE store_id = (SELECT id FROM store WHERE slug = 'clay-yard') AND slug = 'speckled-mug' ON CONFLICT DO NOTHING;
INSERT INTO product (store_id, category_id, slug, name, description, in_the_box, ingredients, option_name, price_cents, special_price_cents, special_ends_on, stock, length_cm, width_cm, height_cm, weight_kg, food, published, created_at)
SELECT c.store_id, c.id, 'espresso-cups-pair', 'Espresso cups, pair', 'Two small cups with saucers.', '2 x cups, 2 x saucers', NULL, NULL, 19000, NULL, NULL, 7, 20, 15, 10, 0.6, false, true, now() - interval '33 minutes'
FROM category c WHERE c.store_id = (SELECT id FROM store WHERE slug = 'clay-yard') AND c.slug = 'mugs' AND c.parent_id IS NULL ON CONFLICT DO NOTHING;
INSERT INTO product (store_id, category_id, slug, name, description, in_the_box, ingredients, option_name, price_cents, special_price_cents, special_ends_on, stock, length_cm, width_cm, height_cm, weight_kg, food, published, created_at)
SELECT c.store_id, c.id, 'terracotta-planter', 'Terracotta planter', 'An unglazed pot with a drainage hole.', '1 x planter, 1 x saucer', NULL, NULL, 21000, NULL, NULL, 9, 24, 24, 22, 1.6, false, true, now() - interval '34 minutes'
FROM category c WHERE c.store_id = (SELECT id FROM store WHERE slug = 'clay-yard') AND c.slug = 'planters' AND c.parent_id IS NULL ON CONFLICT DO NOTHING;
INSERT INTO product (store_id, category_id, slug, name, description, in_the_box, ingredients, option_name, price_cents, special_price_cents, special_ends_on, stock, length_cm, width_cm, height_cm, weight_kg, food, published, created_at)
SELECT c.store_id, c.id, 'honeybush-syrup', 'Honeybush syrup', 'Pour over pancakes or into cold water.', '1 x glass jar', 'Sugar, water, honeybush, lemon juice.', NULL, 15000, NULL, NULL, 10, 9, 9, 16, 0.45, true, true, now() - interval '35 minutes'
FROM category c WHERE c.store_id = (SELECT id FROM store WHERE slug = 'fynbos-pantry') AND c.slug = 'syrups' AND c.parent_id IS NULL ON CONFLICT DO NOTHING;
INSERT INTO product (store_id, category_id, slug, name, description, in_the_box, ingredients, option_name, price_cents, special_price_cents, special_ends_on, stock, length_cm, width_cm, height_cm, weight_kg, food, published, created_at)
SELECT c.store_id, c.id, 'ginger-and-lemon-syrup', 'Ginger and lemon syrup', 'A sharp syrup for drinks.', '1 x glass jar', 'Sugar, water, ginger, lemon juice.', NULL, 11000, 9500, DATE '2027-12-31', 10, 9, 9, 16, 0.45, true, true, now() - interval '36 minutes'
FROM category c WHERE c.store_id = (SELECT id FROM store WHERE slug = 'fynbos-pantry') AND c.slug = 'syrups' AND c.parent_id IS NULL ON CONFLICT DO NOTHING;
INSERT INTO product (store_id, category_id, slug, name, description, in_the_box, ingredients, option_name, price_cents, special_price_cents, special_ends_on, stock, length_cm, width_cm, height_cm, weight_kg, food, published, created_at)
SELECT c.store_id, c.id, 'apricot-jam', 'Apricot jam', 'Cooked in small pots.', '1 x glass jar', 'Apricots, sugar, lemon juice.', NULL, 7000, NULL, NULL, 10, 9, 9, 16, 0.45, true, true, now() - interval '37 minutes'
FROM category c WHERE c.store_id = (SELECT id FROM store WHERE slug = 'fynbos-pantry') AND c.slug = 'preserves' AND c.parent_id IS NULL ON CONFLICT DO NOTHING;
INSERT INTO product (store_id, category_id, slug, name, description, in_the_box, ingredients, option_name, price_cents, special_price_cents, special_ends_on, stock, length_cm, width_cm, height_cm, weight_kg, food, published, created_at)
SELECT c.store_id, c.id, 'green-fig-preserve', 'Green fig preserve', 'Whole figs in syrup.', '1 x glass jar', 'Green figs, sugar, cloves.', NULL, 9500, NULL, NULL, 10, 9, 9, 16, 0.45, true, true, now() - interval '38 minutes'
FROM category c WHERE c.store_id = (SELECT id FROM store WHERE slug = 'fynbos-pantry') AND c.slug = 'preserves' AND c.parent_id IS NULL ON CONFLICT DO NOTHING;
INSERT INTO product (store_id, category_id, slug, name, description, in_the_box, ingredients, option_name, price_cents, special_price_cents, special_ends_on, stock, length_cm, width_cm, height_cm, weight_kg, food, published, created_at)
SELECT c.store_id, c.id, 'smoky-braai-rub', 'Smoky braai rub', 'For meat and vegetables.', '1 x glass jar', 'Paprika, salt, coriander, brown sugar, pepper.', NULL, 6500, NULL, NULL, 10, 9, 9, 16, 0.45, true, true, now() - interval '39 minutes'
FROM category c WHERE c.store_id = (SELECT id FROM store WHERE slug = 'fynbos-pantry') AND c.slug = 'spice-rubs' AND c.parent_id IS NULL ON CONFLICT DO NOTHING;
INSERT INTO product (store_id, category_id, slug, name, description, in_the_box, ingredients, option_name, price_cents, special_price_cents, special_ends_on, stock, length_cm, width_cm, height_cm, weight_kg, food, published, created_at)
SELECT c.store_id, c.id, 'woven-laundry-basket', 'Woven laundry basket', 'A tall basket with a lid.', '1 x basket, 1 x lid', NULL, NULL, 48000, NULL, NULL, 5, 40, 40, 60, 2.2, false, true, now() - interval '40 minutes'
FROM category c WHERE c.store_id = (SELECT id FROM store WHERE slug = 'thread-and-reed') AND c.slug = 'baskets' AND c.parent_id IS NULL ON CONFLICT DO NOTHING;
INSERT INTO product (store_id, category_id, slug, name, description, in_the_box, ingredients, option_name, price_cents, special_price_cents, special_ends_on, stock, length_cm, width_cm, height_cm, weight_kg, food, published, created_at)
SELECT c.store_id, c.id, 'bread-basket', 'Bread basket', 'A shallow oval basket.', '1 x basket', NULL, NULL, 14000, NULL, NULL, 15, 32, 22, 9, 0.3, false, true, now() - interval '41 minutes'
FROM category c WHERE c.store_id = (SELECT id FROM store WHERE slug = 'thread-and-reed') AND c.slug = 'baskets' AND c.parent_id IS NULL ON CONFLICT DO NOTHING;
INSERT INTO product (store_id, category_id, slug, name, description, in_the_box, ingredients, option_name, price_cents, special_price_cents, special_ends_on, stock, length_cm, width_cm, height_cm, weight_kg, food, published, created_at)
SELECT c.store_id, c.id, 'indigo-table-runner', 'Indigo table runner', 'Hand-dyed cotton, so shades vary.', '1 x runner', NULL, 'Length', 26000, NULL, NULL, 11, 30, 25, 4, 0.35, false, true, now() - interval '42 minutes'
FROM category c WHERE c.store_id = (SELECT id FROM store WHERE slug = 'thread-and-reed') AND c.slug = 'textiles' AND c.parent_id IS NULL ON CONFLICT DO NOTHING;
INSERT INTO product_option (product_id, position, label, price_cents, special_price_cents) SELECT id, 0, '1.5m', 26000, NULL FROM product WHERE store_id = (SELECT id FROM store WHERE slug = 'thread-and-reed') AND slug = 'indigo-table-runner' ON CONFLICT DO NOTHING;
INSERT INTO product_option (product_id, position, label, price_cents, special_price_cents) SELECT id, 1, '2m', 32000, NULL FROM product WHERE store_id = (SELECT id FROM store WHERE slug = 'thread-and-reed') AND slug = 'indigo-table-runner' ON CONFLICT DO NOTHING;
INSERT INTO product (store_id, category_id, slug, name, description, in_the_box, ingredients, option_name, price_cents, special_price_cents, special_ends_on, stock, length_cm, width_cm, height_cm, weight_kg, food, published, created_at)
SELECT c.store_id, c.id, 'woven-throw', 'Woven throw', 'A warm cotton throw.', '1 x throw', NULL, NULL, 72000, 65000, DATE '2027-12-31', 3, 40, 35, 15, 1.4, false, true, now() - interval '43 minutes'
FROM category c WHERE c.store_id = (SELECT id FROM store WHERE slug = 'thread-and-reed') AND c.slug = 'textiles' AND c.parent_id IS NULL ON CONFLICT DO NOTHING;

INSERT INTO review (id, product_id, author_name, rating, body, verified_buyer) SELECT '00000000-0000-4000-8000-000000000001', id, 'Dummy Thandi', 5, 'Smells wonderful and arrived well packed.', true FROM product WHERE store_id = (SELECT id FROM store WHERE slug = 'karoo-kettle') AND slug = 'honeybush-blend' ON CONFLICT DO NOTHING;
INSERT INTO review (id, product_id, author_name, rating, body, verified_buyer) SELECT '00000000-0000-4000-8000-000000000002', id, 'Dummy Pieter', 4, 'Lovely flavour. I would buy the bigger pouch next time.', true FROM product WHERE store_id = (SELECT id FROM store WHERE slug = 'karoo-kettle') AND slug = 'honeybush-blend' ON CONFLICT DO NOTHING;
INSERT INTO review (id, product_id, author_name, rating, body, verified_buyer) SELECT '00000000-0000-4000-8000-000000000003', id, 'Dummy Ayesha', 5, 'Solid and beautifully finished.', true FROM product WHERE store_id = (SELECT id FROM store WHERE slug = 'grain-and-joinery') AND slug = 'yellowwood-side-table' ON CONFLICT DO NOTHING;
INSERT INTO review (id, product_id, author_name, rating, body, verified_buyer) SELECT '00000000-0000-4000-8000-000000000004', id, 'Dummy Sipho', 4, 'Good size and comfortable to hold.', true FROM product WHERE store_id = (SELECT id FROM store WHERE slug = 'clay-yard') AND slug = 'speckled-mug' ON CONFLICT DO NOTHING;
INSERT INTO review (id, product_id, author_name, rating, body, verified_buyer) SELECT '00000000-0000-4000-8000-000000000005', id, 'Dummy Lerato', 5, 'Tastes like home.', true FROM product WHERE store_id = (SELECT id FROM store WHERE slug = 'fynbos-pantry') AND slug = 'apricot-jam' ON CONFLICT DO NOTHING;
