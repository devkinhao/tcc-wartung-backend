INSERT INTO INSPECAO (
    DAT_INSPECAO,
    DAT_VENCIMENTO_INSPECAO,
    DES_OBSERVACOES,
    LOG_ATIVO_INATIVO,
    LOG_RENOVADA,
    DAT_INSERCAO_INSPECAO,
    DAT_ALTERACAO_INSPECAO,
    COD_EMPRESA,
    COD_SERVICO
) VALUES
('2024-10-01', '2025-05-20', 'Inspeção 1', true, false, current_timestamp, null, 476, 1),
('2024-10-10', '2025-06-10', 'Inspeção 2', true, false, current_timestamp, null, 476, 2),
('2024-11-01', '2025-07-15', 'Inspeção 3', false, false, current_timestamp, null, 476, 3),
('2024-11-15', '2025-08-25', 'Inspeção 4', false, false, current_timestamp, null, 476, 1),
('2024-12-05', '2025-09-05', 'Inspeção 5', true, false, current_timestamp, null, 476, 2),
('2024-10-20', '2025-06-15', 'Inspeção 1', true, false, current_timestamp, null, 361, 1),
('2024-10-25', '2025-07-10', 'Inspeção 2', true, false, current_timestamp, null, 361, 2),
('2024-11-10', '2025-08-01', 'Inspeção 3', false, false, current_timestamp, null, 361, 3),
('2024-11-20', '2025-09-10', 'Inspeção 4', true, false, current_timestamp, null, 361, 1),
('2024-12-01', '2025-09-20', 'Inspeção 5', true, false, current_timestamp, null, 361, 2);