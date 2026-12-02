-- Ejecutar UNA sola vez en MySQL Workbench (abrir este archivo y pulsar el rayo ⚡).
CREATE DATABASE IF NOT EXISTS milsabores CHARACTER SET utf8mb4;
USE milsabores;

CREATE TABLE usuarios (
    id                   INT AUTO_INCREMENT PRIMARY KEY,
    nombre               VARCHAR(100) NOT NULL,
    email                VARCHAR(150) NOT NULL UNIQUE,
    password             VARCHAR(100) NOT NULL,          -- guardada cifrada (BCrypt)
    fecha_nacimiento     DATE         NOT NULL,
    rol                  VARCHAR(10)  NOT NULL DEFAULT 'CLIENTE',   -- ADMIN o CLIENTE
    descuento_porcentaje INT          NOT NULL DEFAULT 0,           -- 10 si usó el código FELICES50
    torta_cumpleanos     BOOLEAN      NOT NULL DEFAULT FALSE        -- TRUE si el correo es @duocuc.cl
);

CREATE TABLE productos (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    nombre      VARCHAR(120) NOT NULL,
    descripcion VARCHAR(500),
    precio      INT NOT NULL,                             -- pesos chilenos
    imagen      VARCHAR(150)                              -- nombre del archivo en la carpeta img/ del frontend
);

INSERT INTO productos (nombre, descripcion, precio, imagen) VALUES
('Torta Cuadrada de Chocolate', 'Deliciosa torta de chocolate con capas de ganache y un toque de avellanas.', 45000, 'Torta_Cuadrada_Chocolate.webp'),
('Torta Cuadrada de Frutas', 'Una mezcla de frutas frescas y crema chantilly sobre un suave bizcocho de vainilla.', 50000, 'Torta_Cuadrada_Frutas.webp'),
('Torta Circular de Vainilla', 'Bizcocho de vainilla clásico relleno con crema pastelera y glaseado dulce.', 40000, 'Torta_Circular_Vainilla.webp'),
('Torta Circular de Manjar', 'Torta tradicional chilena con manjar y nueces, un deleite dulce y clásico.', 42000, 'Torta_Circular_Manjar.webp'),
('Mousse de Chocolate', 'Postre individual cremoso y suave, hecho con chocolate de alta calidad.', 5000, 'Mousse_Chocolate.webp'),
('Tiramisú Clásico', 'Postre italiano individual con capas de café, mascarpone y cacao.', 5500, 'Tiramisu_Clasico.webp'),
('Torta Sin Azúcar de Naranja', 'Torta ligera y deliciosa, endulzada naturalmente, ideal para cuidarse.', 48000, 'Torta_Naranja_Sin_Azucar.webp'),
('Tarta de Santiago', 'Tradicional tarta española hecha con almendras, azúcar y huevos.', 32000, 'Tarta_De_Santiago.webp'),
('Torta Vegana de Chocolate', 'Torta de chocolate húmeda y deliciosa, hecha sin productos de origen animal.', 50000, 'Torta_Vegana_Chocolate.webp');
