# Implementação do cadastro de prefeitura pela landing page

## Objetivo

Implementar no `rota.facil.monolito` o fluxo que começa em `/join` na landing page e termina com um usuário `ADMIN` capaz de entrar na operação do Rota Fácil.

Fluxo esperado:

```text
Prefeitura preenche formulário público
        ↓
Backend cria candidatura e protocolo
        ↓
Gestor do Rota Fácil analisa documentos e dados
        ↓
Gestor aprova ou rejeita
        ↓
Backend cria prefeitura + convite do administrador
        ↓
Responsável define a senha pelo link recebido
        ↓
Responsável entra como ADMIN e acessa rotas, alunos, veículos e viagens
```

Este documento considera a arquitetura atual do monólito: um único Spring Boot, módulos Maven por domínio, um banco PostgreSQL compartilhado, Flyway, Spring Security e eventos internos do Spring.

## Estado atual

O frontend já chama estes endpoints, mas eles ainda não existem no monólito:

```text
POST /prefecture-applications
POST /prefecture-applications/{applicationId}/documents
GET  /prefecture-applications/public/{token}
GET  /prefecture-applications
GET  /prefecture-applications/stats
GET  /prefecture-applications/{applicationId}
POST /prefecture-applications/{applicationId}/approve
POST /prefecture-applications/{applicationId}/reject
POST /prefecture-applications/{applicationId}/additional-information
POST /prefecture-applications/{applicationId}/notes
GET  /prefecture-invitations/{token}
POST /prefecture-invitations/activate
```

O fluxo atual de prefeitura em `prefectures` ainda é administrativo e exige os dados abaixo imediatamente:

```java
CreatePrefectureRequest(
    String name,
    Region region,
    PrefectureUserRequest prefectureUser
)
```

O `PrefectureUserRequest` exige nome, e-mail, CPF e senha. Isso não é adequado para uma candidatura pública, porque a senha deve ser criada somente depois da aprovação, por meio do convite.

## Decisão de arquitetura

Não criar um novo módulo Maven para essa primeira versão. A candidatura representa o onboarding de uma prefeitura e deve ficar no módulo `prefectures`, reaproveitando a entidade, o repository e o `CreatePrefectureUseCase` existentes.

Organização sugerida:

```text
prefectures/src/main/java/com/rota/facil/prefectures/
├── business/
│   ├── helpers/applications/
│   └── useCases/applications/
├── domain/
│   ├── ApplicationStatus.java
│   └── ApplicationHistoryType.java
├── http/
│   ├── controllers/PrefectureApplicationController.java
│   ├── controllers/PrefectureInvitationController.java
│   ├── dto/request/applications/
│   ├── dto/request/invitations/
│   └── dto/response/applications/
├── persistence/
│   ├── entities/PrefectureApplicationEntity.java
│   ├── entities/PrefectureApplicationDocumentEntity.java
│   ├── entities/PrefectureApplicationHistoryEntity.java
│   ├── entities/PrefectureApplicationNoteEntity.java
│   └── repositories/
└── spring/events/
    ├── dto/PrefectureApplicationApprovedEvent.java
    └── listeners/
```

O convite de ativação pode ficar no módulo `security`, pois ele cria/ativa credenciais. A candidatura continua sendo dona do estado de aprovação.

## Modelo de dados

Criar uma migration nova em:

```text
application/src/main/resources/db.migration/V1.3.1__create_prefecture_applications.sql
```

Não alterar migrations já executadas.

### Tabela principal

Sugestão para `prefecture_applications_tb`:

```sql
CREATE TABLE prefecture_applications_tb (
    application_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    protocol VARCHAR(30) NOT NULL UNIQUE,
    status VARCHAR(40) NOT NULL,

    prefecture_name VARCHAR(150) NOT NULL,
    municipality VARCHAR(120) NOT NULL,
    state VARCHAR(2) NOT NULL,
    ibge_code VARCHAR(10),
    cnpj VARCHAR(18) NOT NULL,
    institutional_email VARCHAR(160) NOT NULL,
    institutional_phone VARCHAR(30) NOT NULL,

    responsible_name VARCHAR(150) NOT NULL,
    responsible_role VARCHAR(100) NOT NULL,
    responsible_email VARCHAR(160) NOT NULL,
    responsible_phone VARCHAR(30) NOT NULL,
    responsible_cpf VARCHAR(14),

    privacy_accepted BOOLEAN NOT NULL,
    privacy_accepted_at TIMESTAMP NOT NULL,
    public_access_token_hash VARCHAR(255) NOT NULL UNIQUE,

    rejection_reason TEXT,
    public_message TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    reviewed_at TIMESTAMP,
    reviewed_by UUID
);

CREATE INDEX idx_prefecture_applications_status
    ON prefecture_applications_tb(status);

CREATE INDEX idx_prefecture_applications_responsible_email
    ON prefecture_applications_tb(responsible_email);
```

O token público usado para acompanhar a candidatura não deve ser salvo em texto puro. O frontend pode receber o token uma única vez na resposta do `POST` e usar esse token na URL de acompanhamento.

### Histórico

```sql
CREATE TABLE prefecture_application_history_tb (
    history_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    application_id UUID NOT NULL REFERENCES prefecture_applications_tb(application_id) ON DELETE CASCADE,
    status VARCHAR(40) NOT NULL,
    description TEXT NOT NULL,
    actor_user_id UUID,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_prefecture_application_history_application
    ON prefecture_application_history_tb(application_id, created_at);
```

Cada transição deve gerar uma linha: criada, informações adicionais solicitadas, aprovada ou rejeitada.

### Notas internas

```sql
CREATE TABLE prefecture_application_notes_tb (
    note_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    application_id UUID NOT NULL REFERENCES prefecture_applications_tb(application_id) ON DELETE CASCADE,
    author_user_id UUID NOT NULL,
    content TEXT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
```

Notas internas nunca devem aparecer no endpoint público.

### Documentos

Há duas opções. A recomendada para o primeiro incremento é reutilizar o módulo `files`, adicionando uma categoria específica:

```java
PREFECTURE_APPLICATION_DOCUMENT
```

O arquivo deve guardar o `applicationId` como owner, e não o `prefectureId`, porque a prefeitura ainda não existe no momento do upload. Se o modelo atual de arquivos não aceitar owner de candidatura, criar uma tabela de vínculo:

```sql
CREATE TABLE prefecture_application_documents_tb (
    document_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    application_id UUID NOT NULL REFERENCES prefecture_applications_tb(application_id) ON DELETE CASCADE,
    file_id UUID NOT NULL REFERENCES files_tb(file_id),
    original_name VARCHAR(255) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
```

O upload deve aceitar somente PDF, JPG e PNG, com limite de 10 MB por arquivo e no máximo cinco arquivos, reproduzindo a validação atual do frontend. O backend deve repetir essa validação.

## DTOs

### Criação pública

Criar um DTO equivalente ao tipo usado pelo frontend:

```java
public record CreatePrefectureApplicationRequest(
    @NotBlank String prefectureName,
    @NotBlank String municipality,
    @NotBlank @Size(min = 2, max = 2) String state,
    String ibgeCode,
    @NotBlank String cnpj,
    @NotBlank @Email String institutionalEmail,
    @NotBlank String institutionalPhone,
    @NotBlank String responsibleName,
    @NotBlank String responsibleRole,
    @NotBlank @Email String responsibleEmail,
    @NotBlank String responsiblePhone,
    String responsibleCpf,
    @AssertTrue boolean privacyAccepted
) {}
```

O CPF deve ser incluído no formulário ou a política de criação do administrador precisa permitir CPF nulo. Como `users_tb.cpf` já existe e o cadastro atual o exige, o caminho recomendado é adicionar CPF do responsável como campo obrigatório antes da aprovação.

### Resposta pública de criação

```java
public record CreatePrefectureApplicationResponse(
    UUID id,
    String protocol,
    String trackingToken
) {}
```

O token pode ser devolvido somente na criação. Para e-mail e acompanhamento posterior, enviar uma URL contendo o token bruto, mas manter apenas o hash no banco.

### Aprovação

```java
public record ApprovePrefectureApplicationRequest(
    String publicMessage
) {}
```

A resposta deve incluir o novo status, o protocolo e, se necessário, a data de envio do convite. Nunca retornar senha ou token privado de ativação no painel administrativo.

## Casos de uso

Implementar um caso de uso por operação, seguindo o padrão do monólito:

1. `CreatePrefectureApplicationUseCase`
   - Normaliza CNPJ, e-mails e UF;
   - Valida duplicidade de CNPJ, e-mail e candidatura aberta;
   - Gera protocolo legível;
   - Gera token público aleatório;
   - Persiste hash do token;
   - Cria histórico `UNDER_ANALYSIS`;
   - Publica evento de candidatura criada;
   - Retorna protocolo e token.

2. `UploadPrefectureApplicationDocumentUseCase`
   - Revalida token público ou exige sessão administrativa;
   - Valida MIME, tamanho e quantidade;
   - Salva arquivo no MinIO;
   - Cria vínculo com a candidatura.

3. `ListPrefectureApplicationsUseCase`
   - Exige `SUPERUSER`;
   - Filtra status e texto;
   - Usa paginação;
   - Nunca retorna documentos ou notas internas na listagem.

4. `FetchPrefectureApplicationUseCase`
   - Exige `SUPERUSER` para o painel;
   - Retorna dados completos, histórico, documentos e notas internas.

5. `FetchPublicPrefectureApplicationUseCase`
   - Usa token público com hash;
   - Retorna somente protocolo, prefeitura, status, histórico público e mensagem pública;
   - Nunca retorna CNPJ completo, documentos privados, notas internas ou dados de outros candidatos.

6. `RequestAdditionalApplicationInformationUseCase`
   - Só permite `UNDER_ANALYSIS`;
   - Salva mensagem pública;
   - Altera para `ADDITIONAL_INFO_REQUIRED`;
   - Registra histórico;
   - Envia e-mail ao responsável.

7. `RejectPrefectureApplicationUseCase`
   - Exige justificativa;
   - Só permite candidatura não finalizada;
   - Altera para `REJECTED`;
   - Registra histórico;
   - Envia comunicação ao responsável.

8. `ApprovePrefectureApplicationUseCase`
   - Executa tudo em transação;
   - Valida que a candidatura ainda não foi aprovada;
   - Converte UF para `Region` ou atualiza o domínio para armazenar UF diretamente;
   - Cria a prefeitura;
   - Cria o usuário `ADMIN` pendente de ativação;
   - Gera convite de ativação;
   - Altera para `APPROVED`;
   - Publica eventos de criação e aprovação;
   - Dispara e-mail de convite.

9. `AddPrefectureApplicationNoteUseCase`
   - Exige `SUPERUSER`;
   - Persiste nota interna;
   - Não altera o status automaticamente.

## Criação da prefeitura e do administrador

O `CreatePrefectureUseCase` atual foi desenhado para receber senha e criar o administrador imediatamente. Para o novo fluxo, existem duas alternativas:

### Alternativa recomendada: administrador pendente

Criar a prefeitura e o usuário com:

```text
role   = ADMIN
active = false
status = PENDING_ACTIVATION
password = valor temporário não utilizável ou null, conforme a regra do UserDetailsService
```

Depois, o endpoint de ativação:

1. valida convite não expirado e não usado;
2. recebe a senha;
3. aplica BCrypt;
4. define `active = true`;
5. marca convite como usado;
6. retorna sucesso ou access token;
7. permite login normal.

Se o `UserEntity` ainda não tiver estado de ativação suficiente, adicionar uma migration para `status` ou `activation_pending` antes de implementar o endpoint.

### Alternativa temporária: criar com senha aleatória

Gerar uma senha aleatória, armazená-la somente em BCrypt e obrigar ativação por convite. Não enviar a senha por e-mail. Ainda assim, o login deve permanecer bloqueado até o convite ser ativado.

## Convites

Criar no módulo `security`:

```sql
CREATE TABLE prefecture_invitations_tb (
    invitation_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    application_id UUID NOT NULL REFERENCES prefecture_applications_tb(application_id),
    user_id UUID NOT NULL REFERENCES users_tb(user_id),
    token_hash VARCHAR(255) NOT NULL UNIQUE,
    expires_at TIMESTAMP NOT NULL,
    activated_at TIMESTAMP,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
```

Endpoints:

```text
GET  /prefecture-invitations/{token}
POST /prefecture-invitations/activate
```

O token deve ser aleatório, de uso único e expirar, por exemplo, em 72 horas. O endpoint de validação retorna somente o nome da prefeitura e o e-mail mascarado ou confirmado.

## Segurança

Atualizar `SecurityConfiguration`:

```java
.requestMatchers(HttpMethod.POST, "/prefecture-applications").permitAll()
.requestMatchers(HttpMethod.POST, "/prefecture-applications/*/documents").permitAll()
.requestMatchers(HttpMethod.GET, "/prefecture-applications/public/**").permitAll()
.requestMatchers(HttpMethod.GET, "/prefecture-invitations/**").permitAll()
.requestMatchers(HttpMethod.POST, "/prefecture-invitations/activate").permitAll()
.requestMatchers("/prefecture-applications/**").hasRole("SUPERUSER")
```

As regras públicas precisam aparecer antes de `.anyRequest().authenticated()`. Os endpoints públicos devem ter proteção contra abuso:

- rate limit por IP e por e-mail;
- limite de tamanho do body e dos arquivos;
- validação de CNPJ, CPF e e-mail;
- token público longo e não sequencial;
- não revelar se um e-mail já existe;
- logs sem senha, token bruto ou documentos;
- expiração e uso único dos tokens.

O painel de análise deve continuar restrito a `SUPERUSER`. `ADMIN` da prefeitura não deve consultar candidaturas de outros municípios.

## Notificações

O módulo `notification` do monólito ainda não possui implementação em `src/main`. Para o primeiro release, implementar um componente simples de e-mail no próprio módulo `security` ou criar o módulo de notificação antes da aprovação.

Templates mínimos:

- candidatura recebida;
- informação adicional solicitada;
- candidatura rejeitada;
- candidatura aprovada e convite de ativação;
- convite expirado ou reenvio de convite.

Usar `spring.mail`, MailHog local e variáveis de ambiente. Nunca registrar tokens ou links completos nos logs de produção.

## Eventos internos do monólito

O monólito usa `ApplicationEventPublisher` e `@EventListener`. Criar eventos imutáveis para desacoplar efeitos secundários:

```java
PrefectureApplicationCreatedEvent
PrefectureApplicationAdditionalInformationRequestedEvent
PrefectureApplicationApprovedEvent
PrefectureApplicationRejectedEvent
PrefectureInvitationCreatedEvent
PrefectureInvitationActivatedEvent
```

O evento de aprovação deve carregar apenas IDs e dados necessários, por exemplo:

```text
applicationId
prefectureId
adminUserId
responsibleEmail
protocol
```

A criação da prefeitura já publica eventos usados por `users`, `places`, `vehicles` e `files`. Reaproveitar esse mecanismo para que a aprovação não duplique lógica de criação de tenant.

## Dados da prefeitura que precisam ser ampliados

Hoje `PrefectureEntity` possui basicamente `name`, `region` e `active`. Para não perder os dados recebidos na candidatura, adicionar, por migration e entidade:

```text
municipality
state
ibgeCode
cnpj
institutionalEmail
institutionalPhone
```

O responsável não deve necessariamente virar dado da prefeitura. O nome, cargo, telefone e CPF pertencem ao usuário administrador ou a uma tabela de contatos institucionais.

Também é necessário decidir se `Region` continuará existindo. Como o formulário já coleta UF, a opção mais consistente é persistir `state` e derivar `Region` apenas quando alguma tela antiga ainda exigir o enum.

## Contrato com o frontend

O frontend atual envia os dados para `NEXT_PUBLIC_WEB_BASE_URL` sem prefixo `/auth` ou `/gateway`:

```text
POST {NEXT_PUBLIC_WEB_BASE_URL}/prefecture-applications
```

Como o monólito não possui gateway, configurar a base URL diretamente para a porta da aplicação Spring Boot e manter os mesmos caminhos do documento. Não adaptar o backend para `/auth/prefecture-applications` sem atualizar o frontend.

Respostas de erro devem seguir o formato já usado pelo monólito, para que `handleHttpError` consiga exibir mensagens. O `POST` inicial deve retornar `201 Created` com `id`, `protocol` e token de acompanhamento.

## Ordem de implementação

1. Ajustar decisão de domínio: CPF obrigatório, estado/UF, dados da prefeitura e política de documentos.
2. Criar migrations de candidatura, histórico, notas, convites e campos adicionais da prefeitura/usuário.
3. Criar entidades, enums, repositories e mappers.
4. Implementar criação pública e acompanhamento por token.
5. Implementar upload seguro dos documentos.
6. Implementar listagem, estatísticas e detalhe para `SUPERUSER`.
7. Implementar solicitação de informação, rejeição e notas.
8. Implementar aprovação transacional criando prefeitura e administrador pendente.
9. Implementar convite e ativação da conta.
10. Implementar e-mails e eventos internos.
11. Atualizar `SecurityConfiguration` e CORS.
12. Atualizar documentação OpenAPI e frontend se algum DTO mudar.
13. Testar o fluxo completo com banco limpo e com candidatura duplicada.

## Testes obrigatórios

### Testes de unidade

- protocolo é gerado corretamente;
- CNPJ e e-mail são normalizados;
- candidatura duplicada é rejeitada;
- transições inválidas de status são bloqueadas;
- token expirado ou usado não ativa conta;
- aprovação cria exatamente uma prefeitura e um administrador;
- senha nunca aparece na resposta ou no log.

### Testes de integração

- `POST /prefecture-applications` sem JWT retorna `201`;
- upload público aceita apenas formatos e tamanhos permitidos;
- consulta pública não expõe notas ou documentos privados;
- endpoints de gestão sem JWT retornam `401`;
- endpoints de gestão com `ADMIN` retornam `403`;
- `SUPERUSER` lista, aprova, rejeita e solicita informações;
- ativação permite login depois da definição da senha;
- aprovação publica os eventos esperados;
- prefeitura criada consegue cadastrar a primeira rota após o login.

### Teste manual ponta a ponta

1. Acessar a landing page e enviar uma candidatura.
2. Guardar o protocolo e acompanhar o status.
3. Entrar como `SUPERUSER` no painel.
4. Abrir a candidatura e visualizar documentos.
5. Aprovar a candidatura.
6. Conferir prefeitura e usuário `ADMIN` no banco.
7. Abrir o convite recebido pelo MailHog.
8. Definir senha e entrar no painel.
9. Criar instituição, ponto, veículo e rota.

## Critério de pronto

O trabalho estará pronto quando uma prefeitura sem conta conseguir iniciar o cadastro pela landing page, receber um protocolo, ser analisada por um `SUPERUSER`, ser aprovada com segurança, ativar o primeiro usuário `ADMIN` e acessar as funcionalidades operacionais sem intervenção manual no banco.
