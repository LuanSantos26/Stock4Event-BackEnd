# ⚙️ Stock4event — Back-end (API REST)

[![Java](https://img.shields.io/badge/Java-17-007396?style=for-the-badge&logo=openjdk&logoColor=white)](https://openjdk.org/)
[![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.4-6DB33F?style=for-the-badge&logo=spring-boot&logoColor=white)](https://spring.io/projects/spring-boot)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-316192?style=for-the-badge&logo=postgresql&logoColor=white)](https://www.postgresql.org/)

API do **Stock4event**, o aplicativo que liga distribuidoras de bebidas a quem compra para eventos (bares, barracas, quiosques e organizadores). Ela guarda os dados no PostgreSQL e aplica as regras de compra, logística, estoque, PDV, financeiro e relatórios.

O app que consome esta API fica no repositório **Stock4Event-FrontEnd**.

---

## 📚 Documentação

| Documento | O que tem |
| --- | --- |
| [Arquitetura](docs/arquitetura.md) | Camadas, segurança (JWT), dados iniciais e serviços externos |
| [API REST](docs/api.md) | Os 98 endpoints por recurso, autenticação, erros e exemplos |
| [Banco de dados](docs/banco-de-dados.md) | Diagrama entidade-relacionamento e dicionário das 20 tabelas |
| [Requisitos e regras de negócio](docs/requisitos-e-regras.md) | Requisitos funcionais e não funcionais, regras e etapas do pedido |

Com a API rodando, a documentação interativa (Swagger) fica em **http://localhost:8080/swagger**.

---

## 👥 Perfis

| Perfil | `empresas.tipo` | O que faz na API |
| --- | --- | --- |
| **Cliente** | `CLIENTE` | Compra no marketplace, acompanha e conclui a entrega, monta quiosques, vende pelo PDV, baixa relatório de compras |
| **Fornecedor** | `DISTRIBUIDOR` | Publica produtos, recebe pedidos, avança as etapas da entrega, cadastra caminhoneiros, baixa relatório de vendas |
| **Ambos** | `AMBOS` | Compra e vende com a mesma conta |

---

## 🚀 Funcionalidades

- **Autenticação:** cadastro de empresa e usuário, login com token JWT (24 horas) e senhas com hash BCrypt.
- **Marketplace:** distribuidoras, catálogo com preço por unidade e por palete fechado, fotos e código de barras.
- **Pedidos:** checkout com entrega ou retirada; um pedido por distribuidora; etapas avançadas pelo fornecedor e conclusão feita só pelo cliente.
- **Estoque e PDV:** estoque creditado ao concluir a compra, quiosques com estoque próprio e venda no PDV com troco e comprovante.
- **Financeiro:** resumo, gráficos mensais (vendas, compras, lucro × compras) e movimento de estoque do dia.
- **Relatórios:** vendas (fornecedor) ou compras (cliente) por dia, mês ou ano.
- **Notificações:** o fornecedor recebe só avisos de pedidos; o cliente, de compras, promoções e ofertas.
- **Logística:** caminhoneiros, entregas vinculadas e previsão de chegada.
- **Pagamentos:** dados bancários e chave PIX de recebimento, cartões mascarados, chaves PIX e formas de pagamento salvas.
- **Fotos:** upload de foto de produto (JPEG, PNG ou WebP até 10 MB) com verificação do conteúdo do arquivo.

---

## 🛠️ Tecnologias

| Item | Versão / biblioteca |
| --- | --- |
| Linguagem | Java 17 |
| Framework | Spring Boot 3.4 (Web, Data JPA, Validation) |
| Banco | PostgreSQL (16 na imagem Docker) |
| Segurança | JJWT 0.12 e Spring Security Crypto (BCrypt) |
| Documentação | springdoc-openapi 2.8 (Swagger) |
| Build | Maven (wrapper `mvnw`) |
| Utilitários | Lombok |
| Testes | JUnit 5 e Spring Test |

---

## 📁 Estrutura

```text
stock4event-backend
├── src/main/java/com/stock4event/backend
│   ├── config/       # Filtro JWT, CORS e arquivos estáticos, runners de dados iniciais
│   ├── controller/   # 24 controllers REST (rotas em /api)
│   ├── dto/          # 50 classes de entrada e saída da API
│   ├── entity/       # 20 entidades JPA (uma por tabela)
│   ├── exception/    # Tratamento central de erros ({"erro": "..."})
│   ├── repository/   # 20 repositórios Spring Data JPA
│   └── service/      # 20 services com as regras de negócio
├── src/main/resources
│   ├── application.properties
│   ├── data.sql                  # Perfil "Admin" e ajustes de colunas antigas
│   └── static/uploads/           # Logos, capas e fotos oficiais do catálogo
├── src/test/java/...             # Testes JUnit
├── uploads/produtos/             # Fotos enviadas pelo app (criada na primeira foto)
├── docs/                         # Esta documentação
├── Dockerfile
├── docker-compose.yml
└── pom.xml
```

---

## ⚙️ Pré-requisitos

- JDK 17
- PostgreSQL 14 ou mais novo, ou Docker Desktop
- Git

---

## ▶️ Como executar

**1. Banco de dados**

Crie um banco vazio chamado `stock4event` e ajuste usuário e senha em `src/main/resources/application.properties`:

```sql
CREATE DATABASE stock4event;
```

Com Docker, `docker compose up -d db` sobe um PostgreSQL 16 com o banco `quickstock`. Nesse caso, troque o nome do banco na URL do `application.properties`.

Não é preciso criar tabelas: o Hibernate cria e atualiza tudo ao subir (`spring.jpa.hibernate.ddl-auto=update`).

**2. API**

```bash
# Windows
mvnw.cmd spring-boot:run

# Linux / macOS
./mvnw spring-boot:run
```

A API sobe em **http://localhost:8080**. Pela IDE (IntelliJ), rode a classe principal com a pasta do projeto como diretório de trabalho, para a pasta `uploads/` ficar no lugar certo.

> **Docker:** o serviço `api` do `docker-compose.yml` publica a porta 8081, mas a API escuta na 8080 (`server.port`). Ajuste uma das duas antes de usar `docker compose up -d --build`.

**3. Testes**

```bash
./mvnw test
```

---

## 🔑 Contas de demonstração

Ao subir, os runners criam (sem duplicar) a conta de demonstração e 8 distribuidoras com 35 produtos.

| Conta | E-mail | Senha | Perfil |
| --- | --- | --- | --- |
| Mercado Demo | `demo@stock4event.com` | `demo1234` | Cliente (troca de visão para fornecedor no app) |
| Fonte Pura Distribuidora de Águas | `fontepura@stock4event.com` | `fornecedor123` | Fornecedor |
| Refri Agreste Distribuidora | `refriagreste@stock4event.com` | `fornecedor123` | Fornecedor |
| Pomar Nordeste Sucos | `pomarnordeste@stock4event.com` | `fornecedor123` | Fornecedor |
| Adega Vale do São Francisco | `adegavsf@stock4event.com` | `fornecedor123` | Fornecedor |
| Agreste Mix Bebidas | `agrestemix@stock4event.com` | `fornecedor123` | Fornecedor |

Casa dos Vinhos, Cervejaria Caruaru e Whisky Labs aparecem no marketplace, mas não têm login.

> Essas senhas existem só para a demonstração. Antes de publicar, troque-as, junto com a senha do banco e a chave do JWT.

---

## 💡 Notas

- **Fotos dos produtos:** as fotos enviadas pelo app ficam em `uploads/produtos/` (fora de `src`) e são servidas em `/uploads/produtos/<arquivo>`. As fotos oficiais do catálogo ficam em `src/main/resources/static/uploads/produtos/`. Os runners de dados iniciais nunca trocam uma foto enviada pelo app.
- **Etapas automáticas:** para apresentações, `stock4event.pedidos.status-automatico=true` faz as etapas avançarem sozinhas a cada `segundos-por-etapa` (padrão 60). A conclusão continua sendo do cliente. Hoje está desligado.
- **Fotos da Open Food Facts:** dois produtos do catálogo ainda usam foto da Open Food Facts (licença CC BY-SA) e precisam de internet no celular. Para desligar a conferência dessas fotos: `stock4event.fotos-reais.ativo=false`.
- **DTOs:** os controllers nunca devolvem entidades, para não expor o hash da senha nem criar laços entre relações JPA.

---

## 👨‍💻 Equipe

- Luan Feitosa Santos — líder técnico e back-end
- Jose Italo Silva Cordeiro Dantas — banco de dados
- Marcelo Vitor Viana da Silva — analista e front-end
- Leticia Viviane Pereira da Silva — QA e front-end
- José Lucas Luiz da Silva — desenvolvedor full stack

Análise e Desenvolvimento de Sistemas — UNINASSAU, Caruaru-PE.

---

## 📄 Licença

Projeto acadêmico, sem fins comerciais.
