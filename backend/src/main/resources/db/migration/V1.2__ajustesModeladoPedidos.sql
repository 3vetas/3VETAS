-- Incorporar el coste del servicio de corte al pedido.
-- Permite conservar el desglose económico de cada pedido.
-- El valor predeterminado garantiza la compatibilidad
-- con los registros existentes.

ALTER TABLE PEDIDOS
    ADD COLUMN coste_corte DECIMAL(10,2) NOT NULL DEFAULT 0.00
    AFTER estado;

-- Permitir el registro de transiciones automáticas de estado
-- realizadas por la API sin la intervención de un usuario.
-- Un identificador de usuario nulo representa una acción del sistema.

ALTER TABLE PEDIDO_ESTADOS
    MODIFY COLUMN ID_usuario INT NULL;