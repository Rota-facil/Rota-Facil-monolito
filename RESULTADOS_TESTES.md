# Resultados dos testes — Rota Fácil Monólito

Data: 10/12/2026. Consolidação: 2026-12-10T13:20:19.486902-03:00.

Projeto: `Rota-Facil-monolito`. Commit base: `8113e050ac2797e9484160339258069fbb3560fb`, incluindo as alterações locais presentes na execução. Os resultados representam esse estado local, não apenas o commit.

## Resumo executivo

Foram aprovados **904 testes unitários** e **37 testes de integração**, sem falhas, erros ou testes ignorados nas execuções finais. A cobertura coletada na execução principal alcançou **68,94% das linhas** e **62,60% das decisões**.

O PIT analisou a camada de negócio de **12 módulos**, gerando **1.014 mutações**. O score consolidado foi **66,17%**. Foram registradas **671 mutações mortas**, **71 sobreviventes**, **272 sem cobertura** e **0 timeouts**. Passar nos testes funcionais não implica que todas as alterações de comportamento sejam detectadas.

## Ambiente e escopo

- Java: OpenJDK 21.0.13.1. Maven: 3.8.7. Docker: 28.5.0.
- 16 módulos Maven avaliados na execução principal.
- Unitários: JUnit Platform e Mockito pelo Maven Surefire.
- Integração da aplicação: Maven Failsafe, Spring Boot, MockMvc e Testcontainers com PostgreSQL/PostGIS, RabbitMQ e armazenamento compatível com MinIO.
- Persistência adicional: `TripDetailsPersistenceIT` e `OAuth2PostgresPersistenceTest` executados explicitamente em bancos descartáveis.
- Cobertura: JaCoCo 0.8.14, adicionado apenas pelo comando Maven, sem alteração dos POMs.
- Mutação: PIT 1.30.2 e adaptador JUnit 5 1.2.3, conforme perfil `mutation` do projeto.

## Testes unitários por módulo

| Módulo | Classes | Testes | Aprovados | Falhas | Erros | Ignorados | Tempo somado (s) |
| --- | --- | --- | --- | --- | --- | --- | --- |
| annotations | 1 | 3 | 3 | 0 | 0 | 0 | 0.167 |
| application | 3 | 7 | 7 | 0 | 0 | 0 | 3.184 |
| audit | 6 | 17 | 17 | 0 | 0 | 0 | 2.698 |
| client-http | 5 | 15 | 15 | 0 | 0 | 0 | 1.949 |
| files | 32 | 78 | 78 | 0 | 0 | 0 | 5.082 |
| interactions | 6 | 14 | 14 | 0 | 0 | 0 | 4.828 |
| journey | 48 | 160 | 160 | 0 | 0 | 0 | 13.190 |
| mcp | 40 | 108 | 108 | 0 | 0 | 0 | 5.058 |
| messaging | 25 | 76 | 76 | 0 | 0 | 0 | 4.612 |
| notification | 22 | 59 | 59 | 0 | 0 | 0 | 4.607 |
| places | 24 | 72 | 72 | 0 | 0 | 0 | 4.109 |
| prefectures | 22 | 70 | 70 | 0 | 0 | 0 | 4.600 |
| reports | 7 | 24 | 24 | 0 | 0 | 0 | 4.789 |
| security | 21 | 82 | 82 | 0 | 0 | 0 | 15.748 |
| users | 19 | 58 | 58 | 0 | 0 | 0 | 3.785 |
| vehicles | 17 | 61 | 61 | 0 | 0 | 0 | 3.583 |
| TOTAL | 298 | 904 | 904 | 0 | 0 | 0 | 81.989 |

Taxa de aprovação entre os testes executados: **100,00%**. A contagem representa casos de teste reportados pelo JUnit, incluindo invocações parametrizadas.

## Testes de integração

| Suíte | Testes | Aprovados | Falhas | Erros | Ignorados | Tempo somado (s) |
| --- | --- | --- | --- | --- | --- | --- |
| AuditTestcontainersIT | 4 | 4 | 0 | 0 | 0 | 31.419 |
| RoutesTestcontainersIT | 13 | 13 | 0 | 0 | 0 | 84.803 |
| RabbitMessagingTestcontainersIT | 7 | 7 | 0 | 0 | 0 | 41.591 |
| TripDetailsPersistenceIT | 12 | 12 | 0 | 0 | 0 | 10.657 |
| OAuth2PostgresPersistenceTest | 1 | 1 | 0 | 0 | 0 | 3.963 |
| TOTAL | 37 | 37 | 0 | 0 | 0 | 172.433 |

As suítes cobrem rotas, permissões e isolamento entre prefeituras, auditoria, publicação e consumo RabbitMQ, retry, rollback, DLQ, persistência dos detalhes de viagens e persistência OAuth2. A suíte principal utiliza infraestrutura real descartável. O envio SMTP é substituído por mock; OAuth Google externo, inteligência e OSRM externos não são exercitados por essas suítes. A presença do armazenamento na infraestrutura não representa cobertura completa das operações de arquivos.

O teste OAuth2 condicionado por variável de ambiente ficou ignorado na execução principal e foi executado com sucesso na etapa explícita de persistência. Ele aparece uma única vez nos totais finais de integração. O teste `TripDetailsPersistenceIT` fica fora da execução padrão e também foi executado explicitamente.

## Cobertura de código — JaCoCo

| Indicador | Cobertos | Não cobertos | Total | Cobertura |
| --- | --- | --- | --- | --- |
| Linhas | 3887 | 1751 | 5638 | 68,94% |
| Decisões / branches | 827 | 494 | 1321 | 62,60% |
| Instruções | 19855 | 8070 | 27925 | 71,10% |
| Métodos | 900 | 382 | 1282 | 70,20% |
| Classes | 467 | 104 | 571 | 81,79% |
| Complexidade ciclomática | 1210 | 745 | 1955 | 61,89% |

A cobertura abaixo é a soma dos relatórios de cada módulo gerados na execução principal, com unitários e integração Testcontainers. Os dois testes adicionais de persistência não alimentaram essa coleta. Não é um relatório agregado de cobertura entre módulos: a execução de uma classe dependente em outro módulo pode não aparecer no relatório do módulo de origem. Não foi definido limiar mínimo de cobertura para aprovação.

| Módulo | Linhas | Decisões | Instruções | Métodos | Classes | Complexidade |
| --- | --- | --- | --- | --- | --- | --- |
| annotations | 0/0 (N/A) | 0/0 (N/A) | 0/0 (N/A) | 0/0 (N/A) | 0/0 (N/A) | 0/0 (N/A) |
| application | 19/21 (90,48%) | 0/0 (N/A) | 65/70 (92,86%) | 4/5 (80,00%) | 3/3 (100,00%) | 4/5 (80,00%) |
| audit | 78/78 (100,00%) | 2/2 (100,00%) | 380/380 (100,00%) | 10/10 (100,00%) | 9/9 (100,00%) | 11/11 (100,00%) |
| client-http | 65/80 (81,25%) | 16/20 (80,00%) | 378/483 (78,26%) | 19/29 (65,52%) | 15/20 (75,00%) | 25/39 (64,10%) |
| files | 270/621 (43,48%) | 22/67 (32,84%) | 1315/2823 (46,58%) | 80/158 (50,63%) | 43/67 (64,18%) | 90/192 (46,88%) |
| interactions | 58/65 (89,23%) | 7/8 (87,50%) | 280/311 (90,03%) | 14/16 (87,50%) | 9/9 (100,00%) | 17/20 (85,00%) |
| journey | 809/1587 (50,98%) | 278/507 (54,83%) | 4778/8189 (58,35%) | 181/351 (51,57%) | 89/124 (71,77%) | 284/605 (46,94%) |
| mcp | 590/650 (90,77%) | 114/134 (85,07%) | 2460/2762 (89,07%) | 93/103 (90,29%) | 60/68 (88,24%) | 141/170 (82,94%) |
| messaging | 129/314 (41,08%) | 46/88 (52,27%) | 1045/1882 (55,53%) | 50/105 (47,62%) | 28/53 (52,83%) | 66/158 (41,77%) |
| notification | 208/208 (100,00%) | 45/49 (91,84%) | 1110/1110 (100,00%) | 55/55 (100,00%) | 25/25 (100,00%) | 76/80 (95,00%) |
| places | 262/267 (98,13%) | 35/38 (92,11%) | 1371/1398 (98,07%) | 65/66 (98,48%) | 36/36 (100,00%) | 81/85 (95,29%) |
| prefectures | 298/306 (97,39%) | 30/38 (78,95%) | 1433/1475 (97,15%) | 63/66 (95,45%) | 40/40 (100,00%) | 74/85 (87,06%) |
| reports | 107/109 (98,17%) | 35/38 (92,11%) | 593/604 (98,18%) | 27/27 (100,00%) | 7/7 (100,00%) | 43/46 (93,48%) |
| security | 474/769 (61,64%) | 113/200 (56,50%) | 2073/3651 (56,78%) | 117/164 (71,34%) | 38/45 (84,44%) | 153/266 (57,52%) |
| users | 229/241 (95,02%) | 40/60 (66,67%) | 1154/1203 (95,93%) | 57/61 (93,44%) | 30/30 (100,00%) | 67/91 (73,63%) |
| vehicles | 291/322 (90,37%) | 44/72 (61,11%) | 1420/1584 (89,65%) | 65/66 (98,48%) | 35/35 (100,00%) | 78/102 (76,47%) |

Valores apresentados como cobertos/total. N/A significa que o JaCoCo não registrou elementos executáveis naquela categoria, e não cobertura de 0%.

## Testes de mutação — PIT

Escopo configurado no projeto: `com.rota.facil.*.business.*`. São utilizados os testes `com.rota.facil.*Test`; `*IT`, `*IntegrationTest` e `*OAuth2PostgresPersistenceTest` ficam excluídos. Classes fora de `business`, como controllers, entidades, DTOs e infraestrutura, não fazem parte desta análise. O PIT altera bytecode temporariamente, sem reescrever o código-fonte.

| Resultado | Quantidade | Percentual do total |
| --- | --- | --- |
| KILLED | 671 | 66,17% |
| NO_COVERAGE | 272 | 26,82% |
| SURVIVED | 71 | 7,00% |

- Score PIT: detectadas / geradas = **671/1014 (66,17%)**.
- Cobertura das mutações: (geradas − sem cobertura) / geradas = **73,18%**.
- Test strength: detectadas / mutações com cobertura = **90,43%**.
- Proporção estritamente morta por testes (`KILLED` / total): **66,17%**.

O score usa o atributo `detected` do XML do PIT. Timeouts podem ser classificados pelo PIT como detecção; por isso aparecem separados e não devem ser tratados automaticamente como asserções que identificaram um erro. `SURVIVED` exige revisão dos cenários e asserções, considerando possíveis mutações equivalentes. `NO_COVERAGE` indica que nenhum teste selecionado executou o trecho.

| Módulo | Geradas | Mortas | Sobreviventes | Sem cobertura | Timeouts | Score PIT | Test strength |
| --- | --- | --- | --- | --- | --- | --- | --- |
| audit | 2 | 2 | 0 | 0 | 0 | 100,00% | 100,00% |
| files | 150 | 62 | 2 | 86 | 0 | 41,33% | 96,88% |
| interactions | 6 | 6 | 0 | 0 | 0 | 100,00% | 100,00% |
| journey | 522 | 309 | 44 | 169 | 0 | 59,20% | 87,54% |
| mcp | 3 | 3 | 0 | 0 | 0 | 100,00% | 100,00% |
| notification | 58 | 56 | 2 | 0 | 0 | 96,55% | 96,55% |
| places | 36 | 32 | 4 | 0 | 0 | 88,89% | 88,89% |
| prefectures | 27 | 26 | 1 | 0 | 0 | 96,30% | 96,30% |
| reports | 61 | 52 | 8 | 1 | 0 | 85,25% | 86,67% |
| security | 59 | 52 | 2 | 5 | 0 | 88,14% | 96,30% |
| users | 43 | 39 | 4 | 0 | 0 | 90,70% | 90,70% |
| vehicles | 47 | 32 | 4 | 11 | 0 | 68,09% | 88,89% |
| TOTAL | 1014 | 671 | 71 | 272 | 0 | 66,17% | 90,43% |

| Módulo | Classes mutadas | Linhas cobertas no escopo PIT | Testes examinados | Execuções de testes | Testes por mutação |
| --- | --- | --- | --- | --- | --- |
| audit | 1 | 6/6 (100%) | 6 | 2 | 1 |
| files | 38 | 155/373 (42%) | 32 | 77 | 0.51 |
| interactions | 2 | 28/28 (100%) | 6 | 6 | 1 |
| journey | 45 | 613/1059 (58%) | 47 | 459 | 0.88 |
| mcp | 1 | 11/11 (100%) | 40 | 3 | 1 |
| notification | 10 | 164/164 (100%) | 22 | 60 | 1.03 |
| places | 16 | 120/120 (100%) | 24 | 40 | 1.11 |
| prefectures | 14 | 89/89 (100%) | 22 | 29 | 1.07 |
| reports | 5 | 102/103 (99%) | 7 | 77 | 1.26 |
| security | 11 | 137/155 (88%) | 21 | 61 | 1.03 |
| users | 14 | 118/118 (100%) | 19 | 50 | 1.16 |
| vehicles | 12 | 88/104 (85%) | 17 | 39 | 0.83 |

A cobertura de linhas informada pelo PIT considera somente classes mutadas e uma seleção de testes unitários. Ela tem escopo diferente da cobertura JaCoCo e não deve ser comparada diretamente como se fosse a mesma medição.

Os módulos `application`, `annotations`, `messaging` e `client-http` não têm classes compiladas no escopo `business.*` e, por isso, não receberam mutações. Isso significa N/A para este perfil, não score de 100%. Não há percentual mínimo de mutação configurado para reprovar o build.

## Lacunas e prioridades

| Módulo | Score PIT | Sobreviventes | Sem cobertura |
| --- | --- | --- | --- |
| files | 41,33% | 2 | 86 |
| journey | 59,20% | 44 | 169 |
| vehicles | 68,09% | 4 | 11 |
| reports | 85,25% | 8 | 1 |
| security | 88,14% | 2 | 5 |

Priorizar testes para os trechos `NO_COVERAGE` nos módulos acima; em seguida, revisar os dados e asserções das mutações `SURVIVED`. Os relatórios HTML do PIT mostram a linha alterada, o operador e o teste que matou cada mutação. Um score menor também pode refletir helpers e fluxos fora do conjunto de testes selecionado, portanto deve ser investigado por classe.

### Classes com mais mutações sobreviventes

| Classe | Sobreviventes |
| --- | --- |
| com.rota.facil.journey.business.helpers.trips.GeneratePathTripNearestNeighborHelper | 14 |
| com.rota.facil.journey.business.helpers.trips.ProcessBoardPointArrivalHelper | 8 |
| com.rota.facil.journey.business.useCases.routes.CreateRouteUseCase | 8 |
| com.rota.facil.reports.business.helpers.ReportPdfHelper | 8 |
| com.rota.facil.journey.business.useCases.trips.ReturnTripUseCase | 4 |
| com.rota.facil.journey.business.helpers.trips.ProcessInstitutionArrivalHelper | 3 |
| com.rota.facil.journey.business.helpers.trips.TripNotificationEventFactory | 2 |
| com.rota.facil.journey.business.useCases.trips.JoinInTripUseCase | 2 |
| com.rota.facil.vehicles.business.useCases.vehicles.CreateVehicleUseCase | 2 |
| com.rota.facil.notification.business.helpers.emails.EmailSender | 2 |
| com.rota.facil.users.business.useCases.users.UpdateAccountUseCase | 2 |
| com.rota.facil.journey.business.useCases.metrics.FetchMetricsUseCase | 1 |
| com.rota.facil.journey.business.useCases.trips.CancelTripUseCase | 1 |
| com.rota.facil.journey.business.useCases.routes.DeleteRouteInterpretationUseCase | 1 |
| com.rota.facil.vehicles.business.helpers.FindDriverForVehicleUpdateHelper | 1 |
| com.rota.facil.vehicles.business.useCases.vehicles.UpdateVehicleUseCase | 1 |
| com.rota.facil.security.business.useCases.auth.LoginWithGoogleSuccessUseCase | 1 |
| com.rota.facil.security.business.useCases.auth.CompleteGoogleLoginUseCase | 1 |
| com.rota.facil.files.business.useCases.boardPoints.UploadBoardPointPhotoUseCase | 1 |
| com.rota.facil.files.business.useCases.institutions.UploadInstitutionPhotoUseCase | 1 |

A relação completa de classes sobreviventes e operadores de mutação está disponível em `indicators.json` e no relatório HTML.

## Execução, tempos e ocorrências

| Etapa | Exit code | Tempo real (s) |
| --- | --- | --- |
| unit-and-testcontainers-with-jacoco | 0 | 304.000 |
| persistence | 1 | 13.541 |
| mutation-security | 0 | 43.153 |
| mutation-files | 0 | 60.587 |
| mutation-notification | 0 | 25.595 |
| mutation-journey | 0 | 88.504 |
| mutation-users | 0 | 37.902 |
| mutation-interactions | 0 | 10.841 |
| mutation-vehicles | 0 | 29.036 |
| mutation-places | 0 | 35.078 |
| mutation-prefectures | 0 | 31.187 |
| mutation-mcp | 0 | 12.718 |
| mutation-audit | 0 | 8.736 |
| mutation-reports | 0 | 17.460 |
| persistence-retry-postgis-enabled | 0 | 23.880 |

Os tempos das tabelas de testes somam o atributo `time` dos XMLs JUnit. Não equivalem ao tempo real do build: compilação, preparação e encerramento de containers, instrumentação e empacotamento acrescentam tempo. As execuções de mutação reexecutam testes; essas reexecuções não são novos casos de teste nos totais de unitários.

A primeira tentativa da etapa extra de persistência falhou porque o novo banco não tinha a extensão PostGIS habilitada. Após `CREATE EXTENSION postgis` em outro banco descartável, os 12 testes de viagens e o teste OAuth2 passaram. O histórico da tentativa inicial foi preservado; os totais finais usam a repetição com o ambiente preparado. Os containers criados exclusivamente para essa etapa foram encerrados ao final.

### Comandos usados

```bash
# Unitários, Testcontainers, instalação dos módulos e cobertura.
mvn -B -fae -Pintegration-tests \
  org.jacoco:jacoco-maven-plugin:0.8.14:prepare-agent \
  install org.jacoco:jacoco-maven-plugin:0.8.14:report

# Persistência adicional: variáveis apontando somente para bancos descartáveis.
mvn -B -pl journey,application \
  -Dtest=TripDetailsPersistenceIT,OAuth2PostgresPersistenceTest \
  -Dsurefire.failIfNoSpecifiedTests=false test

# Repetido para cada módulo com classes no escopo business.
mvn -B -pl <modulo> -Pmutation test-compile pitest:mutationCoverage
```

A etapa de persistência exige `TRIP_TEST_JDBC_URL` e `ROTA_OAUTH_TEST_JDBC_URL`. Elas foram fornecidas apenas aos processos de teste com endereços dos bancos temporários. Nenhum banco da aplicação foi usado nessa etapa.

## Artefatos e evidências

- [Documento HTML na raiz](RESULTADOS_TESTES.html).
- [Indicadores completos em JSON](target/test-results-2026-12-10/indicators.json).
- [Unitários em CSV](target/test-results-2026-12-10/unit.csv).
- [Integração em CSV](target/test-results-2026-12-10/integration.csv).
- [Cobertura em CSV](target/test-results-2026-12-10/coverage.csv).
- [Mutação em CSV](target/test-results-2026-12-10/mutation.csv).
- [Log da execução principal](target/test-results-2026-12-10/verify.log).
- XMLs JUnit preservados em `target/test-results-2026-12-10/baseline/` e `target/test-results-2026-12-10/persistence/`.
- Cópias dos relatórios detalhados PIT e JaCoCo em `target/test-results-2026-12-10/details/`.

| Módulo | Relatório JaCoCo preservado | Relatório PIT preservado |
| --- | --- | --- |
| annotations | [Cobertura](target/test-results-2026-12-10/details/annotations/jacoco/index.html) | N/A |
| application | [Cobertura](target/test-results-2026-12-10/details/application/jacoco/index.html) | N/A |
| audit | [Cobertura](target/test-results-2026-12-10/details/audit/jacoco/index.html) | [Mutação](target/test-results-2026-12-10/details/audit/pit/index.html) |
| client-http | [Cobertura](target/test-results-2026-12-10/details/client-http/jacoco/index.html) | N/A |
| files | [Cobertura](target/test-results-2026-12-10/details/files/jacoco/index.html) | [Mutação](target/test-results-2026-12-10/details/files/pit/index.html) |
| interactions | [Cobertura](target/test-results-2026-12-10/details/interactions/jacoco/index.html) | [Mutação](target/test-results-2026-12-10/details/interactions/pit/index.html) |
| journey | [Cobertura](target/test-results-2026-12-10/details/journey/jacoco/index.html) | [Mutação](target/test-results-2026-12-10/details/journey/pit/index.html) |
| mcp | [Cobertura](target/test-results-2026-12-10/details/mcp/jacoco/index.html) | [Mutação](target/test-results-2026-12-10/details/mcp/pit/index.html) |
| messaging | [Cobertura](target/test-results-2026-12-10/details/messaging/jacoco/index.html) | N/A |
| notification | [Cobertura](target/test-results-2026-12-10/details/notification/jacoco/index.html) | [Mutação](target/test-results-2026-12-10/details/notification/pit/index.html) |
| places | [Cobertura](target/test-results-2026-12-10/details/places/jacoco/index.html) | [Mutação](target/test-results-2026-12-10/details/places/pit/index.html) |
| prefectures | [Cobertura](target/test-results-2026-12-10/details/prefectures/jacoco/index.html) | [Mutação](target/test-results-2026-12-10/details/prefectures/pit/index.html) |
| reports | [Cobertura](target/test-results-2026-12-10/details/reports/jacoco/index.html) | [Mutação](target/test-results-2026-12-10/details/reports/pit/index.html) |
| security | [Cobertura](target/test-results-2026-12-10/details/security/jacoco/index.html) | [Mutação](target/test-results-2026-12-10/details/security/pit/index.html) |
| users | [Cobertura](target/test-results-2026-12-10/details/users/jacoco/index.html) | [Mutação](target/test-results-2026-12-10/details/users/pit/index.html) |
| vehicles | [Cobertura](target/test-results-2026-12-10/details/vehicles/jacoco/index.html) | [Mutação](target/test-results-2026-12-10/details/vehicles/pit/index.html) |

O documento Markdown e o HTML ficam na raiz. Os artefatos em `target` são locais e podem ser removidos por `mvn clean`; preserve uma cópia se precisar manter as evidências. Nenhum código-fonte ou teste existente foi modificado para produzir este relatório.
