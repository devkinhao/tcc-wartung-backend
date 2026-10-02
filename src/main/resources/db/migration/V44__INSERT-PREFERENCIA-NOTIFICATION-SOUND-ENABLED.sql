-- Preferência nova (NOTIFICATION_SOUND_ENABLED) é semeada para todo usuário cadastrado
-- pela aplicação (UserService.DEFAULT_PREFERENCES), mas usuários já existentes nunca
-- tiveram essa linha. Mesmo backfill que V19/V25/V35 fizeram para as preferências
-- anteriores. Padrão 'false': som é opt-in (ver UserService).
INSERT INTO USUARIO_PREFERENCIA (COD_USUARIO, NOM_PREFERENCIA, VAL_PREFERENCIA)
SELECT u.COD_USUARIO, 'NOTIFICATION_SOUND_ENABLED', 'false'
FROM USUARIO u
WHERE NOT EXISTS (
    SELECT 1
    FROM USUARIO_PREFERENCIA up
    WHERE up.COD_USUARIO = u.COD_USUARIO
      AND up.NOM_PREFERENCIA = 'NOTIFICATION_SOUND_ENABLED'
);
