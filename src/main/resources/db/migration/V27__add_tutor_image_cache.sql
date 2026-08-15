-- TutorImageCache.java: caches a resolved image against the normalized
-- imageQuery text that produced it, so repeat requests for the same visual
-- skip the Wikimedia Commons round-trip.
CREATE TABLE tutor_image_cache (
    query_key VARCHAR(300) NOT NULL,
    image_url VARCHAR(1000) NOT NULL,
    alt VARCHAR(500),
    attribution_url VARCHAR(1000),
    cached_at DATETIME(6) NOT NULL,
    PRIMARY KEY (query_key)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;