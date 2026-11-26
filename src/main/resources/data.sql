-- Datos de prueba del taller. El orden respeta las llaves foráneas:
-- cliente -> vehiculo -> servicio -> repuesto.
-- Los ids son autogenerados; las FK se buscan con subconsultas para no depender de ids fijos.

INSERT INTO cliente (nombre, telefono, correo, direccion) VALUES
  ('Carlos Andrés Restrepo', '3104567890', 'carlos.restrepo@gmail.com', 'Calle 5 # 38-25, Cali'),
  ('María Fernanda Gómez', '3157891234', 'mafe.gomez@hotmail.com', 'Carrera 43A # 1-50, Medellín'),
  ('Juan David Ospina', '3001234567', 'jdospina@outlook.com', 'Avenida 19 # 104-37, Bogotá');

INSERT INTO vehiculo (placa, marca, modelo, tipo, cliente_id) VALUES
  ('KLM-482', 'Chevrolet', 'Spark GT 2019', 'Automóvil', (SELECT id FROM cliente WHERE correo = 'carlos.restrepo@gmail.com')),
  ('HRT-915', 'Renault', 'Duster 2021', 'Camioneta', (SELECT id FROM cliente WHERE correo = 'mafe.gomez@hotmail.com')),
  ('XZB-73F', 'Yamaha', 'NMAX 155 2022', 'Motocicleta', (SELECT id FROM cliente WHERE correo = 'jdospina@outlook.com')),
  ('DEP-210', 'Mazda', '2 Sedán 2020', 'Automóvil', (SELECT id FROM cliente WHERE correo = 'carlos.restrepo@gmail.com'));

INSERT INTO servicio (fecha, descripcion, costo, vehiculo_id) VALUES
  ('2026-10-14', 'Cambio de aceite y filtro', 180000, (SELECT id FROM vehiculo WHERE placa = 'KLM-482')),
  ('2026-10-28', 'Cambio de pastillas de freno delanteras', 320000, (SELECT id FROM vehiculo WHERE placa = 'HRT-915')),
  ('2026-11-10', 'Sincronización y revisión general', 450000, (SELECT id FROM vehiculo WHERE placa = 'DEP-210')),
  ('2026-11-20', 'Cambio de kit de arrastre', 260000, (SELECT id FROM vehiculo WHERE placa = 'XZB-73F'));

INSERT INTO repuesto (nombre, precio, servicio_id) VALUES
  ('Aceite Mobil Super 20W-50 (galón)', 95000, (SELECT id FROM servicio WHERE descripcion = 'Cambio de aceite y filtro')),
  ('Filtro de aceite Bosch', 28000, (SELECT id FROM servicio WHERE descripcion = 'Cambio de aceite y filtro')),
  ('Pastillas de freno Brembo', 210000, (SELECT id FROM servicio WHERE descripcion = 'Cambio de pastillas de freno delanteras')),
  ('Bujías NGK (juego x4)', 120000, (SELECT id FROM servicio WHERE descripcion = 'Sincronización y revisión general')),
  ('Kit de arrastre Yamaha original', 185000, (SELECT id FROM servicio WHERE descripcion = 'Cambio de kit de arrastre'));
