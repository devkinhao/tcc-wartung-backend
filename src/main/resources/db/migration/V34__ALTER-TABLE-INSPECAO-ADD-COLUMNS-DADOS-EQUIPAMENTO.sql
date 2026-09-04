-- Dados do equipamento inspecionado, exigidos conforme a categoria do serviço
-- (ver InspectionService#requireServiceFields). Todas nullable: cada categoria
-- usa só um subconjunto, e serviços genéricos não usam nenhum.
ALTER TABLE INSPECAO
    ADD COLUMN IF NOT EXISTS NOM_FABRICANTE VARCHAR(60) NULL,
    ADD COLUMN IF NOT EXISTS NOM_MODELO VARCHAR(60) NULL,
    ADD COLUMN IF NOT EXISTS DES_CAPACIDADE VARCHAR(30) NULL,
    ADD COLUMN IF NOT EXISTS QTD_BOTIJOES INTEGER NULL,
    ADD COLUMN IF NOT EXISTS NUM_BTU INTEGER NULL;
