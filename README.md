# API Biblioteca

API REST para cadastro e consulta de livros e leitores, além do gerenciamento de empréstimos e devoluções. O projeto usa Java 21 e Spring Boot.

## Integrante

- Samuel Ribeiro Nascimento Araujo

Nome identificado no histórico de commits do repositório.

## Requisitos

- JDK 21
- Maven (opcional: o repositório inclui Maven Wrapper)

## Como executar

Na raiz do projeto:

```powershell
.\mvnw.cmd spring-boot:run
```

Ou, com Maven instalado:

```bash
mvn spring-boot:run
```

A API ficará disponível em `http://localhost:8080`. Para executar os testes:

```powershell
.\mvnw.cmd test
```

Os repositórios são **em memória**: os dados são perdidos quando a aplicação para. No primeiro início, se os repositórios de livros e leitores estiverem vazios, a aplicação carrega livros, leitores e empréstimos demonstrativos. Isso inclui um empréstimo atrasado e um livro sem exemplares disponíveis, úteis para experimentar as regras de negócio. Os dados não são carregados no perfil `test`.

Uma collection do Postman está em [`postman/biblioteca.postman_collection.json`](postman/biblioteca.postman_collection.json). Importe-a no Postman e execute as requisições na ordem apresentada. Ela usa `http://localhost:8080` como URL padrão e pressupõe a carga demonstrativa inicial para alguns cenários de erro.

## Endpoints

Todos os recursos e corpos usam JSON. Os enums são enviados em maiúsculas.

### Livros

| Método | Endpoint | Descrição | Resposta de sucesso |
|---|---|---|---|
| `GET` | `/livros` | Lista livros; filtros opcionais `autor` (contém, sem diferenciar maiúsculas/minúsculas) e `disponivel` (`true`/`false). | `200` |
| `GET` | `/livros/{id}` | Consulta um livro e sua quantidade disponível. | `200` |
| `POST` | `/livros` | Cadastra um livro. | `201` |
| `PUT` | `/livros/{id}` | Substitui os dados do livro. | `200` |
| `DELETE` | `/livros/{id}` | Remove um livro sem empréstimos ativos. | `204` |

Corpo de criação/atualização:

```json
{
  "titulo": "Clean Code",
  "autor": "Robert C. Martin",
  "isbn": "9780132350884",
  "anoPublicacao": 2008,
  "quantidadeTotal": 2
}
```

Título e autor são obrigatórios (máximo de 150 e 100 caracteres, respectivamente); ISBN deve conter exatamente 13 dígitos; ano deve ser pelo menos 1450; quantidade total deve ser maior que zero. A resposta inclui `quantidadeDisponivel`.

### Leitores

| Método | Endpoint | Descrição | Resposta de sucesso |
|---|---|---|---|
| `GET` | `/leitores` | Lista leitores; filtros opcionais `nome` (contém, sem diferenciar maiúsculas/minúsculas) e `tipo` (`ALUNO` ou `PROFESSOR`). | `200` |
| `GET` | `/leitores/{id}` | Consulta um leitor. | `200` |
| `POST` | `/leitores` | Cadastra um leitor. | `201` |
| `PUT` | `/leitores/{id}` | Atualiza os dados do leitor. | `200` |
| `DELETE` | `/leitores/{id}` | Remove um leitor sem empréstimos ativos. | `204` |

Corpo de criação/atualização:

```json
{
  "nome": "Maria Souza",
  "email": "maria.souza@exemplo.com",
  "tipo": "ALUNO"
}
```

Nome, e-mail válido e tipo são obrigatórios. `tipo` aceita `ALUNO` ou `PROFESSOR`; e-mails não podem ser repetidos.

### Empréstimos

| Método | Endpoint | Descrição | Resposta de sucesso |
|---|---|---|---|
| `GET` | `/emprestimos` | Lista empréstimos; filtros opcionais `leitorId` e `ativos` (`true` para ativos, `false` para devolvidos). | `200` |
| `GET` | `/emprestimos/{id}` | Consulta um empréstimo. | `200` |
| `POST` | `/emprestimos` | Cria um empréstimo. | `201` |
| `POST` | `/emprestimos/{id}/devolucao` | Registra a devolução e calcula eventual multa. | `200` |
| `GET` | `/emprestimos/atrasados` | Lista empréstimos ativos cuja data prevista já passou. | `200` |

Corpo para criar empréstimo:

```json
{
  "leitorId": 1,
  "livroId": 1
}
```

Os dois IDs são obrigatórios e positivos. A resposta do empréstimo traz datas, estado (`ATIVO` ou `DEVOLVIDO`) e multa.

## Erros

- `400 Bad Request`: corpo inválido, violação de validação ou parâmetro com formato/valor inválido.
- `404 Not Found`: livro, leitor ou empréstimo não encontrado.
- `409 Conflict`: regra de negócio impede a operação, por exemplo ISBN/e-mail duplicado, falta de exemplares, limite de empréstimos atingido, leitor com atraso ou tentativa de devolver novamente.

As respostas são baseadas em `ProblemDetail`. Erros de validação incluem ainda a propriedade `erros`, com os campos inválidos e suas mensagens.

## Principais decisões de projeto

- **Separação em camadas:** controllers expõem os endpoints, services implementam regras de negócio e repositories isolam o acesso aos dados; records separados representam requests e responses.
- **Persistência em memória:** repositories usam coleções concorrentes, sem banco de dados ou configuração externa. É simples para demonstração e testes, mas não persiste dados após reiniciar.
- **Política de empréstimo por tipo:** estratégias distintas para alunos e professores carregam limite, prazo e multa diária configurados em `application.yaml`.
- **Regras de empréstimo:** não permite empréstimo sem exemplar disponível, com atraso ativo do leitor ou acima do limite da categoria. Devoluções após o prazo calculam multa por dia de atraso.
- **Tratamento centralizado de erros:** `@RestControllerAdvice` converte falhas de validação, recursos inexistentes e conflitos de negócio em respostas HTTP apropriadas.
- **Data/hora injetável:** a lógica de datas usa `Clock`, facilitando controle e previsibilidade nos testes.
