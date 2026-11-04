-- O nome de usuário só precisa ser único entre os ativos, para poder ser reutilizado depois que o usuário é excluído (inativado).
DROP INDEX UK_USUARIO_LOGIN;

CREATE UNIQUE INDEX UK_USUARIO_LOGIN
    ON USUARIO (NOM_USUARIO)
    WHERE LOG_ATIVO;
