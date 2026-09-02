-- LOG_ATIVO nunca foi usado: exclusão de empresa é hard delete e não há
-- soft delete/@Where. A coluna era sempre true. Removida junto com os
-- filtros redundantes nas queries de listagem, relatórios e dashboard.
ALTER TABLE CLIENTE DROP COLUMN LOG_ATIVO;
