# Arquitetura do back-end

A API segue o modelo cliente-servidor em três camadas: o app chama a API REST, e só a API acessa o banco. Dentro da API, cada requisição passa pelo filtro JWT, pelo controller, pelo service e pelo repository, nessa ordem.

[← Voltar ao README](../README.md)

## Visão geral

```mermaid
flowchart LR
    app["App Stock4event<br/>React Native + Expo"] -- "HTTP + JSON<br/>Authorization: Bearer" --> filtro

    subgraph api["API Spring Boot (porta 8080)"]
        filtro["JwtAuthFilter"] --> ctrl["24 controllers<br/>/api/**"]
        ctrl --> svc["20 services<br/>regras de negócio"]
        svc --> repo["20 repositories<br/>Spring Data JPA"]
    end

    repo -- SQL --> db[("PostgreSQL<br/>20 tabelas")]
    svc -- grava fotos --> up[["uploads/produtos"]]
    svc -- busca CEP --> viacep["ViaCEP"]
    svc -. confere fotos .-> off["Open Food Facts"]
    app -. carrega fotos .-> off
```

## Camadas

| Camada | Pacote | Responsabilidade |
| --- | --- | --- |
| Segurança | `config.JwtAuthFilter` | Lê o token do cabeçalho `Authorization`, valida e guarda o id do usuário na requisição |
| Controller | `controller` | Recebe a requisição, valida a entrada (`@Valid`) e devolve DTOs |
| Service | `service` | Regras de negócio, cálculos com `BigDecimal` e transações |
| Repository | `repository` | Consultas ao banco com Spring Data JPA |
| Entidade | `entity` | Mapeamento das tabelas (Hibernate cria e atualiza o esquema) |
| DTO | `dto` | Formato de entrada e saída da API, sem expor entidades |
| Erros | `exception` | `GlobalExceptionHandler` devolve `{"erro": "mensagem"}` com o status HTTP certo |

## Segurança

- Toda rota em `/api/**` exige `Authorization: Bearer <token>`.
- Rotas públicas: `POST /api/usuarios/login`, `POST /api/usuarios/register`, `POST /api/usuarios/recuperar-senha`, `POST /api/cadastro` e `GET /api/enderecos/cep/{cep}`.
- O token é gerado pelo `JwtService` (JJWT 0.12) e vale 24 horas (`jwt.expiration-ms=86400000`).
- As senhas são guardadas com hash BCrypt.
- A propriedade `stock4event.auth.obrigatoria=false` desliga a exigência do token. Use só em desenvolvimento.
- CORS liberado para qualquer origem (`WebConfig`), para o app no Expo e no navegador.

## Arquivos estáticos e fotos

`WebConfig` serve `/uploads/**` de dois lugares, nesta ordem:

1. a pasta de uploads do app (`upload.dir`, padrão `uploads/produtos`, relativa ao diretório em que a API roda);
2. `classpath:/static/uploads/`, com logos, capas e as fotos oficiais do catálogo.

O upload (`POST /api/produtos/upload`) aceita até 10 MB e confere os primeiros bytes do arquivo: só grava JPEG, PNG ou WebP. O nome do arquivo é um UUID e a extensão vem do conteúdo, não do nome enviado.

## Dados iniciais (runners)

Ao subir, estes `ApplicationRunner` preparam os dados de demonstração. Todos são idempotentes: criam só o que falta e não duplicam nada a cada reinício.

| Ordem | Runner | O que faz |
| --- | --- | --- |
| 80 | `DemoSeedRunner` | Conta de demonstração `demo@stock4event.com` (Mercado Demo), com endereço, cartão e PIX |
| 90 | `CatalogoBebidasSeedRunner` | 5 distribuidoras (águas, refrigerantes, sucos e vinhos), com login de fornecedor e 20 produtos com preço por palete |
| 91 | `FormaPagamentoSeedRunner` | Formas de pagamento padrão (PIX, crédito, débito e dinheiro) |
| 95 | `DadosBancariosDemoRunner` | Dados bancários e chave PIX de exemplo para fornecedores sem conta cadastrada |
| último − 1 | `ProdutoCatalogoFixRunner` | Catálogo de Casa dos Vinhos, Cervejaria Caruaru e Whisky Labs (15 produtos) |
| último | `MarketplaceDataFixRunner` | Logos, capas e produtos do marketplace; desativa produtos fora do catálogo dessas lojas |
| último | `CodigoBarrasFixRunner` | Dá código de barras (EAN-13 interno com prefixo 2) a produtos que não têm |
| último | `FotoProdutoRealRunner` | Em segundo plano, confere na Open Food Facts as fotos que ainda vêm de lá |
| último | `ImagemProdutoVerificacaoRunner` | Avisa no console se a foto de algum produto não existe e tira do produto arquivos que não são imagem |

Os runners de catálogo atualizam nome, descrição e preço dos seus produtos a cada início. A foto só é trocada quando o produto não tem uma foto enviada pelo app.

## Serviços externos

| Serviço | Uso | Se estiver fora do ar |
| --- | --- | --- |
| ViaCEP | `CepConsultaService` preenche o endereço a partir do CEP | O cliente digita o endereço |
| Open Food Facts | Fotos de 2 produtos do catálogo; conferência por código de barras | As fotos locais continuam; o app mostra as iniciais no lugar das fotos remotas |

## Configuração (`application.properties`)

| Propriedade | Padrão | Para que serve |
| --- | --- | --- |
| `server.port` | `8080` | Porta da API |
| `spring.datasource.url` | `jdbc:postgresql://localhost:5432/stock4event` | Banco de dados |
| `spring.jpa.hibernate.ddl-auto` | `update` | Cria e atualiza as tabelas a partir das entidades |
| `jwt.expiration-ms` | `86400000` | Validade do token (24 h) |
| `upload.dir` | `uploads/produtos` | Pasta das fotos enviadas pelo app |
| `spring.servlet.multipart.max-file-size` | `10MB` | Tamanho máximo do upload |
| `springdoc.swagger-ui.path` | `/swagger` | Endereço do Swagger |
| `stock4event.pedidos.status-automatico` | `false` | Etapas automáticas para apresentações |
| `stock4event.pedidos.segundos-por-etapa` | `60` | Intervalo das etapas automáticas |
| `stock4event.fotos-reais.ativo` | `true` | Conferência das fotos na Open Food Facts |

> A senha do banco e a chave do JWT ainda estão no `application.properties`. Antes de publicar, mova-as para variáveis de ambiente.
