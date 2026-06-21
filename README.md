# Projeto de Autenticação por Código — Entrega 4

Sistema de autenticação via código enviado por e-mail, composto por três serviços independentes: **User Service** (Spring Boot), **Email Service** (Spring Boot) e **Frontend** (Node.js/Express).

---

## Arquitetura

```
┌─────────────────┐       HTTP        ┌──────────────────────┐
│   Navegador     │ ◄───────────────► │  Frontend (Node.js)  │
│  localhost:3000 │                   │     porta 3000       │
└─────────────────┘                   └──────────┬───────────┘
                                                 │ HTTP (proxy)
                                    ┌────────────▼──────────────┐
                                    │   User Service (Java)     │
                                    │   Spring Boot / porta 8081│
                                    └────────────┬──────────────┘
                                                 │ RabbitMQ (CloudAMQP)
                                    ┌────────────▼─────────────┐
                                    │  Email Service (Java)    │
                                    │  Spring Boot / porta 8082│
                                    └──────────────────────────┘
```

**Fluxo completo:**
1. Usuário informa e-mail → Frontend chama `/auth/request-code` → User Service gera código e publica na fila RabbitMQ.
2. Email Service consome a fila e envia o código para o e-mail real via Gmail SMTP.
3. Usuário digita o código → Frontend chama `/auth/verify-code` → User Service valida e retorna JWT.
4. Frontend armazena o JWT no `sessionStorage` e redireciona para `/register`.
5. Usuário preenche nome e cargo → JWT é enviado no header `Authorization` para `/users/update-profile`.
6. No dashboard, o token protege chamadas a `/users/test/customer` e `/users/me`.

---

## Pré-requisitos

| Ferramenta | Versão mínima | Para quê |
|-----------|--------------|---------|
| JDK | 17+ | Compilar e rodar User Service e Email Service |
| Maven | 3.8+ | Build dos projetos Java (ou use o `mvnw` incluso) |
| Node.js | 18+ | Rodar o Frontend |
| MySQL | 8+ | Bancos de dados `ms_user` e `ms_email` |
| Conta CloudAMQP | — | Broker RabbitMQ gratuito |
| Conta Gmail | — | Envio de e-mails (precisa de App Password) |

---

## Configuração

### 1. Bancos de dados MySQL

```sql
CREATE DATABASE ms_user
CREATE DATABASE ms_email
```

### 2. User Service — `user/src/main/resources/application.properties`

```properties
server.port=8081

spring.datasource.url=jdbc:mysql://localhost:3306/ms_user?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
spring.datasource.username=root
spring.datasource.password=SUA_SENHA_MYSQL

spring.jpa.hibernate.ddl-auto=update

spring.rabbitmq.addresses=amqps://USUARIO:SENHA@HOST/VHOST   # URI do CloudAMQP
broker.queue.email.name=default.email

api.security.token.secret=sua-chave-jwt-secreta-aqui
```

### 3. Email Service — `email/src/main/resources/application.properties`

```properties
server.port=8082

spring.datasource.url=jdbc:mysql://localhost:3306/ms_email?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
spring.datasource.username=root
spring.datasource.password=SUA_SENHA_MYSQL

spring.jpa.hibernate.ddl-auto=update

spring.rabbitmq.addresses=amqps://USUARIO:SENHA@HOST/VHOST   # mesma URI do CloudAMQP
broker.queue.email.name=default.email

spring.mail.host=smtp.gmail.com
spring.mail.port=587
spring.mail.username=seu-email@gmail.com
spring.mail.password=sua-app-password-gmail    # App Password de 16 dígitos
spring.mail.properties.mail.smtp.auth=true
spring.mail.properties.mail.smtp.starttls.enable=true
```

> **Como gerar App Password do Gmail:** Minha Conta Google → Segurança → Verificação em duas etapas → Senhas de app → Selecione "Outro" → copie os 16 dígitos.

### 4. Frontend — sem configuração extra

As URLs do User Service já estão configuradas no `server.js` como `http://localhost:8081`.

---

## Executando os serviços

### Manualmente (três terminais)

**Terminal 1 — User Service:**
```bash
cd user
mvn spring-boot:run
```

**Terminal 2 — Email Service:**
```bash
cd email
mvn spring-boot:run
```

**Terminal 3 — Frontend:**
```bash
cd frontend
npm install
node server.js
```

### Com script de inicialização

**Windows (PowerShell):**
```powershell
.\iniciar.ps1
```

---

## Fluxo de uso

1. Abra `http://localhost:3000`
2. Digite seu e-mail → clique em **Enviar código**
3. Verifique a caixa de entrada e insira o código de 6 dígitos
4. Preencha seu **nome** e escolha o **cargo** (Customer ou Administrador)
5. No dashboard:
   - **Testar endpoint protegido** → chama `GET /users/test/customer` via proxy
   - **Meu perfil** → exibe nome, e-mail e cargo do usuário autenticado
   - **Sair** → limpa o token e volta para a tela inicial

---

## Endpoints da API (User Service — porta 8081)

| Método | Rota | Auth | Descrição |
|--------|------|------|-----------|
| POST | `/auth/request-code` | ❌ | Solicita código por e-mail |
| POST | `/auth/verify-code` | ❌ | Valida código e retorna JWT |
| POST | `/users/update-profile` | ✅ JWT | Atualiza nome e cargo |
| GET | `/users/me` | ✅ JWT | Retorna perfil do usuário |
| GET | `/users/test/customer` | ✅ ROLE_CUSTOMER | Endpoint protegido |
| GET | `/users/test/admin` | ✅ ROLE_ADMIN | Endpoint protegido |

---

## .gitignore

Veja o arquivo `.gitignore` na raiz do repositório — ele ignora `target/`, `node_modules/`, `*.class` e arquivos sensíveis.