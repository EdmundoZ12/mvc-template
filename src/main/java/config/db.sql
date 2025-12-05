-- =============================================
-- Sistema Académico - Script PostgreSQL
-- =============================================

DROP TABLE IF EXISTS inscripcion CASCADE;
DROP TABLE IF EXISTS horario CASCADE;
DROP TABLE IF EXISTS materia CASCADE;
DROP TABLE IF EXISTS alumno CASCADE;

-- TABLA: alumno
CREATE TABLE alumno (
    id_alumno SERIAL PRIMARY KEY,
    codigo VARCHAR(20) NOT NULL UNIQUE,
    nombre VARCHAR(100) NOT NULL,
    apellido VARCHAR(100) NOT NULL,
    email VARCHAR(150) UNIQUE,
    telefono VARCHAR(20),
    fecha_nacimiento DATE,
    estado BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- TABLA: materia
CREATE TABLE materia (
    id_materia SERIAL PRIMARY KEY,
    codigo VARCHAR(20) NOT NULL UNIQUE,
    nombre VARCHAR(100) NOT NULL,
    descripcion TEXT,
    creditos INTEGER DEFAULT 3 CHECK (creditos > 0),
    estado BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- TABLA: horario (CASCADE con materia)
CREATE TABLE horario (
    id_horario SERIAL PRIMARY KEY,
    id_materia INTEGER NOT NULL,
    dia_semana VARCHAR(15) NOT NULL CHECK (dia_semana IN ('Lunes', 'Martes', 'Miércoles', 'Jueves', 'Viernes', 'Sábado', 'Domingo')),
    hora_inicio TIME NOT NULL,
    hora_fin TIME NOT NULL,
    aula VARCHAR(50),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    CONSTRAINT fk_horario_materia 
        FOREIGN KEY (id_materia) 
        REFERENCES materia(id_materia) 
        ON DELETE CASCADE 
        ON UPDATE CASCADE,
    
    CONSTRAINT chk_horario_valido CHECK (hora_fin > hora_inicio)
);

CREATE INDEX idx_horario_materia ON horario(id_materia);

-- TABLA: inscripcion (Clave primaria compuesta)
CREATE TABLE inscripcion (
    id_alumno INTEGER NOT NULL,
    id_materia INTEGER NOT NULL,
    fecha_inscripcion DATE DEFAULT CURRENT_DATE,
    estado VARCHAR(20) DEFAULT 'Inscrito' CHECK (estado IN ('Inscrito', 'Cursando', 'Aprobado', 'Reprobado', 'Retirado')),
    nota_final DECIMAL(4,2) CHECK (nota_final >= 0 AND nota_final <= 100),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    PRIMARY KEY (id_alumno, id_materia),
    
    CONSTRAINT fk_inscripcion_alumno 
        FOREIGN KEY (id_alumno) 
        REFERENCES alumno(id_alumno) 
        ON DELETE RESTRICT 
        ON UPDATE CASCADE,
    
    CONSTRAINT fk_inscripcion_materia 
        FOREIGN KEY (id_materia) 
        REFERENCES materia(id_materia) 
        ON DELETE RESTRICT 
        ON UPDATE CASCADE
);

CREATE INDEX idx_inscripcion_alumno ON inscripcion(id_alumno);
CREATE INDEX idx_inscripcion_materia ON inscripcion(id_materia);

-- FUNCIÓN: Actualizar updated_at
CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

-- Triggers
CREATE TRIGGER trg_alumno_updated_at
    BEFORE UPDATE ON alumno
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER trg_materia_updated_at
    BEFORE UPDATE ON materia
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER trg_horario_updated_at
    BEFORE UPDATE ON horario
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER trg_inscripcion_updated_at
    BEFORE UPDATE ON inscripcion
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

-- DATOS DE EJEMPLO
INSERT INTO alumno (codigo, nombre, apellido, email, telefono, fecha_nacimiento) VALUES
('ALU-001', 'Juan', 'Pérez García', 'juan.perez@email.com', '70012345', '2000-05-15'),
('ALU-002', 'María', 'López Mendoza', 'maria.lopez@email.com', '70012346', '2001-08-22'),
('ALU-003', 'Carlos', 'Rodríguez Sánchez', 'carlos.rodriguez@email.com', '70012347', '1999-12-10');

INSERT INTO materia (codigo, nombre, descripcion, creditos) VALUES
('MAT-101', 'Cálculo I', 'Introducción al cálculo diferencial e integral', 5),
('INF-201', 'Programación I', 'Fundamentos de programación', 4),
('FIS-101', 'Física I', 'Mecánica clásica y termodinámica', 4);

INSERT INTO horario (id_materia, dia_semana, hora_inicio, hora_fin, aula) VALUES
(1, 'Lunes', '08:00', '10:00', 'Aula 101'),
(1, 'Miércoles', '08:00', '10:00', 'Aula 101'),
(2, 'Martes', '10:00', '12:00', 'Lab. Computación 1'),
(2, 'Jueves', '10:00', '12:00', 'Lab. Computación 1'),
(3, 'Lunes', '14:00', '16:00', 'Aula 205'),
(3, 'Viernes', '14:00', '16:00', 'Aula 205');

INSERT INTO inscripcion (id_alumno, id_materia, estado) VALUES
(1, 1, 'Cursando'),
(1, 2, 'Cursando'),
(2, 1, 'Cursando'),
(2, 3, 'Cursando'),
(3, 2, 'Cursando'),
(3, 3, 'Cursando');