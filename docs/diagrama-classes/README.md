# Diagramas de classes por módulo

**[Abrir o visualizador](index.html)** — selecione o módulo e use os botões de zoom. A imagem abre em **100%**, com rolagem, para manter os textos legíveis. O botão **Ajustar largura** é opcional.

Cada diagrama apresenta somente as entidades do módulo indicado. As linhas de associação conectam classes desse módulo. Quando um atributo referencia uma entidade de outro módulo, seu tipo permanece no compartimento de atributos e o módulo de origem é identificado no rodapé; não se repetem caixas externas nem suas ligações.

## Arquivos por módulo

| Módulo | Entidades | Diagrama vetorial | Imagem | Arquivo editável |
|---|---:|---|---|---|
| `audit` | 1 | [SVG](audit.svg) | [PNG](audit.png) | [drawio](audit.drawio) |
| `files` | 7 | [SVG](files.svg) | [PNG](files.png) | [drawio](files.drawio) |
| `interactions` | 1 | [SVG](interactions.svg) | [PNG](interactions.png) | [drawio](interactions.drawio) |
| `journey` | 10 | [SVG](journey.svg) | [PNG](journey.png) | [drawio](journey.drawio) |
| `notification` | 1 | [SVG](notification.svg) | [PNG](notification.png) | [drawio](notification.drawio) |
| `places` | 2 | [SVG](places.svg) | [PNG](places.png) | [drawio](places.drawio) |
| `prefectures` | 2 | [SVG](prefectures.svg) | [PNG](prefectures.png) | [drawio](prefectures.drawio) |
| `security` | 2 | [SVG](security.svg) | [PNG](security.png) | [drawio](security.drawio) |
| `users` | 1 | [SVG](users.svg) | [PNG](users.png) | [drawio](users.drawio) |
| `vehicles` | 1 | [SVG](vehicles.svg) | [PNG](vehicles.png) | [drawio](vehicles.drawio) |
| **Total** | **28** | | | |

Os arquivos `.drawio` podem ser abertos e editados no diagrams.net ou em um editor compatível. Os SVGs preservam a definição ao ampliar; os PNGs são alternativas para inserir em relatórios.

Os seis módulos abaixo foram conferidos, mas não declaram entidades JPA próprias. Por isso, não recebem diagramas de entidades vazios ou classes inventadas:

| Módulo | Conteúdo principal |
|---|---|
| `application` | Inicialização e composição da aplicação, configurações e migrations. |
| `annotations` | Anotações compartilhadas. |
| `client-http` | Contratos e clientes HTTP. |
| `mcp` | Ferramentas, DTOs e integração MCP. |
| `messaging` | Eventos e contratos de comunicação interna. |
| `reports` | Geração de relatórios, casos de uso e contratos de consulta. |

## Organização e leitura

- **`journey`:** planejamento na parte superior e operação na parte inferior. As entidades de associação ficam próximas de `RouteEntity` ou `TripEntity`, com caminhos reservados para suas linhas.
- **`files`:** as cinco implementações de `FileComposition` ficam na mesma faixa. A realização da interface aparece acima; o vínculo com `FileEntity` aparece abaixo. `PrefectureApplicationDocumentsEntity` mantém seus metadados próprios e aparece separada.
- **Demais módulos:** apenas suas próprias entidades, com tamanho de fonte comum e sem linhas para classes externas.
- **Atributos e operações:** nomes preservados do código Java. Métodos de acesso, construtores Lombok e métodos utilitários `equals`, `hashCode` e `toString` são omitidos. `(...)` abrevia uma lista extensa de parâmetros; a assinatura completa permanece no código-fonte.
- **Relacionamentos internos:** referências representadas pelas linhas não são repetidas nos atributos. Uma linha bidirecional reúne o lado dono e o lado `mappedBy`, identificados pelos nomes das propriedades.
- **Multiplicidades:** `0..1` significa opcional, `1` obrigatório e `0..*` uma coleção. A notação considera as anotações JPA e seus valores padrão, incluindo `optional`, `JoinColumn(nullable = false)` e `MapsId`.
- **Triângulo vazado e linha tracejada:** realização de `FileComposition`; não representa herança de `FileEntity`. Operações estáticas são sublinhadas.
- **IDs e enums:** UUIDs, identificadores polimórficos e enums permanecem como atributos/tipos. Não são convertidos em associações JPA presumidas.

Os diagramas são uma documentação do modelo de classes atual, não um DER das migrations. A existência de `cascade` não foi usada para inferir composição UML. Motoristas continuam representados por `UserEntity` com perfil `DRIVER`, pois `DriverEntity.java` está comentado.

## Origem

Modelo conferido em 9 de dezembro de 2026 a partir de `*/src/main/java` do repositório `rota.facil.monolito`. As 28 entidades estão distribuídas em 10 dos 16 módulos. Não foram usadas classes de teste, código comentado ou arquivos gerados em `target`.

Os atributos e operações podem ser consultados nos diretórios `persistence/entities` de cada módulo; `places` e `prefectures` usam a grafia `persistence/entitites` no código atual. Após uma mudança no modelo Java, atualize o diagrama do módulo correspondente no arquivo editável.
