# Mensageria do monólito

`messaging` concentra infraestrutura AMQP, contratos e uma classe `*EventSend` para cada evento. Os listeners ficam nos módulos de negócio: `security`, `users`, `places`, `vehicles`, `journey`, `audit` e `notification`. Não há outbox.

## Publicação e consumo

```java
// No caso de uso: injete apenas o envio correspondente.
prefectureDeactivatedEventSend.execute(new PrefectureDeactivatedEvent(prefectureId));

// No módulo users: regra de negócio no consumidor.
@RabbitListener(queues = RabbitQueues.USERS_PREFECTURE_DEACTIVATED)
public void execute(PrefectureDeactivatedEvent event) {
    userRepository.prepareDriversForDeactivation(event.prefectureId());
    userRepository.deactivateDriversAndAdminsByPrefectureId(event.prefectureId());
    userRepository.disassociateNonOperationalUsersByPrefectureId(event.prefectureId());
}
```

`RabbitEventPublisher` serializa um snapshot JSON do evento, atribui UUID `messageId`, timestamp e versão 1. Se há transação, envia em `afterCommit`; em rollback não envia. Sem transação, envia imediatamente. A mensagem é persistente, `mandatory=true`, com confirmação correlacionada: nack, retorno sem rota e timeout geram erro.

`RabbitConfig` declara a exchange topic durável `rota-facil.events`, a exchange direct `rota-facil.events.dlx`, 23 filas quorum duráveis e 23 DLQs quorum (`<fila>.dlq`). Cada consumidor recebe uma cópia independente do evento. O compose fornece um broker com volume persistente; para tolerar a perda do host é necessário um cluster de brokers.

O container usa ACK automático do Spring **depois** do retorno do processamento. Cada tentativa abre uma transação de banco que inclui o recibo em `consumed_messages_tb` e a operação do listener. A chave `(event_id, consumer_queue)` impede reaplicar efeitos de banco em uma redelivery, permitindo que outras filas processem o mesmo evento. A migration é `V1.3.16__create_consumed_messages_table.sql`. Mensagens sem UUID válido no `messageId` são recusadas. Os recibos não têm expiração automática; uma política de retenção precisa preservar a janela de replay desejada.

O padrão é uma tentativa inicial mais duas novas tentativas, com intervalo de 1 s e multiplicador 2. O retry é no consumidor, mantendo a entrega sem ACK. `RabbitConsumerRetryInterceptor` clona a chamada Spring em cada tentativa para reaplicar a transação e o recibo; reutilizar a mesma chamada avançaria a cadeia de interceptadores e pularia essa proteção. Após esgotar as tentativas, o broker transfere o evento para a DLQ correspondente, preservando `messageId` e adicionando `x-death`. O dead lettering usa estratégia `at-least-once` e overflow `reject-publish`.

## Criação de administrador e cascata

1. A criação da prefeitura publica `CreateDefaultAdminUserEvent` após commit.
2. `security` cria o administrador com senha codificada e publica `AdminCreatedEvent` após o commit da conta.
3. `notification` consome `AdminCreatedEvent` e envia o e-mail. O envio SMTP participa da tentativa do consumidor; erros são propagados para retry/DLQ.

A API pode responder antes da criação do administrador. Na desativação, a prefeitura é marcada inativa na requisição; as quatro filas processam usuários, locais, veículos e rotas/viagens de forma assíncrona. A autenticação verifica também `prefecture.active`, bloqueando o acesso enquanto os consumidores terminam a cascata. Instituições e pontos continuam consultando os dois ports de validação antes da desativação individual.

## Limites sem outbox

- Banco e RabbitMQ não são atômicos: se a aplicação cair após commit e antes da publicação, o evento pode se perder. Uma indisponibilidade do broker pode ser reportada depois que a operação já foi gravada.
- Uma transação que publica vários eventos pode enviar parte deles antes de falhar. O mesmo risco existe entre a criação do administrador e a publicação do evento de e-mail.
- O recibo protege efeitos de banco da mesma mensagem/fila. Ele não garante publicação dos eventos seguintes: se o recibo já foi confirmado e uma publicação pós-commit falhar, uma redelivery será ignorada e é necessária reconciliação manual dessa etapa.
- SMTP não participa da transação do banco. Uma queda após o servidor aceitar o e-mail e antes do commit do recibo pode causar envio duplicado.
- Novas chamadas à classe de envio criam novos IDs; o recibo não elimina operações semanticamente duplicadas com IDs diferentes.

## Configuração local

```bash
# Subir somente o novo broker, sem reiniciar os demais serviços:
docker compose up -d rota-facil-rabbitmq
```

Veja [.env.rabbitmq.example](../../.env.rabbitmq.example). A aplicação lê `RABBITMQ_HOST`, `RABBITMQ_PORT`, `RABBITMQ_USERNAME`, `RABBITMQ_PASSWORD`, `RABBITMQ_CONFIRM_TIMEOUT_MS`, `RABBITMQ_CONSUMER_MAX_RETRIES` e `RABBITMQ_CONSUMER_INITIAL_INTERVAL_MS`. O painel local fica em `http://localhost:15672`.

O broker e a aplicação usam o virtual host padrão `/`, sem variável adicional. Um virtual host separa filas, exchanges e permissões dentro do mesmo broker; esta instalação utiliza apenas o espaço padrão.

A conversão usa `JacksonJsonMessageConverter`, com tipos confiáveis limitados ao pacote `com.rota.facil.messaging.events.internal`. Os eventos são JSON e não exigem chave de criptografia de payload. `CreateDefaultAdminUserEvent`, `AdminCreatedEvent` e `DriverCreatedEvent` incluem a senha temporária usada pelos templates atuais, que fica legível no payload do broker e da DLQ. O `toString()` desses records continua ocultando as credenciais.

Mensagens cifradas pelo converter anterior não são compatíveis com o formato JSON atual. Consuma eventuais mensagens pendentes com a versão anterior antes da troca; não descarte filas para realizar essa transição.

## Recuperação de DLQ

Investigue `x-death` e os logs, corrija a causa e reenvie a mensagem original à exchange `rota-facil.events`, usando a routing key da tabela abaixo. Preserve o body JSON, `messageId`, `__TypeId__` e `event-version` para manter o contrato do evento e a deduplicação.

Republicar na exchange entrega novamente a todas as filas associadas; os recibos evitam reaplicar os consumidores já concluídos. Remova a mensagem da DLQ somente após confirmação da republicação. Se a falha ocorreu numa publicação após commit e o recibo já existe, repetir a entrada não executa a etapa seguinte; reconcilie o evento faltante separadamente.

## Detalhes dos eventos de auditoria

`AuditEventRequestedEvent` e `UserAccountStatusChangedEvent` mantêm suas routing keys e os campos existentes. Os produtores preenchem descrições com nomes dos responsáveis e dos recursos; atualizações carregam snapshots explícitos em `beforeData` e `afterData` e a lista real de `changedFields`. A geração compartilhada fica em `messaging/audit/AuditDetails`. O consumidor persiste esses dados sem buscar o estado atual do recurso, preservando nomes e valores no momento da ação. Senhas e tokens não são selecionados para os snapshots.

## Contratos e filas

| Evento | Routing key | Filas consumidoras |
|---|---|---|
| `AuditEventRequestedEvent` | `audit.event.requested` | `audit.event.requested` |
| `BoardPointArrivalNotificationEvent` | `trip.board-point.arrival.notification` | `notification.board.point.arrival` |
| `CreateDefaultAdminUserEvent` | `prefecture.admin.creation.requested` | `security.admin.creation` |
| `AdminCreatedEvent` | `prefecture.admin.created` | `notification.admin.created` |
| `DocumentEvaluatedEvent` | `document.evaluated` | `notification.document.evaluated` |
| `DriverCreatedEvent` | `user.driver.created` | `notification.driver.created` |
| `InstitutionArrivalNotificationEvent` | `trip.institution.arrival.notification` | `notification.institution.arrival` |
| `PrefectureApplicationEvaluatedEvent` | `prefecture.application.evaluated` | `notification.prefecture.application.evaluated` |
| `PrefectureDeactivatedEvent` | `prefecture.deactivated` | `users.prefecture.deactivated`, `places.prefecture.deactivated`, `vehicles.prefecture.deactivated`, `journey.prefecture.deactivated` |
| `StudentJoinedTripNotificationEvent` | `trip.student.joined.notification` | `notification.student.joined.trip` |
| `StudentLeftTripNotificationEvent` | `trip.student.left.notification` | `notification.student.left.trip` |
| `TripCancelledEvent` | `trip.cancelled` | `notification.trip.cancelled.email` |
| `TripCancelledNotificationEvent` | `trip.cancelled.notification` | `notification.trip.cancelled` |
| `TripFinishedEvent` | `trip.finished` | `notification.trip.finished.email` |
| `TripFinishedNotificationEvent` | `trip.finished.notification` | `notification.trip.finished` |
| `TripStartedEvent` | `trip.started` | `notification.trip.started.email` |
| `TripStartedNotificationEvent` | `trip.started.notification` | `notification.trip.started` |
| `UserAccountStatusChangedEvent` | `user.account.status.changed` | `audit.user.account.status.changed` |
| `UserCreatedEvent` | `user.created` | `notification.user.created` |
| `VehicleDeletedEvent` | `vehicle.deleted` | `journey.vehicle.deleted` |

## Verificação

```bash
./mvnw test
./mvnw verify -Pintegration-tests
```

Os unitários validam contratos JSON sem chave, confirmação/retorno/timeout e publicação após commit. `RabbitMessagingTestcontainersIT` usa RabbitMQ e PostgreSQL reais para exercitar os listeners, a deduplicação transacional, retry, rollback, DLQ, cascata e sequência de criação do administrador. Somente SMTP é substituído. Os testes de rotas também usam o broker real.
