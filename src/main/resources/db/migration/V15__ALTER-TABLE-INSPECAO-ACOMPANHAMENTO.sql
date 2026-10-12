-- Acompanhamento da renovação: etapa do contato com o cliente (enum InspectionFollowUpStatus) e o dia
-- em que ele foi avisado do vencimento pela última vez.
ALTER TABLE INSPECAO
    ADD COLUMN TIP_ACOMPANHAMENTO varchar(30) NOT NULL DEFAULT 'NO_FOLLOW_UP',
    ADD COLUMN DAT_CLIENTE_AVISADO date;
