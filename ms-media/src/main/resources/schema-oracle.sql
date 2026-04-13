
CREATE USER RECETAS_MEDIA IDENTIFIED BY "Media2024!";
GRANT CONNECT, RESOURCE TO RECETAS_MEDIA;
GRANT UNLIMITED TABLESPACE TO RECETAS_MEDIA;

-- Conectarse como RECETAS_MEDIA:

CREATE SEQUENCE media_file_seq
    START WITH 1 INCREMENT BY 1 NOCACHE NOCYCLE;

CREATE TABLE media_files (
    id                  NUMBER(19)    DEFAULT media_file_seq.NEXTVAL PRIMARY KEY,
    receta_id           NUMBER(19)    NOT NULL,  -- FK lógica a RECETAS_APP.RECETAS
    nombre_original     VARCHAR2(255) NOT NULL,
    nombre_almacenado   VARCHAR2(255) NOT NULL,  -- UUID + extensión (sin colisiones)
    tipo                VARCHAR2(10)  NOT NULL,  -- 'imagen' o 'video'
    mime_type           VARCHAR2(100),
    tamano_bytes        NUMBER(15),
    url_acceso          VARCHAR2(500) NOT NULL,  -- /api/media/archivo/uuid.jpg
    subido_por          VARCHAR2(50),
    fecha_subida        TIMESTAMP DEFAULT SYSTIMESTAMP NOT NULL,
    CONSTRAINT uk_media_nombre_almacenado UNIQUE (nombre_almacenado),
    CONSTRAINT chk_media_tipo CHECK (tipo IN ('imagen', 'video'))
);

CREATE INDEX idx_media_receta_id ON media_files(receta_id);
CREATE INDEX idx_media_tipo      ON media_files(tipo);


INSERT INTO media_files (id, receta_id, nombre_original, nombre_almacenado, tipo,
    mime_type, tamano_bytes, url_acceso, subido_por)
VALUES (media_file_seq.NEXTVAL, 1, 'carbonara_paso1.jpg',
    'a1b2c3d4-e5f6-7890-abcd-ef1234567890.jpg',
    'imagen', 'image/jpeg', 245760,
    '/api/media/archivo/a1b2c3d4-e5f6-7890-abcd-ef1234567890.jpg', 'chef');

INSERT INTO media_files (id, receta_id, nombre_original, nombre_almacenado, tipo,
    mime_type, tamano_bytes, url_acceso, subido_por)
VALUES (media_file_seq.NEXTVAL, 1, 'carbonara_final.jpg',
    'b2c3d4e5-f6a7-8901-bcde-f12345678901.jpg',
    'imagen', 'image/jpeg', 312400,
    '/api/media/archivo/b2c3d4e5-f6a7-8901-bcde-f12345678901.jpg', 'chef');

INSERT INTO media_files (id, receta_id, nombre_original, nombre_almacenado, tipo,
    mime_type, tamano_bytes, url_acceso, subido_por)
VALUES (media_file_seq.NEXTVAL, 2, 'ceviche_prep.mp4',
    'c3d4e5f6-a7b8-9012-cdef-123456789012.mp4',
    'video', 'video/mp4', 15728640,
    '/api/media/archivo/c3d4e5f6-a7b8-9012-cdef-123456789012.mp4', 'maria');

INSERT INTO media_files (id, receta_id, nombre_original, nombre_almacenado, tipo,
    mime_type, tamano_bytes, url_acceso, subido_por)
VALUES (media_file_seq.NEXTVAL, 4, 'sushi_roll.jpg',
    'd4e5f6a7-b8c9-0123-defa-234567890123.jpg',
    'imagen', 'image/jpeg', 198400,
    '/api/media/archivo/d4e5f6a7-b8c9-0123-defa-234567890123.jpg', 'admin');

COMMIT;
