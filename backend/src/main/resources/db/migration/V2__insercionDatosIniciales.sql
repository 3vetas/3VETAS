-- 3VETAS · Inserción de datos iniciales · MySQL 8.0.16+
-- Ejecutar después de las migraciones estructurales.
-- Incluye los roles de usuario, el catálogo de productos y los datos de demostración.
-- Las inserciones respetan el orden de dependencia entre las tablas.

SET NAMES utf8mb4;

START TRANSACTION;

-- 1. Insertar los roles de usuario.
INSERT INTO ROLES (ID, nombre) VALUES
  (1, 'USUARIO'),
  (2, 'PRODUCCION'),
  (3, 'ADMIN');

-- 2. Insertar los usuarios de demostración y sus datos personales.
INSERT INTO USUARIOS (ID, email, password_hash, ID_rol, activo) VALUES
  (1, 'ana.martinez@example.com', '$2a$10$A6vP47oqJaPOFPX7Qonr8ufZsAv7a7NWaSgSgyAGXWq5.m/b0RjCi', 1, TRUE),
  (2, 'mikel.etxeberria@example.com', '$2a$10$A6vP47oqJaPOFPX7Qonr8ufZsAv7a7NWaSgSgyAGXWq5.m/b0RjCi', 1, TRUE),
  (3, 'iratxe.taller@example.com', '$2a$10$A6vP47oqJaPOFPX7Qonr8ufZsAv7a7NWaSgSgyAGXWq5.m/b0RjCi', 2, TRUE),
  (4, 'jon.admin@example.com', '$2a$10$A6vP47oqJaPOFPX7Qonr8ufZsAv7a7NWaSgSgyAGXWq5.m/b0RjCi', 3, TRUE),
  (5, 'pedro.antiguo@example.com', '$2a$10$A6vP47oqJaPOFPX7Qonr8ufZsAv7a7NWaSgSgyAGXWq5.m/b0RjCi', 1, FALSE);

INSERT INTO PERSONAS (ID, ID_usuario, nombre, apellidos, telefono, dni) VALUES
  (1, 1, 'Ana', 'Martínez López', '600 123 456', '12345678Z'),
  (2, 2, 'Mikel', 'Etxeberria Ruiz', '611 987 654', '87654321X'),
  (3, 3, 'Iratxe', 'Gómez Sanz', NULL, NULL),
  (4, 4, 'Jon', 'Arrieta Olano', NULL, NULL),
  (5, 5, 'Pedro', 'Sáez Vidal', NULL, NULL);

INSERT INTO DIRECCIONES (ID, ID_persona, tipo, direccion, cp, municipio, provincia, pais) VALUES
  (11, 1, 'envio', 'Calle Mayor 12, 3.º B', '48001', 'Bilbao', 'Bizkaia', 'España'),
  (12, 1, 'facturacion', 'Calle Mayor 12, 3.º B', '48001', 'Bilbao', 'Bizkaia', 'España'),
  (21, 2, 'envio', 'Avenida de la Libertad 5, 1.º A', '20004', 'Donostia', 'Gipuzkoa', 'España'),
  (22, 2, 'facturacion', 'Avenida de la Libertad 5, 1.º A', '20004', 'Donostia', 'Gipuzkoa', 'España');

-- 3. Inicializar el catálogo de productos.
INSERT INTO TIPOS_TABLERO (ID, nombre, descripcion, imagen) VALUES

  (1, 'Melamina', 'Tablero de partículas de madera recubierto de melamina, disponible en diferentes colores y diseños.', NULL),
  (2, 'MDF', 'Tablero de fibras de densidad media, de superficie lisa y homogénea, adecuado para mecanizado y pintura.', NULL),
  (3, 'Contrachapado', 'Tablero formado por chapas de madera encoladas en capas cruzadas, que proporcionan estabilidad y resistencia.', NULL),
  (4, 'Aglomerado', 'Tablero fabricado con partículas de madera prensadas y unidas mediante resinas.', NULL),
  (5, 'Madera maciza', 'Tablero de madera natural, formado por una pieza o por listones unidos.', NULL),
  (6, 'OSB', 'Tablero fabricado con virutas de madera orientadas y prensadas.', NULL),
  (7, 'MDF hidrófugo', 'Tablero MDF fabricado para ofrecer una mayor resistencia a la humedad.', NULL),
  (8, 'HDF', 'Tablero de fibras de madera de alta densidad, utilizado en paneles finos, traseras de muebles y revestimientos.',  NULL);

INSERT INTO ACABADOS (ID, familia, nombre, color_base, textura, fabricante, cod_fabricante) VALUES

  (1, 'Unicolor', 'Blanco', '#f4f4f2', 'Lisa', 'Genérico', 'U-100'),
  (2, 'Madera', 'Roble natural', '#c8a27a', 'Poro', 'Genérico', 'M-210'),
  (3, 'Sin acabado', 'Crudo', '#b89b74', 'Lisa', 'Genérico', 'S-000'),
  (4, 'Madera', 'Abedul', '#e3cfa8', 'Natural', 'Genérico', 'M-305'),
  (5, 'Unicolor', 'Blanco mate', '#F5F5F0', 'Mate', 'Genérico', 'U-101'),
  (6, 'Unicolor', 'Blanco brillo', '#FFFFFF', 'Brillo', 'Genérico', 'U-102'),
  (7, 'Unicolor', 'Lacado blanco', '#FAFAFA', 'Lacado', 'Genérico', 'U-103'),
  (8, 'Unicolor', 'Negro', '#252525', 'Lisa', 'Genérico', 'U-104'),
  (9, 'Unicolor', 'Negro mate', '#202020', 'Mate', 'Genérico', 'U-105'),
  (10, 'Unicolor', 'Gris antracita', '#383E42', 'Mate', 'Genérico', 'U-106'),
  (11, 'Unicolor', 'Gris claro', '#C5C5C3', 'Lisa', 'Genérico', 'U-107'),
  (12, 'Unicolor', 'Beige arena', '#D8C7AC', 'Mate', 'Genérico', 'U-108'),
  (13, 'Unicolor', 'Verde salvia', '#A3AD98', 'Mate', 'Genérico', 'U-109'),
  (14, 'Madera', 'Roble oscuro', '#866044', 'Poro', 'Genérico', 'M-211'),
  (15, 'Madera', 'Roble gris', '#A69B8C', 'Poro', 'Genérico', 'M-212'),
  (16, 'Madera', 'Nogal', '#765039', 'Veta', 'Genérico', 'M-213'),
  (17, 'Madera', 'Haya', '#D9B88F', 'Natural', 'Genérico', 'M-214'),
  (18, 'Madera', 'Pino', '#E2C99E', 'Natural', 'Genérico', 'M-215');

INSERT INTO FORMATOS (ID, ancho_mm, alto_mm) VALUES

  (1, 2440, 1220),
  (2, 2750, 1830),
  (3, 2800, 2070),
  (4, 2500, 1250),
  (5, 3050, 1220),
  (6, 2850, 2100),
  (7, 2500, 1220);

INSERT INTO GROSORES (ID, valor_mm) VALUES

  (1, 10),
  (2, 16),
  (3, 18),
  (4, 19),
  (5, 3),
  (6, 12),
  (7, 25),
  (8, 30);

INSERT INTO TABLEROS (ID, ID_tipo, ID_acabado, ID_formato, ID_grosor, referencia, descripcion, precio_tablero, stock_actual, activo) VALUES

  (1, 1, 1, 1, 2, 'MEL-U-100-16-2440', 'Melamina blanco 16 mm', 35.00, 40, TRUE),
  (2, 1, 1, 2, 2, 'MEL-U-100-16-2750', 'Melamina blanco 16 mm', 55.00, 15, TRUE),
  (3, 1, 1, 3, 2, 'MEL-U-100-16-2800', 'Melamina blanco 16 mm', 62.00, 10, TRUE),
  (4, 1, 1, 1, 4, 'MEL-U-100-19-2440', 'Melamina blanco 19 mm', 39.00, 25, TRUE),
  (5, 1, 1, 3, 4, 'MEL-U-100-19-2800', 'Melamina blanco 19 mm', 70.00, 6, TRUE),
  (6, 1, 2, 1, 2, 'MEL-M-210-16-2440', 'Melamina roble natural 16 mm', 42.00, 20, TRUE),
  (7, 1, 2, 3, 2, 'MEL-M-210-16-2800', 'Melamina roble natural 16 mm', 76.00, 0, TRUE),
  (8, 2, 3, 1, 1, 'MDF-S-000-10-2440', 'MDF crudo 10 mm', 22.00, 30, TRUE),
  (9, 2, 3, 1, 4, 'MDF-S-000-19-2440', 'MDF crudo 19 mm', 34.00, 18, TRUE),
  (10, 2, 3, 2, 4, 'MDF-S-000-19-2750', 'MDF crudo 19 mm', 58.00, 8, TRUE),
  (11, 3, 4, 4, 3, 'CON-M-305-18-2500', 'Contrachapado abedul 18 mm', 89.00, 12, TRUE),
  (12, 1, 5, 1, 2, 'MEL-U-101-16-2440', 'Melamina blanco mate 16 mm', 39.00, 30, TRUE),
  (13, 1, 5, 3, 4, 'MEL-U-101-19-2800', 'Melamina blanco mate 19 mm', 78.00, 12, TRUE),
  (14, 1, 6, 1, 4, 'MEL-U-102-19-2440', 'Melamina blanco brillo 19 mm', 58.00, 14, TRUE),
  (15, 1, 8, 1, 2, 'MEL-U-104-16-2440', 'Melamina negro 16 mm', 43.00, 22, TRUE),
  (16, 1, 9, 1, 4, 'MEL-U-105-19-2440', 'Melamina negro mate 19 mm', 53.00, 9, TRUE),
  (17, 1, 10, 3, 2, 'MEL-U-106-16-2800', 'Melamina gris antracita 16 mm', 82.00, 0, TRUE),
  (18, 1, 11, 1, 2, 'MEL-U-107-16-2440', 'Melamina gris claro 16 mm', 38.00, 26, TRUE),
  (19, 1, 12, 2, 4, 'MEL-U-108-19-2750', 'Melamina beige arena 19 mm', 74.00, 11, TRUE),
  (20, 1, 16, 1, 2, 'MEL-M-213-16-2440', 'Melamina nogal 16 mm', 49.00, 16, TRUE),
  (21, 1, 15, 6, 4, 'MEL-M-212-19-2850', 'Melamina roble gris 19 mm', 94.00, 0, FALSE),
  (22, 2, 3, 1, 5, 'MDF-S-000-03-2440', 'MDF crudo 3 mm', 14.00, 35, TRUE),
  (23, 2, 3, 1, 2, 'MDF-S-000-16-2440', 'MDF crudo 16 mm', 29.00, 24, TRUE),
  (24, 2, 3, 5, 7, 'MDF-S-000-25-3050', 'MDF crudo 25 mm', 72.00, 8, TRUE),
  (25, 2, 7, 1, 4, 'MDF-U-103-19-2440', 'MDF lacado blanco 19 mm', 67.00, 10, TRUE),
  (26, 3, 3, 4, 6, 'CON-S-000-12-2500', 'Contrachapado crudo 12 mm', 54.00, 18, TRUE),
  (27, 3, 4, 4, 6, 'CON-M-305-12-2500', 'Contrachapado abedul 12 mm', 65.00, 12, TRUE),
  (28, 3, 3, 7, 3, 'CON-S-000-18-2500', 'Contrachapado crudo 18 mm', 76.00, 6, TRUE),
  (29, 4, 3, 1, 1, 'AGL-S-000-10-2440', 'Aglomerado crudo 10 mm', 19.00, 28, TRUE),
  (30, 4, 3, 1, 2, 'AGL-S-000-16-2440', 'Aglomerado crudo 16 mm', 25.00, 30, TRUE),
  (31, 4, 3, 5, 4, 'AGL-S-000-19-3050', 'Aglomerado crudo 19 mm', 42.00, 0, TRUE),
  (32, 5, 18, 4, 3, 'MAC-M-215-18-2500', 'Madera maciza pino 18 mm', 95.00, 14, TRUE),
  (33, 5, 18, 4, 8, 'MAC-M-215-30-2500', 'Madera maciza pino 30 mm', 145.00, 7, TRUE),
  (34, 5, 2, 1, 8, 'MAC-M-210-30-2440', 'Madera maciza roble natural 30 mm', 245.00, 5, TRUE),
  (35, 5, 17, 1, 7, 'MAC-M-214-25-2440', 'Madera maciza haya 25 mm', 175.00, 0, FALSE),
  (36, 6, 3, 4, 6, 'OSB-S-000-12-2500', 'OSB crudo 12 mm', 28.00, 32, TRUE),
  (37, 6, 3, 4, 3, 'OSB-S-000-18-2500', 'OSB crudo 18 mm', 39.00, 20, TRUE),
  (38, 6, 3, 1, 4, 'OSB-S-000-19-2440', 'OSB crudo 19 mm', 42.00, 0, FALSE),
  (39, 7, 3, 1, 2, 'MDH-S-000-16-2440', 'MDF hidrófugo crudo 16 mm', 43.00, 16, TRUE),
  (40, 7, 3, 1, 4, 'MDH-S-000-19-2440', 'MDF hidrófugo crudo 19 mm', 52.00, 11, TRUE),
  (41, 7, 3, 3, 7, 'MDH-S-000-25-2800', 'MDF hidrófugo crudo 25 mm', 98.00, 0, TRUE),
  (42, 8, 3, 1, 5, 'HDF-S-000-03-2440', 'HDF crudo 3 mm', 17.00, 40, TRUE),
  (43, 8, 1, 1, 5, 'HDF-U-100-03-2440', 'HDF blanco 3 mm', 24.00, 35, TRUE),
  (44, 8, 2, 1, 5, 'HDF-M-210-03-2440', 'HDF roble natural 3 mm', 29.00, 18, TRUE),
  (45, 8, 17, 1, 5, 'HDF-M-214-03-2440', 'HDF haya 3 mm', 29.00, 0, TRUE);

-- 4. Insertar los proyectos y sus piezas.
INSERT INTO PROYECTOS (ID, ID_usuario, nombre, descripcion, estado, fecha_creacion, fecha_modificacion) VALUES
  (102, 1, 'Armario de la entrada', 'Módulo de armario con dos puertas.', 'pedido', '2026-09-15 12:00:00', '2026-09-15 12:00:00'),
  (104, 1, 'Estantería del salón', 'Estantería blanca con tapa y zócalo de roble.', 'pedido', '2026-10-20 10:15:00', '2026-10-20 10:15:00'),
  (107, 1, 'Cajonera del taller', 'Cuatro cajones de MDF para pintar.', 'pedido', '2026-10-29 18:40:00', '2026-10-29 18:40:00'),
  (108, 2, 'Banco de jardín', 'Asiento y respaldo de contrachapado.', 'pedido', '2026-11-01 17:25:00', '2026-11-01 17:25:00'),
  (109, 1, 'Mesa de estudio', 'Tablero de contrachapado con patas.', 'pedido', '2026-11-02 20:10:00', '2026-11-02 20:10:00');

INSERT INTO TABLEROS_PROYECTO (ID, ID_proyecto, ID_tipo_tablero, ID_acabado, ID_grosor) VALUES
  (3, 104, 1, 1, 2),
  (9, 104, 1, 2, 2),
  (14, 107, 2, 3, 4),
  (19, 109, 3, 4, 3),
  (24, 102, 1, 1, 4),
  (29, 108, 3, 4, 3);

INSERT INTO PIEZAS (ID, ID_tableros_proyecto, descripcion, ancho_mm, alto_mm, cantidad, rotacion_permitida) VALUES
  (1, 3, 'Costado', 1800, 300, 2, TRUE),
  (2, 3, 'Balda', 768, 300, 5, TRUE),
  (7, 9, 'Tapa', 800, 320, 1, FALSE),
  (8, 9, 'Zócalo', 800, 100, 1, FALSE),
  (11, 14, 'Frente', 500, 200, 4, TRUE),
  (12, 14, 'Lateral', 450, 200, 8, TRUE),
  (13, 14, 'Fondo', 460, 450, 4, TRUE),
  (17, 19, 'Tablero', 1200, 600, 1, FALSE),
  (18, 19, 'Pata', 700, 80, 4, FALSE),
  (21, 24, 'Costado', 2000, 580, 2, TRUE),
  (22, 24, 'Puerta', 1990, 445, 2, TRUE),
  (23, 24, 'Balda', 862, 560, 3, TRUE),
  (27, 29, 'Asiento', 1500, 400, 1, FALSE),
  (28, 29, 'Respaldo', 1500, 300, 1, FALSE);

-- 5. Insertar las optimizaciones y las distribuciones de piezas.
INSERT INTO OPTIMIZACIONES (ID, ID_tableros_proyecto, nombre_opcion, superficie_utilizada, superficie_desperdiciada, porcentaje_aprovechamiento, coste_estimado, seleccionada) VALUES
  (4, 3, '2440 × 1220', 2232000, 744800, 74.98, 35.00, TRUE),
  (5, 3, '2750 × 1830', 2232000, 2800500, 44.35, 55.00, FALSE),
  (6, 3, '2800 × 2070', 2232000, 3564000, 38.51, 62.00, FALSE),
  (10, 9, '2440 × 1220', 336000, 2640800, 11.29, 42.00, TRUE),
  (15, 14, '2440 × 1220', 1948000, 1028800, 65.44, 34.00, TRUE),
  (16, 14, '2750 × 1830', 1948000, 3084500, 38.71, 58.00, FALSE),
  (20, 19, '2500 × 1250', 944000, 2181000, 30.21, 89.00, TRUE),
  (25, 24, '2440 × 1220', 5539260, 3391140, 62.03, 117.00, TRUE),
  (26, 24, '2800 × 2070', 5539260, 6052740, 47.79, 140.00, FALSE),
  (30, 29, '2500 × 1250', 1050000, 2075000, 33.60, 89.00, TRUE);

INSERT INTO DETALLE_OPTIMIZACION (ID, ID_optimizacion, ID_tablero, cantidad, precio) VALUES
  (1, 4, 1, 1, 35.00),
  (2, 5, 2, 1, 55.00),
  (3, 6, 3, 1, 62.00),
  (4, 10, 6, 1, 42.00),
  (5, 15, 9, 1, 34.00),
  (6, 16, 10, 1, 58.00),
  (7, 20, 11, 1, 89.00),
  (8, 25, 4, 3, 117.00),
  (9, 26, 5, 2, 140.00),
  (10, 30, 11, 1, 89.00);

INSERT INTO UNIDADES_TABLERO_OPTIMIZACION (ID, ID_detalle_optimizacion, numero_tablero) VALUES
  (1, 1, 1),
  (2, 2, 1),
  (3, 3, 1),
  (4, 4, 1),
  (5, 5, 1),
  (6, 6, 1),
  (7, 7, 1),
  (8, 8, 1),
  (9, 8, 2),
  (10, 8, 3),
  (11, 9, 1),
  (12, 9, 2),
  (13, 10, 1);

INSERT INTO DISTRIBUCION_PIEZAS (ID, ID_unidad_tablero, ID_pieza, numero_unidad, orden_dibujo, posicion_x_mm, posicion_y_mm, ancho_final_mm, alto_final_mm, rotada) VALUES
  (1, 1, 1, 1, 1, 0, 0, 1800, 300, FALSE),
  (2, 1, 1, 2, 2, 0, 304, 1800, 300, FALSE),
  (3, 1, 2, 1, 3, 0, 608, 768, 300, FALSE),
  (4, 1, 2, 2, 4, 772, 608, 768, 300, FALSE),
  (5, 1, 2, 3, 5, 1544, 608, 768, 300, FALSE),
  (6, 1, 2, 4, 6, 0, 912, 768, 300, FALSE),
  (7, 1, 2, 5, 7, 772, 912, 768, 300, FALSE),
  (8, 2, 1, 1, 1, 0, 0, 1800, 300, FALSE),
  (9, 2, 1, 2, 2, 0, 304, 1800, 300, FALSE),
  (10, 2, 2, 1, 3, 1804, 0, 768, 300, FALSE),
  (11, 2, 2, 2, 4, 1804, 304, 768, 300, FALSE),
  (12, 2, 2, 3, 5, 0, 608, 768, 300, FALSE),
  (13, 2, 2, 4, 6, 772, 608, 768, 300, FALSE),
  (14, 2, 2, 5, 7, 1544, 608, 768, 300, FALSE),
  (15, 3, 1, 1, 1, 0, 0, 1800, 300, FALSE),
  (16, 3, 1, 2, 2, 0, 304, 1800, 300, FALSE),
  (17, 3, 2, 1, 3, 1804, 0, 768, 300, FALSE),
  (18, 3, 2, 2, 4, 1804, 304, 768, 300, FALSE),
  (19, 3, 2, 3, 5, 0, 608, 768, 300, FALSE),
  (20, 3, 2, 4, 6, 772, 608, 768, 300, FALSE),
  (21, 3, 2, 5, 7, 1544, 608, 768, 300, FALSE),
  (22, 4, 7, 1, 1, 0, 0, 800, 320, FALSE),
  (23, 4, 8, 1, 2, 804, 0, 800, 100, FALSE),
  (24, 5, 13, 1, 1, 0, 0, 460, 450, FALSE),
  (25, 5, 13, 2, 2, 464, 0, 460, 450, FALSE),
  (26, 5, 13, 3, 3, 928, 0, 460, 450, FALSE),
  (27, 5, 13, 4, 4, 1392, 0, 460, 450, FALSE),
  (28, 5, 11, 1, 5, 1856, 0, 500, 200, FALSE),
  (29, 5, 11, 2, 6, 0, 454, 500, 200, FALSE),
  (30, 5, 11, 3, 7, 504, 454, 500, 200, FALSE),
  (31, 5, 11, 4, 8, 1008, 454, 500, 200, FALSE),
  (32, 5, 12, 1, 9, 1512, 454, 450, 200, FALSE),
  (33, 5, 12, 2, 10, 1966, 454, 450, 200, FALSE),
  (34, 5, 12, 3, 11, 0, 658, 450, 200, FALSE),
  (35, 5, 12, 4, 12, 454, 658, 450, 200, FALSE),
  (36, 5, 12, 5, 13, 908, 658, 450, 200, FALSE),
  (37, 5, 12, 6, 14, 1362, 658, 450, 200, FALSE),
  (38, 5, 12, 7, 15, 1816, 658, 450, 200, FALSE),
  (39, 5, 12, 8, 16, 0, 862, 450, 200, FALSE),
  (40, 6, 13, 1, 1, 0, 0, 460, 450, FALSE),
  (41, 6, 13, 2, 2, 464, 0, 460, 450, FALSE),
  (42, 6, 13, 3, 3, 928, 0, 460, 450, FALSE),
  (43, 6, 13, 4, 4, 1392, 0, 460, 450, FALSE),
  (44, 6, 11, 1, 5, 1856, 0, 500, 200, FALSE),
  (45, 6, 11, 2, 6, 0, 454, 500, 200, FALSE),
  (46, 6, 11, 3, 7, 504, 454, 500, 200, FALSE),
  (47, 6, 11, 4, 8, 1008, 454, 500, 200, FALSE),
  (48, 6, 12, 1, 9, 1512, 454, 450, 200, FALSE),
  (49, 6, 12, 2, 10, 1966, 454, 450, 200, FALSE),
  (50, 6, 12, 3, 11, 0, 658, 450, 200, FALSE),
  (51, 6, 12, 4, 12, 454, 658, 450, 200, FALSE),
  (52, 6, 12, 5, 13, 908, 658, 450, 200, FALSE),
  (53, 6, 12, 6, 14, 1362, 658, 450, 200, FALSE),
  (54, 6, 12, 7, 15, 1816, 658, 450, 200, FALSE),
  (55, 6, 12, 8, 16, 2270, 658, 450, 200, FALSE),
  (56, 7, 17, 1, 1, 0, 0, 1200, 600, FALSE),
  (57, 7, 18, 1, 2, 1204, 0, 700, 80, FALSE),
  (58, 7, 18, 2, 3, 0, 604, 700, 80, FALSE),
  (59, 7, 18, 3, 4, 704, 604, 700, 80, FALSE),
  (60, 7, 18, 4, 5, 1408, 604, 700, 80, FALSE),
  (61, 8, 21, 1, 1, 0, 0, 2000, 580, FALSE),
  (62, 8, 21, 2, 2, 0, 584, 2000, 580, FALSE),
  (63, 9, 23, 1, 1, 0, 0, 862, 560, FALSE),
  (64, 9, 23, 2, 2, 866, 0, 862, 560, FALSE),
  (65, 9, 23, 3, 3, 0, 564, 862, 560, FALSE),
  (66, 10, 22, 1, 1, 0, 0, 1990, 445, FALSE),
  (67, 10, 22, 2, 2, 0, 449, 1990, 445, FALSE),
  (68, 11, 21, 1, 1, 0, 0, 2000, 580, FALSE),
  (69, 11, 21, 2, 2, 0, 584, 2000, 580, FALSE),
  (70, 11, 23, 1, 3, 0, 1168, 862, 560, FALSE),
  (71, 11, 23, 2, 4, 866, 1168, 862, 560, FALSE),
  (72, 11, 23, 3, 5, 1732, 1168, 862, 560, FALSE),
  (73, 12, 22, 1, 1, 0, 0, 1990, 445, FALSE),
  (74, 12, 22, 2, 2, 0, 449, 1990, 445, FALSE),
  (75, 13, 27, 1, 1, 0, 0, 1500, 400, FALSE),
  (76, 13, 28, 1, 2, 0, 404, 1500, 300, FALSE);

-- 6. Insertar los pedidos y su historial de estados.
INSERT INTO PEDIDOS (ID, ID_persona, ID_proyecto, ID_direccion_envio, ID_direccion_facturacion, estado, coste_corte, base_imponible, descuento, importe_iva, importe_final, fecha_pedido, fecha_actualizacion) VALUES
  (2, 1, 102, 11, 12, 'entregado', 10.00, 127.00, 0.00, 26.67, 153.67, '2026-09-15 12:00:00', '2026-09-20 11:00:00'),
  (4, 1, 104, 11, 12, 'en_produccion', 10.00, 87.00, 0.00, 18.27, 105.27, '2026-10-20 10:15:00', '2026-10-27 08:30:00'),
  (7, 1, 107, 11, 12, 'rechazado', 10.00, 44.00, 0.00, 9.24, 53.24, '2026-10-29 18:40:00', '2026-10-30 09:05:00'),
  (8, 2, 108, 21, 22, 'pendiente', 10.00, 99.00, 0.00, 20.79, 119.79, '2026-11-01 17:25:00', '2026-11-01 17:25:00'),
  (9, 1, 109, 11, 12, 'pendiente', 10.00, 99.00, 0.00, 20.79, 119.79, '2026-11-02 20:10:00', '2026-11-02 20:10:00');

INSERT INTO LINEAS_PEDIDO (ID, ID_pedido, ID_optimizacion, importe) VALUES
  (21, 2, 25, 117.00),
  (41, 4, 4, 35.00),
  (42, 4, 10, 42.00),
  (71, 7, 15, 34.00),
  (81, 8, 30, 89.00),
  (91, 9, 20, 89.00);

INSERT INTO PEDIDO_ESTADOS (ID, ID_pedido, estado, comentario, ID_usuario, fecha_estado) VALUES
  (21, 2, 'aceptado', NULL, 3, '2026-09-15 12:00:00'),
  (22, 2, 'en_produccion', NULL, 3, '2026-09-17 08:00:00'),
  (23, 2, 'finalizado', NULL, 3, '2026-09-18 13:30:00'),
  (24, 2, 'entregado', NULL, 3, '2026-09-20 11:00:00'),
  (41, 4, 'aceptado', NULL, 3, '2026-10-20 10:15:00'),
  (42, 4, 'en_produccion', NULL, 3, '2026-10-27 08:30:00'),
  (71, 7, 'pendiente', NULL, 3, '2026-10-29 18:40:00'),
  (72, 7, 'rechazado', 'No tendremos MDF de 19 mm hasta dentro de dos semanas.', 3, '2026-10-30 09:05:00'),
  (81, 8, 'pendiente', NULL, 3, '2026-11-01 17:25:00'),
  (91, 9, 'pendiente', NULL, 3, '2026-11-02 20:10:00');

COMMIT;