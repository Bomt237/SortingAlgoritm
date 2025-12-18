-- Script d'initialisation de la base de données
CREATE DATABASE IF NOT EXISTS product_db;
USE product_db;

-- Création de la table products
CREATE TABLE IF NOT EXISTS products (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(255) NOT NULL,
    description TEXT,
    price DECIMAL(10,2) NOT NULL,
    quantity INT DEFAULT 0,
    category VARCHAR(100),
    date_created TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    date_modified TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_category (category),
    INDEX idx_price (price),
    INDEX idx_date_created (date_created)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Insertion de données de test
INSERT INTO products (nom, description, price, quantity, category) VALUES
('Ordinateur Portable', 'PC portable 16Go RAM, SSD 512Go', 999.99, 10, 'Informatique'),
('Smartphone', 'Smartphone 128Go, écran 6.5 pouces', 699.99, 25, 'Téléphonie'),
('Casque Audio', 'Casque sans fil avec réduction de bruit', 199.99, 30, 'Audio'),
('Tablette', 'Tablette 10 pouces 64Go', 349.99, 15, 'Informatique');

-- Création d'un utilisateur dédié (optionnel)
CREATE USER IF NOT EXISTS 'product_user'@'%' IDENTIFIED BY 'product_password';
GRANT ALL PRIVILEGES ON product_db.* TO 'product_user'@'%';
FLUSH PRIVILEGES;