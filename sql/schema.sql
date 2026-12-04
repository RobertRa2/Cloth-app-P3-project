-- Relational SQL Schema for Virtual Wardrobe & Avatar Outfit Matcher
-- Compatible with MySQL 8+ and H2 (MODE=MySQL)

CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password_hash VARCHAR(128) NOT NULL,
    role VARCHAR(20) NOT NULL,
    email VARCHAR(100) NOT NULL,
    created_at VARCHAR(40) NOT NULL
);

CREATE TABLE IF NOT EXISTS avatars (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL UNIQUE,
    avatar_name VARCHAR(60) NOT NULL,
    skin_tone VARCHAR(30) NOT NULL,
    body_type VARCHAR(30) NOT NULL,
    height_cm INT NOT NULL,
    CONSTRAINT fk_avatars_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS clothing_items (
    id VARCHAR(30) PRIMARY KEY,
    user_id BIGINT NOT NULL,
    name VARCHAR(80) NOT NULL,
    category VARCHAR(30) NOT NULL,
    color VARCHAR(40) NOT NULL,
    style VARCHAR(40) NOT NULL,
    season VARCHAR(40) NOT NULL,
    image_path VARCHAR(255) NOT NULL,
    CONSTRAINT fk_items_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS outfits (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    name VARCHAR(80) NOT NULL,
    occasion VARCHAR(40) NOT NULL,
    is_favorite BOOLEAN NOT NULL,
    harmony_score INT NOT NULL,
    CONSTRAINT uq_user_outfit UNIQUE (user_id, name),
    CONSTRAINT fk_outfits_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS outfit_items (
    outfit_id BIGINT NOT NULL,
    category VARCHAR(30) NOT NULL,
    item_id VARCHAR(30) NOT NULL,
    PRIMARY KEY (outfit_id, category),
    CONSTRAINT fk_oi_outfit FOREIGN KEY (outfit_id) REFERENCES outfits(id) ON DELETE CASCADE,
    CONSTRAINT fk_oi_item FOREIGN KEY (item_id) REFERENCES clothing_items(id) ON DELETE CASCADE
);
