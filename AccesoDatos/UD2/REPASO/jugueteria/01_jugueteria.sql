-- Modelo 01: una sola base para las partes A y B.
SET NAMES utf8mb4;
CREATE DATABASE IF NOT EXISTS navidad_modelo_01
 CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
USE navidad_modelo_01;

CREATE TABLE IF NOT EXISTS categoria (
 id INT AUTO_INCREMENT PRIMARY KEY, nombre VARCHAR(80) NOT NULL UNIQUE,
 descripcion VARCHAR(180) NOT NULL DEFAULT '', edad_recomendada INT NOT NULL DEFAULT 3,
 activa BOOLEAN NOT NULL DEFAULT TRUE, ubicacion VARCHAR(60) NOT NULL DEFAULT 'General'
) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS producto (
 id INT AUTO_INCREMENT PRIMARY KEY, nombre VARCHAR(90) NOT NULL UNIQUE,
 precio DECIMAL(10,2) NOT NULL CHECK (precio > 0), stock INT NOT NULL CHECK (stock >= 0),
 categoria_id INT NOT NULL, referencia VARCHAR(40) UNIQUE DEFAULT NULL,
 marca VARCHAR(80) NOT NULL DEFAULT 'Sin marca', edad_minima INT NOT NULL DEFAULT 3,
 descripcion VARCHAR(200) NOT NULL DEFAULT '', destacado BOOLEAN NOT NULL DEFAULT FALSE,
 FOREIGN KEY (categoria_id) REFERENCES categoria(id) ON DELETE RESTRICT
) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS cliente (
 id INT AUTO_INCREMENT PRIMARY KEY, nombre VARCHAR(90) NOT NULL,
 ciudad VARCHAR(80) NOT NULL DEFAULT '', email VARCHAR(120) UNIQUE DEFAULT NULL,
 fecha_alta DATE DEFAULT NULL, socio BOOLEAN NOT NULL DEFAULT FALSE
) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS pedido (
 id INT AUTO_INCREMENT PRIMARY KEY, cliente_id INT NOT NULL, producto_id INT NOT NULL,
 cantidad INT NOT NULL CHECK (cantidad > 0), importe DECIMAL(12,2) NOT NULL CHECK (importe > 0),
 fecha TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, estado VARCHAR(20) NOT NULL DEFAULT 'PENDIENTE',
 canal VARCHAR(20) NOT NULL DEFAULT 'TIENDA', envolver BOOLEAN NOT NULL DEFAULT FALSE,
 FOREIGN KEY (cliente_id) REFERENCES cliente(id) ON DELETE RESTRICT,
 FOREIGN KEY (producto_id) REFERENCES producto(id) ON DELETE RESTRICT
) ENGINE=InnoDB;

INSERT INTO categoria (id,nombre,descripcion,edad_recomendada,activa,ubicacion) VALUES
 (1,'Construcción','Colección Construcción',4,TRUE,'Estantería 1'),
 (2,'Peluches','Colección Peluches',5,TRUE,'Estantería 2'),
 (3,'Puzzles','Colección Puzzles',6,TRUE,'Estantería 3'),
 (4,'Juegos de mesa','Colección Juegos de mesa',7,TRUE,'Estantería 4'),
 (5,'Educativos','Colección Educativos',3,TRUE,'Estantería 5'),
 (6,'Vehículos','Colección Vehículos',4,TRUE,'Estantería 6'),
 (7,'Coleccionables','Colección Coleccionables',5,TRUE,'Estantería 7')
 ON DUPLICATE KEY UPDATE id=id;

INSERT INTO producto (id,nombre,precio,stock,categoria_id,referencia,marca,edad_minima,descripcion,destacado) VALUES
 (1,'Tren de madera',25.00,10,1,'JUG-001','Estrella',4,'Artículo de la colección Construcción',TRUE),
 (2,'Castillo',39.90,4,1,'JUG-002','Norte',5,'Artículo de la colección Construcción',TRUE),
 (3,'Reno de peluche',15.00,7,2,'JUG-003','Bosque',6,'Artículo de la colección Peluches',TRUE),
 (4,'Oso polar',18.00,0,2,'JUG-004','Estrella',7,'Artículo de la colección Peluches',TRUE),
 (5,'Bloques de colores',22.00,12,1,'JUG-005','Norte',8,'Artículo de la colección Construcción',FALSE),
 (6,'Granja de madera',32.50,6,1,'JUG-006','Bosque',9,'Artículo de la colección Construcción',TRUE),
 (7,'Robot de piezas',29.95,8,1,'JUG-007','Estrella',3,'Artículo de la colección Construcción',TRUE),
 (8,'Pingüino de peluche',15.00,9,2,'JUG-008','Norte',4,'Artículo de la colección Peluches',TRUE),
 (9,'Zorro ártico',19.50,3,2,'JUG-009','Bosque',5,'Artículo de la colección Peluches',TRUE),
 (10,'Muñeco de nieve',12.50,16,2,'JUG-010','Estrella',6,'Artículo de la colección Peluches',FALSE),
 (11,'Ajedrez magnético',24.00,8,4,'JUG-011','Norte',7,'Artículo de la colección Juegos de mesa',TRUE),
 (12,'Dominó navideño',9.90,12,4,'JUG-012','Bosque',8,'Artículo de la colección Juegos de mesa',TRUE),
 (13,'Lotería de Reyes',18.00,4,4,'JUG-013','Estrella',9,'Artículo de la colección Juegos de mesa',TRUE),
 (14,'Juego de memoria',13.50,7,4,'JUG-014','Norte',3,'Artículo de la colección Juegos de mesa',TRUE),
 (15,'Laboratorio de cristales',26.00,8,5,'JUG-015','Bosque',4,'Artículo de la colección Educativos',FALSE),
 (16,'Microscopio infantil',49.90,3,5,'JUG-016','Estrella',5,'Artículo de la colección Educativos',TRUE),
 (17,'Kit de planetas',23.00,5,5,'JUG-017','Norte',6,'Artículo de la colección Educativos',TRUE),
 (18,'Letras imantadas',8.50,20,5,'JUG-018','Bosque',7,'Artículo de la colección Educativos',TRUE),
 (19,'Camión de bomberos',21.00,6,6,'JUG-019','Estrella',8,'Artículo de la colección Vehículos',TRUE),
 (20,'Coche de carreras',14.00,15,6,'JUG-020','Norte',9,'Artículo de la colección Vehículos',FALSE),
 (21,'Autobús de madera',27.00,4,6,'JUG-021','Bosque',3,'Artículo de la colección Vehículos',TRUE),
 (22,'Helicóptero',34.90,0,6,'JUG-022','Estrella',4,'Artículo de la colección Vehículos',TRUE),
 (23,'Figura de Melchor',11.00,8,7,'JUG-023','Norte',5,'Artículo de la colección Coleccionables',TRUE),
 (24,'Figura de Gaspar',11.00,8,7,'JUG-024','Bosque',6,'Artículo de la colección Coleccionables',TRUE)
 ON DUPLICATE KEY UPDATE id=id;

INSERT INTO cliente (id,nombre,ciudad,email,fecha_alta,socio) VALUES
 (1,'Ana','Armilla','cliente1@example.test','2026-11-11',FALSE),
 (2,'Luis','Maracena','cliente2@example.test','2026-11-12',FALSE),
 (3,'Lucía','Alhendín','cliente3@example.test','2026-11-13',TRUE),
 (4,'Pablo','Granada','cliente4@example.test','2026-11-14',FALSE),
 (5,'Sara','Armilla','cliente5@example.test','2026-11-15',FALSE),
 (6,'Marcos','Maracena','cliente6@example.test','2026-11-16',TRUE),
 (7,'Beatriz','Alhendín','cliente7@example.test','2026-11-17',FALSE),
 (8,'Daniel','Granada','cliente8@example.test','2026-11-18',FALSE),
 (9,'Elena','Armilla','cliente9@example.test','2026-11-19',TRUE),
 (10,'Julia','Maracena','cliente10@example.test','2026-11-20',FALSE),
 (11,'Álvaro','Alhendín','cliente11@example.test','2026-11-21',FALSE),
 (12,'Carmen','Granada','cliente12@example.test','2026-11-22',TRUE)
 ON DUPLICATE KEY UPDATE id=id;

INSERT INTO pedido (id,cliente_id,producto_id,cantidad,importe,fecha,estado,canal,envolver) VALUES
 (1,7,5,2,44.00,'2026-12-02 10:01:00','ENTREGADO','WEB',FALSE),
 (2,12,8,3,45.00,'2026-12-01 10:02:00','PENDIENTE','TIENDA',FALSE),
 (3,6,11,1,24.00,'2026-12-02 10:03:00','PAGADO','WEB',FALSE),
 (4,11,14,2,27.00,'2026-12-01 10:04:00','ENTREGADO','TIENDA',TRUE),
 (5,5,17,3,69.00,'2026-12-02 10:05:00','PENDIENTE','WEB',FALSE),
 (6,10,20,1,14.00,'2026-12-01 10:06:00','PAGADO','TIENDA',FALSE),
 (7,4,23,2,22.00,'2026-12-02 10:07:00','ENTREGADO','WEB',FALSE),
 (8,9,3,3,45.00,'2026-12-01 10:08:00','PENDIENTE','TIENDA',TRUE),
 (9,3,6,1,32.50,'2026-12-02 10:09:00','PAGADO','WEB',FALSE),
 (10,8,9,2,39.00,'2026-12-01 10:10:00','ENTREGADO','TIENDA',FALSE),
 (11,2,12,3,29.70,'2026-12-02 10:11:00','PENDIENTE','WEB',FALSE),
 (12,7,15,1,26.00,'2026-12-01 10:12:00','PAGADO','TIENDA',TRUE),
 (13,12,18,2,17.00,'2026-12-02 10:13:00','ENTREGADO','WEB',FALSE),
 (14,6,21,3,81.00,'2026-12-01 10:14:00','PENDIENTE','TIENDA',FALSE),
 (15,11,24,1,11.00,'2026-12-02 10:15:00','PAGADO','WEB',FALSE),
 (16,5,4,2,36.00,'2026-12-01 10:16:00','ENTREGADO','TIENDA',TRUE),
 (17,10,7,3,89.85,'2026-12-02 10:17:00','PENDIENTE','WEB',FALSE),
 (18,4,10,1,12.50,'2026-12-01 10:18:00','PAGADO','TIENDA',FALSE),
 (19,9,13,2,36.00,'2026-12-02 10:19:00','ENTREGADO','WEB',FALSE),
 (20,3,16,3,149.70,'2026-12-01 10:20:00','PENDIENTE','TIENDA',TRUE)
 ON DUPLICATE KEY UPDATE id=id;

GRANT ALL PRIVILEGES ON navidad_modelo_01.* TO 'ad_user'@'%';
