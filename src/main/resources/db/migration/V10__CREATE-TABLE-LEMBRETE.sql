
CREATE TABLE LEMBRETE (
    COD_LEMBRETE bigserial PRIMARY KEY,
    DES_LEMBRETE varchar(500) NOT NULL,
    DAT_LEMBRETE date NOT NULL,
    HOR_LEMBRETE time,
    LOG_CONCLUIDO boolean NOT NULL DEFAULT false,
    DAT_CONCLUSAO timestamp,
    COD_INSPECAO bigint,
    COD_CLIENTE bigint,
    COD_USUARIO_INSERIU bigint,
    COD_USUARIO_ALTEROU bigint,
    DAT_INSERCAO timestamp NOT NULL DEFAULT now(),
    DAT_ALTERACAO timestamp,
    -- Tipo do lembrete (enum ReminderKind): o comum, o de falar com o cliente mais tarde e o do serviço agendado,
    -- que o acompanhamento da inspeção usa para saber qual lembrete é o seu.
    TIP_LEMBRETE varchar(20) NOT NULL DEFAULT 'GENERAL',
    CONSTRAINT fk_lembrete_inspecao FOREIGN KEY (COD_INSPECAO) REFERENCES INSPECAO(COD_INSPECAO),
    CONSTRAINT fk_lembrete_cliente FOREIGN KEY (COD_CLIENTE) REFERENCES CLIENTE(COD_CLIENTE),
    CONSTRAINT fk_lembrete_usuario_inseriu FOREIGN KEY (COD_USUARIO_INSERIU) REFERENCES USUARIO(COD_USUARIO),
    CONSTRAINT fk_lembrete_usuario_alterou FOREIGN KEY (COD_USUARIO_ALTEROU) REFERENCES USUARIO(COD_USUARIO)
);

CREATE INDEX idx_lembrete_cliente ON LEMBRETE (COD_CLIENTE);
CREATE INDEX idx_lembrete_inspecao ON LEMBRETE (COD_INSPECAO);
CREATE INDEX idx_lembrete_pendente ON LEMBRETE (LOG_CONCLUIDO, DAT_LEMBRETE);
