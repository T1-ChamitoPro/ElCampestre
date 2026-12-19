CREATE EXTENSION IF NOT EXISTS "pgcrypto";

CREATE TABLE sede(
    id UUID PRIMARY KEY NOT NULL DEFAULT gen_random_uuid(),
    nombre VARCHAR(30) NOT NULL UNIQUE,
    direccion TEXT,
    horario TEXT,
    activo BOOLEAN NOT NULL DEFAULT TRUE,
    creado_en TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TABLE menu(
    id UUID PRIMARY KEY NOT NULL DEFAULT gen_random_uuid(),
    sede_id UUID NOT NULL REFERENCES sede(id) ON DELETE CASCADE,
    nombre VARCHAR(50) NOT NULL,
    descripcion TEXT,
    precio DECIMAL(10,2) NOT NULL CHECK  (precio >= 0),
    imagen_url TEXT,
    creado_en TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TABLE aliados(
    id UUID PRIMARY KEY NOT NULL DEFAULT gen_random_uuid(),
    sede_id UUID NOT NULL REFERENCES sede(id) ON DELETE CASCADE,
    nombre VARCHAR(50) NOT NULL,
    tipo VARCHAR(30) NOT NULL CHECK (tipo IN ('CONSUMO','SERVICIO')),
    tiene_menu BOOLEAN NOT NULL DEFAULT FALSE,
    descripcion TEXT,
    fecha_horario TEXT,
    imagen_url TEXT,
    activo BOOLEAN NOT NULL DEFAULT TRUE,
    creado_en TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TABLE aliados_productos(
    id UUID PRIMARY KEY NOT NULL DEFAULT gen_random_uuid(),
    aliado_id UUID NOT NULL REFERENCES aliados(id) ON DELETE CASCADE,
    nombre VARCHAR(50) NOT NULL,
    descripcion TEXT,
    precio DECIMAL(10,2) NOT NULL CHECK  (precio >= 0),
    imagen_url TEXT,
    creado_en TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TABLE administradores(
    id UUID PRIMARY KEY NOT NULL DEFAULT gen_random_uuid(),
    nombre VARCHAR(70) NOT NULL UNIQUE,
    email VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(225) NOT NULL,
    rol VARCHAR(10) DEFAULT 'ADMIN',
    creado_en TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_menu_sede ON menu(sede_id);
CREATE INDEX idx_aliados_sede ON aliados(sede_id);
CREATE INDEX idx_aliado_productos_aliado ON aliados_productos(aliado_id);