INSERT INTO EMPRESA (
    NOM_FANTASIA,
    NOM_RAZAO_SOCIAL,
    NUM_CNPJ_EMPRESA,

    DES_LOGRADOURO,
    DES_COMPLEMENTO,
    NOM_BAIRRO,
    NUM_RESIDENCIA,
    NUM_CEP,
    COD_CIDADE,

    NUM_TELEFONE,
    NUM_CELULAR,
    DES_EMAIL,

    DAT_INSERCAO,
    DAT_ALTERACAO
) VALUES (
    'NOME FANTASIA AQUI',
    'RAZÃO SOCIAL AQUI',
    '00.000.000/0000-00',

    'Rua Estados Unidos',
    'Portão da direita',
    'Centro',
    '220B',
    '89090-084',
    29, -- COD_CIDADE (ajuste conforme a cidade cadastrada)

    null,
    '(47) 98821-6863',
    'engenhariamaas@gmail.com',

    NOW(),
    NOW()
);
