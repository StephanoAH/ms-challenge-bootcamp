-- Estructura base de bootcamps
-- Tabla principal para almacenar el catálogo de bootcamps con nombre único y descripción.

CREATE TABLE IF NOT EXISTS bootcamps (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL COMMENT 'Nombre único del bootcamp',
    description VARCHAR(255) NOT NULL COMMENT 'Descripción general del bootcamp',
    CONSTRAINT uk_bootcamps_name UNIQUE (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
