# Phase 1

## Introduction
This document contains the relevant design and implementation aspects of LS project's first phase.

## Modeling the Database

### Conceptual Model
The following diagram holds the Entity-Relationship model for the information managed by the system.

![Conceptual Model Diagram](https://github.com/isel-leic-ls/2425-2-LEIC41D-G14/blob/main/docs/Fase%201%20-%20Desenho%20(Arquitectura%20de%20Alto%20N%C3%ADvel).png)

We highlight the following aspects:
- Aspect 1: Cada `Club` é obrigatoriamente associado a um único `User` (o proprietário).
- Aspect 2:  O `Rental` relaciona `Court` e `User` e inclui um atributo `duration` para controlar a reserva em horas.

The conceptual model has the following restrictions:
- Restriction 1: O `email` do `User` deve ser único.
- Restriction 2: A `duration` de um `Rental` deve estar entre 1 e 24 horas, pois os courts estão disponíveis 24h.

### Physical Model
The physical model of the database is available in [this SQL script](https://github.com/isel-leic-ls/2425-2-LEIC41D-G14/blob/main/src/main/sql/createSchema.sql).

We highlight the following aspects of this model:
- Aspect 1: (detalhes do modelo físico)
- Aspect 2: (detalhes do modelo físico)

## Software Organization

### Open-API Specification
The Open-API specification for the project can be found [here](https://github.com/isel-leic-ls/2425-2-LEIC41D-G14/blob/main/docs/openapi.yaml).

In our Open-API specification, we highlight the following aspects:
- Uso de códigos de estado HTTP consistentes Todos os endpoints seguem um padrão de respostas HTTP bem definido (200 para sucesso, 400 para pedidos inválidos, 404 para não encontrado e 500 para erro do servidor).
- Todos os GETs de listagem suportam `limit` e `skip` para paginação.

### Request Details
-> A request is processed by the following components:
- Router (http_server): Define e direciona as requisições para os handlers apropriados.
- Web API Layer (http_webApi): Implementa os handlers para processar as requisições HTTP.
- Service Layer (http_services): Contém a lógica de negócio, como validação de parâmetros e interação com o repositório.
- Data Layer (http_data): Armazena e recupera dados da memória ou base de dados PostgreSQL.
- Logger (http_server.logRequest()): Regista os detalhes das requisições recebidas.

-> The relevant classes/functions used internally in a request include: (for example)
- ClubsWebApi.getClubs(request: Request) – Trata requisições GET /clubs e aplica paginação com limit e skip.
- ClubsWebApi.getClubById(request: Request) – Retorna um clube específico pelo seu cid.
- ClubsWebApi.createClubs(request: Request) – Cria um novo clube a partir de um JSON enviado no body e requer autenticação via Authorization header.
- ClubsServices.sGetClubs(limit: Int, skip: Int) – Obtém uma lista de clubes.
- ClubsServices.sGetClubsById(cid: Int) – Retorna os detalhes de um clube específico.
- ClubsServices.sCreateClubs(name: String, token: String) – Cria um novo clube.

-> Request parameters are validated in the following places: (for example)
- Query parameters (limit, skip) são validados no ClubsWebApi.getClubs() – Valores inválidos lançam InvalidInput.
- Path parameter (cid) é validado no ClubsWebApi.getClubById() – Caso o cid não exista, lança NotFound.
- Request body (ClubInput) é validado no ClubsWebApi.createClubs() – Se o JSON estiver incorreto, é lançado InvalidInput.
- Token de autenticação (Authorization header) é validado no ClubsServices.sCreateClubs() – Se for inválido, a criação do clube falha.

### Connection Management
Connections are created using:
- Method 1: (detalhes do método de criação)

Connections are disposed of in:
- Method 2: (detalhes do método de descarte)

Transaction scopes are used as follows:
- Scope 1: (detalhes do escopo)

### Data Access
The following classes were created to help with data access:
- Class 1: (detalhes da classe)
- Function 1: (detalhes da função)

Some non-trivial SQL statements include:
- SQL Query 1: (detalhes da consulta)
- SQL Query 2: (detalhes da consulta)


### Error Handling/Processing
Errors are handled in the following way:
- Invalid Input (400 Bad Request) Ocorre quando os parâmetros da requisição são inválidos, como valores mal formatados (limit, skip, cid) ou corpo do JSON mal estruturado. Handling: A exceção InvalidInput é capturada e retorna uma resposta com o status 400 Bad Request e a mensagem de erro.
- Resource Not Found (404 Not Found) Ocorre quando o recurso solicitado não existe, como um clube com um cid inexistente. Handling: A exceção NotFound é capturada e retorna 404 Not Found com uma mensagem.
- Unauthorized Access (401 Unauthorized) Ocorre quando a criação de um clube é feita sem um token de autenticação válido. Handling: A validação falha dentro de ClubsServices.sCreateClubs() e uma resposta 401 Unauthorized pode ser retornada.
- Internal Server Error (500 Internal Server Error) Erros inesperados que não são capturados pelos handlers específicos. Handling: Qualquer exceção inesperada é capturada no bloco catch e retorna 500 Internal Server Error com uma mensagem genérica.


## Critical Evaluation

- Functionality not completed:
  - Feature 1: (detalhes)
  - Feature 2: (detalhes)

- Identified defects:
  - Defect 1: (detalhes)
  - Defect 2: (detalhes)

- Improvements to be made in the next phase:
  - Improvement 1: (detalhes)
  - Improvement 2: (detalhes)


