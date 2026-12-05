DROP DATABASE IF EXISTS biblioteca_municipal;
CREATE DATABASE biblioteca_municipal CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE biblioteca_municipal;
CREATE TABLE socio (
    rut VARCHAR(10) NOT NULL,
    nombre VARCHAR(60) NOT NULL,
    telefono CHAR(9) NOT NULL,
    PRIMARY KEY (rut)
);

CREATE TABLE prestamo (
  codigo           CHAR(9)      NOT NULL,
  tipo             VARCHAR(10)  NOT NULL,
  titulo           VARCHAR(100) NOT NULL,
  anio_publicacion INT          NOT NULL,
  fecha_prestamo   DATE         NOT NULL,
  fecha_devolucion DATE         NULL,
  dias_prestamo    INT          NOT NULL,
  estado           VARCHAR(12)  NOT NULL,
  rut_socio        VARCHAR(10)  NOT NULL,
  PRIMARY KEY (codigo),
  CONSTRAINT fk_prestamo_socio FOREIGN KEY (rut_socio) REFERENCES socio (rut)
);

CREATE TABLE prestamo_libro (
    codigo CHAR(9) NOT NULL,
    paginas INT NOT NULL,
    genero VARCHAR(10) NOT NULL,
    renovaciones INT NOT NULL DEFAULT 0,
    PRIMARY KEY (codigo),
    CONSTRAINT fk_libro_prestamo FOREIGN KEY (codigo) REFERENCES prestamo (codigo)
        ON DELETE CASCADE,
    CONSTRAINT ck_libro_genero CHECK (genero IN ('Novela', 'Ensayo', 'Técnico', 'Infantil')),
    CONSTRAINT ck_libro_renovaciones CHECK (renovaciones >= 0)
);

CREATE TABLE prestamo_revista (
    codigo CHAR(9) NOT NULL,
    numero_edicion INT NOT NULL,
    periodicidad VARCHAR(10) NOT NULL,
    renovaciones INT NOT NULL DEFAULT 0,
    PRIMARY KEY (codigo),
    CONSTRAINT fk_revista_prestamo FOREIGN KEY (codigo) REFERENCES prestamo (codigo)
        ON DELETE CASCADE,
    CONSTRAINT ck_revista_period CHECK (periodicidad IN ('Semanal', 'Mensual', 'Anual')),
    CONSTRAINT ck_revista_renovaciones CHECK (renovaciones >= 0)
);

CREATE TABLE prestamo_tesis (
    codigo CHAR(9) NOT NULL,
    nivel VARCHAR(10) NOT NULL,
    paginas INT NOT NULL,
    PRIMARY KEY (codigo),
    CONSTRAINT fk_tesis_prestamo FOREIGN KEY (codigo) REFERENCES prestamo (codigo)
        ON DELETE CASCADE,
    CONSTRAINT ck_tesis_nivel CHECK (nivel IN ('Pregrado', 'Magíster', 'Doctorado'))
);