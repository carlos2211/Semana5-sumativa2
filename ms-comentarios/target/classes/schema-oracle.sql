
-- 1) Crear usuario/esquema Oracle (ejecutar como SYSDBA)
CREATE USER RECETAS_CMTS IDENTIFIED BY "Cmts2024!";
GRANT CONNECT, RESOURCE TO RECETAS_CMTS;
GRANT UNLIMITED TABLESPACE TO RECETAS_CMTS;

-- 2) Conectarse como RECETAS_CMTS y ejecutar:

CREATE SEQUENCE comentario_seq
    START WITH 1 INCREMENT BY 1 NOCACHE NOCYCLE;

CREATE TABLE comentarios (
    id               NUMBER(19)     DEFAULT comentario_seq.NEXTVAL PRIMARY KEY,
    -- FK lógica: no es FK JPA, cada microservicio es dueño de su tabla
    receta_id        NUMBER(19)     NOT NULL,
    texto            VARCHAR2(1000) NOT NULL,
    -- Valoración 1-5 (estrellas)
    valoracion       NUMBER(1)      NOT NULL,
    autor            VARCHAR2(50)   NOT NULL,  -- username del JWT
    fecha_comentario TIMESTAMP      DEFAULT SYSTIMESTAMP NOT NULL,
    activo           NUMBER(1)      DEFAULT 1 NOT NULL,
    CONSTRAINT chk_comentario_valoracion CHECK (valoracion BETWEEN 1 AND 5),
    CONSTRAINT chk_comentario_activo     CHECK (activo IN (0, 1))
);

-- Índices para consultas frecuentes
CREATE INDEX idx_comentario_receta ON comentarios(receta_id);
CREATE INDEX idx_comentario_autor  ON comentarios(autor);


-- Receta 1: Pasta Carbonara
INSERT INTO comentarios (id, receta_id, texto, valoracion, autor)
VALUES (comentario_seq.NEXTVAL, 1,
    'Excelente receta, el secreto está en no cocinar el huevo directamente. Quedó cremosa y deliciosa.',
    5, 'maria');

INSERT INTO comentarios (id, receta_id, texto, valoracion, autor)
VALUES (comentario_seq.NEXTVAL, 1,
    'Muy buena, pero en Chile es difícil conseguir guanciale. Lo hice con panceta y quedó igual de rico.',
    4, 'juan');

INSERT INTO comentarios (id, receta_id, texto, valoracion, autor)
VALUES (comentario_seq.NEXTVAL, 1,
    'La primera vez me quedó revuelto de huevo jaja, pero al segundo intento perfecta.',
    4, 'sofia');

-- Receta 2: Ceviche Peruano
INSERT INTO comentarios (id, receta_id, texto, valoracion, autor)
VALUES (comentario_seq.NEXTVAL, 2,
    'El ají limo es fundamental, no lo reemplaces por otro. Sabor auténtico peruano.',
    5, 'chef');

INSERT INTO comentarios (id, receta_id, texto, valoracion, autor)
VALUES (comentario_seq.NEXTVAL, 2,
    'Riquísimo para el verano, lo dejé marinar 20 minutos y quedó perfecto.',
    5, 'sofia');

-- Receta 4: Sushi Salmon Roll
INSERT INTO comentarios (id, receta_id, texto, valoracion, autor)
VALUES (comentario_seq.NEXTVAL, 4,
    'Difícil pero vale la pena el esfuerzo. El arroz es lo más importante, hay que medirlo bien.',
    4, 'maria');

INSERT INTO comentarios (id, receta_id, texto, valoracion, autor)
VALUES (comentario_seq.NEXTVAL, 4,
    'Practiqué tres veces antes de que me quedara bien enrollado. Muy buen tutorial.',
    3, 'juan');

-- Receta 7: Asado Argentino
INSERT INTO comentarios (id, receta_id, texto, valoracion, autor)
VALUES (comentario_seq.NEXTVAL, 7,
    'El fuego parejo es clave. Carbón de espino es el mejor para esta receta en Chile.',
    5, 'chef');

INSERT INTO comentarios (id, receta_id, texto, valoracion, autor)
VALUES (comentario_seq.NEXTVAL, 7,
    'Hicimos el asado en familia, todos quedaron felices. Las instrucciones son muy claras.',
    5, 'juan');

-- Receta 6: Crème Brûlée
INSERT INTO comentarios (id, receta_id, texto, valoracion, autor)
VALUES (comentario_seq.NEXTVAL, 6,
    'Se necesita el soplete sí o sí, no hay atajo. El resultado es espectacular.',
    5, 'sofia');

COMMIT;
