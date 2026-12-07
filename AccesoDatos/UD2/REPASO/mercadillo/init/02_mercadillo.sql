-- Modelo 02: una sola base para las partes A y B.
SET NAMES utf8mb4;
CREATE DATABASE IF NOT EXISTS navidad_modelo_02
 CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
USE navidad_modelo_02;

CREATE TABLE IF NOT EXISTS puesto (
 id INT AUTO_INCREMENT PRIMARY KEY, nombre VARCHAR(90) NOT NULL UNIQUE, zona VARCHAR(60) NOT NULL,
 responsable VARCHAR(90) NOT NULL DEFAULT '', numero INT NOT NULL DEFAULT 0,
 horario VARCHAR(50) NOT NULL DEFAULT '10:00-20:00', admite_tarjeta BOOLEAN NOT NULL DEFAULT TRUE
) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS articulo (
 id INT AUTO_INCREMENT PRIMARY KEY, nombre VARCHAR(90) NOT NULL,
 precio DECIMAL(10,2) NOT NULL CHECK (precio > 0), disponible BOOLEAN NOT NULL DEFAULT TRUE,
 puesto_id INT NOT NULL, descripcion VARCHAR(200) NOT NULL DEFAULT '',
 material VARCHAR(60) NOT NULL DEFAULT '', referencia VARCHAR(40) UNIQUE DEFAULT NULL,
 FOREIGN KEY (puesto_id) REFERENCES puesto(id) ON DELETE RESTRICT
) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS taller (
 id INT AUTO_INCREMENT PRIMARY KEY, nombre VARCHAR(90) NOT NULL UNIQUE,
 plazas_libres INT NOT NULL CHECK (plazas_libres >= 0), puesto_id INT DEFAULT NULL,
 monitor VARCHAR(90) NOT NULL DEFAULT 'Pendiente', fecha DATE DEFAULT NULL,
 duracion_min INT NOT NULL DEFAULT 60, precio DECIMAL(10,2) NOT NULL DEFAULT 0,
 FOREIGN KEY (puesto_id) REFERENCES puesto(id) ON DELETE RESTRICT
) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS participante (
 id INT AUTO_INCREMENT PRIMARY KEY, nombre VARCHAR(90) NOT NULL,
 edad INT NOT NULL DEFAULT 18, email VARCHAR(120) UNIQUE DEFAULT NULL,
 localidad VARCHAR(80) NOT NULL DEFAULT '', autorizado BOOLEAN NOT NULL DEFAULT TRUE
) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS reserva (
 id INT AUTO_INCREMENT PRIMARY KEY, taller_id INT NOT NULL, participante_id INT NOT NULL,
 fecha TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, canal VARCHAR(20) NOT NULL DEFAULT 'WEB',
 observaciones VARCHAR(180) NOT NULL DEFAULT '', confirmada BOOLEAN NOT NULL DEFAULT TRUE,
 UNIQUE (taller_id,participante_id),
 FOREIGN KEY (taller_id) REFERENCES taller(id) ON DELETE RESTRICT,
 FOREIGN KEY (participante_id) REFERENCES participante(id) ON DELETE RESTRICT
) ENGINE=InnoDB;

INSERT INTO puesto (id,nombre,zona,responsable,numero,horario,admite_tarjeta) VALUES
 (1,'Dulces del Norte','Centro','Pablo',1,'10:00-21:00',TRUE),
 (2,'Artesanía de Navidad','Centro','Sara',2,'10:00-21:00',TRUE),
 (3,'Luces y estrellas','Norte','Marcos',3,'10:00-21:00',FALSE),
 (4,'El Rincón del Belén','Sur','Beatriz',4,'10:00-21:00',TRUE),
 (5,'Cacao y Canela','Centro','Daniel',5,'10:00-21:00',TRUE),
 (6,'Regalos del Bosque','Norte','Elena',6,'10:00-21:00',FALSE),
 (7,'Cerámica de Reyes','Sur','Julia',7,'10:00-21:00',TRUE),
 (8,'La Casa del Reno','Este','Álvaro',8,'10:00-21:00',TRUE)
 ON DUPLICATE KEY UPDATE id=id;

INSERT INTO articulo (id,nombre,precio,disponible,puesto_id,descripcion,material,referencia) VALUES
 (1,'Turrón',8,TRUE,1,'Producto navideño: Turrón','Cerámica','ART-001'),
 (2,'Polvorones',5.50,TRUE,1,'Producto navideño: Polvorones','Textil','ART-002'),
 (3,'Figura de belén',18,TRUE,2,'Producto navideño: Figura de belén','Papel','ART-003'),
 (4,'Corona',12,FALSE,2,'Producto navideño: Corona','Alimentación','ART-004'),
 (5,'Guirnalda',9,TRUE,3,'Producto navideño: Guirnalda','Madera','ART-005'),
 (6,'Mazapán',6,TRUE,1,'Producto navideño: Mazapán','Cerámica','ART-006'),
 (7,'Estrella de madera',8,TRUE,2,'Producto navideño: Estrella de madera','Textil','ART-007'),
 (8,'Adorno de fieltro',4,FALSE,2,'Producto navideño: Adorno de fieltro','Papel','ART-008'),
 (9,'Farolillo',15,TRUE,3,'Producto navideño: Farolillo','Alimentación','ART-009'),
 (10,'Pesebre',25,TRUE,4,'Producto navideño: Pesebre','Madera','ART-010'),
 (11,'Pastor de cerámica',10,TRUE,4,'Producto navideño: Pastor de cerámica','Cerámica','ART-011'),
 (12,'Chocolate caliente',3,TRUE,5,'Producto navideño: Chocolate caliente','Textil','ART-012'),
 (13,'Galletas de jengibre',5.50,TRUE,5,'Producto navideño: Galletas de jengibre','Papel','ART-013'),
 (14,'Caja de bombones',14,TRUE,5,'Producto navideño: Caja de bombones','Alimentación','ART-014'),
 (15,'Reno de madera',11,TRUE,6,'Producto navideño: Reno de madera','Madera','ART-015'),
 (16,'Vela aromática',7,TRUE,6,'Producto navideño: Vela aromática','Cerámica','ART-016'),
 (17,'Taza navideña',9,TRUE,7,'Producto navideño: Taza navideña','Textil','ART-017'),
 (18,'Plato de Reyes',19,TRUE,7,'Producto navideño: Plato de Reyes','Papel','ART-018'),
 (19,'Calcetín bordado',8,TRUE,8,'Producto navideño: Calcetín bordado','Alimentación','ART-019'),
 (20,'Campana dorada',6,FALSE,8,'Producto navideño: Campana dorada','Madera','ART-020'),
 (21,'Bola de cristal',10,TRUE,2,'Producto navideño: Bola de cristal','Cerámica','ART-021'),
 (22,'Miel especiada',12,TRUE,1,'Producto navideño: Miel especiada','Textil','ART-022'),
 (23,'Estrella de papel',4,TRUE,3,'Producto navideño: Estrella de papel','Papel','ART-023'),
 (24,'Muñeco artesanal',20,TRUE,8,'Producto navideño: Muñeco artesanal','Alimentación','ART-024')
 ON DUPLICATE KEY UPDATE id=id;

INSERT INTO taller (id,nombre,plazas_libres,puesto_id,monitor,fecha,duracion_min,precio) VALUES
 (1,'Galletas de Navidad',3,5,'Luis','2026-12-11',60,3),
 (2,'Adornos de madera',4,2,'Lucía','2026-12-12',75,6),
 (3,'Cartas a los Reyes',0,8,'Pablo','2026-12-13',45,9),
 (4,'Pintura de estrellas',6,3,'Sara','2026-12-14',60,0),
 (5,'Belén de arcilla',5,4,'Marcos','2026-12-15',75,3),
 (6,'Decoración de velas',7,6,'Beatriz','2026-12-16',45,6),
 (7,'Tazas de cerámica',2,7,'Daniel','2026-12-17',60,9),
 (8,'Dulces tradicionales',8,1,'Elena','2026-12-18',75,0),
 (9,'Tarjetas navideñas',5,8,'Julia','2026-12-19',45,3),
 (10,'Coronas de invierno',9,2,'Álvaro','2026-12-20',60,6)
 ON DUPLICATE KEY UPDATE id=id;

INSERT INTO participante (id,nombre,edad,email,localidad,autorizado) VALUES
 (1,'Lucía',9,'participante1@example.test','Armilla',TRUE),
 (2,'Pablo',10,'participante2@example.test','Ogíjares',TRUE),
 (3,'Sara',11,'participante3@example.test','Granada',TRUE),
 (4,'Ana',12,'participante4@example.test','Armilla',TRUE),
 (5,'Luis',13,'participante5@example.test','Ogíjares',TRUE),
 (6,'Marcos',14,'participante6@example.test','Granada',TRUE),
 (7,'Beatriz',15,'participante7@example.test','Armilla',TRUE),
 (8,'Daniel',16,'participante8@example.test','Ogíjares',TRUE),
 (9,'Elena',17,'participante9@example.test','Granada',TRUE),
 (10,'Julia',18,'participante10@example.test','Armilla',TRUE),
 (11,'Álvaro',19,'participante11@example.test','Ogíjares',TRUE),
 (12,'Carmen',20,'participante12@example.test','Granada',TRUE)
 ON DUPLICATE KEY UPDATE id=id;

INSERT INTO reserva (id,taller_id,participante_id,fecha,canal,observaciones,confirmada) VALUES
 (1,1,1,'2026-12-01 09:01:00','PUESTO','',TRUE),
 (2,2,1,'2026-12-01 09:02:00','WEB','',TRUE),
 (3,1,2,'2026-12-01 09:03:00','PUESTO','',TRUE),
 (4,3,3,'2026-12-01 09:04:00','WEB','',TRUE),
 (5,3,4,'2026-12-01 09:05:00','PUESTO','',TRUE),
 (6,3,5,'2026-12-01 09:06:00','WEB','',TRUE),
 (7,4,6,'2026-12-01 09:07:00','PUESTO','',TRUE),
 (8,4,7,'2026-12-01 09:08:00','WEB','',TRUE),
 (9,5,8,'2026-12-01 09:09:00','PUESTO','',TRUE),
 (10,5,9,'2026-12-01 09:10:00','WEB','',TRUE),
 (11,6,10,'2026-12-01 09:11:00','PUESTO','',TRUE),
 (12,6,11,'2026-12-01 09:12:00','WEB','',TRUE),
 (13,7,12,'2026-12-01 09:13:00','PUESTO','',TRUE),
 (14,7,3,'2026-12-01 09:14:00','WEB','',TRUE),
 (15,8,4,'2026-12-01 09:15:00','PUESTO','',TRUE),
 (16,8,5,'2026-12-01 09:16:00','WEB','',TRUE),
 (17,9,6,'2026-12-01 09:17:00','PUESTO','',TRUE),
 (18,9,7,'2026-12-01 09:18:00','WEB','',TRUE),
 (19,10,8,'2026-12-01 09:19:00','PUESTO','',TRUE),
 (20,10,9,'2026-12-01 09:20:00','WEB','',TRUE)
 ON DUPLICATE KEY UPDATE id=id;

GRANT ALL PRIVILEGES ON navidad_modelo_02.* TO 'ad_user'@'%';
