
-- 1) Crear el usuario/esquema en Oracle
-- (Ejecutar conectado como SYSDBA o usuario con privilegios DBA)
CREATE USER RECETAS_AUTH IDENTIFIED BY "Auth2024!";
GRANT CONNECT, RESOURCE TO RECETAS_AUTH;
GRANT CREATE SESSION TO RECETAS_AUTH;
GRANT UNLIMITED TABLESPACE TO RECETAS_AUTH;

-- 2) Conectarse como RECETAS_AUTH y ejecutar lo siguiente:

-- Secuencia para los IDs de usuario (Oracle no tiene AUTO_INCREMENT)
CREATE SEQUENCE usuario_seq
    START WITH 1
    INCREMENT BY 1
    NOCACHE
    NOCYCLE;

-- Tabla principal de usuarios
CREATE TABLE usuarios (
    id           NUMBER(19)    DEFAULT usuario_seq.NEXTVAL PRIMARY KEY,
    username     VARCHAR2(50)  NOT NULL,
    -- Contraseña SIEMPRE encriptada con BCrypt (factor 12)
    -- Nunca se almacena texto plano
    password     VARCHAR2(255) NOT NULL,
    role         VARCHAR2(20)  NOT NULL,  -- 'USER' o 'ADMIN'
    activo       NUMBER(1)     DEFAULT 1 NOT NULL,
    fecha_creacion DATE        DEFAULT SYSDATE NOT NULL,
    CONSTRAINT uk_usuario_username UNIQUE (username),
    CONSTRAINT chk_usuario_role CHECK (role IN ('USER', 'ADMIN')),
    CONSTRAINT chk_usuario_activo CHECK (activo IN (0, 1))
);

-- Índice en username (búsqueda frecuente en login)
CREATE INDEX idx_usuario_username ON usuarios(username);

INSERT INTO usuarios (id, username, password, role, activo)
VALUES (usuario_seq.NEXTVAL, 'chef',
    '$2a$12$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy',
    'USER', 1);

INSERT INTO usuarios (id, username, password, role, activo)
VALUES (usuario_seq.NEXTVAL, 'maria',
    '$2a$12$GDmR0O.4nwfcXiBuMQMkPOhfXmNk30I9e3WZB1LnNwKoEVvFqGXCa',
    'USER', 1);

INSERT INTO usuarios (id, username, password, role, activo)
VALUES (usuario_seq.NEXTVAL, 'admin',
    '$2a$12$slYQmyNdgTY79O5mCDXz5eSGJ8KOZ8bT9xjPOJCQVP1OSSzgx11/u',
    'ADMIN', 1);

INSERT INTO usuarios (id, username, password, role, activo)
VALUES (usuario_seq.NEXTVAL, 'juan',
    '$2a$12$dPf4D7e2YGZ6JW5Uk1ZPi.O1Bm9e5Rk8QwHuJv7T3NpFzMbL2Gcq',
    'USER', 1);

INSERT INTO usuarios (id, username, password, role, activo)
VALUES (usuario_seq.NEXTVAL, 'sofia',
    '$2a$12$8rLm3Kx7Vz9QwPn4Yd2Tu.B6Mj1Hs5Re0Cg9Af8Ei3Wk7No6Xlps',
    'USER', 1);

COMMIT;
