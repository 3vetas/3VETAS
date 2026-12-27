-- Incorporar la versión de credenciales para permitir la invalidación
-- de los tokens JWT y los códigos de autenticación anteriores al
-- restablecimiento de la contraseña.

ALTER TABLE USUARIOS
    ADD COLUMN version_credenciales INT NOT NULL DEFAULT 0
    AFTER password_hash;