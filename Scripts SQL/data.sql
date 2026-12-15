USE drogueria;


INSERT INTO departamento (id, nombre) VALUES
  (1, 'Santander'),
  (2, 'Antioquia'),
  (3, 'Cundinamarca');

INSERT INTO ciudad (id, nombre, departamento_id) VALUES
  (1, 'Bucaramanga', 1),
  (2, 'Medellin', 2),
  (3, 'Bogota', 3);

-- roles
INSERT INTO rol (id, nombre) VALUES
  (1, 'ADMIN'),
  (2, 'ENCARGADO_BODEGA'),
  (3, 'AUDITOR'),
  (4, 'EMPLEADO');

-- usuarios
-- SOLO DESARROLLO: todos tienen la misma contrasena de inicio de sesion: drogueria
-- (el hash es BCrypt). No cumple la politica del registro (8-12 caracteres con
-- mayuscula, numero y caracter especial) porque el login no la valida.
-- El administrador global (usuario 1) usa luisacaicedo.dev@gmail.com porque
-- ese correo se usara para las notificaciones por Gmail (solicitudes, etc.).
-- Los demas correos son direcciones de prueba con dominio gmail.com.
-- El usuario 17 esta PENDIENTE: su solicitud de acceso se crea mas abajo.
INSERT INTO usuario
  (id, nombre, apellido, direccion, correo, contrasena, estado) VALUES
  (1, 'Victoria', 'Rojas', 'Calle 100 # 15-20, Bogota', 'luisacaicedo.dev@gmail.com', '$2b$10$a8zG2Krx2bXMfSi2/.7gdul51sJX6WIh3GqkVJncSqgBYXNZRnxNe', 'ACTIVO'),
  (2, 'Angela', 'Cardenas', 'Carrera 27 # 45-10, Bucaramanga', 'angela.drogueria@gmail.com', '$2b$10$a8zG2Krx2bXMfSi2/.7gdul51sJX6WIh3GqkVJncSqgBYXNZRnxNe', 'ACTIVO'),
  (3, 'Mauricio', 'Gomez', 'Calle 36 # 22-14, Bucaramanga', 'mauricio.drogueria@gmail.com', '$2b$10$a8zG2Krx2bXMfSi2/.7gdul51sJX6WIh3GqkVJncSqgBYXNZRnxNe', 'ACTIVO'),
  (4, 'Sara', 'Ortiz', 'Carrera 33 # 52-30, Bucaramanga', 'sara.drogueria@gmail.com', '$2b$10$a8zG2Krx2bXMfSi2/.7gdul51sJX6WIh3GqkVJncSqgBYXNZRnxNe', 'ACTIVO'),
  (5, 'Heli', 'Pinzon', 'Calle 45 # 18-25, Bucaramanga', 'heli.drogueria@gmail.com', '$2b$10$a8zG2Krx2bXMfSi2/.7gdul51sJX6WIh3GqkVJncSqgBYXNZRnxNe', 'ACTIVO'),
  (6, 'Laura', 'Mejia', 'Carrera 21 # 60-12, Bucaramanga', 'laura.drogueria@gmail.com', '$2b$10$a8zG2Krx2bXMfSi2/.7gdul51sJX6WIh3GqkVJncSqgBYXNZRnxNe', 'ACTIVO'),
  (7, 'Stella', 'Restrepo', 'Carrera 43A # 10-50, Medellin', 'stella.drogueria@gmail.com', '$2b$10$a8zG2Krx2bXMfSi2/.7gdul51sJX6WIh3GqkVJncSqgBYXNZRnxNe', 'ACTIVO'),
  (8, 'Alejandro', 'Duque', 'Calle 50 # 70-15, Medellin', 'alejandro.drogueria@gmail.com', '$2b$10$a8zG2Krx2bXMfSi2/.7gdul51sJX6WIh3GqkVJncSqgBYXNZRnxNe', 'ACTIVO'),
  (9, 'Kelly', 'Velez', 'Carrera 65 # 32-40, Medellin', 'kelly.drogueria@gmail.com', '$2b$10$a8zG2Krx2bXMfSi2/.7gdul51sJX6WIh3GqkVJncSqgBYXNZRnxNe', 'ACTIVO'),
  (10, 'Silvia', 'Alvarez', 'Calle 33 # 80-22, Medellin', 'silvia.drogueria@gmail.com', '$2b$10$a8zG2Krx2bXMfSi2/.7gdul51sJX6WIh3GqkVJncSqgBYXNZRnxNe', 'ACTIVO'),
  (11, 'Rosmira', 'Ochoa', 'Carrera 70 # 44-18, Medellin', 'rosmira.drogueria@gmail.com', '$2b$10$a8zG2Krx2bXMfSi2/.7gdul51sJX6WIh3GqkVJncSqgBYXNZRnxNe', 'ACTIVO'),
  (12, 'Azucena', 'Castro', 'Carrera 7 # 72-30, Bogota', 'azucena.drogueria@gmail.com', '$2b$10$a8zG2Krx2bXMfSi2/.7gdul51sJX6WIh3GqkVJncSqgBYXNZRnxNe', 'ACTIVO'),
  (13, 'Oscar', 'Ramirez', 'Calle 80 # 20-45, Bogota', 'oscar.drogueria@gmail.com', '$2b$10$a8zG2Krx2bXMfSi2/.7gdul51sJX6WIh3GqkVJncSqgBYXNZRnxNe', 'ACTIVO'),
  (14, 'Gloria', 'Torres', 'Carrera 15 # 85-10, Bogota', 'gloria.drogueria@gmail.com', '$2b$10$a8zG2Krx2bXMfSi2/.7gdul51sJX6WIh3GqkVJncSqgBYXNZRnxNe', 'ACTIVO'),
  (15, 'Alejandra', 'Pardo', 'Calle 63 # 24-30, Bogota', 'alejandra.drogueria@gmail.com', '$2b$10$a8zG2Krx2bXMfSi2/.7gdul51sJX6WIh3GqkVJncSqgBYXNZRnxNe', 'ACTIVO'),
  (16, 'Angelica', 'Munoz', 'Carrera 30 # 45-12, Bogota', 'angelica.drogueria@gmail.com', '$2b$10$a8zG2Krx2bXMfSi2/.7gdul51sJX6WIh3GqkVJncSqgBYXNZRnxNe', 'ACTIVO'),
  (17, 'Yurley', 'Salazar', 'Calle 12 # 8-40, Bucaramanga', 'yurley.drogueria@gmail.com', '$2b$10$a8zG2Krx2bXMfSi2/.7gdul51sJX6WIh3GqkVJncSqgBYXNZRnxNe', 'PENDIENTE');

-- bodegas con su encargado
INSERT INTO bodega (id, nombre, direccion, ciudad_id, capacidad, encargado_id) VALUES
  (1, 'Bodega Bucaramanga', 'Carrera 27 # 45-10', 1, 5000, 3),
  (2, 'Bodega Medellin', 'Carrera 43A # 10-50', 2, 8000, 8),
  (3, 'Bodega Bogota', 'Calle 80 # 20-45', 3, 10000, 13);

-- rol de cada usuario en cada bodega
-- La bodega NULL identifica al administrador global.
INSERT INTO usuario_bodega_rol (usuario_id, rol_id, bodega_id) VALUES
  (1, 1, NULL),
  (2, 1, 1),
  (3, 2, 1),
  (4, 3, 1),
  (5, 4, 1),
  (6, 4, 1),
  (7, 1, 2),
  (8, 2, 2),
  (9, 3, 2),
  (10, 4, 2),
  (11, 4, 2),
  (12, 1, 3),
  (13, 2, 3),
  (14, 3, 3),
  (15, 4, 3),
  (16, 4, 3);

-- solicitud de acceso pendiente del usuario 17 (Yurley) a la Bodega Bucaramanga.
-- Sin esta fila el administrador no la veria en /api/solicitudes-acceso/pendientes.
-- Una solicitud PENDIENTE no lleva revisor ni fecha de revision (lo exige el CHECK).
INSERT INTO solicitud_acceso (usuario_id, bodega_id, estado, observacion) VALUES
  (17, 1, 'PENDIENTE', NULL);

-- categorias
-- Se amplia la categoria de vitaminas para incluir suplementos minerales.
INSERT INTO categoria (id, nombre) VALUES
  (1, 'Analgesicos'),
  (2, 'Antiinflamatorios'),
  (3, 'Antibioticos'),
  (4, 'Antialergicos'),
  (5, 'Vitaminas y suplementos'),
  (6, 'Primeros auxilios'),
  (7, 'Hidratacion oral');

-- catalogo de 50 productos
-- Las marcas son referencias de ejemplo para pruebas; verificar presentaciones
-- y referencias comerciales reales antes de usar el catalogo en una drogueria.

INSERT INTO producto (id, nombre, marca, categoria_id, presentacion, precio) VALUES
  -- ANALGESICOS (categoria 1)
  (1, 'Acetaminofen 500 mg', 'Genfar', 1, 'Caja x 20 tabletas', 4500.00),
  (13, 'Acetaminofen 650 mg', 'MK', 1, 'Caja x 20 tabletas', 6500.00),
  (14, 'Acetaminofen jarabe 150 mg/5 ml', 'Genfar', 1, 'Frasco x 150 ml', 8500.00),
  (15, 'Dipirona 500 mg', 'La Sante', 1, 'Caja x 20 tabletas', 7000.00),
  (16, 'Acido acetilsalicilico 500 mg', 'Bayer', 1, 'Caja x 20 tabletas', 6500.00),

  -- ANTIINFLAMATORIOS (categoria 2)
  (2, 'Ibuprofeno 400 mg', 'MK', 2, 'Caja x 10 tabletas', 6000.00),
  (3, 'Naproxeno 250 mg', 'Genfar', 2, 'Caja x 10 tabletas', 7500.00),
  (4, 'Diclofenaco gel 1%', 'La Sante', 2, 'Tubo x 30 g', 12000.00),
  (17, 'Ibuprofeno suspension 100 mg/5 ml', 'Genfar', 2, 'Frasco x 100 ml', 9500.00),
  (18, 'Naproxeno 500 mg', 'MK', 2, 'Caja x 10 tabletas', 10500.00),
  (19, 'Diclofenaco 50 mg', 'Genfar', 2, 'Caja x 20 tabletas', 8000.00),
  (20, 'Ketoprofeno gel', 'La Sante', 2, 'Tubo x 30 g', 14000.00),

  -- ANTIBIOTICOS (categoria 3)
  (5, 'Amoxicilina 500 mg', 'Genfar', 3, 'Caja x 21 capsulas', 15000.00),
  (21, 'Amoxicilina 250 mg/5 ml', 'MK', 3, 'Frasco x 100 ml', 18000.00),
  (22, 'Azitromicina 500 mg', 'La Sante', 3, 'Caja x 3 tabletas', 22000.00),
  (23, 'Cefalexina 500 mg', 'Genfar', 3, 'Caja x 20 capsulas', 19000.00),
  (24, 'Amoxicilina con acido clavulanico 875/125 mg', 'MK', 3, 'Caja x 14 tabletas', 25000.00),

  -- ANTIALERGICOS (categoria 4)
  (6, 'Loratadina 10 mg', 'Genfar', 4, 'Caja x 10 tabletas', 5000.00),
  (25, 'Cetirizina 10 mg', 'MK', 4, 'Caja x 10 tabletas', 6500.00),
  (26, 'Desloratadina 5 mg', 'La Sante', 4, 'Caja x 10 tabletas', 9000.00),
  (27, 'Fexofenadina 120 mg', 'Sanofi', 4, 'Caja x 10 tabletas', 13000.00),
  (28, 'Loratadina jarabe 5 mg/5 ml', 'Genfar', 4, 'Frasco x 100 ml', 8500.00),

  -- VITAMINAS Y SUPLEMENTOS (categoria 5)
  (7, 'Vitamina C 500 mg', 'MK', 5, 'Frasco x 30 tabletas', 9000.00),
  (8, 'Complejo B', 'Procaps', 5, 'Caja x 30 tabletas', 11000.00),
  (29, 'Vitamina D3 1000 UI', 'Procaps', 5, 'Frasco x 30 capsulas', 15000.00),
  (30, 'Vitamina E 400 UI', 'Healthy America', 5, 'Frasco x 30 capsulas', 17000.00),
  (31, 'Vitamina B12 1000 mcg', 'MK', 5, 'Frasco x 30 tabletas', 12000.00),
  (32, 'Multivitaminico para adultos', 'Centrum', 5, 'Frasco x 30 tabletas', 18000.00),
  (33, 'Zinc 20 mg', 'Healthy America', 5, 'Frasco x 30 tabletas', 10000.00),
  (34, 'Calcio con vitamina D', 'Caltrate', 5, 'Frasco x 30 tabletas', 16000.00),

  -- PRIMEROS AUXILIOS (categoria 6)
  (9, 'Alcohol antiseptico 350 ml', 'JGB', 6, 'Frasco x 350 ml', 6500.00),
  (10, 'Gasa esteril', 'Sterilux', 6, 'Paquete x 5 unidades', 3000.00),
  (11, 'Curas adhesivas', 'Nexcare', 6, 'Caja x 20 unidades', 4000.00),
  (35, 'Agua oxigenada 3%', 'JGB', 6, 'Frasco x 120 ml', 4500.00),
  (36, 'Solucion salina 0.9%', 'Baxter', 6, 'Frasco x 500 ml', 7500.00),
  (37, 'Algodon', 'JGB', 6, 'Bolsa x 100 g', 5000.00),
  (38, 'Esparadrapo microporoso', '3M', 6, 'Rollo x 5 cm', 5500.00),
  (39, 'Venda elastica 5 cm', '3M', 6, 'Rollo x 5 cm', 6500.00),
  (40, 'Venda elastica 10 cm', '3M', 6, 'Rollo x 10 cm', 8500.00),
  (41, 'Guantes desechables', 'BD', 6, 'Caja x 100 unidades', 22000.00),
  (42, 'Tapabocas desechables', '3M', 6, 'Caja x 50 unidades', 18000.00),
  (43, 'Termometro digital', 'Microlife', 6, 'Unidad', 15000.00),
  (44, 'Jeringa esteril 5 ml', 'BD', 6, 'Unidad', 1500.00),
  (45, 'Jeringa esteril 10 ml', 'BD', 6, 'Unidad', 2000.00),
  (46, 'Curitas infantiles', 'Nexcare', 6, 'Caja x 20 unidades', 4500.00),
  (47, 'Crema para quemaduras', 'Bepanthen', 6, 'Tubo x 30 g', 11000.00),
  (48, 'Gel antibacterial', 'JGB', 6, 'Frasco x 250 ml', 8000.00),
  (49, 'Mascarilla para nebulizar', 'Omron', 6, 'Unidad', 12000.00),
  (50, 'Botiquin basico', 'Nexcare', 6, 'Kit x 1 unidad', 35000.00),

  -- HIDRATACION ORAL (categoria 7)
  (12, 'Suero oral', 'Pedialyte', 7, 'Sobre para preparar 500 ml', 3500.00);

-- inventario inicial de los 50 productos en las tres bodegas
-- Datos de demostracion: las cantidades son el stock actual y no se
-- reconstruyen sumando los movimientos de ejemplo de mas abajo.
-- Los productos 1 al 12 conservan las cantidades de prueba originales.
-- Los productos nuevos reciben cantidades variadas para probar consultas y alertas.
INSERT INTO inventario (producto_id, bodega_id, cantidad) VALUES
  (1, 1, 0), (2, 1, 45), (3, 1, 25),
  (4, 1, 18), (5, 1, 30), (6, 1, 22),
  (7, 1, 40), (8, 1, 15), (9, 1, 60),
  (10, 1, 8), (11, 1, 35), (12, 1, 50),
  (13, 1, 50), (14, 1, 11), (15, 1, 18),
  (16, 1, 25), (17, 1, 32), (18, 1, 39),
  (19, 1, 46), (20, 1, 7), (21, 1, 14),
  (22, 1, 21), (23, 1, 28), (24, 1, 35),
  (25, 1, 42), (26, 1, 49), (27, 1, 10),
  (28, 1, 17), (29, 1, 24), (30, 1, 31),
  (31, 1, 38), (32, 1, 45), (33, 1, 6),
  (34, 1, 13), (35, 1, 20), (36, 1, 27),
  (37, 1, 34), (38, 1, 41), (39, 1, 48),
  (40, 1, 9), (41, 1, 16), (42, 1, 23),
  (43, 1, 30), (44, 1, 37), (45, 1, 44),
  (46, 1, 5), (47, 1, 12), (48, 1, 19),
  (49, 1, 26), (50, 1, 33),
  (1, 2, 30), (2, 2, 70), (3, 2, 40),
  (4, 2, 25), (5, 2, 50), (6, 2, 35),
  (7, 2, 65), (8, 2, 28), (9, 2, 90),
  (10, 2, 50), (11, 2, 45), (12, 2, 60),
  (13, 2, 31), (14, 2, 42), (15, 2, 53),
  (16, 2, 64), (17, 2, 14), (18, 2, 25),
  (19, 2, 36), (20, 2, 47), (21, 2, 58),
  (22, 2, 69), (23, 2, 19), (24, 2, 30),
  (25, 2, 41), (26, 2, 52), (27, 2, 63),
  (28, 2, 13), (29, 2, 24), (30, 2, 35),
  (31, 2, 46), (32, 2, 57), (33, 2, 68),
  (34, 2, 18), (35, 2, 29), (36, 2, 40),
  (37, 2, 51), (38, 2, 62), (39, 2, 12),
  (40, 2, 23), (41, 2, 34), (42, 2, 45),
  (43, 2, 56), (44, 2, 67), (45, 2, 17),
  (46, 2, 28), (47, 2, 39), (48, 2, 50),
  (49, 2, 61), (50, 2, 11),
  (1, 3, 120), (2, 3, 80), (3, 3, 55),
  (4, 3, 30), (5, 3, 5), (6, 3, 60),
  (7, 3, 90), (8, 3, 40), (9, 3, 100),
  (10, 3, 75), (11, 3, 50), (12, 3, 85),
  (13, 3, 22), (14, 3, 35), (15, 3, 48),
  (16, 3, 61), (17, 3, 74), (18, 3, 87),
  (19, 3, 19), (20, 3, 32), (21, 3, 45),
  (22, 3, 58), (23, 3, 71), (24, 3, 84),
  (25, 3, 16), (26, 3, 29), (27, 3, 42),
  (28, 3, 55), (29, 3, 68), (30, 3, 81),
  (31, 3, 94), (32, 3, 26), (33, 3, 39),
  (34, 3, 52), (35, 3, 65), (36, 3, 78),
  (37, 3, 91), (38, 3, 23), (39, 3, 36),
  (40, 3, 49), (41, 3, 62), (42, 3, 75),
  (43, 3, 88), (44, 3, 20), (45, 3, 33),
  (46, 3, 46), (47, 3, 59), (48, 3, 72),
  (49, 3, 85), (50, 3, 17);

-- movimientos de ejemplo
INSERT INTO movimiento
  (id, fecha, tipo, usuario_id, bodega_origen_id, bodega_destino_id, observacion) VALUES
  (1, '2026-11-20 09:30:00', 'ENTRADA', 8, NULL, 2, 'Compra a proveedor'),
  (2, '2026-11-22 10:15:00', 'ENTRADA', 13, NULL, 3, 'Compra a proveedor'),
  (3, '2026-11-25 16:40:00', 'SALIDA', 5, 1, NULL, 'Venta de mostrador'),
  (4, '2026-11-28 11:05:00', 'TRANSFERENCIA', 8, 2, 1, 'Reposicion para Bucaramanga');

INSERT INTO detalle_movimiento (movimiento_id, producto_id, cantidad) VALUES
  (1, 1, 100),
  (1, 2, 60),
  (2, 7, 80),
  (2, 6, 40),
  (3, 1, 30),
  (3, 9, 10),
  (4, 2, 20);

-- solicitudes de transferencia de ejemplo
-- La solicitud guarda la informacion general; los productos van en detalle_solicitud.
INSERT INTO solicitud_transferencia
  (id, fecha, estado, usuario_solicitante_id, bodega_destino_id, bodega_origen_id,
   observacion, usuario_respuesta_id, fecha_respuesta, movimiento_id) VALUES
  (1, '2026-11-28 10:30:00', 'APROBADA', 5, 1, 2, 'Se esta acabando', 8, '2026-11-28 11:05:00', 4),
  (2, '2026-12-02 14:20:00', 'RECHAZADA', 15, 3, 1, 'Necesitamos para la semana', 3, '2026-12-02 15:00:00', NULL),
  (3, '2026-12-03 08:20:00', 'PENDIENTE', 5, 1, 2, 'Se acabo en Bucaramanga', NULL, NULL, NULL);

-- productos y cantidades de cada solicitud
INSERT INTO detalle_solicitud (solicitud_id, producto_id, cantidad) VALUES
  (1, 2, 20),
  (2, 5, 10),
  (3, 1, 30);



-- historial_precio queda vacio inicialmente.
-- Los precios vigentes estan en producto.precio.
-- Cada cambio futuro debe registrar precio anterior, precio nuevo y usuario responsable.

-- consultas opcionales para verificar la carga:
-- SELECT COUNT(*) AS total_productos FROM producto;
-- SELECT c.nombre, COUNT(p.id) AS total
-- FROM categoria c LEFT JOIN producto p ON p.categoria_id = c.id
-- GROUP BY c.id, c.nombre ORDER BY c.id;
-- SELECT COUNT(*) AS registros_inventario FROM inventario;
