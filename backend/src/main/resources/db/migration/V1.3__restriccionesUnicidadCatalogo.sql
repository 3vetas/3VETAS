-- Incorporar restricciones de unicidad al catálogo.
-- Evitar registros duplicados de tipos de tablero,
-- formatos y grosores.

ALTER TABLE TIPOS_TABLERO
    ADD CONSTRAINT uq_tipos_tablero_nombre
    UNIQUE (nombre);

ALTER TABLE FORMATOS
    ADD CONSTRAINT uq_formatos_dimensiones
    UNIQUE (ancho_mm, alto_mm);

ALTER TABLE GROSORES
    ADD CONSTRAINT uq_grosores_valor
    UNIQUE (valor_mm);
