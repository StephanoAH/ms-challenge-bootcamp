-- HU 7: Inscripción en bootcamps
-- Índice sobre la fecha de lanzamiento para optimizar la validación de cruces
-- de calendario cuando una persona se inscribe en múltiples bootcamps.

ALTER TABLE bootcamps
    ADD INDEX idx_bootcamps_launch_date (launch_date);
