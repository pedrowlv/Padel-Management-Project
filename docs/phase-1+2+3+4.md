# ISEL Padel Management App hosted on Render

## Introduction
This document contains the relevant design and implementation aspects of LS project's phases.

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

- Aspect 1: Relacionamentos bem definidos com chaves estrangeiras

  O modelo define relações entre as tabelas através de foreign keys, garantindo integridade referencial.
  A tabela clubs referencia users através da coluna owner, associando cada clube a um user.
  A tabela courts referencia clubs para associar cada campo a um clube específico.
  A tabela rentals contém referências a users e courts, garantindo que cada reserva seja associada a um user e a um campo de ténis válido.

- Aspect 2: Restrições para garantir integridade dos dados

  Atributos como name, email e token na tabela users são NOT NULL, evitando registos incompletos.
  O campo email na tabela users tem a restrição UNIQUE, o que garante que não existem emails duplicados.
  O tipo de dados VARCHAR(10) para date e os inteiros para startTime e endTime garantem um formato adequado para as reservas.

## Software Organization

### Open-API Specification
The Open-API specification for the project can be found [here](https://github.com/isel-leic-ls/2425-2-LEIC41D-G14/blob/main/docs/openapi.yaml).

In our Open-API specification, we highlight the following aspects:
- Uso de códigos de estado HTTP consistentes Todos os endpoints seguem um padrão de respostas HTTP bem definido (200 para sucesso, 400 para pedidos inválidos, 404 para não encontrado e 500 para erro do servidor).
- Todos os GETs de listagem suportam `limit` e `skip` para paginação.

### Request Details
-> A request is processed by the following components:
- Router (Server): Define e direciona as requisições para os handlers apropriados.
- Web API Layer (webApi): Implementa os handlers para processar as requisições HTTP.
- Service Layer (services): Contém a lógica de negócio, como validação de parâmetros e interação com o repositório.
- Data Layer (data): Armazena e recupera dados da memória ou base de dados PostgreSQL.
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
- Leitura da variável de ambiente: A função connect() lê a variável de ambiente JDBC_DATABASE_URL, que contém a string de conexão do banco de dados.

Connections are disposed of in:
- O bloco use { } garante que a conexão fecha corretamente após o uso.

Transaction scopes are used as follows: (for example)
- Scope 1: Verificação do User
  - Recupera o user associado ao token de autenticação fornecido. - Se nenhum user for encontrado, a transação falha.
- Scope 2: Verificação da Disponibilidade do Court
  - Obtém os detalhes do court
  - Verifica se o horário solicitado está disponível.
  - Se o court já estiver reservado, a transação falha.
- Scope 3: Criação do aluguer
  - Insere a nova reserva na tabela `rentals`.
  - Se a inserção falhar, a transação é revertida.

### Data Access
The following classes were created to help with data access:

- **Classe 1: ClubsMem**  
  Esta classe fornece um armazenamento em memória para a gestão de clubes. Implementa a interface `ClubsData`, que recupera e cria clubes. Os clubes são armazenados numa lista mutável e são identificados por um `cid` único. A classe é útil para testes ou cenários onde o armazenamento persistente de dados não é necessário.  

   **Métodos**:  
  - `getClubs(limit: Int, skip: Int)`: Recupera uma lista de clubes com paginação baseada nos parâmetros `limit` e `skip`.  
  - `getClubById(cid: Int)`: Recupera um clube pelo seu identificador único (`cid`). Se o clube não for encontrado, é lançada uma exceção `NotFound`.  
  - `createClubs(name: String, token: String)`: Cria um novo clube com o nome fornecido e o token de autenticação, gerando um `cid` único. O clube é adicionado à lista em memória e retornado.
  - `searchClubsByName(name: String, limit: Int, skip: Int)`: Filtra os clube pelo nome.

- **Classe 2: ClubsPostGres**  
  Esta classe fornece um armazenamento baseado em PostgreSQL para a gestão de clubes. Implementa a interface `ClubsData`, com métodos para recuperar e criar clubes a partir de um banco de dados PostgreSQL. A classe conecta ao banco de dados usando JDBC e executa consultas SQL para interagir com a tabela `clubs`.  

  **Métodos**:  
  - `getClubs(limit: Int, skip: Int)`: Recupera uma lista de clubes do banco de dados PostgreSQL com paginação baseada nos parâmetros `limit` e `skip`.  
  - `getClubById(cid: Int)`: Recupera um clube do banco de dados PostgreSQL pelo seu `cid`. Se o clube for encontrado, os detalhes são retornados como um objeto `Club`. Se nenhum clube for encontrado, é lançada uma exceção `NotFound`.  
  - `createClubs(name: String, token: String)`: Insere um novo clube na tabela `clubs` com o nome fornecido e um token de autenticação. Após a inserção, o clube recém-criado é retornado. Se a criação falhar, uma exceção `InvalidInput` é lançada.
  - `searchClubsByName(name: String, limit: Int, skip: Int)`: Recupera clubes com o nome (parcial) dado.

- **Classe 3: CourtsMem**  
  Esta classe fornece um armazenamento em memória para a gestão de campos (courts). Implementa a interface `CourtsData`, com métodos para recuperar e criar campos. Os campos são armazenados numa lista mutável e são identificados por um `crid` único.  

   **Métodos**:  
  - `getCourtById(crid: Int)`: Recupera um campo pelo seu identificador único (`crid`). Se o campo não for encontrado, é lançada uma exceção `NotFound`.  
  - `getCourtsByClub(cid: Int, limit: Int, skip: Int)`: Recupera uma lista de campos pertencentes a um clube específico, aplicando paginação.  
  - `createCourt(input: CourtInput, token: String)`: Cria um novo campo com base nos dados fornecidos pelo `CourtInput` e um token de autenticação.

- **Classe 4: CourtsPostGres**  
  Esta classe fornece um armazenamento baseado em PostgreSQL para a gestão de campos (courts). Implementa a interface `CourtsData`, com métodos para recuperar e criar campos a partir de um banco de dados PostgreSQL.  

   **Métodos**:  
  - `getCourtById(crid: Int)`: Recupera um campo do banco de dados PostgreSQL pelo seu `crid`. Se o campo for encontrado, os detalhes são retornados como um objeto `Court`. Se nenhum campo for encontrado, é lançada uma         exceção `NotFound`.  
  - `getCourtsByClub(cid: Int, limit: Int, skip: Int)`: Recupera uma lista de campos pertencentes a um clube específico no banco de dados PostgreSQL, aplicando paginação.  
  - `createCourt(input: CourtInput, token: String)`: Insere um novo campo na tabela `courts` com os dados fornecidos pelo `CourtInput` e um token de autenticação. Após a inserção, o campo recém-criado é retornado.

- **Classe 5: RentalsMem**  
  Esta classe fornece um armazenamento em memória para a gestão de alugueres. Implementa a interface `RentalsData`, com métodos para recuperar e criar alugueres.  

  **Métodos**:
  -  `isCourtAvailable(crid: Int, date: String, startTime: Int, endTime: Int, excludeRid: Int? = null `: Verifica se o campo está disponível no dia e horas escolhidas.
  - `getRentalDetails(rid: Int)`: Recupera os detalhes de um aluguer pelo seu identificador único (`rid`).  
  - `createRental(input: RentalInput, token: String)`: Cria um novo aluguer com base nos dados fornecidos pelo `RentalInput` e um token de autenticação.  
  - `getRentalsList(date: String, crid: Int, cid: Int, limit: Int, skip: Int)`: Recupera uma lista de alugueres para um campo (`crid`) num clube (`cid`) numa data específica, aplicando paginação.  
  - `getUserRentals(uid: Int, limit: Int, skip: Int)`: Recupera a lista de alugueres de um user específico (`uid`), aplicando paginação.  
  - `getAvailableHours(cid: Int, crid: Int, date: String)`: Obtém a lista de horários disponíveis para aluguer de um campo (`crid`) num clube (`cid`) numa data específica.
  - `deleteRental(rid: Int, token: String)`: Apaga um aluguer pelo seu identificador único (`rid`).
  - `updateRental(rid: Int, newDate: String, newStart: Int, newEnd: Int, token: String)`: Atualiza os dados de um aluguer existente identificado por rid, atribuindo-lhe uma nova data (newDate) e novo intervalo horário (newStart a newEnd). Requer um token de autenticação para garantir que o utilizador tem permissão para realizar a operação.

- **Classe 6: RentalsPostGres**  
  Esta classe fornece um armazenamento baseado em PostgreSQL para a gestão de alugueres.  

  **Métodos**:  
  - `getRentalDetails(rid: Int)`: Recupera os detalhes de um aluguer do banco de dados PostgreSQL pelo seu `rid`.  
  - `createRental(input: RentalInput, token: String)`: Insere um novo aluguer na tabela `rentals` com os dados fornecidos pelo `RentalInput` e um token de autenticação. Após a inserção, o aluguer recém-criado é retornado.
  - `getRentalsList(date: String, crid: Int, cid: Int, limit: Int, skip: Int)`: Recupera uma lista de alugueres de um campo (`crid`) num clube (`cid`) numa data específica, aplicando paginação.  
  - `getUserRentals(uid: Int, limit: Int, skip: Int)`: Recupera a lista de alugueres de um user específico (`uid`), aplicando paginação.  
  - `getAvailableHours(cid: Int, crid: Int, date: String)`: Obtém a lista de horários disponíveis para aluguer de um campo (`crid`) num clube (`cid`) numa data específica.
  - `deleteRental (rid: Int, token: String)`: Remove um aluguer da base de dados identificado por rid, após verificar que o token do utilizador associado corresponde ao fornecido.
  - `updateRental(rid: Int, newDate: String, newStart: Int, newEnd: Int, token: String)`: Atualiza um aluguer existente com uma nova data e intervalo horário.

- **Classe 7: UsersMem**  
  Esta classe fornece um armazenamento em memória para a gestão de users.  

  **Métodos**:  
  - `getUsers(uid: Int)`: Recupera um user pelo seu identificador único (`uid`).  
  - `createUser(name: String, email: Email, password: String)`: Cria um novo user com o nome, o e-mail e a palavra-passe fornecidos. Gera um uid sequencial e um token aleatório. A palavra-passe é guardada após ser encriptada com BCrypt. Lança exceção se já existir um utilizador com o mesmo nome ou e-mail.
  - `matchUser(name: String, password: String)`: Procura um utilizador pelo nome e verifica se a palavra-passe corresponde à armazenada (encriptada). Lança exceção se não existir correspondência.

- **Classe 8: UsersPostGres**  
  Esta classe fornece um armazenamento baseado em PostgreSQL para a gestão de users.  

  **Métodos**:  
  - `getUsers(uid: Int)`: Recupera um user do banco de dados PostgreSQL pelo seu `uid`.  
  - `createUser(name: String, email: Email, password: String)`: Insere um novo user na tabela `users` com o nome, email, token e palavra-passe (encriptatada com `BCrypt`). Valida se o nome ou email já existem
  - `matchUser(name: String, password: String)`: Procura um utilizador pelo nome na base de dados e verifica se a palavra-passe fornecida corresponde à versão encriptada. Lança exceção se não houver correspondência.


Some non-trivial SQL statements include:

- SQL Query 1: Obter detalhes de um aluguer por ID
  
  Esta consulta junta várias tabelas (`rentals`, `users`, `courts` e `clubs`) para recuperar os detalhes completos de um aluguer específico.  
  ```sql
  SELECT r.rid, r.date, r.starttime, r.endtime,
         u.uid, u.name AS user_name, u.email, u.token,
         cr.crid, cr.name AS court_name,
         c.cid, c.name AS club_name
  FROM rentals r
  JOIN users u ON r.user_id = u.uid
  JOIN courts cr ON r.court_id = cr.crid
  JOIN clubs c ON cr.club = c.cid
  WHERE r.rid = ?;
  ```
  
  Explicação:

  Retorna informações sobre um aluguer (rental), incluindo o nome do usuário, detalhes do campo e do clube.
  Faz JOIN entre rentals, users, courts e clubs para consolidar os dados.
  O WHERE r.rid = ? filtra o resultado para um aluguer específico.
  
- SQL Query 2: Criar um novo aluguer garantindo que o horário está disponível.
  
  Antes de inserir um novo aluguer, esta query verifica se já existe um aluguer sobrepondo o mesmo horário no mesmo campo.
  ```sql
  SELECT 1 FROM rentals
  WHERE court_id = ? 
  AND date = ? 
  AND (starttime < ? AND endtime > ?);
  ```
  
  Explicação:

  Verifica se há conflitos de horário para um campo (court_id) numa data específica.
  Garante que o starttime e endtime do novo aluguer não se sobrepõem a um já existente.
  Se a consulta retornar algum resultado, significa que há conflito e a reserva deve ser rejeitada.
  
- SQL Query 3: Obter horários disponíveis para aluguer de um campo

  Retorna os horários livres de um campo (court_id) num clube (cid) para um dia específico.
  ```sql
  SELECT r.starttime, r.endtime
  FROM rentals r
  JOIN courts cr ON r.court_id = cr.crid
  JOIN clubs c ON cr.club = c.cid
  WHERE c.cid = ? AND cr.crid = ? AND r.date = ?;
  ```
  
  Explicação:

  Retorna todos os horários já reservados num campo para um determinado dia.
  Os horários disponíveis podem ser calculados subtraindo os horários já ocupados do intervalo de funcionamento do campo.

- SQL Query 4: Obter todos os clubes com paginação

  Retorna uma lista de clubes aplicando um limite e um deslocamento (offset).
  ```sql
  SELECT c.cid, c.name, u.uid, u.name AS owner_name, u.email
  FROM clubs c
  JOIN users u ON c.owner = u.uid
  LIMIT ? OFFSET ?;
  ```
  
  Explicação:

  Retorna informações sobre os clubes e seus donos (owner).
  Aplica paginação usando LIMIT e OFFSET.

- SQL Query 5: Apagar um aluguer se o token corresponder

  Antes de apagar um aluguer, verifica se o token do utilizador autenticado corresponde ao dono da reserva, só depois faz DELETE.
  ```sql
  SELECT u.token
  FROM rentals r
  JOIN users u ON r.user_id = u.uid
  WHERE r.rid = ?;
  ```
  
  Explicação:

  Esta verificação impede que um utilizador apague alugueres de outros.

- SQL Query 6: Atualizar um aluguer garantindo disponibilidade e autorização

  Verificar existência e permissões:
  ```sql
  SELECT r.court_id, u.token
  FROM rentals r
  JOIN users u ON r.user_id = u.uid
  WHERE r.rid = ?;
  ```
  
  Explicação:

  Garante que o utilizador autenticado tem permissão para fazer alterações.

  Verificar conflitos de horário:
  ```sql
  SELECT 1 FROM rentals
  WHERE court_id = ? AND date = ?
  AND (starttime < ? AND endtime > ?)
  AND rid != ?;
  ```
  
  Explicação:

  Garante que não há sobreposição de horários com outros alugueres no mesmo campo (court_id). Exclui o próprio aluguer da verificação com rid != ?.

  Atualizar o aluguer:
  ```sql
  UPDATE rentals
  SET date = ?, starttime = ?, endtime = ?
  WHERE rid = ?;
  ```
  
  Explicação:

  Atualiza a data e os horários do aluguer com o novo intervalo fornecido.

  Reobter os detalhes completos do aluguer atualizado:
  ```sql
  SELECT r.rid, r.date, r.starttime, r.endtime,
         u.uid, u.name AS user_name, u.email, u.token,
         cr.crid, cr.name AS court_name,
         c.cid, c.name AS clube_name
  FROM rentals r
  JOIN users u ON r.user_id = u.uid
  JOIN courts cr ON r.court_id = cr.crid
  JOIN clubs c ON cr.club = c.cid
  WHERE r.rid = ?;
  ```
  
  Explicação:

  Depois de atualizar, recupera os dados completos do aluguer, incluindo as informações do utilizador, campo e clube associados, para devolver ao cliente a versão atualizada.

### Error Handling/Processing
Errors are handled in the following way:
- Invalid Input (400 Bad Request) Ocorre quando os parâmetros da requisição são inválidos, como valores mal formatados (limit, skip, cid) ou corpo do JSON mal estruturado. Handling: A exceção InvalidInput é capturada e retorna uma resposta com o status 400 Bad Request e a mensagem de erro.
- Resource Not Found (404 Not Found) Ocorre quando o recurso solicitado não existe, como um clube com um cid inexistente. Handling: A exceção NotFound é capturada e retorna 404 Not Found com uma mensagem.
- Unauthorized Access (401 Unauthorized) Ocorre quando a criação de um clube é feita sem um token de autenticação válido. Handling: A validação falha dentro de ClubsServices.sCreateClubs() e uma resposta 401 Unauthorized pode ser retornada.
- Internal Server Error (500 Internal Server Error) Erros inesperados que não são capturados pelos handlers específicos. Handling: Qualquer exceção inesperada é capturada no bloco catch e retorna 500 Internal Server Error com uma mensagem genérica.

# Organização das Views

Cada um dos ficheiros trata da visualização (views) de um tipo de entidade diferente no sistema de gestão de clubes de padel.

## Resumo geral

| Ficheiro       | Funções Principais                     | O que fazem                          | Elementos Relacionados           |
|----------------|-----------------------------------------|--------------------------------------|----------------------------------|
| `clubViews.js` | `viewClubs`, `viewClubById`, `viewClubsByName`   | Lista clubes, mostra detalhes de um clube, cria clubes | Clubes (`clubs`) e Donos (`users`) |
| `courtViews.js`| `viewClubCourts`, `viewCourtDetails`    | Lista campos, mostra detalhes de um campo, cria alugueres (escolhendo o dia e hora), ver uma lista de alugueres nesse court, ver os horários disponíveis, cria campos | Campos (`courts`), Clubes (`clubs`) e Alugueres (`rentals`)|
| `rentalViews.js`| `viewCourtRentals`, `viewRentalDetails`, `viewUserRentals`, `viewAvailableHours`  | Lista alugueres, mostra detalhes de aluguer. mostra alugueres do utilizador, mostra os horários disponíveis, edita ou apaga alugueres existentes | Alugueres (`rentals`), Campos (`courts`), Utilizadores (`users`) |
| `homeViews.js` | `viewHome`                             | Mostra a página inicial, ver os clubes disponíveis, pesquisar pelo nome do clube (incluíndo pesquisas parciais do nome)             | Página inicial (`home`) e Clubes (`clubs`)           |
| `errorViews.js`| `viewError`                            | Mostra uma mensagem de erro          | Página de erro(`error`)                    |
| `userViews.js`| `viewUser`, `viewCreateUser`                            | Mostra o ID e nome do utilizador, confirma criação do utilizador após signup          | Utilizadores (`users`) e Alugueres (`rentals`)                   |
| `loginViews.js`| `viewLogin`, `viewSignup`, `viewAfterLogin`                            | Mostra o formulário de login, registo e ecrã de login bem-sucedido          | Sessão (`sessionStorage`), Utilizadores (`users`)                   |

---

# Explicação detalhada de cada ficheiro

## 1. `clubViews.js`

### `viewClubs(clubs, mainContent, limit, skip)`
- Lista todos os clubes recebidos.
- Cada clube é um link que leva para os detalhes desse clube.
- Botões "Next" e "Previous" mudam a lista com base na paginação.
- Permite criar novos clubes apenas com novos nomes

### `viewClubById(club, mainContent)`
- Mostra detalhes de um clube:
  - ID do clube
  - Dono do clube (com link para o utilizador)
  - Botão para ver os campos (View Courts) do clube
  - Botão para voltar à lista de clubes

**Conexões importantes:**
- Liga clubes a utilizadores (proprietário).
- Liga clubes aos seus campos.

### `viewClubsByName(clubs, mainContent, name)`
- Mostra detalhes de um clube:
  - ID do clube
  - Dono do clube (com link para o utilizador)
  - Botão para ver os campos (View Courts) do clube
  - Botão para voltar à lista de clubes

**Conexões importantes:**
- Liga clubes a utilizadores (proprietário).
- Liga clubes aos seus campos.
- Liga a home e à pesquisa pelo nome (parcial) do clube.

---

## 2. `courtViews.js`

### `viewClubCourts(courts, mainContent, cid)`
- Lista todos os campos de um clube.
- Botões "Next" e "Previous" mudam a lista com base na paginação.
- Cada campo é um link para os detalhes desse campo.
- Permite criar novos campos com nomes diferentes caso sejam do mesmo clube ou com o mesmo novo caso seja de um clube diferente.

### `viewCourtDetails(court, mainContent)`
- Mostra detalhes de um campo:
  - ID do campo
  - Nome
  - Link para o clube a que pertence
  - Botão para ver alugueres desse campo
  - Botão para ver os horários disponíveis
  - Botão para criar alugueres

**Conexões importantes:**
- Liga campos ao clube a que pertencem.
- Liga campos aos seus alugueres.
- Liga a home e à pesquisa pelo nome (parcial) do clube.

---

## 3. `rentalViews.js`

### `viewCourtRentals(rentals, mainContent, crid, cid)`
- Lista todos os alugueres de um certo campo.
- Cria uma nova reserva

### `viewRentalDetails(rental, mainContent)`
- Mostra detalhes de um aluguer:
  - Utilizador
  - Campo
  - Data, hora de início e fim
- Permite editar e apagar alugueres existentes com botões

### `viewUserRentals(rentals, mainContent, uid)`
- Lista todos os alugueres de um certo utilizador.

### `viewAvailableHours(availableHours, mainContent, crid, cid)`
- Lista os horários disponíveis para aluguer de um court.

**Conexões importantes:**
- Liga alugueres a utilizadores e campos.
- Liga alugueres aos clubes via campos.
- Liga a home e à pesquisa pelo nome (parcial) do clube.

---

## 4. `homeViews.js`

### `viewHome(mainContent)`
- Mostra a página inicial:
  - Título
  - Logo
  - Autores
  - Versão do projeto
  - Lista de clubes com botão
  - Pesquisa pelo nome do clube (incluíndo pesquisa parcial do nome)

**Conexões importantes:**
- Liga a página inicial aos campos.

---

## 5. `errorViews.js`

### `viewError(mainContent, error)`
- Mostra uma mensagem de erro com o `error.message`.

**Conexões importantes:**
- Usado por todos os outros views caso ocorra um erro a carregar dados.
- Liga a home e à pesquisa pelo nome (parcial) do clube.


---

## 6. `userViews.js`

### `viewUser(user, mainContent)`
- Mostra os detalhes de um utilizador:
  - ID do utilizador
  - Nome
  - Botão para ver todos os alugueres feitos por este utilizador 

### `viewCreateUser(mainContent, user)`
- Mostra uma mensagem de sucesso após o registo de um novo utilizador.
- Exibe o nome do utilizador com um ícone de sucesso.

**Conexões importantes:**
- Liga utilizadores aos alugueres.
- Está ligado ao processo de registo (signup).
- Mostra feedback visual após criação de conta.

---

# Como estão interligadas

Clicando num clube, campo, etc, o sistema:

1. Carrega a informação correspondente.
2. Chama a view certa para desenhar.
3. As views têm links (`<a>`, botões, etc.) com `href` especiais como `#clubs/123`, `#courts/456`, etc.
4. O router lê esses `href`.
5. Chama os handlers corretos (ex: `clubsHandler`, `courtsHandler`).
6. O handler vai buscar dados ao servidor/repositório.
7. Chama a função da view correspondente.
8. A view desenha no `mainContent`.
9. Se houver erro → `viewError` é chamado.

---

## 7. `loginViews.js`

### `viewLogin(mainContent)`
- Mostra o formulário de login com:
  - Campo de username
  - Campo de password
  - Botão de login
  - Link para "Sign up"
- Valida se os campos estão preenchidos.
- Guarda os dados no `sessionStorage`.

**Conexões importantes:**
- Início de sessão para aceder ao sistema.
- Liga ao ecrã `viewAfterLogin` e ao `Sign up`.

### `viewSignUp(mainContent)`
- Mostra o formulário de registo com:
  - Username, Email, Password e Confirm Password
- Valida campos e verifica se as passwords coincidem.
- Guarda os dados no `sessionStorage`.

**Conexões importantes:**
- Liga ao processo de criação de utilizadores.
- Ligação com `users`.

### `viewAfterLogin(mainContent, username)`
- Mostra um ecrã de sucesso após o login:
  - Mensagem de boas-vindas com o nome do utilizador
  - Ícone de sucesso
  - Botão de login

**Conexões importantes:**
- Depende da informação guardada na sessão.
- Confirma o login antes de prosseguir para outras página.
  
---

# Como estão interligadas

Clicando num clube, campo, etc, o sistema:

1. Carrega a informação correspondente.
2. Chama a view certa para desenhar.
3. As views têm links (`<a>`, botões, etc.) com `href` especiais como `#clubs/123`, `#courts/456`, etc.
4. O router lê esses `href`.
5. Chama os handlers corretos (ex: `clubsHandler`, `courtsHandler`).
6. O handler vai buscar dados ao servidor/repositório.
7. Chama a função da view correspondente.
8. A view desenha no `mainContent`.
9. Se houver erro → `viewError` é chamado.

---

## Critical Evaluation

- Functionality not completed:
  

- Identified defects:
   

- Improvements to be made in the next phase:
