-- Datos de prueba ficticios para la base biblioteca_municipal
-- Ejecutar despues de biblioteca_municipal.sql

USE biblioteca_municipal;

-- Socios
INSERT INTO socio (rut, nombre, telefono) VALUES
('11111111-1', 'Ana Torres Rojas',    '912345001'),
('22222222-2', 'Pedro Soto Vega',     '912345002'),
('33333333-3', 'María Fuentes Díaz',  '912345003'),
('44444444-4', 'Diego Navarro Paz',   '912345004');

-- Préstamos (datos comunes)
INSERT INTO prestamo
    (codigo, tipo, titulo, anio_publicacion, fecha_prestamo, fecha_devolucion, dias_prestamo, estado, rut_socio)
VALUES

('BIB-00001', 'Libro',   'Introducción a la programación',          2019, '2026-11-10', NULL,         10, 'Prestado',   '11111111-1'),
('BIB-00002', 'Revista', 'Revista de Ciencia y Tecnología',         2025, '2026-12-01', NULL,          7, 'Prestado',   '11111111-1'),
('BIB-00003', 'Tesis',   'Sistemas de gestión para pequeñas empresas', 2022, '2026-12-03', NULL,      15, 'Solicitado', '11111111-1'),

('BIB-00004', 'Libro',   'Cuentos del sur',                         2015, '2026-11-20', NULL,         21, 'Prestado',   '22222222-2'),
('BIB-00005', 'Libro',   'Historia de Chile para niños',            2020, '2026-10-15', '2026-11-05', 15, 'Devuelto',   '22222222-2'),

('BIB-00006', 'Revista', 'Naturaleza Hoy',                          2026, '2026-11-25', NULL,          7, 'Prestado',   '33333333-3'),
('BIB-00007', 'Tesis',   'Energías renovables en la región',        2023, '2026-10-01', '2026-10-12', 15, 'Devuelto',   '33333333-3'),
socio
('BIB-00008', 'Libro',   'Manual de jardinería',                    2018, '2026-12-04', NULL,         10, 'Solicitado', '44444444-4');

-- Datos propios de cada tipo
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