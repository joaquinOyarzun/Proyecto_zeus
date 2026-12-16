-- MySQL 8.0.16 o superior. No elimina datos existentes.
CREATE DATABASE IF NOT EXISTS gimzeus CHARACTER SET utf8mb4;
USE gimzeus;
CREATE TABLE IF NOT EXISTS cliente (
    rut VARCHAR(10) PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    correo VARCHAR(120) NOT NULL,
    telefono CHAR(9) NOT NULL,
    CHECK (telefono REGEXP '^[0-9]{9}$')
) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS secuencia_membresia (
    id INT PRIMARY KEY, ultimo INT NOT NULL,
    CHECK (id=1 AND ultimo BETWEEN 0 AND 9999)
) ENGINE=InnoDB;
INSERT IGNORE INTO secuencia_membresia VALUES (1,0);
CREATE TABLE IF NOT EXISTS membresia (
    codigo CHAR(8) PRIMARY KEY,
    rut_cliente VARCHAR(10) NOT NULL,
    tipo ENUM('Mensual','Anual') NOT NULL,
    fecha_inicio DATE NOT NULL,
    fecha_termino DATE NOT NULL,
    estado ENUM('ACTIVA','SUSPENDIDA','VENCIDA') NOT NULL DEFAULT 'ACTIVA',
    precio_base INT NOT NULL,
    meses INT, clases INT, dias_congelacion INT, descuento INT, sesiones INT,
    CONSTRAINT fk_cliente FOREIGN KEY (rut_cliente) REFERENCES cliente(rut),
    CHECK (codigo REGEXP '^MEM-[0-9]{4}$' AND codigo <> 'MEM-0000'),
    CHECK (fecha_termino >= fecha_inicio AND precio_base > 0),
    CHECK ((tipo='Mensual' AND meses IS NOT NULL AND meses>0 AND clases IS NOT NULL AND clases>0 AND dias_congelacion IS NOT NULL AND dias_congelacion>0 AND descuento IS NULL AND sesiones IS NULL)
       OR (tipo='Anual' AND meses IS NULL AND clases IS NULL AND dias_congelacion IS NULL AND descuento IS NOT NULL AND descuento BETWEEN 1 AND 99 AND sesiones IS NOT NULL AND sesiones>0))
) ENGINE=InnoDB;
-- Datos de demostración ficticios opcionales: ejecutar por separado datos_demo.sql.
