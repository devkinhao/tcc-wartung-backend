-- Tipo do lembrete (enum ReminderKind): o comum, o de falar com o cliente mais tarde e o do serviço agendado,
-- que o acompanhamento da inspeção usa para saber qual lembrete é o seu.
ALTER TABLE LEMBRETE
    ADD COLUMN TIP_LEMBRETE varchar(20) NOT NULL DEFAULT 'GENERAL';

UPDATE LEMBRETE SET TIP_LEMBRETE = 'SERVICE'
WHERE COD_INSPECAO IS NOT NULL AND DES_LEMBRETE = 'Serviço de renovação agendado';

UPDATE LEMBRETE SET TIP_LEMBRETE = 'CONTACT'
WHERE COD_INSPECAO IS NOT NULL AND DES_LEMBRETE = 'Falar com o cliente sobre a renovação da inspeção';
