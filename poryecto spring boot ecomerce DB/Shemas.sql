-- =====================================================
-- Esquema de ecommerce - MySQL 8.x (compatible con Workbench)
-- =====================================================
DROP DATABASE IF EXISTS ecommerce;
CREATE DATABASE ecommerce
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;
USE ecommerce;

-- -----------------------------------------------------
-- usuarios (administrador). Sin relaciones con otras tablas
-- -----------------------------------------------------
CREATE TABLE usuarios (
  id         INT UNSIGNED NOT NULL AUTO_INCREMENT,
  nombre     VARCHAR(100) NOT NULL,
  email      VARCHAR(150) NOT NULL,
  password   VARCHAR(255) NOT NULL,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uq_usuarios_email (email)
) ENGINE=InnoDB;

-- -----------------------------------------------------
-- categoria_producto
-- -----------------------------------------------------
CREATE TABLE categoria_producto (
  id     INT UNSIGNED NOT NULL AUTO_INCREMENT,
  nombre VARCHAR(100) NOT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uq_categoria_nombre (nombre)
) ENGINE=InnoDB;

-- -----------------------------------------------------
-- producto
-- -----------------------------------------------------
CREATE TABLE producto (
  id           INT UNSIGNED NOT NULL AUTO_INCREMENT,
  categoria_id INT UNSIGNED NOT NULL,
  nombre       VARCHAR(150) NOT NULL,
  descripcion  TEXT NULL,
  precio       DECIMAL(10,2) NOT NULL CHECK (precio >= 0),
  cantidad     INT UNSIGNED NOT NULL DEFAULT 0,   -- stock disponible
  imagen       VARCHAR(255) NULL,                 -- URL o ruta de la imagen
  PRIMARY KEY (id),
  KEY idx_producto_categoria (categoria_id),
  CONSTRAINT fk_producto_categoria
    FOREIGN KEY (categoria_id) REFERENCES categoria_producto (id)
    ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB;

-- -----------------------------------------------------
-- cliente
-- -----------------------------------------------------
CREATE TABLE cliente (
  id        INT UNSIGNED NOT NULL AUTO_INCREMENT,
  nombres   VARCHAR(100) NOT NULL,
  apellidos VARCHAR(100) NOT NULL,
  email     VARCHAR(150) NOT NULL,
  phone     VARCHAR(30)  NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uq_cliente_email (email)
) ENGINE=InnoDB;

-- -----------------------------------------------------
-- pedido
-- -----------------------------------------------------
CREATE TABLE pedido (
  id          INT UNSIGNED NOT NULL AUTO_INCREMENT,
  cliente_id  INT UNSIGNED NOT NULL,
  status      ENUM('pending','paid','shipped','delivered','cancelled')
              NOT NULL DEFAULT 'pending',
  envio       DECIMAL(10,2) NOT NULL DEFAULT 0.00,
  total       DECIMAL(10,2) NOT NULL DEFAULT 0.00,
  metodo_pago VARCHAR(50) NULL,
  pago        BOOLEAN NOT NULL DEFAULT FALSE,
  created_at  TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  KEY idx_pedido_cliente (cliente_id),
  CONSTRAINT fk_pedido_cliente
    FOREIGN KEY (cliente_id) REFERENCES cliente (id)
    ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB;

-- -----------------------------------------------------
-- detalle_pedido
-- -----------------------------------------------------
CREATE TABLE detalle_pedido (
  id              INT UNSIGNED NOT NULL AUTO_INCREMENT,
  pedido_id       INT UNSIGNED NOT NULL,
  producto_id     INT UNSIGNED NOT NULL,
  cantidad        INT UNSIGNED NOT NULL CHECK (cantidad > 0),
  precio_unitario DECIMAL(10,2) NOT NULL CHECK (precio_unitario >= 0),
  PRIMARY KEY (id),
  KEY idx_detalle_pedido (pedido_id),
  KEY idx_detalle_producto (producto_id),
  CONSTRAINT fk_detalle_pedido
    FOREIGN KEY (pedido_id) REFERENCES pedido (id)
    ON UPDATE CASCADE ON DELETE CASCADE,
  CONSTRAINT fk_detalle_producto
    FOREIGN KEY (producto_id) REFERENCES producto (id)
    ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB;