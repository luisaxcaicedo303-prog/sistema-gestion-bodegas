-- Ejecutar una sola vez en la base de datos drogueria.
-- Permite conservar la observacion original y agregar el motivo de respuesta
-- (por ejemplo, el motivo de rechazo) sin truncarlo.
ALTER TABLE solicitud_transferencia
MODIFY COLUMN observacion VARCHAR(700) NULL;
