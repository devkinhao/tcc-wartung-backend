# Postgres com o banco já populado. O dump em seed/ roda só na primeira
# inicialização (quando o volume de dados está vazio).
FROM postgres:17-alpine
COPY seed/compressor.sql /docker-entrypoint-initdb.d/01-compressor.sql
