

CREATE USER RECETAS_SOCIAL IDENTIFIED BY "Social2024!";
GRANT CONNECT, RESOURCE TO RECETAS_SOCIAL;
GRANT UNLIMITED TABLESPACE TO RECETAS_SOCIAL;

-- Conectarse como RECETAS_SOCIAL:

CREATE SEQUENCE compartido_seq
    START WITH 1 INCREMENT BY 1 NOCACHE NOCYCLE;

CREATE TABLE compartidos (
    id               NUMBER(19)   DEFAULT compartido_seq.NEXTVAL PRIMARY KEY,
    -- FK lógica (desacoplamiento entre microservicios)
    receta_id        NUMBER(19)   NOT NULL,
    receta_nombre    VARCHAR2(200),         -- denormalizado para no llamar a ms-recetas
    -- Red social o plataforma destino
    red_social       VARCHAR2(50) NOT NULL, -- 'whatsapp','facebook','twitter','instagram','web'
    -- URL completa generada para compartir
    url_compartir    VARCHAR2(1000) NOT NULL,
    -- Usuario que compartió (extraído del JWT)
    compartido_por   VARCHAR2(50) NOT NULL,
    fecha_compartido TIMESTAMP DEFAULT SYSTIMESTAMP NOT NULL,
    CONSTRAINT chk_red_social CHECK (
        red_social IN ('whatsapp','facebook','twitter','instagram','web','copiar')
    )
);

CREATE INDEX idx_compartido_receta ON compartidos(receta_id);
CREATE INDEX idx_compartido_user   ON compartidos(compartido_por);
CREATE INDEX idx_compartido_red    ON compartidos(red_social);

-- ============================================================
-- DATOS INICIALES – registros de compartir de prueba
-- ============================================================
INSERT INTO compartidos (id, receta_id, receta_nombre, red_social, url_compartir, compartido_por)
VALUES (compartido_seq.NEXTVAL, 1, 'Pasta Carbonara', 'whatsapp',
    'https://wa.me/?text=Mira%20esta%20receta%3A%20http%3A%2F%2Flocalhost%3A3000%2Frecetas%2F1',
    'chef');

INSERT INTO compartidos (id, receta_id, receta_nombre, red_social, url_compartir, compartido_por)
VALUES (compartido_seq.NEXTVAL, 2, 'Ceviche Peruano', 'facebook',
    'https://www.facebook.com/sharer/sharer.php?u=http%3A%2F%2Flocalhost%3A3000%2Frecetas%2F2',
    'maria');

INSERT INTO compartidos (id, receta_id, receta_nombre, red_social, url_compartir, compartido_por)
VALUES (compartido_seq.NEXTVAL, 4, 'Sushi Salmon Roll', 'twitter',
    'https://twitter.com/intent/tweet?url=http%3A%2F%2Flocalhost%3A3000%2Frecetas%2F4&text=Aprende%20a%20hacer%20Sushi%20Salmon%20Roll',
    'juan');

INSERT INTO compartidos (id, receta_id, receta_nombre, red_social, url_compartir, compartido_por)
VALUES (compartido_seq.NEXTVAL, 7, 'Asado Argentino', 'whatsapp',
    'https://wa.me/?text=Mira%20esta%20receta%3A%20http%3A%2F%2Flocalhost%3A3000%2Frecetas%2F7',
    'sofia');

COMMIT;
