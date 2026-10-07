INSERT INTO CONFIGURACAO (NOM_CONFIG, VAL_CONFIG) VALUES
('EXPIRATION_ALERT_DAYS', '30'),
('MAX_FILE_SIZE_MB', '10'),
('ALLOWED_FILE_EXTENSIONS', 'pdf,doc,docx,png,jpg,jpeg'),
('MAIL_HOST', '${mailHost}'),
('MAIL_PORT', '${mailPort}'),
('MAIL_USERNAME', '${mailUsername}'),
('MAIL_PASSWORD', '${mailPassword}'),
('MAIL_FROM', '${mailFrom}'),
('MAIL_SEND_COPY_TO_SENDER', 'false'),
('REMINDER_DELETE_AFTER_DAYS', '7'),
('REMINDER_ALERT_DAYS', '1');
