-- Script complémentaire reproductible pour inspecter et renforcer les contraintes PostgreSQL
-- Utile après spring.jpa.hibernate.ddl-auto=update (qui ne corrige pas toujours les contraintes existantes).
-- À exécuter connecté à tp_rest avec le rôle propriétaire tp_api.

DO $$
BEGIN
    IF EXISTS (SELECT 1 FROM information_schema.tables WHERE table_schema = 'public' AND table_name = 'users') THEN
        IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'uk_users_email') THEN
            ALTER TABLE users ADD CONSTRAINT uk_users_email UNIQUE (email);
        END IF;

        IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'chk_users_role') THEN
            ALTER TABLE users ADD CONSTRAINT chk_users_role CHECK (role IN ('USER', 'ADMIN'));
        END IF;
    END IF;

    IF EXISTS (SELECT 1 FROM information_schema.tables WHERE table_schema = 'public' AND table_name = 'products') THEN
        IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'chk_products_price_positive') THEN
            ALTER TABLE products ADD CONSTRAINT chk_products_price_positive CHECK (price > 0);
        END IF;
    END IF;
END $$;
