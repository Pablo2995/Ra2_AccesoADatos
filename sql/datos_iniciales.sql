USE gimnasio;

INSERT INTO socios (nombre, dni, cuota_mensual, activo) VALUES
('Lucía Martín', '12345678A', 39.90, TRUE),
('Diego Navarro', '23456789B', 49.90, TRUE),
('Sara Jiménez', '34567890C', 29.90, TRUE);

INSERT INTO reservas_clase (actividad, sala, precio_extra, estado, fecha_reserva, id_socio) VALUES
('Spinning', 'Sala Ciclo 1', 0.00, 'CONFIRMADA', '2026-12-01', 1),
('CrossFit', 'Box Principal', 15.00, 'EN_CURSO', '2026-12-03', 2),
('Pilates', 'Sala Zen', 0.00, 'PENDIENTE', '2026-12-05', 3),
('Boxeo Técnico', 'Ring / Saco', 10.00, 'PENDIENTE', '2026-12-08', 1);
