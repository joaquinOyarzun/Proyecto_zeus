USE gimzeus;
-- Datos ficticios para pruebas. Usar en base recién creada.
INSERT INTO cliente VALUES ('11111111-1','Cliente Ejemplo Uno','uno@example.com','912345678'), ('22222222-2','Cliente Ejemplo Dos','dos@example.com','987654321');
INSERT INTO membresia(codigo,rut_cliente,tipo,fecha_inicio,fecha_termino,estado,precio_base,meses,clases,dias_congelacion,descuento,sesiones) VALUES
('MEM-0001','11111111-1','Mensual','2026-01-01','2026-03-31','ACTIVA',20000,3,12,5,NULL,NULL),
('MEM-0002','22222222-2','Anual','2026-01-01','2026-12-31','ACTIVA',240000,NULL,NULL,NULL,15,12);
UPDATE secuencia_membresia SET ultimo=2 WHERE id=1 AND ultimo=0;
