-- creacion de usuario
CREATE DATABASE IF NOT EXISTS biblioteca_municipal;

CREATE USER IF NOT EXISTS 'biblioteca_mun'@'localhost' IDENTIFIED BY 'TU_CONTRASEÑA_AQUI';
GRANT ALL PRIVILEGES ON biblioteca_municipal.* TO 'biblioteca_mun'@'localhost';
FLUSH PRIVILEGES;