USE gimnasio;

DROP TABLE IF EXISTS reservas_clase;
DROP TABLE IF EXISTS socios;

CREATE TABLE socios (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    dni VARCHAR(15) NOT NULL UNIQUE,
    cuota_mensual DECIMAL(8,2) NOT NULL CHECK (cuota_mensual > 0),
    activo BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE reservas_clase (
    id INT AUTO_INCREMENT PRIMARY KEY,
    actividad VARCHAR(100) NOT NULL,
    sala VARCHAR(50) NOT NULL,
    precio_extra DECIMAL(8,2) NOT NULL DEFAULT 0.00 CHECK (precio_extra >= 0),
    estado VARCHAR(20) NOT NULL DEFAULT 'CONFIRMADA',
    fecha_reserva DATE NOT NULL,
    id_socio INT NOT NULL,
    CONSTRAINT fk_reservas_socio
        FOREIGN KEY (id_socio) REFERENCES socios(id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT
);
