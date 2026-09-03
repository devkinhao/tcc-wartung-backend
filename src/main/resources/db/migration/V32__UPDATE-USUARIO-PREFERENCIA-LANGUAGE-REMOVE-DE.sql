-- O idioma alemão (de_DE) foi removido da aplicação. Usuários que o tinham
-- selecionado voltam para o idioma padrão (pt_BR).
UPDATE USUARIO_PREFERENCIA
SET VAL_PREFERENCIA = 'pt_BR'
WHERE NOM_PREFERENCIA = 'LANGUAGE'
  AND VAL_PREFERENCIA = 'de_DE';
