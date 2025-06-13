-- حذف داده‌های قبلی
DELETE FROM reservation_table;
DELETE FROM restaurant_table;
DELETE FROM restaurant;

-- اضافه کردن داده‌های جدید برای رستوران‌ها
INSERT INTO restaurant (id, name, address, description, image_url) VALUES
(1, 'Green Garden', 'Via Nazionale 10, Rome', 'A cozy place with lots of plants and a peaceful garden.', '/images/green_garden.jpeg'),
(2, 'Tasty Corner', 'Piazza Venezia 5, Rome', 'Known for its street food vibes and fast service.', '/images/tasty_corner.jpeg'),
(3, 'Classic Dine', 'Via del Corso 22, Rome', 'Elegant dining with classic Italian dishes.', '/images/classic_dine.jpeg'),
(4, 'Sunset Grill', 'Via Appia 88, Rome', 'Enjoy grilled food with a beautiful sunset view.', '/images/sunset_grill.jpeg'),
(5, 'Bella Roma', 'Via Cavour 13, Rome', 'Authentic Roman cuisine in the heart of the city.', '/images/bella_roma.jpeg');

-- جدول‌های هر رستوران
INSERT INTO restaurant_table (id, table_number, capacity, status, restaurant_id) VALUES
(1, 1, 4, 'Available', 1),
(2, 2, 2, 'Available', 1),
(3, 3, 6, 'Available', 1),
(4, 4, 4, 'Available', 1),
(5, 5, 2, 'Available', 1),

(6, 1, 4, 'Available', 2),
(7, 2, 2, 'Available', 2),
(8, 3, 6, 'Available', 2),
(9, 4, 4, 'Available', 2),
(10, 5, 2, 'Available', 2),

(11, 1, 4, 'Available', 3),
(12, 2, 2, 'Available', 3),
(13, 3, 6, 'Available', 3),
(14, 4, 4, 'Available', 3),
(15, 5, 2, 'Available', 3),

(16, 1, 4, 'Available', 4),
(17, 2, 2, 'Available', 4),
(18, 3, 6, 'Available', 4),
(19, 4, 4, 'Available', 4),
(20, 5, 2, 'Available', 4),

(21, 1, 4, 'Available', 5),
(22, 2, 2, 'Available', 5),
(23, 3, 6, 'Available', 5),
(24, 4, 4, 'Available', 5),
(25, 5, 2, 'Available', 5);
