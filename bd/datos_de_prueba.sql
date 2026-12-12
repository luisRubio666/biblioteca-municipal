-- Reinicio completo y coherente de datos de prueba para biblioteca_municipal
-- Fecha de referencia: 2026-12-12

USE biblioteca_municipal;

-- 1. Eliminar todos los registros actuales (orden por llaves foráneas)
DELETE FROM prestamo_libro;
DELETE FROM prestamo_revista;
DELETE FROM prestamo_tesis;
DELETE FROM prestamo;
DELETE FROM socio;

-- 2. Insertar socios
INSERT INTO socio (rut, nombre, telefono) VALUES
                                              ('11111111-1', 'Ana Torres Rojas',    '912345001'),
                                              ('22222222-2', 'Pedro Soto Vega',     '912345002'),
                                              ('33333333-3', 'María Fuentes Díaz',  '912345003'),
                                              ('44444444-4', 'Diego Navarro Paz',   '912345004');

-- 3. Insertar préstamos con los 4 estados y fechas válidas respecto al 2026-12-12
INSERT INTO prestamo
(codigo, tipo, titulo, anio_publicacion, fecha_prestamo, fecha_devolucion, dias_prestamo, estado, rut_socio)
VALUES
-- Socio 11111111-1 (3 préstamos -> aplica 10% descuento por volumen)
-- Atrasado real: prestado el 2026-11-20 por 10 días (venció el 2026-11-30 -> 12 días de atraso)
('BIB-00001', 'Libro',   'Introducción a la programación',            2019, '2026-11-20', NULL,         10, 'Atrasado',   '11111111-1'),
-- Prestado vigente (sin atraso): prestado el 2026-12-08 por 7 días (vence el 2026-12-15 -> 0 días atraso)
('BIB-00002', 'Revista', 'Revista de Ciencia y Tecnología',           2025, '2026-12-08', NULL,          7, 'Prestado',   '11111111-1'),
-- Solicitado vigente: fecha 2026-12-12 por 15 días (vence el 2026-12-27 -> 0 días atraso)
('BIB-00003', 'Tesis',   'Sistemas de gestión para pequeñas empresas', 2022, '2026-12-12', NULL,         15, 'Solicitado', '11111111-1'),

-- Socio 22222222-2
-- Prestado vigente con 1 renovación (sin atraso): prestado el 2026-12-01 por 14 días (vence 2026-12-15)
('BIB-00004', 'Libro',   'Cuentos del sur',                           2015, '2026-12-01', NULL,         14, 'Prestado',   '22222222-2'),
-- Devuelto a tiempo: prestado el 2026-10-15 por 15 días, devuelto el 2026-10-28
('BIB-00005', 'Libro',   'Historia de Chile para niños',              2020, '2026-10-15', '2026-10-28', 15, 'Devuelto',   '22222222-2'),

-- Socio 33333333-3
-- Atrasado real: prestado el 2026-11-28 por 7 días (venció el 2026-12-05 -> 7 días de atraso)
('BIB-00006', 'Revista', 'Naturaleza Hoy',                            2026, '2026-11-28', NULL,          7, 'Atrasado',   '33333333-3'),
-- Devuelto: prestado el 2026-10-01 por 15 días, devuelto el 2026-10-12
('BIB-00007', 'Tesis',   'Energías renovables en la región',          2023, '2026-10-01', '2026-10-12', 15, 'Devuelto',   '33333333-3'),

-- Socio 44444444-4
-- Solicitado vigente: fecha 2026-12-11 por 10 días (vence el 2026-12-21 -> 0 días atraso)
('BIB-00008', 'Libro',   'Manual de jardinería',                      2018, '2026-12-11', NULL,         10, 'Solicitado', '44444444-4');

-- 4. Insertar datos específicos por subtipo
INSERT INTO prestamo_libro (codigo, paginas, genero, renovaciones) VALUES
                                                                       ('BIB-00001', 420, 'Técnico',  0),
                                                                       ('BIB-00004', 210, 'Novela',   1),
                                                                       ('BIB-00005',  96, 'Infantil', 0),
                                                                       ('BIB-00008', 150, 'Técnico',  0);

INSERT INTO prestamo_revista (codigo, numero_edicion, periodicidad, renovaciones) VALUES
                                                                                      ('BIB-00002', 87, 'Mensual', 0),
                                                                                      ('BIB-00006', 12, 'Semanal', 0);

INSERT INTO prestamo_tesis (codigo, nivel, paginas) VALUES
                                                        ('BIB-00003', 'Magíster',  180),
                                                        ('BIB-00007', 'Doctorado', 310);