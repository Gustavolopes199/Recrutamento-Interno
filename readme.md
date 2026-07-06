# Recrutamento Interno

Aplicação web para recrutamento interno de colaboradores. Permite que colaboradores visualizem vagas e se candidatem, enquanto administradores gerenciam oportunidades, avaliam candidaturas e enviam feedbacks. Ambos recebem notificações dos eventos relevantes.

## Stack

| Camada | Tecnologia |
|---|---|
| Backend | Java 17, Spring Boot 3, Spring Security (JWT), Spring Data JPA |
| Banco | PostgreSQL 16 |
| Build | Maven |
| Testes | JUnit 5, Mockito, MockMvc, H2 (em memória), JaCoCo |
| Documentação da API | Springdoc OpenAPI (Swagger UI) |
| Infra | Docker + Docker Compose |
| Frontend | Angular 21 (standalone components, signals), SCSS, Nginx |

## Pré-requisitos

- [Docker Desktop](https://www.docker.com/products/docker-desktop/) instalado e em execução

> Não é necessário Java ou Maven instalados localmente se você rodar tudo via Docker. Para rodar os testes localmente, é necessário JDK 17.

## Como rodar

1. Descompacte o projeto (ou clone o repositório).

2. Na raiz do projeto, copie o arquivo de variáveis de ambiente:

```bash
cp .env.example .env
```

No Windows (PowerShell):

```powershell
Copy-Item .env.example .env
```

3. Suba a aplicação:

```bash
docker compose up --build
```

4. Acesse:

| Serviço | URL |
|---|---|
| Aplicação (frontend) | `http://localhost:4200` |
| API (backend) | `http://localhost:8080` |
| Swagger (documentação da API) | `http://localhost:8080/swagger-ui.html` |

Para derrubar a aplicação:

```bash
docker compose down
```

### Desenvolvimento local (sem Docker para o frontend)

Com Node.js 22+ instalado, na pasta `frontend`:

```bash
npm install
npm start
```

O dev server sobe em `http://localhost:4200` com proxy para a API em `http://localhost:8080` (configurado em `proxy.conf.json`) — suba o backend antes (via Docker ou IDE).

## Usuários de teste (seed)

Na primeira execução, o sistema cria automaticamente:

| Usuário | E-mail | Senha | Papel |
|---|---|---|---|
| Usuario Admin | admin@empresa.com | admin123 | ADMIN |
| João Silva | joao@empresa.com | colab123 | COLABORADOR |

Também são criadas 3 vagas de exemplo.

## Autenticação

Faça login para obter o token JWT:

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email": "admin@empresa.com", "password": "admin123"}'
```

Use o token retornado no header das demais requisições:

```
Authorization: Bearer <token>
```

## Endpoints

### Autenticação

| Método | Rota | Acesso | Descrição |
|---|---|---|---|
| POST | `/api/auth/login` | Público | Login (retorna token JWT) |

### Vagas

| Método | Rota | Acesso | Descrição |
|---|---|---|---|
| GET | `/api/vagas` | Autenticado | Lista vagas (filtro opcional `?status=ATIVA`) |
| GET | `/api/vagas/{id}` | Autenticado | Detalhe de uma vaga |
| POST | `/api/vagas` | ADMIN | Cadastra vaga |
| PUT | `/api/vagas/{id}` | ADMIN | Atualiza vaga |
| DELETE | `/api/vagas/{id}` | ADMIN | Exclui vaga (bloqueado se houver candidaturas) |

### Candidaturas

| Método | Rota | Acesso | Descrição |
|---|---|---|---|
| POST | `/api/candidaturas` | Autenticado | Candidata o usuário logado a uma vaga (notifica responsável e candidato) |
| GET | `/api/candidaturas/minhas` | Autenticado | Painel do candidato (status e feedback) |
| GET | `/api/candidaturas/vaga/{vagaId}` | ADMIN | Candidaturas de uma vaga (filtro opcional `?tempoMinimoMeses=12`) |
| PATCH | `/api/candidaturas/{id}/avaliar` | ADMIN | Avalia candidatura (status + feedback, notifica o candidato) |

### Notificações

| Método | Rota | Acesso | Descrição |
|---|---|---|---|
| GET | `/api/notificacoes` | Autenticado | Notificações do usuário logado |
| GET | `/api/notificacoes/nao-lidas/count` | Autenticado | Total de não lidas |
| PATCH | `/api/notificacoes/{id}/lida` | Autenticado | Marca notificação como lida |

## Regras de negócio principais

- Apenas vagas com status `ATIVA` aceitam candidaturas.
- Um usuário não pode se candidatar duas vezes à mesma vaga.
- Vagas com candidaturas não podem ser excluídas (altere o status para `FINALIZADA`).
- Toda candidatura notifica o responsável pela vaga e o candidato.
- Toda avaliação (aprovação/reprovação/análise) notifica o candidato com o feedback.
- Um usuário só pode ler/gerenciar as próprias notificações.

## Testes

Com JDK 17 instalado, na pasta `backend`:

```bash
./mvnw test
```

No Windows:

```powershell
.\mvnw.cmd test
```

Os testes usam H2 em memória — não é necessário PostgreSQL nem Docker. O relatório de cobertura (JaCoCo) é gerado em `backend/target/site/jacoco/index.html`.

## Funcionalidades do frontend

- **Login** com JWT (sessão persistida, expiração do token respeitada).
- **Vagas**: listagem com busca por texto e filtro por status; admin cria, edita e exclui.
- **Candidatura** em um clique, com indicação de vagas já candidatadas.
- **Painel do candidato**: acompanhamento de status e feedback das candidaturas.
- **Avaliação (admin)**: lista de candidatos por vaga com filtro por tempo de empresa, aprovação/reprovação com feedback.
- **Notificações**: badge com contador de não lidas na navbar (atualizado a cada 30s) e página para leitura.
- **Responsivo**: layout adaptado para dispositivos móveis.

## Estrutura do projeto

```
.
├── backend/
│   └── src/
│       ├── main/java/Rh/recrutamentointerno/
│       │   ├── config/          # Seed de dados (DataLoader)
│       │   ├── controller/      # Endpoints REST
│       │   ├── dto/             # Objetos de entrada/saída da API
│       │   ├── exception/       # Exceções e handler global de erros
│       │   ├── model/           # Entidades JPA e enums
│       │   ├── repository/      # Repositórios Spring Data
│       │   ├── security/        # JWT, filtro e configuração de segurança
│       │   └── services/        # Regras de negócio
│       └── test/                # Testes unitários e de camada web
├── frontend/
│   └── src/app/
│       ├── core/                # Modelos, AuthService, interceptor, guards e services de API
│       ├── layout/              # Shell (navbar + notificações)
│       └── pages/               # Login, vagas, candidaturas e notificações
├── docker-compose.yml
├── .env.example
└── readme.md
```

## Variáveis de ambiente

| Variável | Descrição | Padrão |
|---|---|---|
| `POSTGRES_DB` / `POSTGRES_USER` / `POSTGRES_PASSWORD` | Credenciais do banco | `recrutamento` / `app` / `app123` |
| `POSTGRES_PORT` | Porta exposta do PostgreSQL | `5432` |
| `BACKEND_PORT` | Porta exposta da API | `8080` |
| `FRONTEND_PORT` | Porta exposta do frontend | `4200` |
| `JWT_SECRET` | Segredo de assinatura do JWT (mín. 32 caracteres) | valor de desenvolvimento |
| `JWT_EXPIRATION` | Validade do token em ms | `86400000` (24h) |
| `CORS_ALLOWED_ORIGINS` | Origens permitidas (separadas por vírgula) | `http://localhost:4200` |
