# Voting API — Avaliação Técnica

Solução em **Java 17 + Spring Boot** para gerenciamento de pautas e sessões de votação, com persistência PostgreSQL e respostas JSON para um cliente mobile dinâmico.

## Requisitos atendidos

- Cadastro de pauta.
- Abertura de sessão com duração informada ou **60 segundos por padrão**.
- Voto `Sim`/`Não` (a API também aceita `SIM`/`NAO`), com um único voto por associado em cada pauta.
- Contabilização e resultado (`SIM`, `NAO`, `EMPATE`, `SEM_VOTOS`).
- Persistência em PostgreSQL, inclusive após restart.
- Tratamento centralizado de erros e validação.
- Logs das operações principais.
- Documentação OpenAPI/Swagger.
- Versionamento por URL: `/api/v1`.
- Contratos de tela mobile `FORMULARIO` e `SELECAO`, seguindo o Anexo 1.
- URL dos callbacks configurável por `CALLBACK_BASE_URL`.
- Bônus de integração de elegibilidade por CPF, configurável e desligado por padrão para não tornar a execução dependente de serviço externo.
- Bônus de performance: índices, constraint única no banco e script k6.

## Decisões de design

A solução evita over engineering: Controller → Service → Repository. Não há scheduler para “fechar” sessões; o estado aberto/fechado é derivado de `openedAt/closesAt`, eliminando jobs e inconsistências após restart.

A regra de “um voto por associado por pauta” possui duas proteções: validação na aplicação para resposta amigável e `UNIQUE (agenda_id, associate_id)` no banco para garantir consistência mesmo em concorrência.

A contabilização usa `COUNT` no banco e índice `(agenda_id, choice)`, evitando carregar centenas de milhares de votos em memória.

## Executar com Docker

Pré-requisito: Docker + Docker Compose.

```bash
docker compose up --build
```

- API: `http://localhost:8080`
- Swagger: `http://localhost:8080/swagger-ui.html`
- Health: `http://localhost:8080/actuator/health`

O volume `voting_pgdata` mantém os dados após restart dos containers.

## Fluxo principal

### 1. Criar pauta

```http
POST /api/v1/agendas
Content-Type: application/json

{
  "title": "Aprovação do orçamento",
  "description": "Votação do orçamento anual"
}
```

### 2. Abrir sessão

Duração default de 60 segundos:

```http
POST /api/v1/agendas/1/sessions
Content-Type: application/json

{}
```

Ou duração explícita:

```json
{ "durationSeconds": 300 }
```

### 3. Votar

```http
POST /api/v1/agendas/1/votes
Content-Type: application/json

{
  "associateId": "assoc-001",
  "vote": "Sim"
}
```

### 4. Resultado

```http
GET /api/v1/agendas/1/results
```

## Contrato mobile do Anexo 1

Entrada inicial:

```http
GET /api/v1/mobile/home
```

Também existe `POST /api/v1/mobile/home` para permitir o comportamento de callback definido no PDF. Os endpoints `/api/v1/mobile` devolvem `FORMULARIO` ou `SELECAO` com `tipo`, `titulo`, `itens`, `botaoOk` e `botaoCancelar`. As URLs são montadas a partir de `CALLBACK_BASE_URL`.

## Bônus 1 — elegibilidade por CPF

A integração foi implementada com a URL descrita na avaliação, mas fica **desabilitada por padrão** para não impedir a execução caso o serviço externo esteja indisponível.

```bash
ELIGIBILITY_ENABLED=true \
ELIGIBILITY_BASE_URL=https://user-info.herokuapp.com \
docker compose up --build
```

Quando habilitada, envie também `cpf` (11 dígitos) no voto. `ABLE_TO_VOTE` permite; `UNABLE_TO_VOTE` retorna 403; CPF não encontrado retorna 400; indisponibilidade retorna 503.

## Bônus 2 — performance

- Constraint única contra votos duplicados concorrentes.
- Índice `(agenda_id, choice)`.
- `COUNT` executado no banco, sem carregar votos em memória.
- Script `performance/votes-k6.js`.

```bash
k6 run -e AGENDA_ID=1 performance/votes-k6.js
```

Abra antes uma sessão com duração suficiente.

## Bônus 3 — versionamento

Estratégia por URI: `/api/v1`. É explícita para clientes mobile e permite manter versões simultâneas quando houver breaking changes.

## Testes

```bash
mvn test
```

Há testes unitários e integração do fluxo completo, voto duplicado e contrato mobile.

## Arquivos úteis

- `postman/Voting-API.postman_collection.json`
- `performance/votes-k6.js`
- `src/main/resources/db/migration/V1__create_schema.sql`
- `docker-compose.yml`
- `DECISOES_TECNICAS.md`

## Documentação do código

As principais APIs públicas do projeto possuem JavaDoc, com atenção especial aos contratos das interfaces de serviço e repositórios, métodos públicos da camada de serviço e endpoints dos controllers. Os endpoints também são descritos via OpenAPI/Swagger.

A documentação prioriza contratos, parâmetros, retornos, exceções e regras de negócio relevantes, evitando comentários redundantes sobre código autoexplicativo.
