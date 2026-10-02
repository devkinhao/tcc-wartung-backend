-- Habilita a extensão unaccent (nativa do Postgres, só precisa ser ligada) e cria uma
-- função auxiliar que normaliza texto pra busca tolerante a acentos, pontuação,
-- espaços e caixa: minúsculas, sem acento, só letras e números sobram.
-- "N.S.G.Facção Ltda" e "nsg facçao ltda" normalizam pro mesmo "nsgfacaoltda";
-- "12.345.678/0001-00" e "12345678000100" normalizam pro mesmo "12345678000100".
-- Usada pela busca de empresas (nome/CNPJ) e de inspeções (empresa/fabricante/modelo)
-- — ver CustomerRepository e InspectionRepository.
CREATE EXTENSION IF NOT EXISTS unaccent;

CREATE OR REPLACE FUNCTION fn_normalizar_busca(texto text)
RETURNS text
LANGUAGE sql
STABLE
AS $$
    SELECT regexp_replace(unaccent(lower($1)), '[^a-z0-9]', '', 'g')
$$;
