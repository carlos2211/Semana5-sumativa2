
BEGIN
  EXECUTE IMMEDIATE 'CREATE USER RECETAS_AUTH IDENTIFIED BY "Auth2024!"';
EXCEPTION WHEN OTHERS THEN
  IF SQLCODE != -1920 THEN RAISE; END IF; -- -1920 = usuario ya existe
END;
/
BEGIN
  EXECUTE IMMEDIATE 'GRANT CONNECT, RESOURCE TO RECETAS_AUTH';
  EXECUTE IMMEDIATE 'GRANT UNLIMITED TABLESPACE TO RECETAS_AUTH';
  EXECUTE IMMEDIATE 'GRANT CREATE SESSION TO RECETAS_AUTH';
EXCEPTION WHEN OTHERS THEN NULL;
END;
/
BEGIN
  EXECUTE IMMEDIATE '
    CREATE SEQUENCE RECETAS_AUTH.USUARIO_SEQ
    START WITH 1 INCREMENT BY 1 NOCACHE NOCYCLE';
EXCEPTION WHEN OTHERS THEN
  IF SQLCODE != -955 THEN RAISE; END IF; -- -955 = objeto ya existe
END;
/
BEGIN
  EXECUTE IMMEDIATE '
    CREATE TABLE RECETAS_AUTH.USUARIOS (
      id              NUMBER(19)    DEFAULT RECETAS_AUTH.USUARIO_SEQ.NEXTVAL PRIMARY KEY,
      username        VARCHAR2(50)  NOT NULL,
      password        VARCHAR2(255) NOT NULL,
      role            VARCHAR2(20)  NOT NULL,
      activo          NUMBER(1)     DEFAULT 1 NOT NULL,
      fecha_creacion  DATE          DEFAULT SYSDATE NOT NULL,
      CONSTRAINT uk_auth_username UNIQUE (username),
      CONSTRAINT chk_auth_role   CHECK (role IN (''USER'',''ADMIN'')),
      CONSTRAINT chk_auth_activo CHECK (activo IN (0,1))
    )';
EXCEPTION WHEN OTHERS THEN
  IF SQLCODE != -955 THEN RAISE; END IF;
END;
/
-- Índice (ignorar si ya existe)
BEGIN
  EXECUTE IMMEDIATE 'CREATE INDEX RECETAS_AUTH.IDX_AUTH_USERNAME ON RECETAS_AUTH.USUARIOS(USERNAME)';
EXCEPTION WHEN OTHERS THEN
  IF SQLCODE != -955 THEN RAISE; END IF;
END;
/
-- Datos iniciales solo si la tabla está vacía
DECLARE
  v_count NUMBER;
BEGIN
  SELECT COUNT(*) INTO v_count FROM RECETAS_AUTH.USUARIOS;
  IF v_count = 0 THEN
    -- Contraseñas BCrypt factor 12:
    -- chef/chef123 | maria/maria456 | admin/admin789 | juan/juan321 | sofia/sofia654
    INSERT INTO RECETAS_AUTH.USUARIOS (username, password, role, activo)
    VALUES ('chef', '$2a$12$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'USER', 1);
    INSERT INTO RECETAS_AUTH.USUARIOS (username, password, role, activo)
    VALUES ('maria', '$2a$12$GDmR0O.4nwfcXiBuMQMkPOhfXmNk30I9e3WZB1LnNwKoEVvFqGXCa', 'USER', 1);
    INSERT INTO RECETAS_AUTH.USUARIOS (username, password, role, activo)
    VALUES ('admin', '$2a$12$slYQmyNdgTY79O5mCDXz5eSGJ8KOZ8bT9xjPOJCQVP1OSSzgx11/u', 'ADMIN', 1);
    INSERT INTO RECETAS_AUTH.USUARIOS (username, password, role, activo)
    VALUES ('juan', '$2a$12$dPf4D7e2YGZ6JW5Uk1ZPi.O1Bm9e5Rk8QwHuJv7T3NpFzMbL2Gcq', 'USER', 1);
    INSERT INTO RECETAS_AUTH.USUARIOS (username, password, role, activo)
    VALUES ('sofia', '$2a$12$8rLm3Kx7Vz9QwPn4Yd2Tu.B6Mj1Hs5Re0Cg9Af8Ei3Wk7No6Xlps', 'USER', 1);
    COMMIT;
  END IF;
END;
/

-- ============================================================
-- ESQUEMA 2: RECETAS_APP  (ms-recetas - puerto 8082)
-- ============================================================
BEGIN
  EXECUTE IMMEDIATE 'CREATE USER RECETAS_APP IDENTIFIED BY "RecetasApp2024!"';
EXCEPTION WHEN OTHERS THEN
  IF SQLCODE != -1920 THEN RAISE; END IF;
END;
/
BEGIN
  EXECUTE IMMEDIATE 'GRANT CONNECT, RESOURCE TO RECETAS_APP';
  EXECUTE IMMEDIATE 'GRANT UNLIMITED TABLESPACE TO RECETAS_APP';
  EXECUTE IMMEDIATE 'GRANT CREATE SESSION TO RECETAS_APP';
EXCEPTION WHEN OTHERS THEN NULL;
END;
/
BEGIN
  EXECUTE IMMEDIATE '
    CREATE SEQUENCE RECETAS_APP.RECETA_SEQ
    START WITH 1 INCREMENT BY 1 NOCACHE NOCYCLE';
EXCEPTION WHEN OTHERS THEN
  IF SQLCODE != -955 THEN RAISE; END IF;
END;
/
BEGIN
  EXECUTE IMMEDIATE '
    CREATE TABLE RECETAS_APP.RECETAS (
      id              NUMBER(19)    DEFAULT RECETAS_APP.RECETA_SEQ.NEXTVAL PRIMARY KEY,
      nombre          VARCHAR2(200) NOT NULL,
      tipo_cocina     VARCHAR2(100),
      pais_origen     VARCHAR2(100),
      dificultad      VARCHAR2(50),
      tiempo_coccion  NUMBER(5),
      descripcion     VARCHAR2(2000),
      imagen          VARCHAR2(500),
      popular         NUMBER(1)     DEFAULT 0 NOT NULL,
      activo          NUMBER(1)     DEFAULT 1 NOT NULL,
      creado_por      VARCHAR2(50),
      fecha_creacion  DATE          DEFAULT SYSDATE,
      CONSTRAINT chk_rec_popular    CHECK (popular IN (0,1)),
      CONSTRAINT chk_rec_activo     CHECK (activo  IN (0,1)),
      CONSTRAINT chk_rec_dificultad CHECK (dificultad IN (''Fácil'',''Media'',''Difícil'') OR dificultad IS NULL)
    )';
EXCEPTION WHEN OTHERS THEN
  IF SQLCODE != -955 THEN RAISE; END IF;
END;
/
BEGIN
  EXECUTE IMMEDIATE 'CREATE INDEX RECETAS_APP.IDX_REC_NOMBRE  ON RECETAS_APP.RECETAS(NOMBRE)';
EXCEPTION WHEN OTHERS THEN IF SQLCODE != -955 THEN RAISE; END IF;
END;
/
BEGIN
  EXECUTE IMMEDIATE 'CREATE INDEX RECETAS_APP.IDX_REC_POPULAR ON RECETAS_APP.RECETAS(POPULAR)';
EXCEPTION WHEN OTHERS THEN IF SQLCODE != -955 THEN RAISE; END IF;
END;
/
DECLARE
  v_count NUMBER;
BEGIN
  SELECT COUNT(*) INTO v_count FROM RECETAS_APP.RECETAS;
  IF v_count = 0 THEN
    INSERT INTO RECETAS_APP.RECETAS (nombre,tipo_cocina,pais_origen,dificultad,tiempo_coccion,descripcion,imagen,popular,creado_por)
    VALUES ('Pasta Carbonara','Italiana','Italia','Media',25,
      'Clásica pasta italiana cremosa con huevo, queso pecorino romano y guanciale.',
      'https://images.unsplash.com/photo-1612874742237-6526221588e3?w=600&q=80',1,'admin');
    INSERT INTO RECETAS_APP.RECETAS (nombre,tipo_cocina,pais_origen,dificultad,tiempo_coccion,descripcion,imagen,popular,creado_por)
    VALUES ('Ceviche Peruano','Peruana','Perú','Fácil',30,
      'Refrescante ceviche con pescado fresco marinado en limón, cebolla morada, ají limo y cilantro.',
      'https://images.unsplash.com/photo-1535399831218-d5bd36d1a6b3?q=80&w=600',1,'chef');
    INSERT INTO RECETAS_APP.RECETAS (nombre,tipo_cocina,pais_origen,dificultad,tiempo_coccion,descripcion,imagen,popular,creado_por)
    VALUES ('Empanadas Chilenas','Chilena','Chile','Media',90,
      'Tradicionales empanadas chilenas de horno rellenas con pino de carne, cebolla, huevo duro y aceitunas.',
      'https://images.unsplash.com/photo-1624128082323-beb6b8b508db?q=80&w=600',0,'maria');
    INSERT INTO RECETAS_APP.RECETAS (nombre,tipo_cocina,pais_origen,dificultad,tiempo_coccion,descripcion,imagen,popular,creado_por)
    VALUES ('Sushi Salmon Roll','Japonesa','Japón','Difícil',60,
      'Delicioso rollo de sushi con salmón fresco, palta y queso crema.',
      'https://images.unsplash.com/photo-1579584425555-c3ce17fd4351?w=600&q=80',1,'chef');
    INSERT INTO RECETAS_APP.RECETAS (nombre,tipo_cocina,pais_origen,dificultad,tiempo_coccion,descripcion,imagen,popular,creado_por)
    VALUES ('Tacos al Pastor','Mexicana','México','Media',40,
      'Auténticos tacos al pastor con cerdo marinado en achiote, asado en trompo, con piña y cilantro.',
      'https://images.unsplash.com/photo-1565299585323-38d6b0865b47?w=600&q=80',0,'admin');
    INSERT INTO RECETAS_APP.RECETAS (nombre,tipo_cocina,pais_origen,dificultad,tiempo_coccion,descripcion,imagen,popular,creado_por)
    VALUES ('Crème Brûlée','Francesa','Francia','Difícil',70,
      'Elegante postre francés con crema de vainilla y costra de caramelo quemado con soplete.',
      'https://images.unsplash.com/photo-1676300184943-09b2a08319a3?q=80&w=600',1,'maria');
    INSERT INTO RECETAS_APP.RECETAS (nombre,tipo_cocina,pais_origen,dificultad,tiempo_coccion,descripcion,imagen,popular,creado_por)
    VALUES ('Asado Argentino','Argentina','Argentina','Media',180,
      'Tradicional asado con cortes de vacuno, chorizos y morcillas cocinados lentamente en parrilla de carbón.',
      'https://images.unsplash.com/photo-1544025162-d76694265947?q=80&w=600',1,'chef');
    INSERT INTO RECETAS_APP.RECETAS (nombre,tipo_cocina,pais_origen,dificultad,tiempo_coccion,descripcion,imagen,popular,creado_por)
    VALUES ('Pad Thai','Tailandesa','Tailandia','Media',25,
      'Salteado tailandés de fideos de arroz con camarones, tofu, brotes de soja y cacahuates.',
      'https://images.unsplash.com/photo-1559314809-0d155014e29e?q=80&w=600',0,'admin');
    COMMIT;
  END IF;
END;
/

-- ============================================================
-- ESQUEMA 3: RECETAS_MEDIA  (ms-media - puerto 8083)
-- ============================================================
BEGIN
  EXECUTE IMMEDIATE 'CREATE USER RECETAS_MEDIA IDENTIFIED BY "Media2024!"';
EXCEPTION WHEN OTHERS THEN
  IF SQLCODE != -1920 THEN RAISE; END IF;
END;
/
BEGIN
  EXECUTE IMMEDIATE 'GRANT CONNECT, RESOURCE TO RECETAS_MEDIA';
  EXECUTE IMMEDIATE 'GRANT UNLIMITED TABLESPACE TO RECETAS_MEDIA';
  EXECUTE IMMEDIATE 'GRANT CREATE SESSION TO RECETAS_MEDIA';
EXCEPTION WHEN OTHERS THEN NULL;
END;
/
BEGIN
  EXECUTE IMMEDIATE '
    CREATE SEQUENCE RECETAS_MEDIA.MEDIA_FILE_SEQ
    START WITH 1 INCREMENT BY 1 NOCACHE NOCYCLE';
EXCEPTION WHEN OTHERS THEN
  IF SQLCODE != -955 THEN RAISE; END IF;
END;
/
BEGIN
  EXECUTE IMMEDIATE '
    CREATE TABLE RECETAS_MEDIA.MEDIA_FILES (
      id                  NUMBER(19)    DEFAULT RECETAS_MEDIA.MEDIA_FILE_SEQ.NEXTVAL PRIMARY KEY,
      receta_id           NUMBER(19)    NOT NULL,
      nombre_original     VARCHAR2(255) NOT NULL,
      nombre_almacenado   VARCHAR2(255) NOT NULL,
      tipo                VARCHAR2(10)  NOT NULL,
      mime_type           VARCHAR2(100),
      tamano_bytes        NUMBER(15),
      url_acceso          VARCHAR2(500) NOT NULL,
      subido_por          VARCHAR2(50),
      fecha_subida        TIMESTAMP     DEFAULT SYSTIMESTAMP NOT NULL,
      CONSTRAINT uk_media_nombre UNIQUE (nombre_almacenado),
      CONSTRAINT chk_media_tipo  CHECK (tipo IN (''imagen'',''video''))
    )';
EXCEPTION WHEN OTHERS THEN
  IF SQLCODE != -955 THEN RAISE; END IF;
END;
/
BEGIN
  EXECUTE IMMEDIATE 'CREATE INDEX RECETAS_MEDIA.IDX_MEDIA_RECETA ON RECETAS_MEDIA.MEDIA_FILES(RECETA_ID)';
EXCEPTION WHEN OTHERS THEN IF SQLCODE != -955 THEN RAISE; END IF;
END;
/
-- Sin datos iniciales de media (se suben via API)

-- ============================================================
-- ESQUEMA 4: RECETAS_SOCIAL  (ms-social - puerto 8084)
-- ============================================================
BEGIN
  EXECUTE IMMEDIATE 'CREATE USER RECETAS_SOCIAL IDENTIFIED BY "Social2024!"';
EXCEPTION WHEN OTHERS THEN
  IF SQLCODE != -1920 THEN RAISE; END IF;
END;
/
BEGIN
  EXECUTE IMMEDIATE 'GRANT CONNECT, RESOURCE TO RECETAS_SOCIAL';
  EXECUTE IMMEDIATE 'GRANT UNLIMITED TABLESPACE TO RECETAS_SOCIAL';
  EXECUTE IMMEDIATE 'GRANT CREATE SESSION TO RECETAS_SOCIAL';
EXCEPTION WHEN OTHERS THEN NULL;
END;
/
BEGIN
  EXECUTE IMMEDIATE '
    CREATE SEQUENCE RECETAS_SOCIAL.COMPARTIDO_SEQ
    START WITH 1 INCREMENT BY 1 NOCACHE NOCYCLE';
EXCEPTION WHEN OTHERS THEN
  IF SQLCODE != -955 THEN RAISE; END IF;
END;
/
BEGIN
  EXECUTE IMMEDIATE '
    CREATE TABLE RECETAS_SOCIAL.COMPARTIDOS (
      id               NUMBER(19)     DEFAULT RECETAS_SOCIAL.COMPARTIDO_SEQ.NEXTVAL PRIMARY KEY,
      receta_id        NUMBER(19)     NOT NULL,
      receta_nombre    VARCHAR2(200),
      red_social       VARCHAR2(50)   NOT NULL,
      url_compartir    VARCHAR2(1000) NOT NULL,
      compartido_por   VARCHAR2(50)   NOT NULL,
      fecha_compartido TIMESTAMP      DEFAULT SYSTIMESTAMP NOT NULL,
      CONSTRAINT chk_red_social CHECK (
        red_social IN (''whatsapp'',''facebook'',''twitter'',''instagram'',''web'',''copiar'')
      )
    )';
EXCEPTION WHEN OTHERS THEN
  IF SQLCODE != -955 THEN RAISE; END IF;
END;
/
BEGIN
  EXECUTE IMMEDIATE 'CREATE INDEX RECETAS_SOCIAL.IDX_COMP_RECETA ON RECETAS_SOCIAL.COMPARTIDOS(RECETA_ID)';
EXCEPTION WHEN OTHERS THEN IF SQLCODE != -955 THEN RAISE; END IF;
END;
/
BEGIN
  EXECUTE IMMEDIATE 'CREATE INDEX RECETAS_SOCIAL.IDX_COMP_USER ON RECETAS_SOCIAL.COMPARTIDOS(COMPARTIDO_POR)';
EXCEPTION WHEN OTHERS THEN IF SQLCODE != -955 THEN RAISE; END IF;
END;
/

-- ============================================================
-- ESQUEMA 5: RECETAS_CMTS  (ms-comentarios - puerto 8085)
-- ============================================================
BEGIN
  EXECUTE IMMEDIATE 'CREATE USER RECETAS_CMTS IDENTIFIED BY "Cmts2024!"';
EXCEPTION WHEN OTHERS THEN
  IF SQLCODE != -1920 THEN RAISE; END IF;
END;
/
BEGIN
  EXECUTE IMMEDIATE 'GRANT CONNECT, RESOURCE TO RECETAS_CMTS';
  EXECUTE IMMEDIATE 'GRANT UNLIMITED TABLESPACE TO RECETAS_CMTS';
  EXECUTE IMMEDIATE 'GRANT CREATE SESSION TO RECETAS_CMTS';
EXCEPTION WHEN OTHERS THEN NULL;
END;
/
BEGIN
  EXECUTE IMMEDIATE '
    CREATE SEQUENCE RECETAS_CMTS.COMENTARIO_SEQ
    START WITH 1 INCREMENT BY 1 NOCACHE NOCYCLE';
EXCEPTION WHEN OTHERS THEN
  IF SQLCODE != -955 THEN RAISE; END IF;
END;
/
BEGIN
  EXECUTE IMMEDIATE '
    CREATE TABLE RECETAS_CMTS.COMENTARIOS (
      id               NUMBER(19)     DEFAULT RECETAS_CMTS.COMENTARIO_SEQ.NEXTVAL PRIMARY KEY,
      receta_id        NUMBER(19)     NOT NULL,
      texto            VARCHAR2(1000) NOT NULL,
      valoracion       NUMBER(1)      NOT NULL,
      autor            VARCHAR2(50)   NOT NULL,
      fecha_comentario TIMESTAMP      DEFAULT SYSTIMESTAMP NOT NULL,
      activo           NUMBER(1)      DEFAULT 1 NOT NULL,
      CONSTRAINT chk_cmt_valoracion CHECK (valoracion BETWEEN 1 AND 5),
      CONSTRAINT chk_cmt_activo     CHECK (activo IN (0,1))
    )';
EXCEPTION WHEN OTHERS THEN
  IF SQLCODE != -955 THEN RAISE; END IF;
END;
/
BEGIN
  EXECUTE IMMEDIATE 'CREATE INDEX RECETAS_CMTS.IDX_CMT_RECETA ON RECETAS_CMTS.COMENTARIOS(RECETA_ID)';
EXCEPTION WHEN OTHERS THEN IF SQLCODE != -955 THEN RAISE; END IF;
END;
/
DECLARE
  v_count NUMBER;
BEGIN
  SELECT COUNT(*) INTO v_count FROM RECETAS_CMTS.COMENTARIOS;
  IF v_count = 0 THEN
    INSERT INTO RECETAS_CMTS.COMENTARIOS (receta_id,texto,valoracion,autor)
    VALUES (1,'Excelente receta, el secreto está en no cocinar el huevo directamente. Quedó cremosa y deliciosa.',5,'maria');
    INSERT INTO RECETAS_CMTS.COMENTARIOS (receta_id,texto,valoracion,autor)
    VALUES (1,'Muy buena, pero en Chile es difícil conseguir guanciale. Lo hice con panceta y quedó igual de rico.',4,'juan');
    INSERT INTO RECETAS_CMTS.COMENTARIOS (receta_id,texto,valoracion,autor)
    VALUES (1,'La primera vez me quedó revuelto de huevo, pero al segundo intento perfecta.',4,'sofia');
    INSERT INTO RECETAS_CMTS.COMENTARIOS (receta_id,texto,valoracion,autor)
    VALUES (2,'El ají limo es fundamental, no lo reemplaces. Sabor auténtico peruano.',5,'chef');
    INSERT INTO RECETAS_CMTS.COMENTARIOS (receta_id,texto,valoracion,autor)
    VALUES (2,'Riquísimo para el verano, lo dejé marinar 20 minutos y quedó perfecto.',5,'sofia');
    INSERT INTO RECETAS_CMTS.COMENTARIOS (receta_id,texto,valoracion,autor)
    VALUES (4,'Difícil pero vale la pena el esfuerzo. El arroz es lo más importante.',4,'maria');
    INSERT INTO RECETAS_CMTS.COMENTARIOS (receta_id,texto,valoracion,autor)
    VALUES (4,'Practiqué tres veces antes de que me quedara bien enrollado.',3,'juan');
    INSERT INTO RECETAS_CMTS.COMENTARIOS (receta_id,texto,valoracion,autor)
    VALUES (7,'El fuego parejo es clave. Carbón de espino es el mejor.',5,'chef');
    INSERT INTO RECETAS_CMTS.COMENTARIOS (receta_id,texto,valoracion,autor)
    VALUES (6,'Se necesita el soplete sí o sí. El resultado es espectacular.',5,'sofia');
    COMMIT;
  END IF;
END;
/

COMMIT;
