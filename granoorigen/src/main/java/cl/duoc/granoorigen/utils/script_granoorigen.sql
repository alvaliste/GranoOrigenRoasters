-- Base de datos GranoOrigen Roasters (MySQL / XAMPP)
-- Ejecutar completo antes de iniciar la aplicación.

CREATE DATABASE IF NOT EXISTS tostaduria_granoorigen;
USE tostaduria_granoorigen;

DROP TABLE IF EXISTS lote_tueste;
DROP TABLE IF EXISTS maestro_tostador;

CREATE TABLE maestro_tostador (
    codigo_tostador       VARCHAR(20)  NOT NULL PRIMARY KEY,
    nombre_completo       VARCHAR(100) NOT NULL,
    certificacion_qgrader BOOLEAN      NOT NULL
);

CREATE TABLE lote_tueste (
    codigo_lote              VARCHAR(11)  NOT NULL PRIMARY KEY,   -- formato CAF-XX-0000
    variedad_grano           VARCHAR(80)  NOT NULL,
    peso_verde_kg            DECIMAL(5,1) NOT NULL,                -- 1,0 a 150,0
    estado                   VARCHAR(20)  NOT NULL DEFAULT 'RECEPCION_VERDE',
    codigo_tostador          VARCHAR(20)  NOT NULL,
    fecha_consumo_preferente DATE         NOT NULL,
    tipo                     VARCHAR(10)  NOT NULL,                -- FILTRO / ESPRESSO
    nivel_acidez             INT          NULL,                    -- 1 a 10
    perfil_tueste            VARCHAR(15)  NULL,                    -- Claro / Medio Claro
    notas_florales           BOOLEAN      NULL,
    porcentaje_robusta       INT          NULL,                    -- 0 a 50
    tiempo_desarrollo_seg    INT          NULL,                    -- 15 a 300
    descafeinado_natural     BOOLEAN      NULL,
    CONSTRAINT fk_lote_tostador FOREIGN KEY (codigo_tostador) REFERENCES maestro_tostador(codigo_tostador),
    CONSTRAINT ck_peso   CHECK (peso_verde_kg BETWEEN 1.0 AND 150.0),
    CONSTRAINT ck_estado CHECK (estado IN ('RECEPCION_VERDE','EN_TOSTADORA','EN_REPOSO','EMPAQUETADO')),
    CONSTRAINT ck_tipo   CHECK (tipo IN ('FILTRO','ESPRESSO'))
);

-- Datos ficticios
INSERT INTO maestro_tostador(codigo_tostador, nombre_completo, certificacion_qgrader) VALUES
('TOS-001', 'Valentina Rojas Fuentes', TRUE),
('TOS-002', 'Matías Soto Herrera', FALSE);

INSERT INTO lote_tueste(codigo_lote, variedad_grano, peso_verde_kg, estado, codigo_tostador, fecha_consumo_preferente,
                        tipo, nivel_acidez, perfil_tueste, notas_florales, porcentaje_robusta, tiempo_desarrollo_seg, descafeinado_natural)
VALUES
('CAF-ET-0412', 'Heirloom Etíope',      45.5,  'RECEPCION_VERDE', 'TOS-001', DATE_ADD(CURDATE(), INTERVAL 6 MONTH), 'FILTRO',   8,    'Claro', TRUE,  NULL, NULL, NULL),
('CAF-CO-1085', 'Caturra Colombiano',   80.0,  'EN_TOSTADORA',    'TOS-001', DATE_ADD(CURDATE(), INTERVAL 8 MONTH), 'ESPRESSO', NULL, NULL,    NULL,  10,   75,   FALSE),
('CAF-BR-0230', 'Bourbon Brasileño',    120.0, 'EN_REPOSO',       'TOS-002', DATE_ADD(CURDATE(), INTERVAL 5 MONTH), 'ESPRESSO', NULL, NULL,    NULL,  40,   120,  TRUE);
