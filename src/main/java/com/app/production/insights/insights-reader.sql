-- Run once on your PostgreSQL database as its owner. Change the password first.
-- Run the DO block again after adding tables or columns.
CREATE ROLE insights_reader LOGIN PASSWORD 'change-this-password';
ALTER ROLE insights_reader SET default_transaction_read_only = on;
GRANT USAGE ON SCHEMA public TO insights_reader;

DO $$
DECLARE t record;
BEGIN
  FOR t IN
    SELECT table_name, string_agg(quote_ident(column_name), ', ') AS cols
    FROM information_schema.columns
    WHERE table_schema = 'public'
      AND column_name !~* 'password|email|phone|token|secret'
      AND table_name !~* 'token|session|secret'
    GROUP BY table_name
  LOOP
    EXECUTE format('GRANT SELECT (%s) ON public.%I TO insights_reader', t.cols, t.table_name);
  END LOOP;
END $$;
