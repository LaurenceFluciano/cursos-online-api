ALTER TABLE curso
    ADD COLUMN unidade_duracao VARCHAR(16) NOT NULL DEFAULT 'MES';

-- Cursos existentes usavam apenas o número da duração; a convenção histórica
-- adotada para esses registros é mês (30 dias). Novos cadastros enviam a unidade.
ALTER TABLE curso
    ALTER COLUMN unidade_duracao DROP DEFAULT;
