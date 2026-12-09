# 🏢 MultaJá — SCNMC 3.0 (Microsserviços + Docker Compose + Web & Mobile)

Protótipo prático do **Sistema de Controle de Notificações e Multas de Condomínio (SCNMC 3.0 / MultaJá)** construído com **Java 17**, **Spring Boot 3**, **PostgreSQL 16**, **JWT**, **Docker Compose** e clientes independentes para **Administrador** e **Proprietário** nas versões **Web** e **Mobile (React Native / Expo)**.

---

## 🏗️ Arquitetura e Isolamento

Ao executar `docker compose up --build -d`, são criados **6 containers isolados** na rede virtual privada `multaja-net`:

```text
  [ Admin Web (:3001) ]     [ Proprietário Web (:3002) ]
  [ Admin Mobile (Expo) ]   [ Proprietário Mobile (Expo) ]
              │                          │
              ▼ (porta 8081)             ▼ (porta 8082)
   ┌───────────────────────┐   HTTP   ┌──────────────────────┐
   │ identidade-unidades   │◄─────────│   notificacoes-api   │
   │        -api           │  (DNS)   │ (Multas/Contestações)│
   └───────────┬───────────┘          └──────────┬───────────┘
               ▼                                 ▼
   ┌───────────────────────┐          ┌──────────────────────┐
   │    identidade-db      │          │   notificacoes-db    │
   │    (PostgreSQL 16)    │          │   (PostgreSQL 16)    │
   └───────────────────────┘          └──────────────────────┘
```

### Princípios de Isolamento Demonstrados
1. **Banco exclusivo por microsserviço (*Database-per-Service*):** `identidade-db` e `notificacoes-db` não são compartilhados e ficam trancados na rede interna `multaja-net`.
2. **Comunicação apenas via API REST:** ao registrar uma notificação, `notificacoes-api` chama `http://identidade-unidades-api:8080/api/internal/unidades/{id}` pelo DNS interno do Docker.
3. **Aplicativos independentes:** `admin-web` (`:3001`) e `proprietario-web` (`:3002`) rodam em containers separados, e `admin-mobile` / `proprietario-mobile` são projetos Expo independentes.
4. **Isolamento de segurança (RNF04 — JWT + RBAC):**
   * Proprietários só visualizam e contestam notificações das suas próprias unidades.
   * Tentativa de acesso a unidade de outro proprietário ou a rotas `/api/admin/**` retorna **`403 Forbidden`**.
   * Credenciais inválidas ou ausência de token retornam **`401 Unauthorized`**.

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

### 2. (Opcional) Configurar variáveis de ambiente
O `docker-compose.yml` já possui valores padrão prontos para teste local. Se desejar personalizar, copie o arquivo de exemplo:
```bash
cp .env.example .env
```

### 3. Subir todo o ecossistema com Docker Compose
```bash
docker compose up --build -d
```
*(Na primeira execução, o Docker baixa as imagens do PostgreSQL 16 / Nginx / Maven, compila os 2 microsserviços Java 17 e sobe os 6 containers na rede isolada `multaja-net`).*

Acompanhe os logs até ambos os serviços Spring Boot iniciarem (`Started IdentidadeApplication` e `Started NotificacoesApplication`):
```bash
docker compose logs -f
```

### 4. Acessar os Aplicativos Web (PC e Celular)
* **Portal do Administrador (Web):** http://localhost:3001
* **Portal do Proprietário (Web):** http://localhost:3002
* **Swagger Identidade (`:8081`):** http://localhost:8081/swagger-ui.html
* **Swagger Notificações (`:8082`):** http://localhost:8082/swagger-ui.html
* **Postman:** importe o arquivo `postman_multaja_collection.json` diretamente no Postman.

> **Para abrir no celular via navegador (sem instalar nada):** conecte o celular na mesma rede Wi-Fi do PC e acesse `http://<IP_DO_SEU_PC>:3001` (Admin) ou `http://<IP_DO_SEU_PC>:3002` (Proprietário).

---

## 📱 Como Executar os Apps Mobile Independentes (Expo)

1. Em `admin-mobile/src/config.js` e `proprietario-mobile/src/config.js`, ajuste `HOST_IP`:
   * **Emulador Android Studio:** `"10.0.2.2"` (já configurado por padrão).
   * **Celular físico (Expo Go na mesma rede Wi-Fi):** coloque o IPv4 do seu PC (ex.: `"192.168.1.100"`).
2. Para rodar o **App Mobile do Administrador**:
   ```bash
   cd admin-mobile
   npm.cmd install
   npx.cmd expo start
   ```
3. Para rodar o **App Mobile do Proprietário** (em outro terminal):
   ```bash
   cd proprietario-mobile
   npm.cmd install
   npx.cmd expo start
   ```

---

## 🧪 Roteiro de Demonstração ao Vivo (REST + Isolamento)

1. **Fluxo Completo (Web Admin ↔ Web Proprietário):**
   * Abra `http://localhost:3001` (Admin) e registre uma nova notificação para **Bloco A - Ap 101**.
   * Abra `http://localhost:3002` (Proprietário — João) e veja a notificação aparecer em tempo real; envie uma **Contestação**.
   * Volte ao Admin (`:3001`), abra **Fila de Contestações** e clique em **Aceitar** ou **Rejeitar** (com justificativa).
   * Atualize o portal do Proprietário (`:3002`) para ver o resultado e o parecer do síndico.
2. **Teste de Isolamento de Dados (RNF04):**
   * No portal do Proprietário (`:3002`), logado como **João**, clique nos botões **🔒 Testar Isolamento (Outra Unidade)** e **🔒 Testar Rota Admin** — ambos exibem o bloqueio **`HTTP 403 Forbidden`** vindo da API.
3. **Teste de Isolamento de Falhas (Docker):**
   * Derrube apenas o serviço de notificações:
     ```bash
     docker stop multaja-notificacoes-api
     ```
   * O serviço de **Identidade (`:8081`)** e o login continuam funcionando normalmente!
   * Agora derrube `multaja-identidade-api` com `multaja-notificacoes-api` ligado e tente criar uma nova notificação: a API responde graciosamente **`503 Service Unavailable`** informando indisponibilidade do serviço de identidade.
   * Religie os containers com:
     ```bash
     docker start multaja-notificacoes-api multaja-identidade-api
     ```
4. **Resetar o ambiente (apagar volumes e recriar seed):**
   ```bash
   docker compose down -v --remove-orphans
   ```
