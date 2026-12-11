
CREATE TABLE users (
                       id BIGINT AUTO_INCREMENT PRIMARY KEY,
                       name VARCHAR(100) NOT NULL,
                       email VARCHAR(150) NOT NULL UNIQUE,
                       password VARCHAR(255) NOT NULL,
                       role VARCHAR(20) NOT NULL,
                       created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6)
);

CREATE TABLE cities (
                        id BIGINT AUTO_INCREMENT PRIMARY KEY,
                        name VARCHAR(100) NOT NULL UNIQUE
);

CREATE TABLE amenities (
                           id BIGINT AUTO_INCREMENT PRIMARY KEY,
                           name VARCHAR(100) NOT NULL UNIQUE
);

CREATE TABLE listings (
                          id BIGINT AUTO_INCREMENT PRIMARY KEY,
                          title VARCHAR(200) NOT NULL,
                          description TEXT,
                          city_id BIGINT NOT NULL,
                          agent_id BIGINT NOT NULL,
                          asking_price DECIMAL(15,2) NOT NULL,
                          status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
                          version BIGINT NOT NULL DEFAULT 0,
                          created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),

                          CONSTRAINT fk_listing_city
                              FOREIGN KEY (city_id) REFERENCES cities(id),

                          CONSTRAINT fk_listing_agent
                              FOREIGN KEY (agent_id) REFERENCES users(id),

                          INDEX idx_listing_city (city_id),
                          INDEX idx_listing_price (asking_price),
                          INDEX idx_listing_status (status)
);

CREATE TABLE listing_amenities (
                                   listing_id BIGINT NOT NULL,
                                   amenity_id BIGINT NOT NULL,

                                   PRIMARY KEY (listing_id, amenity_id),

                                   CONSTRAINT fk_la_listing
                                       FOREIGN KEY (listing_id) REFERENCES listings(id),

                                   CONSTRAINT fk_la_amenity
                                       FOREIGN KEY (amenity_id) REFERENCES amenities(id)
);

CREATE TABLE offers (
                        id BIGINT AUTO_INCREMENT PRIMARY KEY,
                        listing_id BIGINT NOT NULL,
                        buyer_id BIGINT NOT NULL,
                        offer_amount DECIMAL(15,2) NOT NULL,
                        status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
                        created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),

                        CONSTRAINT fk_offer_listing
                            FOREIGN KEY (listing_id) REFERENCES listings(id),

                        CONSTRAINT fk_offer_buyer
                            FOREIGN KEY (buyer_id) REFERENCES users(id),

                        INDEX idx_offer_listing (listing_id),
                        INDEX idx_offer_status (status)
);
