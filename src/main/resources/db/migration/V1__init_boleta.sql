CREATE TABLE IF NOT EXISTS boleta (
    id_boleta     BIGINT AUTO_INCREMENT PRIMARY KEY,
    id_pedido     BIGINT        NOT NULL,
    id_cliente    BIGINT        NOT NULL,
    id_mesa       BIGINT        NOT NULL,
    fecha_emision TIMESTAMP     DEFAULT CURRENT_TIMESTAMP,
    subtotal      DECIMAL(10,2) NOT NULL,
    impuesto      DECIMAL(10,2) NOT NULL,
    total         DECIMAL(10,2) NOT NULL,
    metodo_pago   VARCHAR(50)   NOT NULL,
    estado        VARCHAR(20)   NOT NULL
);
