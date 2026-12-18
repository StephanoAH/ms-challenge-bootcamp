-- HU 4: Registrar bootcamp
-- Se agregan la fecha de lanzamiento y la duración (en días) requeridas para programar
-- el inicio de los bootcamps y garantizar que la duración sea siempre positiva.

ALTER TABLE bootcamps
    ADD COLUMN launch_date DATE NOT NULL COMMENT 'Fecha de lanzamiento del bootcamp',
    ADD COLUMN duration INT NOT NULL COMMENT 'Duración del bootcamp en días',
    ADD CONSTRAINT chk_bootcamps_duration_positive CHECK (duration > 0);
