-- Modelo 03: una sola base para las partes A y B.
SET NAMES utf8mb4;
CREATE DATABASE IF NOT EXISTS navidad_modelo_03
 CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
USE navidad_modelo_03;

CREATE TABLE IF NOT EXISTS almacen (
 id INT AUTO_INCREMENT PRIMARY KEY, nombre VARCHAR(90) NOT NULL UNIQUE,
 direccion VARCHAR(120) NOT NULL DEFAULT '', responsable VARCHAR(90) NOT NULL DEFAULT '',
 capacidad INT NOT NULL DEFAULT 1000, abierto BOOLEAN NOT NULL DEFAULT TRUE
) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS carroza (
 id INT AUTO_INCREMENT PRIMARY KEY, nombre VARCHAR(90) NOT NULL UNIQUE,
 almacen_id INT DEFAULT NULL, orden_salida INT NOT NULL DEFAULT 0,
 tematica VARCHAR(90) NOT NULL DEFAULT '', responsable VARCHAR(90) NOT NULL DEFAULT '',
 preparada BOOLEAN NOT NULL DEFAULT FALSE,
 FOREIGN KEY (almacen_id) REFERENCES almacen(id) ON DELETE RESTRICT
) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS voluntario (
 id INT AUTO_INCREMENT PRIMARY KEY, nombre VARCHAR(90) NOT NULL,
 turno VARCHAR(10) NOT NULL CHECK (turno IN ('MANANA','TARDE')), carroza_id INT NOT NULL,
 edad INT NOT NULL DEFAULT 18, telefono VARCHAR(20) NOT NULL DEFAULT '',
 tarea VARCHAR(80) NOT NULL DEFAULT 'Apoyo', acreditado BOOLEAN NOT NULL DEFAULT TRUE,
 FOREIGN KEY (carroza_id) REFERENCES carroza(id) ON DELETE RESTRICT
) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS regalo (
 id INT AUTO_INCREMENT PRIMARY KEY, nombre VARCHAR(90) NOT NULL UNIQUE,
 peso DECIMAL(8,2) NOT NULL CHECK (peso > 0), categoria VARCHAR(60) NOT NULL DEFAULT 'General',
 edad_minima INT NOT NULL DEFAULT 3, fragil BOOLEAN NOT NULL DEFAULT FALSE,
 referencia VARCHAR(40) UNIQUE DEFAULT NULL
) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS existencia (
 regalo_id INT NOT NULL, almacen_id INT NOT NULL, unidades INT NOT NULL CHECK (unidades >= 0),
 estanteria VARCHAR(30) NOT NULL DEFAULT 'General', lote VARCHAR(40) NOT NULL DEFAULT '',
 actualizado TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
 PRIMARY KEY (regalo_id,almacen_id),
 FOREIGN KEY (regalo_id) REFERENCES regalo(id) ON DELETE RESTRICT,
 FOREIGN KEY (almacen_id) REFERENCES almacen(id) ON DELETE RESTRICT
) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS traslado (
 id INT AUTO_INCREMENT PRIMARY KEY, regalo_id INT NOT NULL, origen_id INT NOT NULL, destino_id INT NOT NULL,
 unidades INT NOT NULL CHECK (unidades > 0), fecha TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
 motivo VARCHAR(100) NOT NULL DEFAULT 'Redistribución', responsable VARCHAR(90) NOT NULL DEFAULT 'Sin asignar',
 CHECK (origen_id <> destino_id),
 FOREIGN KEY (regalo_id) REFERENCES regalo(id) ON DELETE RESTRICT,
 FOREIGN KEY (origen_id) REFERENCES almacen(id) ON DELETE RESTRICT,
 FOREIGN KEY (destino_id) REFERENCES almacen(id) ON DELETE RESTRICT
) ENGINE=InnoDB;

INSERT INTO almacen (id,nombre,direccion,responsable,capacidad,abierto) VALUES
 (1,'Almacén Norte','Zona logística 1','Luis',600,TRUE),
 (2,'Almacén Sur','Zona logística 2','Lucía',700,TRUE),
 (3,'Almacén Este','Zona logística 3','Pablo',800,FALSE),
 (4,'Almacén Oeste','Zona logística 4','Sara',900,TRUE),
 (5,'Almacén Centro','Zona logística 5','Marcos',1000,TRUE),
 (6,'Almacén Municipal','Zona logística 6','Beatriz',1100,TRUE)
 ON DUPLICATE KEY UPDATE id=id;

INSERT INTO carroza (id,nombre,almacen_id,orden_salida,tematica,responsable,preparada) VALUES
 (1,'Melchor',1,1,'Melchor','Pablo',TRUE),
 (2,'Gaspar',2,2,'Gaspar','Sara',TRUE),
 (3,'Baltasar',3,3,'Baltasar','Marcos',FALSE),
 (4,'Estrella de Oriente',4,4,'Estrella de Oriente','Beatriz',TRUE),
 (5,'Caramelos',5,5,'Caramelos','Daniel',TRUE),
 (6,'Bosque encantado',6,6,'Bosque encantado','Elena',FALSE),
 (7,'Juguetes',1,7,'Juguetes','Julia',TRUE),
 (8,'Nieve',2,8,'Nieve','Álvaro',TRUE),
 (9,'Tren de Reyes',3,9,'Tren de Reyes','Carmen',FALSE),
 (10,'Cartero Real',4,10,'Cartero Real','Ana',TRUE)
 ON DUPLICATE KEY UPDATE id=id;

INSERT INTO voluntario (id,nombre,turno,carroza_id,edad,telefono,tarea,acreditado) VALUES
 (1,'Ana','MANANA',1,19,'600000001','Seguridad',TRUE),
 (2,'Marcos','TARDE',1,20,'600000002','Decoración',TRUE),
 (3,'Beatriz','MANANA',2,21,'600000003','Reparto',TRUE),
 (4,'Lucía','TARDE',2,22,'600000004','Seguridad',TRUE),
 (5,'Pablo','MANANA',4,23,'600000005','Decoración',TRUE),
 (6,'Sara','TARDE',4,24,'600000006','Reparto',TRUE),
 (7,'Daniel','MANANA',5,25,'600000007','Seguridad',TRUE),
 (8,'Elena','TARDE',5,26,'600000008','Decoración',TRUE),
 (9,'Julia','MANANA',6,27,'600000009','Reparto',TRUE),
 (10,'Álvaro','TARDE',6,28,'600000010','Seguridad',TRUE),
 (11,'Carmen','MANANA',7,29,'600000011','Decoración',TRUE),
 (12,'Luis','TARDE',7,30,'600000012','Reparto',TRUE),
 (13,'Irene','MANANA',1,31,'600000013','Seguridad',TRUE),
 (14,'Hugo','TARDE',1,32,'600000014','Decoración',TRUE),
 (15,'Nuria','MANANA',2,33,'600000015','Reparto',TRUE),
 (16,'Mario','TARDE',2,34,'600000016','Seguridad',TRUE),
 (17,'Rocío','MANANA',9,35,'600000017','Decoración',TRUE),
 (18,'Jaime','TARDE',9,36,'600000018','Reparto',TRUE),
 (19,'Clara','MANANA',10,37,'600000019','Seguridad',TRUE),
 (20,'Jorge','TARDE',10,18,'600000020','Decoración',TRUE),
 (21,'Eva','MANANA',5,19,'600000021','Reparto',TRUE),
 (22,'Raúl','TARDE',4,20,'600000022','Seguridad',TRUE),
 (23,'Marta','MANANA',7,21,'600000023','Decoración',TRUE),
 (24,'Diego','TARDE',6,22,'600000024','Reparto',TRUE)
 ON DUPLICATE KEY UPDATE id=id;

INSERT INTO regalo (id,nombre,peso,categoria,edad_minima,fragil,referencia) VALUES
 (1,'Tren',1.50,'Educativo',4,FALSE,'REG-001'),
 (2,'Muñeca',0.75,'Deporte',5,FALSE,'REG-002'),
 (3,'Puzzle',0.40,'Música',6,FALSE,'REG-003'),
 (4,'Balón',0.45,'Juego',7,TRUE,'REG-004'),
 (5,'Libro ilustrado',0.35,'Educativo',8,FALSE,'REG-005'),
 (6,'Coche',0.60,'Deporte',9,FALSE,'REG-006'),
 (7,'Peluche',0.80,'Música',10,FALSE,'REG-007'),
 (8,'Patinete',3.20,'Juego',3,TRUE,'REG-008'),
 (9,'Juego de mesa',1.10,'Educativo',4,FALSE,'REG-009'),
 (10,'Robot',1.40,'Deporte',5,FALSE,'REG-010'),
 (11,'Mochila',0.65,'Música',6,FALSE,'REG-011'),
 (12,'Kit de pintura',0.50,'Juego',7,TRUE,'REG-012'),
 (13,'Tambor',0.90,'Educativo',8,FALSE,'REG-013'),
 (14,'Cometa',0.30,'Deporte',9,FALSE,'REG-014'),
 (15,'Dinosaurio',0.55,'Música',10,FALSE,'REG-015'),
 (16,'Baraja',0.15,'Juego',3,TRUE,'REG-016'),
 (17,'Trompeta de juguete',0.45,'Educativo',4,FALSE,'REG-017'),
 (18,'Castillo',2.10,'Deporte',5,FALSE,'REG-018'),
 (19,'Bloques',1.30,'Música',6,FALSE,'REG-019'),
 (20,'Cuento',0.25,'Juego',7,TRUE,'REG-020')
 ON DUPLICATE KEY UPDATE id=id;

INSERT INTO existencia (regalo_id,almacen_id,unidades,estanteria,lote) VALUES
 (1,1,8,'E2','L-001'),
 (1,2,2,'E2','L-001'),
 (2,1,5,'E3','L-002'),
 (2,2,0,'E3','L-002'),
 (3,1,12,'E4','L-003'),
 (3,2,13,'E4','L-003'),
 (3,4,15,'E4','L-003'),
 (3,5,16,'E4','L-003'),
 (4,1,15,'E5','L-004'),
 (4,4,3,'E5','L-004'),
 (4,6,5,'E5','L-004'),
 (5,2,4,'E1','L-005'),
 (5,5,7,'E1','L-005'),
 (5,6,8,'E1','L-005'),
 (6,1,6,'E2','L-006'),
 (6,2,7,'E2','L-006'),
 (6,4,9,'E2','L-006'),
 (6,5,10,'E2','L-006'),
 (7,1,9,'E3','L-007'),
 (7,4,12,'E3','L-007'),
 (7,6,14,'E3','L-007'),
 (8,2,13,'E4','L-008'),
 (8,5,16,'E4','L-008'),
 (8,6,2,'E4','L-008'),
 (9,1,15,'E5','L-009'),
 (9,2,16,'E5','L-009'),
 (9,4,3,'E5','L-009'),
 (9,5,4,'E5','L-009'),
 (10,1,3,'E1','L-010'),
 (10,4,6,'E1','L-010'),
 (10,6,8,'E1','L-010'),
 (11,2,7,'E2','L-011'),
 (11,5,10,'E2','L-011'),
 (11,6,11,'E2','L-011'),
 (12,1,9,'E3','L-012'),
 (12,2,10,'E3','L-012'),
 (12,4,12,'E3','L-012'),
 (12,5,13,'E3','L-012'),
 (13,1,12,'E4','L-013'),
 (13,4,15,'E4','L-013'),
 (13,6,2,'E4','L-013'),
 (14,2,16,'E5','L-014'),
 (14,5,4,'E5','L-014'),
 (14,6,5,'E5','L-014'),
 (15,1,3,'E1','L-015'),
 (15,2,4,'E1','L-015'),
 (15,4,6,'E1','L-015'),
 (15,5,7,'E1','L-015'),
 (16,1,6,'E2','L-016'),
 (16,4,9,'E2','L-016'),
 (16,6,11,'E2','L-016'),
 (17,2,10,'E3','L-017'),
 (17,5,13,'E3','L-017'),
 (17,6,14,'E3','L-017'),
 (18,1,12,'E4','L-018'),
 (18,2,13,'E4','L-018'),
 (18,4,15,'E4','L-018'),
 (18,5,16,'E4','L-018'),
 (19,1,15,'E5','L-019'),
 (19,4,3,'E5','L-019'),
 (19,6,5,'E5','L-019'),
 (20,2,4,'E1','L-020'),
 (20,5,7,'E1','L-020'),
 (20,6,8,'E1','L-020')
 ON DUPLICATE KEY UPDATE unidades=unidades;

INSERT INTO traslado (id,regalo_id,origen_id,destino_id,unidades,fecha,motivo,responsable) VALUES
 (1,4,4,5,2,'2026-12-01 12:01:00','Preparación de reparto','Equipo 2'),
 (2,5,5,4,3,'2026-12-01 12:02:00','Preparación de reparto','Equipo 3'),
 (3,6,4,5,4,'2026-12-01 12:03:00','Preparación de reparto','Equipo 1'),
 (4,7,5,4,1,'2026-12-01 12:04:00','Preparación de reparto','Equipo 2'),
 (5,8,4,5,2,'2026-12-01 12:05:00','Preparación de reparto','Equipo 3'),
 (6,9,5,4,3,'2026-12-01 12:06:00','Preparación de reparto','Equipo 1'),
 (7,10,4,5,4,'2026-12-01 12:07:00','Preparación de reparto','Equipo 2'),
 (8,11,5,4,1,'2026-12-01 12:08:00','Preparación de reparto','Equipo 3'),
 (9,12,4,5,2,'2026-12-01 12:09:00','Preparación de reparto','Equipo 1'),
 (10,13,5,4,3,'2026-12-01 12:10:00','Preparación de reparto','Equipo 2'),
 (11,14,4,5,4,'2026-12-01 12:11:00','Preparación de reparto','Equipo 3'),
 (12,15,5,4,1,'2026-12-01 12:12:00','Preparación de reparto','Equipo 1')
 ON DUPLICATE KEY UPDATE id=id;

GRANT ALL PRIVILEGES ON navidad_modelo_03.* TO 'ad_user'@'%';

DELIMITER //
CREATE PROCEDURE total_unidades_almacen(IN p_almacen_id INT, OUT p_total INT)
BEGIN
  SELECT COALESCE(SUM(unidades), 0) INTO p_total
  FROM existencia WHERE almacen_id = p_almacen_id;
END //
DELIMITER ;