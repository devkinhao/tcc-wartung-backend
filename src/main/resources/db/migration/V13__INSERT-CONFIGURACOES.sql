INSERT INTO CONFIGURACAO (NOM_CONFIG, VAL_CONFIG) VALUES
('EXPIRATION_ALERT_DAYS', '30'),
('MAX_FILE_SIZE_MB', '10'),
('ALLOWED_FILE_EXTENSIONS', 'pdf,doc,docx,png,jpg,jpeg'),
-- A configuração de e-mail nasce em branco e é preenchida pelo administrador na tela de configurações de e-mail.
('MAIL_HOST', ''),
('MAIL_PORT', '587'),
('MAIL_USERNAME', ''),
('MAIL_PASSWORD', ''),
('MAIL_FROM', ''),
('MAIL_SEND_COPY_TO_SENDER', 'false'),
('REMINDER_DELETE_AFTER_DAYS', '7'),
('REMINDER_ALERT_DAYS', '1'),
-- E-mail de contato com o suporte, exibido pelo assistente e editável pelo administrador na tela de configurações.
('SUPPORT_EMAIL', 'ermaas@furb.br');
