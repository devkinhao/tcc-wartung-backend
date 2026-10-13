-- Último login do usuário e o último aviso de inatividade enviado por e-mail. Quem já existe começa com o
-- acesso de agora, para não receber o aviso só porque a data ainda não era registrada.
ALTER TABLE USUARIO
    ADD COLUMN DAT_ULTIMO_ACESSO timestamp,
    ADD COLUMN DAT_AVISO_INATIVIDADE timestamp;

UPDATE USUARIO SET DAT_ULTIMO_ACESSO = now();
