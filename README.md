# 🏢 MultaJá — SCNMC 3.0 (Microsserviços + Spring Cloud + Docker Compose + Web & Mobile)

Protótipo completo do **Sistema de Controle de Notificações e Multas de Condomínio (SCNMC 3.0 / MultaJá)** construído com **Java 17**, **Spring Boot 3**, **Spring Cloud (API Gateway, Netflix Eureka, OpenFeign e Resilience4j Circuit Breaker)**, **PostgreSQL 16**, **JWT**, **Upload binário de anexos**, **Docker Compose** e clientes independentes para **Administrador** e **Proprietário** nas versões **Web** e **Mobile (React Native / Expo)**.

---

## 🏗️ Arquitetura Docker e Comunicação (8 Containers)

![Arquitetura Docker e Comunicação — MultaJá (SCNMC 3.0)](docs/arquitetura-docker-multaja.jpg)

### Pilares Arquiteturais Implementados
1. **API Gateway (`:8080` — Spring Cloud Gateway):** porta única de entrada para Web, Mobile e Postman, com validação central de **JWT**, **RBAC na borda** (`/api/admin/**` vs `/api/proprietario/**`) e cabeçalho de rastreabilidade `X-Gateway-Handled`.
2. **Service Discovery (`:8761` — Netflix Eureka Server):** registro dinâmico e descoberta via nome lógico (`lb://identidade-unidades-api`, `lb://notificacoes-api`) sem URLs fixas.
3. **Resiliência (`OpenFeign` + `Resilience4j` Circuit Breaker):** `notificacoes-api` consulta `identidade-unidades-api` via `@FeignClient` protegido por `@CircuitBreaker` com fallback gracioso (`503 Service Unavailable`).
4. **Upload Binário Real de Anexos:** suporte a múltiplos arquivos (`JPG`, `PNG`, `MP4`, `PDF`) persistidos no volume Docker `uploads_data:/app/uploads` (`POST /api/anexos/upload` e `GET /api/anexos/arquivo/{nome}`).
5. **Banco exclusivo por microsserviço (*Database-per-Service*)** e **aplicativos independentes** (Admin e Proprietário em containers Web e projetos Mobile separados).

---

## 📁 Estrutura Completa do Projeto

```text
multaja-scnmc/
├── docker-compose.yml              # Orquestração dos 8 containers, rede multaja-net e volumes
├── .env.example                    # Modelo de variáveis de ambiente (PostgreSQL e JWT_SECRET)
├── .gitignore                      # Ignora .env, target/, node_modules/ e arquivos locais
├── postman_multaja_collection.json # Coleção Postman pronta (via API Gateway :8080)
├── docs/
│   └── arquitetura-docker-multaja.jpg # Diagrama visual da arquitetura e comunicação
│
├── eureka-server/                  # [Spring Cloud] Service Discovery (porta 8761)
│   ├── Dockerfile                  # Build multi-stage Maven + Temurin JRE 17 Alpine
│   ├── pom.xml
│   └── src/main/
│       ├── java/.../EurekaServerApplication.java
│       └── resources/application.properties
│
├── api-gateway/                    # [Spring Cloud] Porta única de entrada (porta 8080)
│   ├── Dockerfile
│   ├── pom.xml
│   └── src/main/
│       ├── java/.../gateway/
│       │   ├── ApiGatewayApplication.java # Health check do Gateway
│       │   └── JwtGatewayFilter.java      # Filtro global: valida JWT e RBAC na borda (401/403)
│       └── resources/application.yml      # Rotas lb:// via Eureka e configuração de CORS
│
├── identidade-unidades-api/        # [Microsserviço 1] Auth JWT, Usuários, Unidades e Titularidades
│   ├── Dockerfile
│   ├── pom.xml
│   └── src/main/java/br/edu/ufpi/multaja/identidade/
│       ├── IdentidadeApplication.java
│       ├── config/                 # CorsConfig e DataSeeder (seed de Admin, João, Maria e Unidades)
│       ├── controller/             # AuthController (/api/auth/login) e UnidadeController (/api/unidades)
│       ├── dto/                    # AuthDtos (records de entrada e saída)
│       ├── exception/              # GlobalExceptionHandler (respostas JSON padronizadas)
│       ├── model/                  # Entidades JPA: Usuario, Perfil, Unidade, Titularidade
│       ├── repository/             # Interfaces Spring Data JPA (banco identidade-db)
│       ├── security/               # JwtService (geração e validação de token HMAC-SHA256)
│       └── service/                # AuthUnidadeService (regras de login BCrypt e titularidade)
│
├── notificacoes-api/               # [Microsserviço 2] Infrações, Ocorrências, Contestações e Anexos
│   ├── Dockerfile
│   ├── pom.xml
│   └── src/main/java/br/edu/ufpi/multaja/notificacoes/
│       ├── NotificacoesApplication.java   # @EnableFeignClients
│       ├── client/                 # IdentidadeFeignClient (Eureka) + IdentidadeClient (Resilience4j Circuit Breaker)
│       ├── config/                 # CorsConfig e DataSeeder (tipos de infração e ocorrências iniciais)
│       ├── controller/             # AdminController, ProprietarioController, AnexoController (upload/download) e IntegracaoHealthController
│       ├── dto/                    # NotificacaoDtos (contratos REST e validações Bean Validation)
│       ├── exception/              # GlobalExceptionHandler
│       ├── model/                  # Entidades JPA: TipoInfracao, Ocorrencia, Contestacao, Anexo e Enums de status
│       ├── repository/             # Interfaces Spring Data JPA (banco notificacoes-db)
│       ├── security/               # JwtAuthHelper (validação de token e isolamento por perfil/unidade)
│       └── service/                # NotificacaoService (reincidência RF08, prazo 5 dias, julgamento e isolamento)
│
├── admin-web/                      # [Web 1] Portal independente do Administrador (Nginx — porta 3001)
│   ├── Dockerfile
│   └── index.html                  # Login Admin, CRUD de notificações com data/upload, detalhes com contestação, fila de análise e tipos
│
├── proprietario-web/               # [Web 2] Portal independente do Proprietário (Nginx — porta 3002)
│   ├── Dockerfile
│   └── index.html                  # Login Proprietário, histórico isolado, contestação com upload/edição/exclusão e botões de teste 403
│
├── admin-mobile/                   # [Mobile 1] App independente do Administrador (React Native / Expo)
│   ├── App.js
│   ├── app.json
│   ├── package.json
│   └── src/config.js               # Configura HOST_IP apontando para o API Gateway (:8080)
│
└── proprietario-mobile/            # [Mobile 2] App independente do Proprietário (React Native / Expo)
    ├── App.js
    ├── app.json
    ├── package.json
    └── src/config.js               # Configura HOST_IP apontando para o API Gateway (:8080)
```

### Resumo dos Containers e Portas

| Container | Tecnologia | Porta Host → Interna | Responsabilidade |
| :--- | :--- | :---: | :--- |
| `multaja-eureka-server` | Spring Cloud Eureka | `8761 → 8761` | Service Discovery (registro e heartbeat dos serviços) |
| `multaja-api-gateway` | Spring Cloud Gateway | `8080 → 8080` | Porta única, validação JWT/RBAC na borda e roteamento `lb://` |
| `multaja-identidade-api` | Java 17 + Spring Boot 3 | `8081 → 8080` | Autenticação (`BCrypt` + `JWT`), usuários, unidades e titularidades |
| `multaja-identidade-db` | PostgreSQL 16 | *Interna `:5432`* | Banco isolado do serviço de Identidade (`identidade_pgdata`) |
| `multaja-notificacoes-api` | Java 17 + Spring Boot 3 | `8082 → 8080` | Infrações, notificações, reincidência, contestações, upload e OpenFeign/Circuit Breaker |
| `multaja-notificacoes-db` | PostgreSQL 16 | *Interna `:5432`* | Banco isolado do serviço de Notificações (`notificacoes_pgdata`) |
| `multaja-admin-web` | Nginx Alpine | `3001 → 80` | Interface Web responsiva exclusiva do Administrador |
| `multaja-proprietario-web` | Nginx Alpine | `3002 → 80` | Interface Web responsiva exclusiva do Proprietário |

---

## 🔐 Credenciais Iniciais (Seed Automático)

| Perfil | E-mail | Senha | Unidades |
| :--- | :--- | :--- | :--- |
| **ADMIN** | `admin@multaja.com` | `admin123` | Todas (gestão geral) |
| **PROPRIETARIO** | `joao@multaja.com` | `123456` | Bloco A - Ap 101 e Bloco C - Ap 302 |
| **PROPRIETARIO** | `maria@multaja.com` | `123456` | Bloco B - Ap 204 |

---

## 🚀 Como Baixar e Testar do Zero (Qualquer Pessoa)

### Pré-requisitos
* **Docker Desktop** (com Docker Compose) instalado e em execução.
* *(Opcional, apenas para os apps Mobile nativos)* **Node.js (LTS)** + app **Expo Go** no celular (ou Emulador Android Studio).

### 1. Clonar o repositório
```bash
git clone https://github.com/santsousa/multaja-scnmc.git
cd multaja-scnmc
```

### 2. Subir todo o ecossistema com Docker Compose
```bash
docker compose up --build -d
```
*(Aguarde ~30–40s após o build para que ambos os microsserviços e o Gateway se registrem no Eureka Server).*

### 3. Acessar os Serviços e Portais Web (PC e Celular)
* **Portal do Administrador (Web):** http://localhost:3001
* **Portal do Proprietário (Web):** http://localhost:3002
* **Painel Service Discovery (Eureka):** http://localhost:8761
* **API Gateway (Porta Única):** http://localhost:8080
* **Swagger das APIs:** http://localhost:8081/swagger-ui.html e http://localhost:8082/swagger-ui.html
* **Postman:** importe `postman_multaja_collection.json`.

> **Para abrir no celular via navegador (sem instalar nada):** conecte o celular na mesma rede Wi-Fi do PC e acesse `http://<IP_DO_SEU_PC>:3001` (Admin) ou `http://<IP_DO_SEU_PC>:3002` (Proprietário).

---

## 📱 Como Executar os Apps Mobile Independentes (Expo)

1. Em `admin-mobile/src/config.js` e `proprietario-mobile/src/config.js`, ajuste `HOST_IP` (ambos já apontam para a porta única do **API Gateway `:8080`**):
   * **Emulador Android Studio:** `"10.0.2.2"` (padrão).
   * **Celular físico (Expo Go na mesma rede Wi-Fi):** IPv4 do seu PC (ex.: `"192.168.1.100"`).
2. **App Mobile do Administrador:**
   ```bash
   cd admin-mobile
   npm install
   npx expo start
   ```
3. **App Mobile do Proprietário** (em outro terminal):
   ```bash
   cd proprietario-mobile
   npm install
   npx expo start
   ```

---

## 🧪 Roteiro de Demonstração ao Vivo

1. **Service Discovery (Eureka):** abra http://localhost:8761 e mostre `API-GATEWAY`, `IDENTIDADE-UNIDADES-API` e `NOTIFICACOES-API` registrados com status `UP`.
2. **Fluxo Completo + Upload Real de Anexos:**
   * No **Admin (`:3001`)**, crie uma notificação escolhendo unidade, tipo, **data/hora da ocorrência** e anexando uma foto ou PDF real.
   * Clique em **Detalhes** na tabela do Admin para visualizar todos os dados completos da ocorrência e a contestação associada (texto, data de envio, status e anexos).
   * No **Proprietário (`:3002` — João)**, clique no anexo para abri-lo e envie uma **Contestação** dentro do prazo de 5 dias (com opção de editar/excluir enquanto `AGUARDANDO_ANALISE`).
   * No **Admin (`:3001`)**, abra a **Fila de Contestações** e julgue (Aceitar ou Rejeitar com justificativa obrigatória).
3. **Isolamento de Dados e Gateway RBAC (`403 Forbidden`):**
   * No **Proprietário (`:3002`)**, clique em **🔒 Testar Isolamento (Outra Unidade)** e **🔒 Testar Rota Admin (Gateway RBAC)**.
4. **Isolamento de Falhas + Circuit Breaker (Resilience4j) pela View:**
   * Com o Admin logado em `http://localhost:3001` na aba `+ Nova Notificação`, derrube apenas o serviço de identidade:
     ```bash
     docker stop multaja-identidade-api
     ```
   * Clique em **Atualizar** no topo (Identidade fica **OFF**, Gateway e Notificações continuam **UP**) e clique em **Salvar Notificação**: o **Circuit Breaker (Resilience4j)** aciona o fallback automaticamente exibindo o erro **`503 Service Unavailable`** sem derrubar `notificacoes-api`.
   * Religie o serviço:
     ```bash
     docker start multaja-identidade-api
     ```
5. **Resetar o ambiente (apagar bancos e uploads):**
   ```bash
   docker compose down -v --remove-orphans
   ```
