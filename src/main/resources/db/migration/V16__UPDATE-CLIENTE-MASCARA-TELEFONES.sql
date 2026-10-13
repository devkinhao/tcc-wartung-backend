-- Corrige a máscara dos telefones e celulares migrados do sistema antigo. Só mexe nos formatos conhecidos
-- como errados, então rodar de novo ou em um banco já corrigido não altera nada.

-- Telefone com o hífen deslocado: (xx) xxxxx-xxx vira (xx) xxxx-xxxx.
UPDATE CLIENTE
SET NUM_TELEFONE = regexp_replace(NUM_TELEFONE, '^\((\d{2})\) (\d{4})(\d)-(\d{3})$', '(\1) \2-\3\4')
WHERE NUM_TELEFONE ~ '^\(\d{2}\) \d{5}-\d{3}$';

-- Celular de 8 dígitos, do tempo anterior ao nono dígito, em (xx) xxxx-xxxx: ganha o 9 depois do DDD.
UPDATE CLIENTE
SET NUM_CELULAR = regexp_replace(NUM_CELULAR, '^\((\d{2})\) (\d{4})-(\d{4})$', '(\1) 9\2-\3')
WHERE NUM_CELULAR ~ '^\(\d{2}\) [89]\d{3}-\d{4}$';

-- Celular de 8 dígitos com o hífen deslocado, em (xx) xxxxx-xxx: acerta o hífen e ganha o 9.
UPDATE CLIENTE
SET NUM_CELULAR = regexp_replace(NUM_CELULAR, '^\((\d{2})\) (\d{4})(\d)-(\d{3})$', '(\1) 9\2-\3\4')
WHERE NUM_CELULAR ~ '^\(\d{2}\) [89]\d{4}-\d{3}$';
