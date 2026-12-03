-- Script d'initialisation PostgreSQL reproductible (à exécuter avec un compte d'administration, ex: postgres)
-- Remplacez <mot_de_passe_local_a_definir> par votre mot de passe local avant exécution.

-- 1. Création du rôle applicatif sans privilèges d'administration
CREATE ROLE tp_api WITH
    LOGIN
    NOSUPERUSER
    NOCREATEDB
    NOCREATEROLE
    NOINHERIT
    NOREPLICATION
    PASSWORD '<mot_de_passe_local_a_definir>';

-- 2. Création de la base de données principale du TP et de la base séparée pour les tests
CREATE DATABASE tp_rest OWNER tp_api;
CREATE DATABASE tp_rest_test OWNER tp_api;

-- 3. Droits sur le schéma public de tp_rest (nécessaire sous PostgreSQL 15+)
\connect tp_rest
GRANT USAGE, CREATE ON SCHEMA public TO tp_api;
GRANT ALL PRIVILEGES ON ALL TABLES IN SCHEMA public TO tp_api;
GRANT ALL PRIVILEGES ON ALL SEQUENCES IN SCHEMA public TO tp_api;
ALTER DEFAULT PRIVILEGES IN SCHEMA public GRANT ALL ON TABLES TO tp_api;
ALTER DEFAULT PRIVILEGES IN SCHEMA public GRANT ALL ON SEQUENCES TO tp_api;

-- 4. Droits sur le schéma public de tp_rest_test
\connect tp_rest_test
GRANT USAGE, CREATE ON SCHEMA public TO tp_api;
GRANT ALL PRIVILEGES ON ALL TABLES IN SCHEMA public TO tp_api;
GRANT ALL PRIVILEGES ON ALL SEQUENCES IN SCHEMA public TO tp_api;
ALTER DEFAULT PRIVILEGES IN SCHEMA public GRANT ALL ON TABLES TO tp_api;
ALTER DEFAULT PRIVILEGES IN SCHEMA public GRANT ALL ON SEQUENCES TO tp_api;
