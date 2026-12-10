# Rota Fácil — Monólito multimodular

Backend do Rota Fácil, plataforma para gerenciamento de transporte escolar. O sistema atende prefeituras, administradores, motoristas, estudantes e gestores do produto, permitindo cadastrar a estrutura do transporte, planejar rotas, operar viagens e acompanhar documentos, arquivos e avaliações.

Este repositório representa a arquitetura nova do sistema. Ele substitui a antiga composição de microserviços — `auth-service`, `transport-service`, `places-service`, `file-service`, `notification-service`, `audit-service`, `gateway-service` e `eureka-service` — por uma aplicação Spring Boot organizada em módulos Maven por domínio.

## Sumário

- [Visão geral](#visão-geral)
- [Arquitetura](#arquitetura)
- [Módulos](#módulos)
- [Como o sistema funciona](#como-o-sistema-funciona)
- [Funcionalidades](#funcionalidades)
- [API HTTP](#api-http)
- [Segurança e autorização](#segurança-e-autorização)
- [Persistência e modelo de dados](#persistência-e-modelo-de-dados)
- [Arquivos e MinIO](#arquivos-e-minio)
- [Integração com inteligência](#integração-com-inteligência)
- [Execução local](#execução-local)
- [CI: testes unitários e cobertura](#ci-testes-unitários-e-cobertura)
- [Testes de mutação com PIT](#testes-de-mutação-com-pit)
- [Estrutura de código](#estrutura-de-código)
- [Diagrama de classes](#diagrama-de-classes)
- [Pontos de atenção](#pontos-de-atenção)

## Visão geral

O Rota Fácil gerencia o ciclo completo do transporte escolar:

1. O gestor cria e administra prefeituras.
2. A prefeitura cadastra instituições, pontos de embarque, veículos e motoristas.
3. Um administrador cria rotas com horários, dias da semana, instituições e pontos associados.
4. A associação de uma rota a veículos gera viagens recorrentes e, conforme o dia, viagens operacionais.
5. O motorista inicia, executa, finaliza ou cancela uma viagem.
6. Estudantes consultam viagens, fazem check-in/entrada e podem participar delas.
7. O sistema registra alunos, pontos e instituições visitados, localização, status, lotação e avaliações.

O isolamento entre prefeituras é realizado principalmente por `prefectureId` e pelas consultas que recebem a prefeitura do usuário autenticado.

## Arquitetura

### Estilo arquitetural

O projeto é um **monólito multimodular**:

- existe um único processo Spring Boot e um único contexto de aplicação;
- os domínios continuam separados em módulos Maven;
- os módulos compartilham a mesma JVM, banco e transação quando necessário;
- a comunicação interna é feita por injeção de dependência, chamadas diretas, ports/adapters e eventos RabbitMQ;
- não há gateway, service discovery ou comunicação HTTP entre os módulos de domínio;
- a integração externa de inteligência continua sendo HTTP, por meio do `client-http`.

```mermaid
flowchart TB
    Client[Web / App móvel] --> App[application\nSpring Boot]

    App --> Security[security\nJWT, OAuth2, autorização]
    App --> Users[users\ncontas, motoristas, perfis]
    App --> Prefectures[prefectures\nprefeituras e tenants]
    App --> Places[places\ninstituições e pontos]
    App --> Vehicles[vehicles\nveículos e motoristas]
    App --> Journey[journey\nrotas, viagens e métricas]
    App --> Interactions[interactions\navaliações]
    App --> Files[files\ndocumentos e imagens]

    Journey --> ClientHTTP[client-http]
    ClientHTTP --> Intelligence[Serviço externo de inteligência]
    Files --> Minio[MinIO]
    App --> PostgreSQL[(PostgreSQL + PostGIS)]

    Prefectures -. eventos RabbitMQ .-> Users
    Prefectures -. eventos RabbitMQ .-> Places
    Prefectures -. eventos RabbitMQ .-> Vehicles
    Prefectures -. eventos RabbitMQ .-> Journey
    Places -->|ports de validação| Journey
    Vehicles -. eventos RabbitMQ .-> Journey
```

### Camadas dentro de cada domínio

Os módulos seguem uma organização consistente:

```text
<modulo>/src/main/java/com/rota/facil/<dominio>/
├── business/
│   ├── useCases/     # casos de uso, uma operação de negócio por classe
│   └── helpers/      # validações e operações reutilizáveis
├── domain/           # enums, objetos de dados e conceitos do domínio
├── http/
│   ├── controllers/  # entrada HTTP
│   ├── dto/          # requests e responses
│   └── exceptions/   # erros expostos pela API
├── persistence/
│   ├── entities/     # entidades JPA
│   ├── repositories/ # acesso ao banco
│   └── mappers/      # conversão entre persistência e API
└── spring/events/    # eventos e listeners entre módulos
```

A regra de negócio não fica concentrada em um `Service` gigante. Cada operação relevante possui um caso de uso próprio, normalmente composto por helpers, repositories, mappers e outros casos de uso.

## Módulos

| Módulo | Responsabilidade | Principais capacidades |
|---|---|---|
| `application` | Composição e inicialização | Classe `Application`, configuração OpenAPI, dependência dos demais módulos |
| `security` | Identidade e proteção da API | Login, cadastro, JWT, Google OAuth2, logout, desativação e filtros de autenticação |
| `users` | Usuários e perfis | Usuário atual, conta, troca de prefeitura, criação/listagem de motoristas |
| `prefectures` | Multi-tenant | Criar, listar, buscar, atualizar e desativar prefeituras |
| `places` | Estrutura geográfica da prefeitura | Instituições e pontos de embarque, coordenadas, ativação/desativação |
| `vehicles` | Frota | Veículos, capacidade, placa, tipo, status e motorista associado |
| `journey` | Operação do transporte | Rotas, viagens, recorrência, check-in, localização, status, lotação, métricas e mapa de calor |
| `interactions` | Avaliações | Feedback entre estudantes e motoristas |
| `files` | Arquivos | Fotos, documentos, CNH, comprovante de matrícula e mapas de calor |
| `notification` | Notificações por e-mail | Templates Thymeleaf, consumo RabbitMQ e envio SMTP com retry para contas, prefeituras e viagens |
| `client-http` | Clientes externos | Cliente HTTP tipado para o serviço de inteligência |
| `messaging` | Mensageria RabbitMQ | Contratos, uma classe de envio por evento, exchanges, filas, conversão, confirmação e retry |
| `annotations` | Infraestrutura compartilhada | Anotação `@UseCase`, usada para registrar casos de uso como componentes Spring |

### Dependências e composição

O `pom.xml` raiz é um `packaging=pom` e agrega todos os módulos. O módulo `application` depende dos módulos de domínio e fornece o artefato executável Spring Boot. Assim, a separação é de organização, compilação e responsabilidade — não de processos independentes.

## Como o sistema funciona

### Fluxo de uma requisição

```text
HTTP request
  ↓
SecurityFilterChain
  ↓
RotaFacilAuthenticationFilter
  ↓  (JWT validado e UserEntity carregado)
Controller
  ↓
UseCase
  ↓
Helpers + Repositories + outros domínios
  ↓
Mapper
  ↓
Response DTO
```

O usuário autenticado é recebido nos controllers com `@AuthenticationPrincipal UserEntity currentUser`. Os casos de uso usam essa identidade para validar papel, prefeitura e acesso ao recurso.

### Criação e operação de uma rota

Uma rota contém:

- nome e turno;
- horário de ida, fim da ida, volta e fim da volta;
- dias da semana;
- veículos recorrentes;
- instituições, cada uma com horário esperado de ida e retorno;
- pontos de embarque, cada um com horário de ida e retorno.

Ao criar a rota, `CreateRouteUseCase`:

1. converte o request em entidade;
2. associa a rota à prefeitura do usuário;
3. valida instituições e pontos existentes;
4. cria as entidades de associação com seus horários;
5. salva a rota;
6. cria as recorrências de veículos;
7. cria viagens para o dia atual quando o dia da rota é aplicável.

Na atualização, `UpdateRouteUseCase` compara as associações recebidas, remove as que não vieram, cria as novas e atualiza os horários das existentes. A atualização é bloqueada quando existem viagens iniciadas para a rota.

### Ciclo de uma viagem

Uma `TripEntity` representa uma execução de uma rota com um veículo. Ela mantém:

- status operacional (`Progress`);
- localização e ponto geográfico PostGIS;
- quantidade de estudantes;
- histórico de status e atrasos;
- instituições e pontos visitados;
- instituições e pontos ignorados;
- motivo de cancelamento;
- relacionamento com rota, veículo e prefeitura.

O fluxo operacional é dividido em casos de uso: criação, consulta do dia, consulta das próprias viagens, entrada do estudante, início, processamento, retorno, cancelamento, listagem de alunos e desativação.

## Funcionalidades

### Autenticação e contas

Endpoints públicos:

- `POST /auth/register`
- `POST /auth/login`
- `POST /auth/complete/google`

Endpoints autenticados:

- `DELETE /auth/logout`
- `DELETE /auth/deactivate`
- `GET /users/me`
- `PUT /users/update`

O login tradicional usa senha com BCrypt. O login Google possui um fluxo de conclusão com `pendingToken`. O JWT é enviado como `Authorization: Bearer <token>`.

### Prefeituras e multi-tenancy

O módulo `prefectures` fornece criação, consulta, listagem, atualização e desativação de prefeituras, além de região/estado e eventos para que os outros módulos reajam à desativação. A criação da prefeitura dispara a criação de um usuário administrador padrão por evento.

Rotas de prefeitura são públicas para leitura e protegidas por `SUPERUSER` para mutação.

### Instituições e pontos de embarque

O módulo `places` gerencia nome e coordenadas de instituições e pontos. Ambos possuem CRUD paginado, associação à prefeitura e validações para impedir remoções incompatíveis com viagens/rotas ativas.

Rotas principais:

- `/places/institutions`
- `/places/board-points`

As associações de rota guardam os horários esperados individualmente. Isso permite que duas instituições ou pontos da mesma rota tenham previsões diferentes.

### Veículos e motoristas

O módulo `vehicles` gerencia placa, capacidade, tipo, status operacional, motorista associado, troca de motorista e consulta do veículo de um motorista. Também há integração com `users` para criação e listagem de motoristas.

### Rotas e viagens

Rotas:

- `POST /routes`
- `GET /routes`
- `GET /routes/{routeId}`
- `PUT /routes/{routeId}`
- `DELETE /routes/{routeId}` — desativação lógica
- `POST /routes/heat-map/{routeId}`

Viagens:

- `POST /trips`
- `GET /trips/today`
- `GET /trips/my-today`
- `POST /trips/{tripId}/join`
- `POST /trips/{tripId}/exit`
- `POST /trips/{tripId}/checkin`
- `POST /trips/{tripId}/init`
- `POST /trips/{tripId}/return`
- `POST /trips/{tripId}/cancel`
- `GET /trips/{tripId}/students`
- `DELETE /trips/{tripId}` — desativação lógica

Notificações:

- `GET /notifications/my`
- `PATCH /notifications/{notificationId}/read`

### Início da ida e da volta

O planejamento usa vizinhos mais próximos dentro de cada grupo: na ida, pontos de embarque antes de instituições; na volta, instituições antes de pontos. A escolha usa as distâncias viárias direcionais do OSRM, sem retornar automaticamente à origem. A heurística não garante o menor percurso global.

Cada trecho exige alunos inscritos, incluindo os que selecionaram ida e volta, e só pode ser iniciado pelo motorista responsável ou por um administrador da mesma prefeitura. Trechos sem instituições/pontos e respostas de mapas inválidas ou sem ligação para a próxima parada são rejeitados sem persistir o início da viagem.

`POST /trips/{tripId}/init` recebe latitude e longitude no corpo. `POST /trips/{tripId}/return` continua aceitando requisições sem corpo, usando a última posição registrada. Opcionalmente, o retorno aceita `{ "latitude": -6.1, "longitude": -38.2 }` para recalcular o percurso a partir de uma nova posição. Sem coordenadas enviadas pelo cliente, o backend não consegue garantir que a posição armazenada seja atual.

### Criação após cancelamento de viagem

Na criação manual, a verificação de duplicidade considera veículo, rota, prefeitura e dia atual. Somente registros ativos e não cancelados impedem uma nova viagem para essa combinação; uma viagem concluída continua impedindo outra para a mesma combinação no mesmo dia. Viagens de outros veículos na mesma rota não geram esse conflito.

Cancelar não apaga nem desativa o registro: viagens `CANCELLED` permanecem com `active=true` e continuam nas listagens e no histórico. A criação da substituta produz um novo registro e preserva as canceladas anteriores.

### Consulta de detalhes da viagem

`GET /trips/{tripId}` consulta a viagem pela prefeitura do usuário, sem lock de escrita. A montagem da resposta ocorre dentro de uma transação somente de leitura, incluindo as coleções relacionadas. Operações que alteram a viagem usam explicitamente a consulta com lock pessimista dentro de suas transações; o processamento de GPS mantém seu lock por viagem.

O teste `TripDetailsPersistenceIT` cobre esse comportamento com Hibernate e PostGIS reais, sem Open Session in View. Para executá-lo, aponte `TRIP_TEST_JDBC_URL` para um banco **descartável** acessível com o usuário `postgres` sem senha e execute `mvn -pl journey -am test -Dtest=TripDetailsPersistenceIT -Dsurefire.failIfNoSpecifiedTests=false`. O teste cria e remove tabelas nesse banco; ele não faz parte da execução padrão de testes unitários.

### Processamento de GPS da viagem

`POST /trips/{tripId}/process?latitude=...&longitude=...` recebe GPS do motorista responsável ou de um administrador da mesma prefeitura. O processamento usa lock pessimista por viagem e considera todos os locais ativos da rota dentro de 30 metros.

O estado operacional define o trecho: `STARTED` registra a ida e `RETURN_STARTED` registra a volta. Horários previstos servem para calcular adiantamento/atraso, sem descartar chegadas fora da janela planejada. Viagens não iniciadas, entre trechos, canceladas ou concluídas não registram novas visitas.

Cada local tem uma visita por viagem, com flags independentes para ida e volta. Passagens repetidas não geram novas chegadas. A ida termina em uma instituição após visitar todos os locais obrigatórios; a volta termina em um ponto de embarque após visitar todos os locais obrigatórios. Uma nova passagem por um local já visitado pode concluir o trecho se as demais paradas tiverem sido atendidas depois da primeira passagem. Os locais ignorados são recalculados ao iniciar cada trecho.

A migration `V1.3.18` sincroniza os pontos geográficos existentes com latitude/longitude. Alterações futuras nas coordenadas dos locais também atualizam seu ponto geográfico.

### Avaliações

O módulo `interactions` permite estudante ou motorista enviar feedback e administrador consultar feedbacks de um usuário. O domínio possui regras para impedir autoavaliação e avaliações entre papéis incompatíveis.

### Arquivos e documentos

O módulo `files` separa metadados do arquivo e armazenamento físico. A persistência registra categoria, usuário, prefeitura, tamanho, tipo MIME e chave do objeto; o conteúdo é enviado ao MinIO.

Categorias e fluxos existentes:

- foto de perfil do usuário;
- foto de perfil de motorista administrada por admin;
- CNH própria do motorista;
- CNH de motorista administrada por admin;
- comprovante de matrícula do estudante;
- avaliação de documentos por status;
- fotos de instituições, pontos e veículos;
- upload de mapa de calor de rota.

### Métricas e inteligência

`GET /journey/metrics` expõe métricas para administrador. Além das métricas convencionais, o produto possui funcionalidades de análise operacional e visualização geográfica implementadas no `intelligence-service`. Embora o processamento esteja em outro repositório/processo, essas capacidades fazem parte do Rota Fácil e só são acessadas pelos fluxos autorizados do Rota Fácil.

#### Mapa de calor das rotas

Fluxo público do produto:

```text
Front / app
  │ POST /routes/heat-map/{routeId}
  ▼
Rota Fácil — journey
  │ busca pontos de embarque escolhidos por estudantes
  │ envia POST /intelligence/route/heat-map
  ▼
intelligence-service
  │ constrói mapa de densidade com latitude/longitude
  │ gera PNG com Plotly/OpenStreetMap
  │ envia multipart para POST /files/heat-map/{routeId}
  ▼
Rota Fácil — files
  │ grava metadados e objeto no MinIO
  └─ disponibiliza o arquivo associado à rota
```

O endpoint do monólito é `POST /routes/heat-map/{routeId}`. O `GenerateHeatMapRouteUseCase` monta o contexto do usuário — ID, prefeitura, e-mail e papel — e coleta os pontos por meio de `TripUserRepository`. O cliente declarado em `client-http` chama `POST /intelligence/route/heat-map`.

O `intelligence-service` recebe:

- `currentUser`: identidade e prefeitura que originaram a solicitação;
- `routeId`: rota analisada;
- `points`: lista de latitude/longitude dos pontos selecionados pelos estudantes.

Internamente, o serviço usa Pandas para montar os dados, Plotly para gerar o mapa de densidade e faz uma chamada de retorno ao Rota Fácil. Essa chamada usa `multipart/form-data` para o PNG e o header `x-api-key` para autenticação entre serviços. O filtro `RotaFacilIntelligenceCommunicationFilter` reconhece essa comunicação no endpoint de upload do mapa.

#### Interpretação operacional de uma rota

O `intelligence-service` também expõe `POST /intelligence/route/interpretation`. Essa funcionalidade recebe o contexto operacional da rota:

- horários esperados de ida, fim da ida, volta e fim da volta;
- turno e dias recorrentes;
- histórico de viagens;
- instituições esperadas e efetivamente atendidas;
- status, atraso e momento dos eventos.

O serviço envia esses dados para um modelo da OpenAI (`gpt-4.1-nano`) com instruções para produzir uma interpretação curta e objetiva. A análise procura:

- percentual e frequência de atrasos;
- cancelamentos e pontualidade;
- tendências de melhora ou piora;
- padrões recorrentes;
- possíveis comportamentos futuros da rota;
- justificativas baseadas nos dados recebidos, sem inventar informações.

O resultado retorna no campo `routeInterpretation` e representa uma capacidade analítica do Rota Fácil, não uma funcionalidade genérica exposta diretamente aos usuários do serviço de inteligência.

#### Estado da integração

No código atual do monólito, o cliente `IntelligenceHttpClient` declara explicitamente o fluxo de mapa de calor. O controller do serviço de inteligência já possui o endpoint de interpretação, mas não há, neste monólito, um client HTTP/use case/controller correspondente para consumi-lo. A integração de interpretação deve ser considerada uma capacidade existente no ecossistema, porém ainda pendente de completar no backend monolítico caso o front precise acessá-la por este contrato.

O `client-http` usa `RestClient` e `HttpServiceProxyFactory`, com timeout de conexão de 10 segundos e leitura de 660 segundos. As URLs são configuradas por `INTELLIGENCE_BASE_URL`, e a autenticação de retorno usa `X_API_KEY_INTELLIGENCE`/`ROTA_FACIL_API_KEY`.

## API HTTP

| Área | Prefixo | Leitura | Escrita principal |
|---|---|---|---|
| Auth | `/auth` | — | registro, login, Google, logout |
| Prefeituras | `/prefectures` | pública | `SUPERUSER` |
| Instituições | `/places/institutions` | autenticada | `ADMIN` |
| Pontos | `/places/board-points` | autenticada | `ADMIN` |
| Rotas | `/routes` | autenticada | criação/alteração/exclusão por `ADMIN` |
| Viagens | `/trips` | autenticada | depende do papel e operação |
| Veículos | `/vehicles` | autenticada | criação/alteração/exclusão por `ADMIN` |
| Usuários | `/users` | autenticada | admin para motoristas; usuário para própria conta |
| Feedbacks | `/feedbacks` | admin para leitura | estudante/motorista para escrita |
| Documentos | `/documents` | conforme documento | estudante, motorista e admin |
| Arquivos | `/files` | autenticada | conforme recurso |
| Métricas | `/journey/metrics` | `ADMIN` |

A especificação OpenAPI é disponibilizada pelo Springdoc. Em ambiente local, os endereços esperados são:

- Swagger UI: `http://localhost:8080/swagger-ui/index.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`
- Health: `http://localhost:8080/actuator/health`

## Segurança e autorização

Os papéis usados pelo domínio são `SUPERUSER`, `ADMIN`, `DRIVER` e `STUDENT`.

O `SecurityConfiguration` desabilita CSRF para a API stateless, configura CORS para `web.base.url` e `app.base.url`, registra login OAuth2 Google, usa `SessionCreationPolicy.STATELESS`, instala o filtro JWT e aplica regras por método HTTP, caminho e papel.

O filtro JWT extrai o e-mail do token, carrega o usuário e coloca `UserEntity` no `SecurityContext`. Os casos de uso continuam responsáveis por validar escopo da prefeitura e regras do domínio.

### Conexão OAuth do ChatGPT

A conexão externa usa `/oauth2/authorize` e o login em `/oauth2/connect/login`, com o mesmo visual do painel administrativo. Logo, fontes e ícone Google são servidos pelo backend em `/oauth2/connect/assets/**`, sem depender do frontend ou de CDN. O formulário mantém sessão e proteção CSRF.

Tanto o login com senha quanto com Google exigem administrador ou superusuário ativo vinculado a uma prefeitura ativa. No retorno do Google, a identidade externa é associada à conta municipal e convertida em principal de usuário/prefeitura antes de retomar a autorização original, preservando `state`, PKCE, escopos e callback. Sessões Google antigas sem perfil municipal voltam ao login com orientação, em vez de retornar 403. O login Google habitual do painel e do aplicativo mantém seu fluxo anterior.

### Autenticação do Radar no MCP

Ao receber `POST /agents/radar`, o backend emite um JWT exclusivo para o MCP e o encaminha ao `intelligence-service` no campo interno `mcpAuthorization`. O Radar acessa diretamente o `server_url`; esse fluxo não usa túnel e não encaminha o access token de login para a OpenAI.

A emissão exige administrador ou superusuário ativo, prefeitura ativa e sessão de login válida. O JWT é assinado com a chave RSA existente e contém emissor, audiência do MCP, usuário, prefeitura, perfil, escopos `mcp:read mcp:write`, identificador único e um hash que o vincula à sessão de login. As ferramentas continuam aplicando suas próprias permissões e o escopo da prefeitura.

A validade padrão é de um ano (`RADAR_MCP_TOKEN_TTL_SECONDS=31536000`), limitada pela expiração da sessão de login. Cada pergunta recebe um novo token automaticamente. Logout, rotação do access token, desativação de conta/prefeitura ou mudança de perfil invalidam a delegação; não há armazenamento nem refresh token específico do Radar. O endpoint MCP valida assinatura, emissor, audiência, expiração e escopos, preservando o fluxo OAuth externo.

## Persistência e modelo de dados

O sistema usa PostgreSQL com PostGIS:

- `spring.jpa.hibernate.ddl-auto=validate`: o Hibernate não cria nem altera o schema;
- Flyway executa as migrações em `application/src/main/resources/db.migration`;
- entidades JPA são separadas por módulo, mas compartilham o mesmo banco;
- viagens armazenam `geography(Point,4326)` para localização.

Principais grupos de tabelas:

- identidade: usuários, tokens e prefeituras;
- lugares: instituições, pontos e arquivos associados;
- frota: veículos e arquivos;
- planejamento: rotas, dias recorrentes e associações de rota;
- operação: viagens, status, usuários da viagem, visitas e itens ignorados;
- arquivos: metadados, validações e associações por recurso;
- interações: feedbacks.

As migrações começam na `V1.0.0` e evoluem o domínio até a `V1.3.0`, cobrindo as entidades principais, recorrência de rotas, operação de viagens, arquivos, desativação de prefeitura e status de usuários. Para alterar o banco, crie uma nova migration versionada; não altere migrations já aplicadas.

## Arquivos e MinIO

O `FileStorage` abstrai o armazenamento e `MinioFileStorage` implementa o acesso ao MinIO. A aplicação utiliza URL privada para comunicação servidor-servidor, URL pública configurável, bucket configurável e entidades específicas para arquivos de usuário, veículo, instituição, ponto e rota.

O `docker-compose.yaml` deste repositório sobe a infraestrutura local — PostgreSQL/PostGIS e MinIO — mas não sobe a aplicação Java.

## Configuração

As principais propriedades podem ser sobrescritas por variáveis de ambiente:

| Variável | Uso | Padrão de desenvolvimento |
|---|---|---|
| `ROTA_FACIL_DATASOURCE_URL` | JDBC do PostgreSQL | `jdbc:postgresql://localhost:5432/rota_facil_database` |
| `ROTA_FACIL_DATASOURCE_USERNAME` | usuário do banco | `rota_facil` |
| `ROTA_FACIL_DATASOURCE_PASSWORD` | senha do banco | `admin` |
| `MINIO_URL` | endpoint MinIO | `http://localhost:9000` |
| `MINIO_PUBLIC_URL` | endpoint público MinIO | valor de `MINIO_URL` |
| `MINIO_ROOT_USER` | usuário MinIO | `admin` |
| `MINIO_ROOT_PASSWORD` | senha MinIO | `admin123` |
| `MINIO_BUCKET_NAME` | bucket | `rota-facil` |
| `SECURITY_PUBLIC_KEY` | chave pública RSA do JWT | valor de desenvolvimento no properties |
| `SECURITY_PRIVATE_KEY` | chave privada RSA do JWT | valor de desenvolvimento no properties |
| `GOOGLE_CLIENT_ID` | OAuth2 Google | obrigatório para Google |
| `GOOGLE_CLIENT_SECRET` | OAuth2 Google | obrigatório para Google |
| `WEB_BASE_URL` | origem do front | `http://localhost:3001` |
| `APP_BASE_URL` | origem do app | `http://localhost:8099` |
| `INTELLIGENCE_BASE_URL` | serviço de inteligência | `http://localhost:8000/intelligence` |
| `X_API_KEY_INTELLIGENCE` | autenticação da integração | valor de desenvolvimento |

Em ambientes reais, chaves, senhas e API keys devem ser fornecidas pelo ambiente de execução ou por um secret manager. Os valores de fallback do arquivo de configuração são apenas para desenvolvimento e não devem ser reutilizados em produção.

## Execução local

### Pré-requisitos

- Java 21;
- Maven Wrapper (`./mvnw`);
- Docker e Docker Compose;
- PostgreSQL/PostGIS, MinIO e RabbitMQ, ou os containers deste projeto;
- credenciais Google apenas se o fluxo Google for utilizado;
- serviço de inteligência apenas para o mapa de calor.

### Subir infraestrutura

```bash
docker compose up -d
```

Antes de iniciar o backend, configure a conexão com o broker usando as variáveis de [.env.rabbitmq.example](.env.rabbitmq.example). Os eventos usam JSON, sem chave de criptografia de payload.

### Compilar todos os módulos

```bash
./mvnw clean package
```

### Executar a aplicação

```bash
./mvnw -pl application -am spring-boot:run
```

Alternativamente, execute a classe `com.rota.facil.Application` pela IDE.

### Verificar saúde

```bash
curl http://localhost:8080/actuator/health
```

## Testes de integração com Docker

Os testes de API ficam em `application/src/test/java/com/rota/facil/integration`, porque o módulo `application` reúne os domínios do monólito. A suíte `RoutesTestcontainersIT` declara `@Testcontainers`, `@SpringBootTest` e `@AutoConfigureMockMvc`: as requisições passam pelos filtros de segurança, controllers, casos de uso, mappers e repositories reais.

A classe base `InfrastructureIntegrationSupport` declara três containers: PostgreSQL/PostGIS, armazenamento compatível com MinIO e RabbitMQ. A extensão JUnit do Testcontainers inicia os containers antes dos testes da classe e os encerra depois. `@DynamicPropertySource` fornece ao Spring as URLs e credenciais das portas dinâmicas; o Flyway aplica as migrations da aplicação. Não é necessário subir o compose nem iniciar o backend pela IDE.

Com Java 21 e Docker disponíveis, execute na raiz deste repositório:

```bash
./mvnw -pl application -am -Pintegration-tests verify
```

O comando executa os testes unitários dos módulos necessários e os testes `*IT` pelo Maven Failsafe. Os resultados de integração ficam em `application/target/failsafe-reports`. O comando usual `./mvnw test` continua sem iniciar esses containers.

Os cenários verificam login e JWT, rejeição de senha incorreta, acesso sem autenticação, restrição de criação de rotas a administradores, persistência das associações da rota, geração de viagens conforme o dia selecionado, criação sem veículos, validação de campos obrigatórios, paginação, separação entre prefeituras e desativação de rotas.

A suíte `RabbitMessagingTestcontainersIT` verifica fanout da desativação, publicação após commit, rollback, duplicatas, retry com rollback dos efeitos, DLQ, criação de administrador com payload JSON e falhas SMTP. Antes de cada cenário, os consumidores são parados, as filas são limpas e os dados do banco de teste são truncados.

O perfil `application-integration.properties` fornece configurações exclusivas de teste. As chaves RSA são geradas em memória e os dados são limpos antes de cada cenário, apenas no banco criado pelo Testcontainers. A classe usa `@Execution(SAME_THREAD)` para executar os cenários sequencialmente e `@DirtiesContext(AFTER_CLASS)` para descartar o contexto Spring ao concluir a classe. As verificações SQL observam os dados efetivamente persistidos pelas requisições, sem uma transação de teste envolvendo todo o cenário.

Somente o envio de e-mails é substituído por `@MockitoBean JavaMailSender`, evitando SMTP externo. Banco, RabbitMQ, autenticação e armazenamento são reais; OAuth Google, inteligência e OSRM não são exercitados nesta suíte. A presença do container MinIO permite inicializar a aplicação completa, mas os testes de rotas não validam operações com arquivos.

## CI: testes unitários e cobertura

O workflow `.github/workflows/unit-tests.yml` executa os testes unitários de todos os módulos em pushes, pull requests e acionamento manual pelo GitHub Actions, usando Java 21. Não faz deploy, não exige serviços externos ou secrets e não impõe percentual mínimo de cobertura. Testes com falha deixam a execução com falha; não são configuradas regras de proteção de branches.

Para executar a mesma análise localmente:

```bash
./mvnw --batch-mode --no-transfer-progress --fail-at-end -Punit-coverage clean test
```

O perfil `unit-coverage` usa JaCoCo e exclui os testes `*IT`, `*IntegrationTest` e `OAuth2PostgresPersistenceTest`, que dependem de infraestrutura. Não altera os perfis de integração e mutação existentes.

A cobertura de linhas, instruções e ramificações aparece no resumo da execução no GitHub Actions, separada por módulo. O artefato `testes-e-cobertura`, disponível por 14 dias, contém os relatórios do Surefire e o HTML/XML do JaCoCo. Após baixar e extrair, abra `<módulo>/target/site/jacoco/index.html`. Os módulos sem código ou sem dados de execução podem não gerar relatório.

Se algum teste falhar, uma etapa adicional tenta gerar os relatórios com os dados coletados até a falha e disponibilizá-los no artefato. Localmente, isso pode ser feito com `./mvnw -Punit-coverage jacoco:report`.

## Testes de mutação com PIT

O perfil Maven `mutation`, definido no `pom.xml` da raiz, disponibiliza o plugin `pitest-maven` e seu adaptador `pitest-junit5-plugin`. Essa configuração é herdada pelos módulos; não há um módulo novo nem uma dependência de produção do PIT. O adaptador fica nas dependências do plugin e permite reaproveitar os testes JUnit Jupiter existentes.

O PIT altera temporariamente o bytecode compilado e executa os testes para verificar se detectam a mudança. Os arquivos Java de produção e de testes não são reescritos. O perfil não associa a análise ao ciclo normal do Maven: `./mvnw test`, `./mvnw verify` e `./mvnw -Pmutation test` não executam mutações. É necessário solicitar o objetivo `pitest:mutationCoverage` explicitamente.

### Executar no módulo journey

Com Java 21, execute na raiz deste repositório:

```bash
# Compilar e instalar o módulo e suas dependências locais.
./mvnw -pl journey -am install -DskipTests

# Analisar somente o módulo journey com seus testes unitários.
./mvnw -pl journey -Pmutation test-compile pitest:mutationCoverage
```

A preparação deve ser repetida quando as dependências locais forem alteradas. O segundo comando não usa `-am`, para que a análise não seja executada também nos módulos auxiliares.

Por padrão, são analisadas as classes em `com.rota.facil.*.business.*`, usando os testes `com.rota.facil.*Test`. Assim, no `journey`, o recorte inclui casos de uso e helpers de rotas, viagens e métricas, sem misturar entidades, DTOs ou implementações geradas de mappers. Testes `*IT`, `*IntegrationTest` e `*OAuth2PostgresPersistenceTest` ficam excluídos. Essa análise unitária não exige subir o backend, Docker, PostgreSQL ou MinIO.

Para restringir a análise aos casos de uso de viagens:

```bash
./mvnw -pl journey -Pmutation test-compile pitest:mutationCoverage \
  '-Dpitest.targetClasses=com.rota.facil.journey.business.useCases.trips.*'
```

Para outro módulo, substitua `journey` nos dois comandos. O filtro `pitest.targetClasses` pode ser sobrescrito quando a camada desejada estiver fora de `business`; `pitest.targetTests` permite restringir os testes considerados. As classes analisadas continuam sendo as do módulo selecionado, sem ativar análise entre módulos.

### Consultar o resultado

Os relatórios da última execução ficam em:

- `journey/target/pit-reports/index.html`: visão navegável por pacote, classe, linha e mutação;
- `journey/target/pit-reports/mutations.xml`: resultados para processamento automatizado.

Uma nova análise no mesmo módulo substitui esses relatórios. O diretório `target` já é ignorado pelo Git.

| Resultado | Interpretação |
|---|---|
| `KILLED` | Um teste detectou a mutação. |
| `SURVIVED` | Os testes que exercitam o trecho não detectaram a alteração; revisar dados e asserções, considerando possíveis mutações equivalentes. |
| `NO_COVERAGE` | Nenhum teste executou o trecho alterado. |
| `TIMED_OUT` | A execução excedeu o tempo permitido; avaliar a causa antes de interpretar o resultado. |

Nesta configuração inicial não há um percentual mínimo de mutação exigido para aprovar o build. Portanto, `BUILD SUCCESS` significa que a análise terminou, não que todas as mutações foram detectadas. A cobertura de mutação avalia a capacidade dos testes de detectar mudanças e deve ser interpretada separadamente da cobertura de linhas.

Referências: [PIT com Maven](https://pitest.org/quickstart/maven/) e [adaptador JUnit Platform](https://github.com/pitest/pitest-junit5-plugin).

## Estrutura de código

```text
.
├── pom.xml
├── application/       # bootstrap Spring Boot e configuração global
├── security/          # autenticação, JWT, OAuth2 e autorização
├── users/              # usuários, motoristas e dados da conta
├── prefectures/       # prefeituras e eventos de tenant
├── places/             # instituições e pontos de embarque
├── vehicles/           # frota e associação de motoristas
├── journey/            # rotas, viagens, recorrências e métricas
├── interactions/       # feedbacks
├── files/              # upload, validação e armazenamento de arquivos
├── notification/       # módulo reservado
├── client-http/        # clientes HTTP externos
├── annotations/        # anotações compartilhadas
├── docs/               # diagramas e documentação do projeto
└── Dockerfile
```

## Diagrama de classes

As entidades atuais do monólito estão documentadas em [docs/diagrama-classes](docs/diagrama-classes/README.md), com um diagrama por módulo. O [visualizador](docs/diagrama-classes/index.html) permite selecionar o módulo e ampliar a imagem. Os 10 módulos com entidades têm versões SVG, PNG e arquivos editáveis `.drawio`; as referências externas permanecem nos atributos para manter cada diagrama legível.

## Padrões de implementação

### Casos de uso + helpers

Casos de uso são componentes Spring identificados por `@UseCase`. Eles representam operações observáveis do negócio, como `CreateRouteUseCase`, `UpdateRouteUseCase`, `JoinInTripUseCase` ou `UploadCnhUseCase`.

Helpers encapsulam operações menores e reutilizáveis, por exemplo localizar recurso e lançar exceção específica, validar atualização de rota, calcular atraso, verificar intervalo de horário, processar chegada em ponto ou instituição e registrar itens ignorados.

### DTOs e mappers

Controllers recebem requests e devolvem responses. Entidades JPA não deveriam ser o contrato público da API. Mappers como `RouteMapper`, `TripMapper`, `UserMapper`, `McpInstitutionMapper` e `FileMapper` fazem a conversão.

### Validação entre módulos com ports/adapters

O módulo `places` define dois contratos síncronos independentes em `domain/intermodule/ports/journey`: `ValidateInstitutionDeactivationPort` e `ValidateBoardPointDeactivationPort`. Cada caso de uso de desativação consulta seu port antes de alterar a entidade.

O módulo `journey` implementa esses contratos com `ValidateInstitutionDeactivationAdapter` e `ValidateBoardPointDeactivationAdapter`, em `domain/intermodule/adapters`. Os adapters consultam as viagens em andamento e lançam, respectivamente, `InstitutionInActiveTripException` ou `BoardPointInActiveTripException` quando a desativação não é permitida. A operação é interrompida antes da alteração e da publicação da auditoria.

### Descrições de auditoria

Os casos de uso publicam descrições com o nome do responsável e do recurso, por exemplo: `Ana criou a instituição "Escola Central"` ou `João iniciou a ida da viagem "Centro — Manhã"`. Desativações são descritas como desativações, preservando a semântica da exclusão lógica.

Nas atualizações, os campos auditáveis são capturados antes da alteração e comparados com os valores efetivamente persistidos: `Ana atualizou a instituição "Escola A": nome de "Escola A" para "Escola B"`. `beforeData`, `afterData` e `changedFields` acompanham a descrição; apenas campos alterados entram no texto. Atualizações sem mudanças são identificadas explicitamente. Rotas incluem horários, dias da semana, instituições, pontos de embarque e veículos. Senhas e tokens não entram nesses snapshots.

`messaging/audit/AuditDetails` padroniza o texto e cria snapshots imutáveis de campos selecionados, sem serializar entidades completas. O transporte e o contrato dos eventos RabbitMQ permanecem iguais; nomes e valores são capturados na operação, sem depender de consultas posteriores no consumidor. Na desativação de prefeitura, o controller projeta a identidade autenticada em `AuditActor`, sem dependência circular entre `prefectures` e `users`.

A migration `V1.3.17__expand_audit_description.sql` amplia `audit_events.description` para `TEXT`, permitindo detalhes maiores que 500 caracteres. Os registros históricos existentes são preservados; as novas descrições valem para operações realizadas após esta mudança.

### Eventos internos

Os 20 contratos de evento usam RabbitMQ, com infraestrutura e classes de envio em `messaging`. Os 23 consumidores continuam nos módulos responsáveis pelas ações de negócio e usam `@RabbitListener`. A desativação de prefeitura possui quatro filas independentes, para `users`, `places`, `vehicles` e `journey`; criação de administrador e envio do e-mail são etapas separadas.

As publicações aguardam o commit da transação e a confirmação do broker. Filas quorum duráveis, mensagens persistentes, retry e uma DLQ por consumidor permitem recuperar falhas de consumo. `consumed_messages_tb` impede reaplicar a mesma mensagem na mesma fila, gravando o recibo e as alterações de banco em uma única transação. As validações de desativação de instituição e ponto continuam síncronas pelos dois ports/adapters.

**Sem outbox:** ainda existe uma janela de perda entre o commit no banco e a publicação no broker. Isso também se aplica a eventos produzidos por consumidores, como `AdminCreatedEvent`. Confirmação RabbitMQ não torna banco e broker uma transação atômica. Detalhes da configuração, catálogo e recuperação estão em [docs/messaging/README.md](docs/messaging/README.md).

## Pontos de atenção encontrados na análise

Esta seção descreve o estado observado no código, não necessariamente bugs já corrigidos.

1. **Notificações:** o módulo `notification` envia e-mails HTML por SMTP e persiste notificações operacionais em `notifications_tb`. O endpoint `/notifications/my` filtra alunos e motoristas pelo próprio usuário e administradores pelo `prefectureId`; o `SUPERUSER` recebe uma página vazia e não exibe o painel no frontend. Eventos de entrada/saída de aluno, início/cancelamento/finalização de viagem e chegada a ponto/instituição são persistidos após o commit. Os e-mails continuam usando MailHog no ambiente local e os templates ficam em `notification/src/main/resources/templates/email`.
2. **Docker Compose apenas de infraestrutura:** a aplicação Java não possui serviço no `docker-compose.yaml`; é necessário executá-la pelo Maven/IDE ou criar uma imagem/serviço adicional.
3. **Contrato de atualização de rota:** `UpdateRouteRequest` marca instituições e pontos como `@NotNull`, mas o controller não usa `@Valid` e `UpdateRouteUseCase` trata `null` como lista vazia. Isso permite limpar associações, mas o contrato deve ser padronizado.
4. **Identificador das associações de rota:** os responses de rota atuais mapeiam o ID da entidade de associação (`InstitutionRouteEntity`/`BoardPointRouteEntity`), enquanto o request de atualização usa o ID da instituição/ponto. Clientes precisam resolver essa diferença ou o response deve expor explicitamente os dois IDs.
5. **Escopo de prefeitura deve ser revisado por endpoint:** a intenção do sistema é multi-tenant, mas a proteção depende de cada caso de uso e repository. Novos casos de uso devem sempre validar `prefectureId` do usuário autenticado.
6. **Chaves com fallback no properties:** há chaves RSA e credenciais de desenvolvimento como fallback. Elas devem ser substituídas por secrets externos e rotacionadas antes de qualquer ambiente público.
7. **Filtro de comunicação com inteligência:** o filtro usa o header `x-api-key` e deve tratar sua ausência com segurança antes de chamar `equals`; também é importante garantir que a leitura do body não interfira no processamento posterior da requisição. Além disso, o matcher atual está configurado para `/files/heat-map`, enquanto o controller recebe `/files/heat-map/{routeId}`.
8. **Contrato do mapa de calor:** o `intelligence-service` espera uma resposta JSON contendo `presignedUrl`, mas o `HeatMapRouteController` atual do monólito declara `ResponseEntity<Void>`. Esse contrato precisa ser alinhado para o fluxo retornar a URL gerada ao chamador.
9. **Cobertura automatizada:** há testes unitários nos módulos e suítes de integração em `application/src/test/java/com/rota/facil/integration`, com MockMvc, PostgreSQL/PostGIS, MinIO e RabbitMQ gerenciados por Testcontainers. Ela cobre autenticação, permissões, persistência, recorrência, paginação e isolamento de rotas por prefeitura. O ciclo operacional completo de viagens e os demais domínios ainda precisam de ampliação dos testes de integração.
10. **Processamento de recorrências e viagens:** criação e atualização de rotas têm regras dependentes do dia atual e do estado das viagens. Alterações nesse fluxo devem ser verificadas com cenários de rota ativa, viagem iniciada, veículo alterado e associação removida.

## Direção recomendada para a evolução

Para completar a migração com segurança:

1. estabilizar os contratos HTTP, principalmente IDs de associações e valores `null` versus listas vazias;
2. centralizar políticas de escopo por prefeitura em helpers/repositories reutilizáveis;
3. adicionar testes de integração para os fluxos de autenticação, rota, viagem e desativação;
4. concluir ou remover o módulo de notificações conforme o plano de produto;
5. separar secrets de desenvolvimento do código versionado;
6. documentar os eventos internos e as invariantes de cada agregado;
7. adicionar observabilidade de requisições, erros, jobs de recorrência e chamadas ao serviço de inteligência.

## Licença e documentação adicional

Os diagramas, documentos de projeto e artefatos complementares estão em `docs/`. Consulte também `AGENTS.md` para o contexto de domínio e as regras de organização do monólito.
