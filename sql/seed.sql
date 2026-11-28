-- Seed data: test users and 45 products (15 per category).
-- Passwords are stored as PBKDF2 hashes in the format
-- pbkdf2$<iterations>$<base64 salt>$<base64 hash>  (PBKDF2WithHmacSHA256, 256-bit).
-- Test logins: cust/cust, sell/sell, admin/admin

INSERT INTO users (username, password_hash, name, surname, role, seller_status) VALUES
('admin', 'pbkdf2$120000$xAdITPlNfY2jF5fD+h1Y+w==$kV0RVNMzE/XiOLJti/efMA9PD0vO+3fUiI46LU0CY90=', 'Ayşe',   'Yılmaz', 'ADMIN',    'NONE'),
('cust',  'pbkdf2$120000$ELpQ28Fri3XYYueO+wYChg==$dUEKj54QmkjRwm4tAK1VappLHApXqmP+zmrWiVh+RXU=',  'Göktuğ', 'Ateş',   'CUSTOMER', 'NONE'),
('sell',  'pbkdf2$120000$agrwZ12EIVeyZYjFRvwo6g==$2dj1LlvPtzFD7zFiHtKAxUd0zy2PvFzOkJXjbM4KqT0=',  'Çağla',  'Şahin',  'SELLER',   'APPROVED');

SET @seller = (SELECT user_id FROM users WHERE username = 'sell');

INSERT INTO products (name, category, price, item_condition, vat_rate, stock, seller_id) VALUES
-- Home and Furniture
('Oak Coffee Table',        'HOME_FURNITURE',    1899.90, 'NEW',         20, 12, @seller),
('3-Seater Fabric Sofa',    'HOME_FURNITURE',    8499.00, 'NEW',         20,  5, @seller),
('Wooden Bookshelf',        'HOME_FURNITURE',    2299.50, 'NEW',         20,  9, @seller),
('Memory Foam Pillow',      'HOME_FURNITURE',     349.90, 'NEW',         10, 40, @seller),
('Double Bed Linen Set',    'HOME_FURNITURE',     699.00, 'NEW',         10, 25, @seller),
('Floor Lamp',              'HOME_FURNITURE',     549.00, 'NEW',         20, 18, @seller),
('Dining Chair (Set of 4)', 'HOME_FURNITURE',    3199.00, 'NEW',         20,  7, @seller),
('Wall Mirror 60x90',       'HOME_FURNITURE',     899.90, 'NEW',         20, 14, @seller),
('Vintage Armchair',        'HOME_FURNITURE',    1750.00, 'SECOND_HAND', 20,  1, @seller),
('Shoe Cabinet',            'HOME_FURNITURE',    1299.00, 'NEW',         20, 11, @seller),
('Wool Carpet 160x230',     'HOME_FURNITURE',    2599.00, 'NEW',         10,  6, @seller),
('Kitchen Storage Jars',    'HOME_FURNITURE',     239.90, 'NEW',         10, 60, @seller),
('Used Writing Desk',       'HOME_FURNITURE',     950.00, 'SECOND_HAND', 20,  2, @seller),
('Blackout Curtain Pair',   'HOME_FURNITURE',     779.00, 'NEW',         10, 22, @seller),
('Bedside Table',           'HOME_FURNITURE',     849.00, 'NEW',         20, 16, @seller),
-- Stationery and Office
('A4 Copy Paper (500 sheets)', 'STATIONERY_OFFICE',  189.90, 'NEW',         10, 120, @seller),
('Ballpoint Pen Pack (20)',    'STATIONERY_OFFICE',   79.90, 'NEW',         10, 200, @seller),
('Spiral Notebook A5',         'STATIONERY_OFFICE',   45.00, 'NEW',         10, 150, @seller),
('Ergonomic Office Chair',     'STATIONERY_OFFICE', 3499.00, 'NEW',         20,   8, @seller),
('Desk Organizer',             'STATIONERY_OFFICE',  199.50, 'NEW',         20,  35, @seller),
('Stapler with Staples',       'STATIONERY_OFFICE',   89.00, 'NEW',         20,  70, @seller),
('Highlighter Set (6 colors)', 'STATIONERY_OFFICE',   64.90, 'NEW',         10,  90, @seller),
('Whiteboard 60x90',           'STATIONERY_OFFICE',  459.00, 'NEW',         20,  15, @seller),
('Used Filing Cabinet',        'STATIONERY_OFFICE',  600.00, 'SECOND_HAND', 20,   2, @seller),
('Desk Calculator',            'STATIONERY_OFFICE',  129.90, 'NEW',         20,  45, @seller),
('Ring Binder Pack (5)',       'STATIONERY_OFFICE',  149.00, 'NEW',         10,  55, @seller),
('Sticky Notes Pack (12)',     'STATIONERY_OFFICE',   59.90, 'NEW',         10, 130, @seller),
('Fountain Pen',               'STATIONERY_OFFICE',  329.00, 'NEW',         20,  20, @seller),
('Paper Shredder',             'STATIONERY_OFFICE', 1899.00, 'NEW',         20,   6, @seller),
('Laminator A4',               'STATIONERY_OFFICE',  749.00, 'NEW',         20,  10, @seller),
-- Electronics
('Wireless Mouse',            'ELECTRONICS',   299.00, 'NEW',         20,  50, @seller),
('Mechanical Keyboard',       'ELECTRONICS',  1499.00, 'NEW',         20,  25, @seller),
('27" Full HD Monitor',       'ELECTRONICS',  5499.00, 'NEW',         20,  12, @seller),
('Bluetooth Headphones',      'ELECTRONICS',  1299.90, 'NEW',         20,  30, @seller),
('USB-C Charger 65W',         'ELECTRONICS',   449.00, 'NEW',         20,  80, @seller),
('Portable Power Bank 20000', 'ELECTRONICS',   699.00, 'NEW',         20,  40, @seller),
('Webcam 1080p',              'ELECTRONICS',   799.00, 'NEW',         20,  22, @seller),
('Used Laptop 15"',           'ELECTRONICS',  9500.00, 'SECOND_HAND', 20,   1, @seller),
('Smart Speaker',             'ELECTRONICS',  1199.00, 'NEW',         20,  18, @seller),
('External SSD 1TB',          'ELECTRONICS',  2399.00, 'NEW',         20,  20, @seller),
('Wi-Fi Router AX1800',       'ELECTRONICS',  1349.00, 'NEW',         20,  14, @seller),
('Tablet 10"',                'ELECTRONICS',  6999.00, 'NEW',         20,   9, @seller),
('Used Smartphone',           'ELECTRONICS',  4200.00, 'SECOND_HAND', 20,   3, @seller),
('HDMI Cable 2m',             'ELECTRONICS',   119.90, 'NEW',         20, 100, @seller),
('Gaming Mouse Pad XL',       'ELECTRONICS',   249.00, 'NEW',         20,  60, @seller);
