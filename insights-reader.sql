-- Creates (seeds) the read-only login Insights uses. Run as the database owner.
-- Safe to run again, for example after adding tables or columns.

DO $$
BEGIN
  IF NOT EXISTS (SELECT 1 FROM pg_roles WHERE rolname = 'insights_reader') THEN
    CREATE ROLE insights_reader LOGIN;
  END IF;
END $$;

ALTER ROLE insights_reader WITH LOGIN PASSWORD 'JXj6iOQtJYDoxScorTEIbGMdBEA1';
ALTER ROLE insights_reader SET default_transaction_read_only = on;
GRANT USAGE ON SCHEMA public TO insights_reader;

-- Read access to every table. Only passwords, tokens and secrets stay hidden.
DO $$
DECLARE t record;
BEGIN
  FOR t IN
    SELECT table_name, string_agg(quote_ident(column_name), ', ') AS cols
    FROM information_schema.columns
    WHERE table_schema = 'public'
      AND column_name !~* 'password|token|secret'
      AND table_name !~* 'token|session|secret'
    GROUP BY table_name
  LOOP
    EXECUTE format('GRANT SELECT (%s) ON public.%I TO insights_reader', t.cols, t.table_name);
  END LOOP;
END $$;
