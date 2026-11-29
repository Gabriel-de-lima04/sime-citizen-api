# SIME-Citizen API

> Global Solution 2026.2 · **CitizenTech** · Microservice and Web Engineering & IT Services · FIAP 3SIR

| | |
|---|---|
| **API no Azure** | `https://sime-citizen-api-99659.azurewebsites.net` *(ajuste após o deploy)* |
| **Swagger** | `https://sime-citizen-api-99659.azurewebsites.net/swagger-ui/index.html` |
| **Docker Hub** | `https://hub.docker.com/r/SEU_USUARIO/sime-citizen-api` |
| **Imagem** | `SEU_USUARIO/sime-citizen-api:latest` (também `:v1` e `:sha-xxxxxxx`) |
| **Workflow** | `.github/workflows/docker-publish.yml` (aba **Actions** do repositório) |

## Integrantes

| Nome | RM |
|---|---|
| Gabriel de Lima | 99659 |
| Felipe Gasparetto Ohara Sato | 554315 |
| Arthur Queiroz Nascimento | 555205 |

---

## 1. Objetivo da solução

Em dias de chuva forte, alagamentos, deslizamentos e quedas de árvore chegam à população tarde demais. O **SIME-Citizen** é um microsserviço que:

1. cadastra **regiões** da cidade com seu nível de risco;
2. cadastra **cidadãos** moradores dessas regiões, que optam por receber alertas;
3. registra **eventos urbanos** (ocorrências) reportados pelos cidadãos, com tipo, gravidade e geolocalização;
4. emite **alertas urbanos** à população a partir desses eventos.

### Regras de negócio (camada Service)

- Não pode haver duas regiões com o mesmo nome na mesma cidade, nem dois cidadãos com o mesmo e-mail → `409`.
- Uma região com cidadãos ou eventos vinculados não pode ser excluída, e um evento com alertas também não → `409`.
- Um evento não pode ser criado já `RESOLVIDO`, e um evento `RESOLVIDO` não pode ser reaberto → `400`.
- **Ao resolver um evento, todos os seus alertas são desativados automaticamente.**
- Não se emite alerta para evento resolvido. Um alerta `EMERGENCIA` exige evento com gravidade ≥ 4, e a expiração precisa ser posterior à emissão → `400`.
- Ao excluir um cidadão, os eventos que ele reportou continuam no histórico, só ficam sem reportante.

## 2. Arquitetura

```
Controller  →  Service  →  Repository  →  SQL Server
   ↑  ↓           ↑ ↓
Request DTO   ModelMapper   Entity
Response DTO
```

```
src/main/java/br/com/fiap/simecitizen
├── controller/   # 1 controller por entidade, rotas /api/v1/... (nunca acessa Repository)
├── service/      # regras de negócio e intermediação
├── repository/   # Spring Data JPA → SQL Server
├── entity/       # Regiao, Cidadao, EventoUrbano, AlertaUrbano
├── dto/request/  # entrada validada com Bean Validation
├── dto/response/ # saída (nunca expõe a entidade)
├── config/       # ModelMapper e OpenAPI
├── exception/    # exceções de negócio + GlobalExceptionHandler
└── enums/
```

### Modelo de dados

| Tabela | Atributos (* = obrigatório) | Relacionamento |
|---|---|---|
| `regioes` | id, nome\*, cidade\*, uf\*, nivel_risco\*, populacao_estimada, area_km2, data_cadastro\* | 1:N cidadaos, 1:N eventos_urbanos |
| `cidadaos` | id, nome\*, email\* (único), telefone, data_nascimento, recebe_alertas\*, data_cadastro\*, id_regiao\* | N:1 regioes, 1:N eventos (reportante) |
| `eventos_urbanos` | id, tipo\*, descricao\*, gravidade\* (1-5), status\*, latitude, longitude, data_ocorrencia\*, id_regiao\*, id_cidadao_reportante | N:1 regioes, N:1 cidadaos, 1:N alertas |
| `alertas_urbanos` | id, titulo\*, mensagem\*, nivel\*, data_emissao\*, data_expiracao, ativo\*, id_evento\* | N:1 eventos_urbanos |

O script de referência com DDL e dados de exemplo está em [`database/script-sqlserver.sql`](database/script-sqlserver.sql).

## 3. Endpoints (v1)

A rota `/` redireciona para o **Swagger UI**.

| Recurso | Base |
|---|---|
| Regiões | `/api/v1/regioes` |
| Cidadãos | `/api/v1/cidadaos` |
| Eventos urbanos | `/api/v1/eventos-urbanos` (filtros opcionais `?regiaoId=` e `?status=`) |
| Alertas urbanos | `/api/v1/alertas-urbanos` (filtro opcional `?ativos=true`) |

Cada recurso tem `POST /`, `GET /`, `GET /{id}`, `PUT /{id}` e `DELETE /{id}`.

| Situação | Status |
|---|---|
| Criação | `201 Created` + header `Location` |
| Consulta / atualização | `200 OK` |
| Exclusão | `204 No Content` |
| Dados inválidos, JSON mal formado, enum ou id inválido, regra de negócio | `400 Bad Request` |
| Recurso inexistente | `404 Not Found` |
| Duplicidade ou exclusão com vínculos | `409 Conflict` |
| Falha inesperada | `500` com mensagem genérica, sem stack trace |

Exemplo de erro padronizado:

```json
{
  "timestamp": "2026-11-29T18:10:00",
  "status": 400,
  "erro": "Bad Request",
  "mensagem": "Dados inválidos na requisição",
  "caminho": "/api/v1/regioes",
  "campos": [
    { "campo": "nome", "mensagem": "nome é obrigatório" },
    { "campo": "uf", "mensagem": "uf deve ter exatamente 2 letras" }
  ]
}
```

## 4. Como executar

### 4.1 Tudo com Docker Compose (SQL Server + API), o jeito mais fácil

```bash
cp .env.example .env          # defina MSSQL_SA_PASSWORD
docker compose up -d --build
# Swagger: http://localhost:8080
```

O compose sobe o SQL Server 2022, cria o banco `simecitizen` e inicia a API. As tabelas são criadas automaticamente pelo Hibernate (`ddl-auto=update`).

### 4.2 Spring Boot local (Maven) + SQL Server em container

```bash
# 1) SQL Server
docker run -d --name sime-sqlserver -e ACCEPT_EULA=Y -e MSSQL_SA_PASSWORD='TroqueEstaSenha@2026' \
  -p 1433:1433 mcr.microsoft.com/mssql/server:2022-latest
docker exec -it sime-sqlserver /opt/mssql-tools18/bin/sqlcmd -S localhost -U sa \
  -P 'TroqueEstaSenha@2026' -C -Q "CREATE DATABASE simecitizen"

# 2) API (Java 21 + Maven)
export DB_URL="jdbc:sqlserver://localhost:1433;databaseName=simecitizen;encrypt=true;trustServerCertificate=true"
export DB_USERNAME=sa
export DB_PASSWORD='TroqueEstaSenha@2026'
mvn spring-boot:run
```

### Variáveis de ambiente

| Variável | Descrição |
|---|---|
| `DB_URL` | JDBC do SQL Server |
| `DB_USERNAME` / `DB_PASSWORD` | credenciais (nunca commitadas) |
| `PORT` | porta HTTP (padrão 8080) |
| `DDL_AUTO` | estratégia do Hibernate (padrão `update`) |

### Testes automatizados

```bash
mvn verify     # teste de integração (H2 em modo MSSQLServer) cobrindo CRUD e status HTTP
```

## 5. Docker Hub

```bash
docker pull SEU_USUARIO/sime-citizen-api:latest
docker run -p 8080:8080 \
  -e DB_URL="jdbc:sqlserver://HOST:1433;databaseName=simecitizen;encrypt=true;trustServerCertificate=true" \
  -e DB_USERNAME=sa -e DB_PASSWORD='***' \
  SEU_USUARIO/sime-citizen-api:latest
```

O `Dockerfile` é multi-stage: compila com Maven + JDK 21 e roda num JRE 21 Alpine, com usuário sem root e healthcheck.

## 6. Continuous Delivery (GitHub Actions)

O workflow `.github/workflows/docker-publish.yml` roda **a cada push na branch `main`**:

1. checkout e JDK 21;
2. `mvn verify`, que compila e roda os testes;
3. login no Docker Hub com secrets;
4. build da imagem e push com as tags `latest`, `v1` e `sha-<commit>`.

**Configuração (uma única vez):** em *Settings → Secrets and variables → Actions*, crie:

| Secret | Valor |
|---|---|
| `DOCKERHUB_USERNAME` | seu usuário do Docker Hub |
| `DOCKERHUB_TOKEN` | Access Token criado em hub.docker.com → Account settings → Personal access tokens (Read & Write) |

## 7. Azure

A aplicação roda no **Azure App Service for Containers (Linux)**, usando a imagem do Docker Hub, com banco **Azure SQL Database**. Tudo é criado pelo script:

```bash
az login
export DOCKERHUB_USER="SEU_USUARIO"
export SQL_ADMIN_PASSWORD='SenhaForte@2026'
bash azure/deploy-azure.sh
```

O script cria o resource group, o servidor e o banco Azure SQL, a regra de firewall para serviços Azure, o plano Linux B1 e o Web App, e configura `DB_URL`, `DB_USERNAME` e `DB_PASSWORD` como *App Settings*. As credenciais ficam só no Azure. O script também ativa o redeploy automático quando sai imagem nova no Docker Hub.

## 8. Como testar

**Swagger:** abra a URL da API (`/` redireciona) e use *Try it out*, nesta ordem: região → cidadão → evento → alerta.

**Script ponta a ponta** (CRUD, erros 400/404/409 e exclusões 204):

```bash
bash scripts/testar-api.sh                                              # local
bash scripts/testar-api.sh https://sime-citizen-api-99659.azurewebsites.net   # Azure
```

**cURL rápido:**

```bash
curl -i -X POST $URL/api/v1/regioes -H "Content-Type: application/json" \
  -d '{"nome":"Jardim Pantanal","cidade":"São Paulo","uf":"SP","nivelRisco":"ALTO"}'
curl -i $URL/api/v1/regioes
```

**Persistência:** reinicie o app (`az webapp restart ...`) e liste de novo, os dados continuam lá. Também dá para consultar direto no SQL Server (Azure Data Studio, SSMS ou *Query editor* do portal): `SELECT * FROM regioes;`.
