-- ============================================================
-- SCRIPT DDL + DML – Microservicio ms-recetas
-- Esquema Oracle: RECETAS_APP
-- ============================================================

-- 1) Crear usuario/esquema Oracle
CREATE USER RECETAS_APP IDENTIFIED BY "RecetasApp2024!";
GRANT CONNECT, RESOURCE TO RECETAS_APP;
GRANT UNLIMITED TABLESPACE TO RECETAS_APP;

-- 2) Conectarse como RECETAS_APP:

CREATE SEQUENCE receta_seq
    START WITH 1 INCREMENT BY 1 NOCACHE NOCYCLE;

CREATE TABLE recetas (
    id              NUMBER(19)    DEFAULT receta_seq.NEXTVAL PRIMARY KEY,
    nombre          VARCHAR2(200) NOT NULL,
    tipo_cocina     VARCHAR2(100),
    pais_origen     VARCHAR2(100),
    dificultad      VARCHAR2(50),
    tiempo_coccion  NUMBER(5),        -- minutos
    descripcion     VARCHAR2(2000),
    imagen          VARCHAR2(500),    -- URL imagen portada
    popular         NUMBER(1)  DEFAULT 0 NOT NULL,
    activo          NUMBER(1)  DEFAULT 1 NOT NULL,
    creado_por      VARCHAR2(50),     -- username del creador
    fecha_creacion  DATE DEFAULT SYSDATE,
    CONSTRAINT chk_receta_popular CHECK (popular IN (0,1)),
    CONSTRAINT chk_receta_activo  CHECK (activo  IN (0,1)),
    CONSTRAINT chk_receta_dificultad CHECK (
        dificultad IN ('Fácil','Media','Difícil') OR dificultad IS NULL
    )
);

CREATE INDEX idx_receta_nombre    ON recetas(nombre);
CREATE INDEX idx_receta_tipo      ON recetas(tipo_cocina);
CREATE INDEX idx_receta_popular   ON recetas(popular);

-- ============================================================
-- DATOS INICIALES – 8 recetas de distintas cocinas
-- ============================================================
INSERT INTO recetas (id, nombre, tipo_cocina, pais_origen, dificultad,
    tiempo_coccion, descripcion, imagen, popular, creado_por)
VALUES (receta_seq.NEXTVAL, 'Pasta Carbonara', 'Italiana', 'Italia', 'Media', 25,
    'Clásica pasta italiana cremosa con huevo, queso pecorino romano y guanciale. Un plato sencillo y delicioso que requiere técnica para no cuajar el huevo.',
    'https://images.unsplash.com/photo-1612874742237-6526221588e3?w=600&q=80', 1, 'admin');

INSERT INTO recetas (id, nombre, tipo_cocina, pais_origen, dificultad,
    tiempo_coccion, descripcion, imagen, popular, creado_por)
VALUES (receta_seq.NEXTVAL, 'Ceviche Peruano', 'Peruana', 'Perú', 'Fácil', 30,
    'Refrescante ceviche con pescado fresco marinado en limón, cebolla morada, ají limo y cilantro. Servido con choclo y camote.',
    'https://images.unsplash.com/photo-1535399831218-d5bd36d1a6b3?q=80&w=600', 1, 'chef');

INSERT INTO recetas (id, nombre, tipo_cocina, pais_origen, dificultad,
    tiempo_coccion, descripcion, imagen, popular, creado_por)
VALUES (receta_seq.NEXTVAL, 'Empanadas Chilenas', 'Chilena', 'Chile', 'Media', 90,
    'Tradicionales empanadas chilenas de horno rellenas con pino de carne, cebolla, huevo duro, aceitunas y pasas. Ideales para el 18 de septiembre.',
    'https://images.unsplash.com/photo-1624128082323-beb6b8b508db?q=80&w=600', 0, 'maria');

INSERT INTO recetas (id, nombre, tipo_cocina, pais_origen, dificultad,
    tiempo_coccion, descripcion, imagen, popular, creado_por)
VALUES (receta_seq.NEXTVAL, 'Sushi Salmon Roll', 'Japonesa', 'Japón', 'Difícil', 60,
    'Delicioso rollo de sushi con salmón fresco, palta y queso crema. Arroz sazonado con vinagre de arroz y nori crujiente.',
    'https://images.unsplash.com/photo-1579584425555-c3ce17fd4351?w=600&q=80', 1, 'chef');

INSERT INTO recetas (id, nombre, tipo_cocina, pais_origen, dificultad,
    tiempo_coccion, descripcion, imagen, popular, creado_por)
VALUES (receta_seq.NEXTVAL, 'Tacos al Pastor', 'Mexicana', 'México', 'Media', 40,
    'Auténticos tacos al pastor con cerdo marinado en achiote y especias, asado en trompo vertical, con piña, cilantro y cebolla.',
    'https://images.unsplash.com/photo-1565299585323-38d6b0865b47?w=600&q=80', 0, 'admin');

INSERT INTO recetas (id, nombre, tipo_cocina, pais_origen, dificultad,
    tiempo_coccion, descripcion, imagen, popular, creado_por)
VALUES (receta_seq.NEXTVAL, 'Crème Brûlée', 'Francesa', 'Francia', 'Difícil', 70,
    'Elegante postre francés con crema de vainilla cocida a baño maría y costra de caramelo quemado con soplete. Textura sedosa y contraste de temperaturas.',
    'https://images.unsplash.com/photo-1676300184943-09b2a08319a3?q=80&w=600', 1, 'maria');

INSERT INTO recetas (id, nombre, tipo_cocina, pais_origen, dificultad,
    tiempo_coccion, descripcion, imagen, popular, creado_por)
VALUES (receta_seq.NEXTVAL, 'Asado Argentino', 'Argentina', 'Argentina', 'Media', 180,
    'Tradicional asado argentino con cortes de vacuno, chorizos y morcillas cocinados lentamente en parrilla con carbón. El secreto está en el fuego parejo.',
    'https://images.unsplash.com/photo-1544025162-d76694265947?q=80&w=600', 1, 'chef');

INSERT INTO recetas (id, nombre, tipo_cocina, pais_origen, dificultad,
    tiempo_coccion, descripcion, imagen, popular, creado_por)
VALUES (receta_seq.NEXTVAL, 'Pad Thai', 'Tailandesa', 'Tailandia', 'Media', 25,
    'Salteado tailandés de fideos de arroz con camarones, tofu, brotes de soja, huevo y cacahuates. Sazonado con salsa de tamarindo y fish sauce.',
    'https://images.unsplash.com/photo-1559314809-0d155014e29e?q=80&w=600', 0, 'admin');

COMMIT;
