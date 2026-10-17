# Wartung — backend

API do sistema de controle de vencimento de inspeções (Java 21, Spring Boot 3.4, Spring Security com JWT, JPA/Hibernate, Flyway, PostgreSQL, JasperReports, Lombok).
O frontend (React) fica em outro repositório, `tcc-wartung-frontend`; funcionalidades completas costumam mexer nos dois.

Comandos: `./mvnw -o -B test` (testes), `./mvnw -q -o compile` (compilação rápida), `docker compose up` (banco e API de desenvolvimento), `.\package.ps1` (JAR único com o frontend embutido em `src/main/resources/static`).
Configuração por variáveis de ambiente (`DB_PASSWORD` e `JWT_SECRET` são obrigatórias, ver `application.properties.example`). O Swagger (`/swagger-ui.html`) só existe com `SWAGGER_ENABLED=true` (o docker-compose liga), porque as rotas dele não exigem autenticação. Nunca coloque senha ou segredo em arquivo versionado.
Em produção o sistema roda como serviço do Windows (WinSW), na máquina do cliente, com o frontend servido pelo próprio JAR e todos os endpoints sob `/api` (prefixo aplicado por `WebConfig`, não nos controllers).

## Princípios

- **Código limpo é requisito, não preferência.** O mínimo necessário para o pedido, legível e sem sobra. Prefira corrigir a causa a acrescentar remendo.
- **Reutilize antes de criar.** Procure no serviço, no pacote vizinho e em `infra/` o que já resolve o problema. Só crie classe, método ou arquivo novo quando nada existente servir, e nunca para uso único que caiba onde já está.
- **Uma definição, um lugar.** Antes de escrever regra, constante, formato, mensagem, consulta ou helper, procure se já existe e use. Se achar a mesma lógica em dois lugares, mantenha uma só e faça o outro usá-la. Não copie e cole entre serviços, entidades ou DTOs; extraia.
- **Sem código desnecessário.** Nada de método, parâmetro, campo, constante, import, query de repositório ou DTO sem uso, nem abstração antecipada, camada extra ou método que só repassa a chamada. Ao terminar, procure o que sobrou por causa da mudança (referências com busca no projeto) e remova.
- **Organização.** Cada classe tem uma responsabilidade. Regra de negócio fica no serviço (inclusive a escolha do filtro de uma consulta), o controller só recebe, autoriza e devolve, e o serviço não conhece HTTP (nada de `ResponseEntity` nele), a entidade mapeia o banco e guarda só regra simples do próprio estado (como `requireActive()`). Integração externa fica em `infra/`. Siga o jeito dos pacotes vizinhos; não introduza um segundo estilo para a mesma coisa.
- **Arquivos pequenos demais.** Uma classe de poucas linhas com um único consumidor vai para dentro dele. Só mantenha separado o que é compartilhado.

## Estrutura de pacotes

Base: `com.engenhariamaas.wartung`.

- `controllers/` — um controller por recurso (REST). Integrações expostas ficam em `controllers/integration/<servico>/`, autenticação em `controllers/auth/`.
- `domain/<feature>/` — entidade, `XRepository`, `XService` e, quando houver, `dto/request`, `dto/response`, `enums`. Uma pasta por área (customer, inspection, reminder, user, notification...). Agendadores (`XScheduler`) e e-mails (`XEmail`) ficam na feature a que servem.
- `infra/` — o que não é regra de negócio: `security` (JWT, rate limit), `exception` (`ApiExceptionHandler`), `logging`, `mail`, `integration` (ReceitaWS, ViaCEP, lista da ABVTEX), `persistence` (auditoria), `image`, `util`.
- `config/` — beans de configuração do Spring (segurança, CORS, OpenAPI, SPA, prefixo `/api`).
- `src/main/resources/db/migration/` — migrations Flyway. `reports/` — templates `.jrxml` do JasperReports.
- `src/test/java/` — espelha a estrutura de `src/main`.

Nova funcionalidade: entidade + migration, DTOs, serviço, controller com a permissão, testes, e o aviso de que o frontend precisa acompanhar.

## Convenções de código

- **Idioma:** identificadores, mensagens de exceção e mensagens de log em inglês. Comentários, textos enviados ao usuário (notificações, e-mails) e mensagens de commit em português. Colunas e tabelas do banco em português.
- **Injeção:** `@RequiredArgsConstructor` com campos `private final`. Logs com `@Slf4j`. Entidades com `@Getter @Setter @NoArgsConstructor @AllArgsConstructor` e `@EqualsAndHashCode(of = "id")`.
- **Entidades:** nomes em inglês, `@Table` e `@Column` em português com o prefixo do tipo (`COD_` chave, `NOM_` nome, `DES_` descrição/texto livre, `NUM_` número, `QTD_` quantidade, `TIP_` tipo/enum, `LOG_` booleano, `DAT_` data/hora, `HOR_` hora, `VAL_` valor, `TAM_` tamanho). Enums gravados como `EnumType.STRING`. Auditoria com `@CreatedBy`/`@LastModifiedBy`/`@CreationTimestamp`/`@UpdateTimestamp`.
- **DTOs:** `record`. Entrada `XRequestDTO` com Bean Validation, saída `XResponseDTO` com construtor que recebe a entidade. Nunca exponha a entidade no controller.
- **Tamanho e formato dos campos:** o limite vem do `@Column(length)` da entidade e o DTO de entrada repete esse limite com `@Size(max = ...)`, para o cliente receber 400 com o campo e não um erro de banco. Campo com formato fixo usa `@Pattern` (CPF, CNPJ, CEP, ART, usuário) e e-mail usa `@Email`. O frontend espelha esses limites em `src/validation/fields.ts`; mudou uma coluna ou um `@Size`, avise para o outro lado ser atualizado.
- **Senha:** o BCrypt ignora em silêncio o que passa de 72 bytes, então todo DTO com senha nova usa `@NotBlank @PasswordSize`. A senha atual (login e troca) não tem limite.
- **Normalização de texto:** `StringUtils.blankToNull` (vazio vira `null`) e `StringUtils.upperOrNull` (caixa alta com `Locale.ROOT`), dentro do construtor compacto do record, como nos DTOs de inspeção e cliente. Não reimplemente.
- **Erros:** regra de negócio lança `BusinessException(mensagem, "CODIGO_EM_MAIUSCULAS")`; registro inexistente lança `EntityNotFoundException("X not found")`. O `ApiExceptionHandler` traduz para `ProblemDetail`, e esse é o único lugar que decide status e formato. Código de erro novo exige a chave `notify.errorCodes.<CODIGO>` nos dois idiomas do frontend, então avise. Não engula exceção com `catch` vazio; trate, registre ou deixe subir, e comente quando for intencional.
- **Segurança:** `@PreAuthorize("hasRole('ADMIN')")` ou `hasRole('<PERMISSAO>')` no controller. A permissão é decidida aqui, nunca só no frontend. Endpoint novo sob `/api` já exige autenticação. Quem opera sobre o próprio usuário usa `Authentication` e nunca um id na URL. Endpoint com restrição de acesso ganha teste de segurança (ver `*ControllerSecurityTest`).
- **Transações:** `@Transactional` nas escritas e `@Transactional(readOnly = true)` nas leituras do serviço (exceto os getters de `ConfigurationService`, chamados o tempo todo pelas rotinas). `open-in-view` está desligado, então carregue o que for usar dentro do serviço (`@EntityGraph` ou fetch na query).
- **Parâmetros editáveis em tela** (dias de alerta, tamanho de arquivo, extensões, SMTP) ficam na tabela `CONFIGURACAO`, lidos por `ConfigurationService` com as chaves de `ConfigNames`. Não crie `@Value` nem constante para o que o administrador pode ajustar.
- **Número ou texto mágico:** valor com significado de negócio (prazos, limites, dias de alerta) vira constante nomeada, com comentário curto do porquê.
- **Datas:** `LocalDate`/`LocalDateTime`, fuso `America/Sao_Paulo`. Datas da API trafegam como `AAAA-MM-DD`.
- **Imports:** sem nome totalmente qualificado no corpo (`java.util.Set`, `java.time.LocalDate`...); importe no topo.
- **Retorno dos controllers:** siga o do controller vizinho. `ResponseEntity` quando o status importa (`201`, `204`), o DTO direto quando for `200`.
- **Fim de linha:** a árvore mistura CRLF e LF (`core.autocrlf`); mantenha o que o arquivo já tem e não reformate o resto.

## Logs

- Alteração de dado vai para INFO com o que mudou, usando `FieldChanges` (antes e depois). Salvar sem mudar nada não gera log.
- Exclusão definitiva e operações sensíveis (redefinir senha, alterar permissão) sempre registradas, pois o log é o único rastro. O usuário e o `requestId` vêm do MDC, não precisam entrar na mensagem.
- Rotina que roda de hora em hora ou por minuto registra em DEBUG quando não fez nada.
- **Nunca registre** senha, token de redefinição, corpo de e-mail ou segredo.

## Banco e migrations

- Flyway com `ddl-auto=validate`: a entidade tem de bater com a migration, senão a aplicação não sobe.
- **V1 a V4 não podem mudar nem um byte** (checksum do Flyway no banco oficial). Migration que já rodou em produção também é imutável; mudança é sempre uma migration nova (`V<n>__VERBO-OBJETO.sql`, em maiúsculas, com um comentário no topo dizendo o porquê).
- As migrations V5 em diante só podem ser reescritas enquanto não foram para o banco oficial. Confirme com o Erick qual a versão do banco do cliente antes de editar qualquer uma. Editar migration só para mexer em comentário quebra o checksum e nunca vale a pena.
- Alterou migration que o seed do Docker conhece (`db/seed/compressor.sql`, fora do git)? O seed carrega o histórico do Flyway com checksums e precisa ser regerado, e o volume do Docker recriado (`docker compose down -v`).
- Coluna nova de texto: defina o `VARCHAR(n)` na migration, o `length` na entidade e o `@Size` no DTO com o mesmo valor, e avise o frontend.

## Testes

- JUnit 5, Mockito e AssertJ para serviços (`@ExtendWith(MockitoExtension.class)`), `@WebMvcTest` com `MethodSecurityTestConfig` para segurança de controllers.
- Nome do teste descreve o comportamento: `createShouldRejectWhenNameAlreadyExists`. Teste de regra de negócio nova acompanha o código.
- Com a aplicação rodando no IntelliJ, `target/` fica travado e `clean` falha (ou deixa classes faltando). Pare a aplicação, ou rode os testes numa cópia do projeto.
- Há um teste instável conhecido, `LoginRateLimitFilterTest.evictStaleBucketsKeepsPartiallyConsumedBuckets`; já falhou numa árvore limpa, então confira se a falha é anterior à sua mudança.
- `WartungApplicationTests` sobe o contexto inteiro contra o PostgreSQL local; é ele que pega migration que não bate com a entidade.

## Já existe, reutilize

- `StringUtils.blankToNull` e `upperOrNull` para normalizar texto, `FieldChanges` para registrar o que mudou.
- `Customer.requireActive()` e `Inspection.requireActive()` para a regra de empresa e inspeção ativas. Não reescreva a checagem no serviço.
- `LegalEntity` (base de `Company` e `Customer`) com os dados cadastrais, e `Address.of(dto, city)` para montar o endereço.
- `InspectionData` (interface dos DTOs de cadastro, edição e renovação de inspeção) e `applyData` no serviço.
- `Document` (base de `InspectionDocument` e `UserDocument`) com `attach(file)` e `originalContent()`, `DocumentResponseDTO`, `FileUploadValidator.validate(file)` e `FileResponses.attachment(...)` nos downloads.
- `User.displayName()`, `UserPreferenceService.languageOf(userId)`, `PreferenceNames.LANGUAGE_PT_BR` e `LANGUAGE_EN_US` para os idiomas, e `UserDetailsImpl.idOf(authentication)`.
- Em cada serviço, `findOrThrow` privado em vez de repetir `findById(...).orElseThrow(...)`.

## Duplicações e pendências conhecidas

Já existem no código. Ao mexer na área, resolva em vez de copiar mais uma vez.

- `CompanyUpdateRequestDTO`, `CompanyResponseDTO` e os DTOs de cliente repetem os mesmos campos de empresa, e `CompanyService.updateCompany` repete a comparação de campos para o log que o `CustomerService` também faz.
- Os registros `PasswordResetEmail` e `InactivityNoticeEmail` repetem o padrão de escolher o texto por idioma.
- `NotificationService.create` busca o usuário e a preferência de novo a cada aviso, embora o `NotificationScheduler` já tenha o `User` em mãos.
- Os tokens de recuperação de senha ficam no banco em texto puro (valem 30 minutos); gravar só o hash fecharia o vazamento por leitura do banco.

## Comentários

- Português, só os pertinentes: o porquê (decisão de segurança, de log ou regra de negócio, contorno de limitação), nunca o que o código já diz nem histórico. Costuma caber em uma ou duas linhas.
- Documentação de classe, método e campo em `/** ... */`; dentro do corpo, `//` só para um porquê não óbvio. Nada de divisor decorativo.
- Não altere nem acrescente comentário em código em que você não está mexendo, a menos que peçam.

## Evite

- **Dependência nova** sem que peçam, e **versão fixa de biblioteca que o Spring Boot já gerencia** (o `pom.xml` não fixa `slf4j`, `logback` e semelhantes).
- **Endpoint de depuração** que dispara rotina à mão em produção; teste a rotina chamando o método direto.
- **Regra no controller** ou na entidade, e **consulta no controller**.
- **Entidade na resposta da API**, **`Optional.get()` sem checar**, **`catch (Exception)` que esconde falha**.
- **Segredo, senha ou token** em código, propriedades versionadas ou log.
- **Arquivos extras.** Não crie README, documentação ou arquivos de apoio sem que peçam.

## Ao terminar

- `./mvnw -q -o compile` sem erros e os testes da área mexida passando (`./mvnw -o -B test -Dtest=NomeDoTeste`). Antes de entregar uma mudança maior, a suíte inteira.
- Procure o que ficou sem uso por causa da mudança e remova.
- Mudou DTO, endpoint, tamanho de campo ou código de erro? O frontend (`tcc-wartung-frontend`) precisa refletir; avise em vez de assumir.
- Não faça commit sem que peçam.
