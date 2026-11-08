# Wartung — Backend

API do **Wartung**, sistema web para controle de vencimento de inspeções de uma empresa de engenharia mecânica. O sistema avisa quando as inspeções dos equipamentos das empresas atendidas estão perto de vencer, guarda os documentos de cada inspeção e acompanha a renovação até o fim.

Este repositório contém a API (Spring Boot). A interface fica em [tcc-wartung-frontend](https://github.com/devkinhao/tcc-wartung-frontend).

![Java 21](https://img.shields.io/badge/Java-21-orange)
![Spring Boot 3.4](https://img.shields.io/badge/Spring%20Boot-3.4-6DB33F)
![PostgreSQL 17](https://img.shields.io/badge/PostgreSQL-17-336791)

## Funcionalidades

- **Empresas:** cadastro com preenchimento automático por CNPJ (ReceitaWS) e por CEP (ViaCEP), classificação quanto ao selo ABVTEX e sincronização com a lista pública da ABVTEX.
- **Inspeções:** cadastro, edição, renovação, desativação e reativação, com documentos anexados e acompanhamento da renovação (aviso ao cliente, agendamento do serviço).
- **Lembretes** livres, ligados a uma empresa, a uma inspeção ou a nenhuma.
- **Notificações** e e-mails automáticos de vencimento, recuperação de senha e inatividade.
- **Dashboard e relatórios** em PDF (JasperReports).
- **Usuários e permissões**, com login por JWT e limite de tentativas de login.
- **Configurações** editáveis em tela, como dias de alerta, limites de arquivo e servidor de e-mail.
- Textos de e-mail e notificações em português e inglês, conforme a preferência do usuário.

## Tecnologias

Java 21, Spring Boot 3.4, Spring Security (JWT), Spring Data JPA/Hibernate, Flyway, PostgreSQL, JasperReports, Lombok, Maven, JUnit 5 e Mockito.

## Como rodar

O sistema roda como um único arquivo JAR, que contém a API e a interface e responde na porta 8080. O passo a passo abaixo é para Windows.

### Pré-requisitos

- [Git](https://git-scm.com/)
- [JDK 21](https://adoptium.net/), com o `java` disponível no PATH ou a variável `JAVA_HOME` configurada. Ele compila o projeto e também precisa estar instalado na máquina em que o JAR for executado.
- [Node.js](https://nodejs.org/) 20.19 ou superior, usado pelo script para compilar a interface
- [PostgreSQL](https://www.postgresql.org/download/) 17

### 1. Criar o banco de dados

Crie um banco chamado `wartung` no PostgreSQL, pelo pgAdmin ou pelo terminal:

```powershell
psql -U postgres -c "CREATE DATABASE wartung;"
```

O banco começa vazio. Na primeira execução, a API cria as tabelas e os dados iniciais (cidades, tipos de serviço, usuário administrador e configurações) pelas migrations do Flyway.

### 2. Baixar os dois repositórios

Deixe as duas pastas lado a lado, pois o script do próximo passo procura o frontend na pasta ao lado.

```powershell
git clone https://github.com/devkinhao/tcc-wartung-backend.git
git clone https://github.com/devkinhao/tcc-wartung-frontend.git
```

### 3. Gerar o JAR

```powershell
cd tcc-wartung-backend
.\package.ps1
```

O script compila o frontend, copia o resultado para dentro da API e gera o arquivo `target\Wartung-0.0.1-SNAPSHOT.jar`. Na primeira vez, baixar as dependências leva alguns minutos.

Se o Windows bloquear a execução do script, rode:

```powershell
powershell -ExecutionPolicy Bypass -File .\package.ps1
```

### 4. Executar o JAR

Defina as variáveis de ambiente e inicie a aplicação. `DB_PASSWORD` (a senha do usuário `postgres`) e `JWT_SECRET` são obrigatórias.

```powershell
$env:DB_PASSWORD = "senha-do-postgres"
$env:JWT_SECRET  = [guid]::NewGuid().ToString("N") + [guid]::NewGuid().ToString("N")
$env:FRONTEND_URL = "http://localhost:8080"
java -jar target\Wartung-0.0.1-SNAPSHOT.jar
```

O `JWT_SECRET` assina os tokens de login e, se mudar entre uma execução e outra, as sessões abertas precisam entrar de novo. Para guardar um valor fixo, defina-o como variável de ambiente permanente do Windows (`setx`), assim como as demais. O `FRONTEND_URL` é a base do link de redefinição de senha enviado por e-mail.

As variáveis definidas com `$env:` valem só para a janela do PowerShell em que foram criadas, e a aplicação para quando essa janela é fechada.

### 5. Entrar no sistema

Com a mensagem de que a aplicação iniciou, acesse `http://localhost:8080` e entre com o usuário `admin` e a senha inicial do projeto, que é 123. Altere a senha no primeiro acesso, em **Meu perfil › Alterar senha**.

## Variáveis de ambiente

| Variável               | Obrigatória | Padrão                                     | Para que serve                                                       |
| ---------------------- | :---------: | ------------------------------------------ | -------------------------------------------------------------------- |
| `DB_PASSWORD`          |     Sim     | —                                          | Senha do PostgreSQL                                                  |
| `JWT_SECRET`           |     Sim     | —                                          | Segredo usado para assinar os tokens de login                        |
| `DB_URL`               |     Não     | `jdbc:postgresql://localhost:5432/wartung` | Endereço do banco                                                    |
| `DB_USERNAME`          |     Não     | `postgres`                                 | Usuário do banco                                                     |
| `JWT_EXPIRATION`       |     Não     | `28800000` (8 horas)                       | Validade do token, em milissegundos                                  |
| `FRONTEND_URL`         |     Não     | `http://localhost:5173`                    | Base do link de redefinição de senha enviado por e-mail              |
| `CORS_ALLOWED_ORIGINS` |     Não     | `http://localhost:5173`                    | Origens autorizadas a chamar a API de outro endereço                 |
| `SWAGGER_ENABLED`      |     Não     | `false`                                    | Liga o Swagger, que não exige login, então use só em desenvolvimento |

O servidor de e-mail (SMTP) é configurado dentro do sistema, em **Configurações**, por um usuário administrador.

## Testes

```powershell
.\mvnw.cmd test
```

Os testes de serviço e de segurança dos controllers rodam sem banco. O `WartungApplicationTests` sobe o contexto completo e precisa do PostgreSQL ligado, com o banco `wartung` criado e `DB_PASSWORD` e `JWT_SECRET` definidas.

## Estrutura do projeto

```
src/main/java/com/engenhariamaas/wartung/
├── controllers/   Endpoints REST, um por recurso
├── domain/        Uma pasta por área (customer, inspection, reminder, user...) com entidade, repositório, serviço e DTOs
├── infra/         Segurança, tratamento de erros, logs, e-mail e integrações (ReceitaWS, ViaCEP, ABVTEX)
└── config/        Configuração do Spring (segurança, CORS, OpenAPI, prefixo /api)
src/main/resources/
├── db/migration/  Migrations do Flyway
└── reports/       Templates dos relatórios (JasperReports)
```

## Banco de dados

O esquema é criado e atualizado pelo Flyway, e o Hibernate apenas valida que as entidades batem com as tabelas. Mudanças no banco entram sempre como uma nova migration em `src/main/resources/db/migration`.

## Autores

Éricke Rafael Maas, Trabalho de Conclusão de Curso (TCC).
