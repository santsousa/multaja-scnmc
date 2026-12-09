# 🏢 MultaJá — SCNMC 3.0 (Microsserviços + Spring Cloud + Docker Compose + Web & Mobile)

Protótipo completo do **Sistema de Controle de Notificações e Multas de Condomínio (SCNMC 3.0 / MultaJá)** construído com **Java 17**, **Spring Boot 3**, **Spring Cloud (API Gateway, Netflix Eureka, OpenFeign e Resilience4j Circuit Breaker)**, **PostgreSQL 16**, **JWT**, **Upload binário de anexos**, **Docker Compose** e clientes independentes para **Administrador** e **Proprietário** nas versões **Web** e **Mobile (React Native / Expo)**.

---

## 🏗️ Arquitetura e Isolamento (8 Containers Docker)

Ao executar `docker compose up --build -d`, são criados **8 containers isolados** na rede virtual privada `multaja-net`:

```text
  [ Admin Web (:3001) ]     [ Proprietário Web (:3002) ]
  [ Admin Mobile (Expo) ]   [ Proprietário Mobile (Expo) ]
              └──────────────┬──────────────┘
                             ▼ (Porta Única :8080)
                  ┌────────────────────┐      ┌─────────────────────┐
                  │    api-gateway     │◄────►│    eureka-server    │
                  │ (JWT + RBAC + CORS)│      │ (Service Discovery) │
                  └────┬──────────┬────┘      └─────────────────────┘
          lb://        │          │        lb://
                       ▼          ▼
   ┌───────────────────────┐   OpenFeign +    ┌──────────────────────┐
   │ identidade-unidades   │◄──CircuitBreaker─│   notificacoes-api   │
   │        -api           │  (Resilience4j)  │ (Multas + Upload)    │
   └───────────┬───────────┘                  └──────────┬───────────┘
               ▼                                         ▼
   ┌───────────────────────┐                  ┌──────────────────────┐
   │    identidade-db      │                  │   notificacoes-db    │
   │    (PostgreSQL 16)    │                  │   + volume uploads   │
   └───────────────────────┘                  └──────────────────────┘
```

### Pilares Arquiteturais Implementados
1. **API Gateway (`:8080` — Spring Cloud Gateway):** porta única de entrada para Web, Mobile e Postman, com validação central de **JWT**, **RBAC na borda** (`/api/admin/**` vs `/api/proprietario/**`) e cabeçalho de rastreabilidade `X-Gateway-Handled`.
2. **Service Discovery (`:8761` — Netflix Eureka Server):** registro dinâmico e descoberta via nome lógico (`lb://identidade-unidades-api`, `lb://notificacoes-api`) sem URLs fixas.
3. **Resiliência (`OpenFeign` + `Resilience4j` Circuit Breaker):** `notificacoes-api` consulta `identidade-unidades-api` via `@FeignClient` protegido por `@CircuitBreaker` com fallback gracioso (`503 Service Unavailable`).
4. **Upload Binário Real de Anexos:** suporte a múltiplos arquivos (`JPG`, `PNG`, `MP4`, `PDF`) persistidos no volume Docker `uploads_data:/app/uploads` (`POST /api/anexos/upload` e `GET /api/anexos/arquivo/{nome}`).
5. **Banco exclusivo por microsserviço (*Database-per-Service*)** e **aplicativos independentes** (Admin e Proprietário em containers Web e projetos Mobile separados).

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
   npm.cmd install
   npx.cmd expo start
   ```
3. **App Mobile do Proprietário** (em outro terminal):
   ```bash
   cd proprietario-mobile
   npm.cmd install
   npx.cmd expo start
   ```

---

## 🧪 Roteiro de Demonstração ao Vivo

1. **Service Discovery (Eureka):** abra http://localhost:8761 e mostre `API-GATEWAY`, `IDENTIDADE-UNIDADES-API` e `NOTIFICACOES-API` registrados com status `UP`.
2. **Fluxo Completo + Upload Real de Anexos:**
   * No **Admin (`:3001`)**, crie uma notificação para **Bloco A - Ap 101** anexando uma foto ou PDF real.
   * No **Proprietário (`:3002` — João)**, clique no anexo para abri-lo e envie uma **Contestação** anexando um comprovante.
   * No **Admin (`:3001`)**, julgue a contestação (Aceitar ou Rejeitar com justificativa).
3. **Isolamento de Dados e Gateway RBAC (`403 Forbidden`):**
   * No **Proprietário (`:3002`)**, clique em **🔒 Testar Isolamento (Outra Unidade)** e **🔒 Testar Rota Admin (Gateway RBAC)**.
4. **Isolamento de Falhas + Circuit Breaker (Resilience4j):**
   ```bash
   docker stop multaja-identidade-api
   ```
   * Tente criar uma nova notificação em `notificacoes-api`: o **Circuit Breaker (Resilience4j)** aciona o fallback automaticamente retornando **`503 Service Unavailable`** com mensagem clara, sem travar ou derrubar `notificacoes-api`!
   * Religie o serviço:
   ```bash
   docker start multaja-identidade-api
   ```
5. **Resetar o ambiente (apagar bancos e uploads):**
   ```bash
   docker compose down -v --remove-orphans
   ```
