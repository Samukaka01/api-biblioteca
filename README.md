# API Biblioteca

API REST para cadastro de autores, categorias, livros e leitores, gestão de empréstimos e devoluções e consulta de relatórios.

Desenvolvida com Java 21, Spring Boot 4 e Spring Data JPA.

## Integrante

- Samuel Ribeiro Nascimento Araujo

## Tecnologias

- Java 21
- Spring Boot 4.1.2
- Spring Web e Bean Validation
- Spring Data JPA / Hibernate
- H2 Database
- Flyway
- Maven Wrapper
- Lombok

## Requisitos

- JDK 21
- Maven opcional (o projeto inclui `mvnw.cmd`)

## Executar

Na raiz do projeto:

```powershell
.\mvnw.cmd spring-boot:run
```

Com Maven instalado:

```bash
mvn spring-boot:run
```

A API fica disponível em `http://localhost:8080`.

O console H2 fica disponível em `http://localhost:8080/h2-console`. A configuração padrão usa:

- JDBC URL: `jdbc:h2:file:./data/biblioteca`
- Usuário: `sa`
- Senha: vazia

Os dados ficam persistidos no banco H2 em `data/biblioteca.mv.db`. Flyway cria e evolui o esquema pelas migrations em `src/main/resources/db/migration`.

## Banco e dados iniciais

Na primeira execução, as migrations carregam dados demonstrativos:

- 3 categorias
- 4 autores
- 6 livros
- 4 leitores
- empréstimos demonstrativos, incluindo um ativo atrasado e um devolvido

Os dados iniciais são executados pelo Flyway e permanecem em `data/biblioteca.mv.db` após reinícios.

## Testes

```powershell
.\mvnw.cmd test
```

## Collection do Postman

Importe [`postman/biblioteca.postman_collection.json`](postman/biblioteca.postman_collection.json).

A collection usa `http://localhost:8080` por meio da variável `baseUrl` e contém exemplos de sucesso e erro para todos os recursos da API.

## Convenções da API

- Todos os recursos usam JSON.
- Enumerações de leitor e empréstimo são enviadas em maiúsculas: `ALUNO`, `PROFESSOR`, `ATIVO` e `DEVOLVIDO`.
- As consultas paginadas retornam o formato `PagedModel` do Spring.
- Os parâmetros comuns de paginação são `page`, `size` e `sort`.
- O tamanho padrão é 10 itens e o máximo configurado é 100 por página.
- Respostas de erro usam `ProblemDetail`.
- Erros de validação incluem a propriedade `erros`, contendo os campos inválidos.

## Endpoints

### Autores

| Método | Endpoint | Descrição | Sucesso |
|---|---|---|---|
| `GET` | `/autores` | Lista autores paginados; filtro opcional `nome` | `200` |
| `POST` | `/autores` | Cadastra um autor | `201` |

Exemplo:

```json
{
  "nome": "Martin Fowler",
  "nacionalidade": "Estados Unidos"
}
```

`nome` é obrigatório e tem máximo de 100 caracteres. `nacionalidade` tem máximo de 60 caracteres.

### Categorias

| Método | Endpoint | Descrição | Sucesso |
|---|---|---|---|
| `GET` | `/categorias` | Lista categorias paginadas | `200` |
| `POST` | `/categorias` | Cadastra uma categoria | `201` |
| `DELETE` | `/categorias/{id}` | Remove uma categoria sem livros vinculados | `204` |

Exemplo:

```json
{
  "nome": "Java",
  "descricao": "Livros sobre Java e ecossistema JVM"
}
```

`nome` é obrigatório e único sem diferenciar maiúsculas/minúsculas, com máximo de 60 caracteres. `descricao` tem máximo de 255 caracteres.

### Livros

| Método | Endpoint | Descrição | Sucesso |
|---|---|---|---|
| `GET` | `/livros` | Lista livros paginados | `200` |
| `GET` | `/livros/{id}` | Consulta um livro | `200` |
| `POST` | `/livros` | Cadastra um livro | `201` |
| `PUT` | `/livros/{id}` | Atualiza um livro | `200` |
| `DELETE` | `/livros/{id}` | Remove um livro sem empréstimos ativos | `204` |

Filtros de `GET /livros`:

| Parâmetro | Tipo | Descrição |
|---|---|---|
| `titulo` | `String` | Contém o texto informado, sem diferenciar maiúsculas/minúsculas |
| `autor` | `String` | Contém o nome do autor |
| `categoriaId` | `Long` | Filtra pela categoria |
| `disponivel` | `Boolean` | `true` para exemplares disponíveis; `false` para quantidade disponível zero |
| `page` | `int` | Número da página |
| `size` | `int` | Itens por página |
| `sort` | `String` | Campo e direção, por exemplo `titulo,asc` |

Exemplo:

```json
{
  "titulo": "Effective Java",
  "isbn": "9780134685991",
  "anoPublicacao": 2018,
  "quantidadeTotal": 3,
  "categoriaId": 1,
  "autoresIds": [1]
}
```

- `titulo`: obrigatório, máximo de 200 caracteres.
- `isbn`: obrigatório, exatamente 13 dígitos numéricos e único.
- `anoPublicacao`: obrigatório e maior ou igual a 1450.
- `quantidadeTotal`: obrigatório e maior que zero.
- `categoriaId`: categoria existente.
- `autoresIds`: conjunto não vazio de IDs existentes de autores.

A resposta contém `quantidadeDisponivel`, além da categoria e dos nomes dos autores.

### Leitores

| Método | Endpoint | Descrição | Sucesso |
|---|---|---|---|
| `GET` | `/leitores` | Lista leitores paginados | `200` |
| `GET` | `/leitores/{id}` | Consulta um leitor | `200` |
| `POST` | `/leitores` | Cadastra um leitor | `201` |
| `PUT` | `/leitores/{id}` | Atualiza um leitor | `200` |
| `DELETE` | `/leitores/{id}` | Remove um leitor sem empréstimos ativos | `204` |

Filtros de `GET /leitores`: `nome` contém o texto informado e `tipo` aceita `ALUNO` ou `PROFESSOR`.

Exemplo:

```json
{
  "nome": "Maria Souza",
  "email": "maria.souza@email.com",
  "tipo": "ALUNO",
  "endereco": {
    "logradouro": "Rua das Flores, 120",
    "cidade": "Santa Teresa",
    "uf": "ES",
    "cep": "29650000"
  }
}
```

- `nome`: obrigatório, máximo de 100 caracteres.
- `email`: obrigatório, válido, máximo de 150 caracteres e único sem diferenciar maiúsculas/minúsculas.
- `tipo`: obrigatório (`ALUNO` ou `PROFESSOR`).
- `endereco`: obrigatório; UF com exatamente duas letras e CEP com exatamente oito dígitos.

### Empréstimos

| Método | Endpoint | Descrição | Sucesso |
|---|---|---|---|
| `GET` | `/emprestimos` | Lista empréstimos paginados | `200` |
| `GET` | `/emprestimos/{id}` | Consulta um empréstimo | `200` |
| `POST` | `/emprestimos` | Cria um empréstimo | `201` |
| `POST` | `/emprestimos/{id}/devolucao` | Registra a devolução | `200` |
| `GET` | `/emprestimos/atrasados` | Lista empréstimos ativos vencidos | `200` |

Filtros de `GET /emprestimos`: `leitorId` e `status` (`ATIVO` ou `DEVOLVIDO`).

Exemplo para criar:

```json
{
  "leitorId": 1,
  "livroId": 1
}
```

As políticas configuradas em `application.yaml` são:

| Tipo | Limite ativo | Prazo | Multa por dia |
|---|---:|---:|---:|
| `ALUNO` | 3 empréstimos | 7 dias | R$ 1,00 |
| `PROFESSOR` | 5 empréstimos | 14 dias | R$ 0,50 |

Na criação, são validados:

- existência do leitor e do livro;
- disponibilidade de exemplares;
- ausência de empréstimos ativos vencidos;
- limite de empréstimos ativos por tipo.

Na devolução, a multa é calculada apenas quando a data de devolução ocorre após a data prevista. Dias de atraso são multiplicados pela multa diária da política do leitor.

### Relatórios

| Método | Endpoint | Descrição | Sucesso |
|---|---|---|---|
| `GET` | `/relatorios/livros-mais-emprestados?limite=5` | Ranking de livros por quantidade de empréstimos | `200` |

O limite é inteiro. Valores menores que 1 são ajustados para 1 e valores maiores que 100 são ajustados para 100.

## Códigos de erro

| Código | Situação |
|---|---|
| `400` | JSON/campos inválidos, enum inválido ou parâmetro com tipo inválido |
| `404` | Recurso não encontrado |
| `409` | Conflito de regra de negócio, integridade ou concorrência otimista |
| `500` | Erro interno inesperado |

Exemplos de conflito:

- nome de categoria ou e-mail duplicado;
- ISBN duplicado;
- categoria com livros vinculados;
- livro ou leitor com empréstimos ativos;
- quantidade total menor que os exemplares emprestados;
- livro sem exemplares disponíveis;
- leitor com atraso;
- limite ativo excedido;
- devolução repetida.

## Principais decisões

- Persistência real em H2 com Flyway, não armazenamento em memória.
- Separação em controllers, services, repositories, DTOs e models.
- Paginação e filtros server-side.
- Lock otimista na entidade `LivroModel`.
- Estratégia de política de empréstimo por tipo de leitor.
- Data/hora injetável por meio de `Clock`.
- Tratamento centralizado de exceções com `ProblemDetail`.
