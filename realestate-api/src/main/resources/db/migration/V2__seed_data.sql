-- 1. Sample users
-- Accounts are not login-ready until BCrypt passwords
-- are configured during authentication implementation.

INSERT INTO users (id, name, email, password, role)
VALUES
    (1, 'Rahul Sharma', 'rahul@example.com', 'DISABLED', 'AGENT'),
    (2, 'Priya Reddy', 'priya@example.com', 'DISABLED', 'AGENT'),
    (3, 'Amit Kumar', 'amit@example.com', 'DISABLED', 'BUYER'),
    (4, 'Sneha Singh', 'sneha@example.com', 'DISABLED', 'BUYER'),
    (5, 'Vikram Patel', 'vikram@example.com', 'DISABLED', 'BUYER');


-- 2. Cities

INSERT INTO cities (id, name)
VALUES
    (1, 'Hyderabad'),
    (2, 'Bangalore'),
    (3, 'Mumbai'),
    (4, 'Delhi'),
    (5, 'Pune');


-- 3. Amenities

INSERT INTO amenities (id, name)
VALUES
    (1, 'Parking'),
    (2, 'Swimming Pool'),
    (3, 'Gym'),
    (4, 'Security'),
    (5, 'Garden');


-- 4. Property listings

INSERT INTO listings
(id, title, description, city_id, agent_id, asking_price, status)
VALUES
    (1, 'Luxury 3 BHK Apartment',
     'Modern apartment with premium facilities',
     1, 1, 8500000.00, 'ACTIVE'),

    (2, 'Independent Villa',
     'Spacious villa with private garden',
     1, 1, 15000000.00, 'ACTIVE'),

    (3, 'Affordable 2 BHK Flat',
     'Budget-friendly residential apartment',
     1, 2, 4500000.00, 'ACTIVE'),

    (4, 'Premium Penthouse',
     'Luxury penthouse with city views',
     2, 2, 22000000.00, 'ACTIVE'),

    (5, 'Modern 2 BHK Apartment',
     'Apartment near IT parks',
     2, 1, 6500000.00, 'ACTIVE'),

    (6, 'Residential Villa',
     'Beautiful villa in a peaceful location',
     2, 2, 13500000.00, 'ACTIVE'),

    (7, 'Sea View Apartment',
     'Apartment overlooking the sea',
     3, 1, 25000000.00, 'ACTIVE'),

    (8, 'Luxury Studio Apartment',
     'Fully furnished studio apartment',
     3, 2, 9500000.00, 'ACTIVE'),

    (9, 'Premium 4 BHK Flat',
     'Spacious flat with modern interiors',
     3, 1, 32000000.00, 'SOLD'),

    (10, 'Family Apartment',
     'Residential apartment near schools',
     4, 2, 7500000.00, 'ACTIVE'),

    (11, 'Luxury Duplex House',
     'Duplex house with private parking',
     4, 1, 18000000.00, 'ACTIVE'),

    (12, 'Compact 1 BHK Flat',
     'Ideal apartment for professionals',
     4, 2, 3500000.00, 'INACTIVE'),

    (13, 'Modern Residential Apartment',
     'Well-connected residential property',
     5, 1, 5500000.00, 'ACTIVE'),

    (14, 'Premium Gated Community Villa',
     'Villa with premium community facilities',
     5, 2, 14500000.00, 'ACTIVE'),

    (15, 'Spacious 3 BHK Apartment',
     'Family apartment with garden views',
     5, 1, 8000000.00, 'ACTIVE');


-- 5. Listing and amenity relationships

INSERT INTO listing_amenities (listing_id, amenity_id)
VALUES
    (1, 1), (1, 2), (1, 3), (1, 4),
    (2, 1), (2, 4), (2, 5),
    (3, 1), (3, 4),
    (4, 1), (4, 2), (4, 3), (4, 4),
    (5, 1), (5, 3),
    (6, 1), (6, 5),
    (7, 1), (7, 2), (7, 4),
    (8, 3), (8, 4),
    (9, 1), (9, 2), (9, 3),
    (10, 1), (10, 5),
    (11, 1), (11, 4),
    (12, 4),
    (13, 1), (13, 3),
    (14, 1), (14, 2), (14, 4), (14, 5),
    (15, 1), (15, 5);


-- 6. Sample buyer offers

INSERT INTO offers
(id, listing_id, buyer_id, offer_amount, status)
VALUES
    (1, 1, 3, 8200000.00, 'PENDING'),
    (2, 2, 4, 14000000.00, 'PENDING'),
    (3, 5, 5, 6200000.00, 'REJECTED'),
    (4, 9, 3, 31500000.00, 'ACCEPTED'),
    (5, 13, 4, 5300000.00, 'PENDING');