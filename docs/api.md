# API REST

A API tem 98 endpoints em 24 controllers, todos sob `/api`, na porta 8080. Ela recebe e devolve JSON, exceto o upload de foto, que usa `multipart/form-data`.

[← Voltar ao README](../README.md)

Com a API rodando, o Swagger em **http://localhost:8080/swagger** lista todas as rotas com os campos e permite testar cada uma.

## Autenticação

1. Faça login em `POST /api/usuarios/login` e guarde o `token` da resposta.
2. Envie o token em toda chamada: `Authorization: Bearer <token>`.
3. O token vale 24 horas. Sem token, ou com token vencido, a API responde `401`.

Rotas que não pedem token: login, registro, cadastro, recuperação de senha e busca de CEP.

## Erros

Erros de regra de negócio voltam como JSON com uma mensagem em português:

```json
{ "erro": "Estoque insuficiente para \"Cerveja Heineken Long Neck 330ml\". Disponível: 10" }
```

| Status | Quando |
| --- | --- |
| `400` | Dados inválidos ou regra de negócio violada |
| `401` | Sem token, token inválido ou login incorreto |
| `403` | O recurso pertence a outra empresa |
| `404` | Registro não encontrado |
| `409` | Conflito, como uma chave de venda do PDV repetida em outro ponto de venda |
| `500` | Erro inesperado no servidor |

## Endpoints por recurso

Nas tabelas, rotas curtas (`/{id}`, `/me`) ficam sob o prefixo do recurso.

### Acesso e contas

| Método | Rota | Finalidade |
| --- | --- | --- |
| POST | `/api/usuarios/login` | Login: devolve `token`, `expiresIn` e o usuário |
| POST | `/api/usuarios/register` | Registro de usuário |
| POST | `/api/usuarios/recuperar-senha` | Define uma senha nova (mínimo 6 caracteres) pelo e-mail |
| GET | `/api/usuarios/me` | Usuário do token |
| GET | `/api/usuarios` · `/{id}` · `/empresa/{empresaId}` | Listar e buscar usuários |
| PUT · DELETE | `/api/usuarios/{id}` | Atualizar e desativar usuário |
| POST | `/api/cadastro` | Cria a empresa e o primeiro usuário numa só chamada |
| GET · POST · PUT · DELETE | `/api/perfis` (`/{id}`) | Perfis de acesso |
| GET · POST · PUT · DELETE | `/api/empresas` (`/{id}`) | Dados da empresa, logo e capa |

### Catálogo e marketplace

| Método | Rota | Finalidade |
| --- | --- | --- |
| GET | `/api/produtos` · `/{id}` | Listar e buscar produtos |
| POST | `/api/produtos` | Criar produto (o código do catálogo é gerado pela API) |
| PUT | `/api/produtos/{id}` | Atualizar produto, incluindo foto, palete e código de barras |
| DELETE | `/api/produtos/{id}` | Desativar produto |
| POST | `/api/produtos/upload` | Enviar foto (campo `file`); devolve `{"imagemUrl": "/uploads/produtos/<uuid>.jpg"}` |
| GET | `/api/marketplace/fornecedores` | Distribuidoras disponíveis |
| GET | `/api/marketplace/fornecedores/{id}/produtos` | Produtos de uma distribuidora |
| GET | `/api/marketplace/produtos-recentes?limite=20` | Produtos adicionados pelos fornecedores |
| GET | `/api/marketplace/quiosques?busca=` | Quiosques disponíveis |

### Pedidos de compra (marketplace)

| Método | Rota | Finalidade |
| --- | --- | --- |
| POST | `/api/solicitacoes-compra/simular` | Calcula subtotal, frete, desconto do plano e total de uma distribuidora, sem gravar (a sacola usa) |
| POST | `/api/solicitacoes-compra` | Checkout: cria o pedido para uma distribuidora. O servidor calcula o frete; `taxaEntrega` enviado pelo app é ignorado |
| GET | `/api/solicitacoes-compra?empresaCompradoraId=` | Pedidos do cliente |
| GET | `/api/solicitacoes-compra/{id}?empresaCompradoraId=` | Detalhe e etapas do pedido |
| GET | `/api/solicitacoes-compra/recebidas?empresaFornecedoraId=` | Pedidos recebidos pelo fornecedor |
| PATCH | `/api/solicitacoes-compra/{id}/status` | Fornecedor avança uma etapa ou cancela |
| PATCH | `/api/solicitacoes-compra/{id}/concluir?empresaCompradoraId=` | Cliente conclui a entrega ou a retirada e recebe o estoque |
| PATCH | `/api/solicitacoes-compra/{id}/cancelar?empresaCompradoraId=` | Cliente cancela (até "em separação") |

### Pedidos internos, pagamentos e PDV

| Método | Rota | Finalidade |
| --- | --- | --- |
| GET · POST | `/api/pedidos` | Listar e criar pedidos internos |
| GET | `/api/pedidos/{id}` · `/{id}/itens` | Detalhe e itens |
| PATCH · PUT · DELETE | `/api/pedidos/{id}/status` · `/{id}` | Status, atualização e cancelamento |
| GET · POST · DELETE | `/api/itens-pedido` (`/{id}`) | Itens dos pedidos internos |
| GET · POST · DELETE | `/api/pagamentos` (`/{id}`) | Pagamentos |
| PATCH | `/api/pagamentos/{id}/status` | Status do pagamento |
| GET | `/api/pdv/produtos` | Produtos do quiosque para o PDV |
| POST | `/api/pdv/vendas` | Registra a venda, baixa o estoque e calcula o troco |
| GET | `/api/pdv/vendas/{id}` | Dados do comprovante |

### Eventos, quiosques e estoque

| Método | Rota | Finalidade |
| --- | --- | --- |
| GET · POST · PUT · DELETE | `/api/eventos` (`/{id}`) | Eventos da empresa |
| GET · POST · PUT · DELETE | `/api/barracas` (`/{id}`) | Quiosques e barracas |
| PUT | `/api/barracas/{id}/estoque` | Define o estoque e o preço de venda do quiosque |
| GET · POST · DELETE | `/api/estoque-barraca` (`/{id}`) | Saldos por quiosque |
| GET | `/api/estoque-barraca/barraca/{barracaId}/produto/{produtoId}` | Saldo de um produto num quiosque |
| PATCH | `/api/estoque-barraca/{id}/quantidade` | Ajusta a quantidade |

### Endereços e meios de pagamento

| Método | Rota | Finalidade |
| --- | --- | --- |
| GET · POST · PUT · DELETE | `/api/enderecos` (`/{id}`) | Endereços de entrega |
| GET | `/api/enderecos/cep/{cep}` | Consulta o CEP no ViaCEP (rota pública) |
| PATCH | `/api/enderecos/{id}/principal` | Define o endereço principal |
| GET · PUT | `/api/dados-bancarios` | Conta e chave PIX de recebimento do fornecedor |
| GET · POST · DELETE | `/api/chaves-pix` (`/{id}`) | Chaves PIX salvas |
| GET · POST · DELETE | `/api/cartoes-pagamento` (`/{id}`) | Cartões salvos (mascarados) |
| GET · POST · DELETE | `/api/formas-pagamento` (`/{id}`) | Formas de pagamento salvas |
| PATCH | `/api/formas-pagamento/{id}/principal` | Forma de pagamento preferida |

### Gestão

| Método | Rota | Finalidade |
| --- | --- | --- |
| GET | `/api/financeiro/resumo?empresaCompradoraId=` | Totais e séries mensais dos gráficos |
| GET | `/api/financeiro/stock-dia?empresaCompradoraId=` | Movimento de estoque do dia |
| GET | `/api/relatorios?empresaId=&perfil=&periodo=&data=` | Relatório: `perfil` = `cliente` ou `fornecedor`; `periodo` = `dia`, `mes` ou `ano`; `data` = AAAA-MM-DD |
| GET | `/api/notificacoes?empresaCompradoraId=&perfil=` | Notificações do perfil |
| GET | `/api/logistica` | Resumo das entregas |
| GET · POST | `/api/caminhoneiros` | Caminhoneiros e entregas vinculadas |

### Planos e assinatura

| Método | Rota | Finalidade |
| --- | --- | --- |
| GET | `/api/planos?empresaId=` | Os três planos (Cliente, Fornecedor, Ambos), com o recomendado e os que a conta pode assinar |
| GET | `/api/assinaturas/atual?empresaId=` | Assinatura em vigor (204 quando a empresa não tem plano) |
| POST | `/api/assinaturas` | Assina ou troca de plano: `{ empresaId, plano, ciclo: "mensal"\|"anual", metodoPagamento }` (pagamento simulado) |
| PATCH | `/api/assinaturas/{id}/cancelar?empresaId=` | Cancela a assinatura |

## Exemplos

### Login

```http
POST /api/usuarios/login
Content-Type: application/json

{ "email": "demo@stock4event.com", "senha": "demo1234" }
```

```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "expiresIn": 86400000,
  "usuario": { "id": 1, "nome": "Conta Demo", "email": "demo@stock4event.com", "...": "..." }
}
```

### Checkout (pedido para uma distribuidora)

```http
POST /api/solicitacoes-compra
Authorization: Bearer <token>
Content-Type: application/json

{
  "empresaCompradoraId": 1,
  "empresaFornecedoraId": 7,
  "usuarioId": 1,
  "tipoEntrega": "entrega",
  "enderecoEntregaId": 3,
  "metodoPagamento": "pix",
  "taxaEntrega": 7.00,
  "observacao": "Entregar antes das 18h",
  "itens": [
    { "produtoId": 1031, "quantidade": 24, "tipoVenda": "unidade" },
    { "produtoId": 1032, "quantidade": 1, "tipoVenda": "palete" }
  ]
}
```

Com `"tipoVenda": "palete"`, `quantidade` é o número de paletes. A API converte para unidades e usa o preço do palete. Preços e total são calculados no servidor com os valores do banco. A taxa de entrega vem no campo `taxaEntrega` (o app envia R$ 7,00 por pedido) e é zero na retirada.

### Fornecedor avança uma etapa

```http
PATCH /api/solicitacoes-compra/128/status
Authorization: Bearer <token>
Content-Type: application/json

{ "empresaFornecedoraId": 7, "status": "em_separacao" }
```

Etapas da entrega: `aguardando_liberacao` → `em_separacao` → `abastecendo` → `em_rota` → `entregue`. Na retirada: `aguardando_liberacao` → `em_separacao` → `pronto_retirada` → `entregue`. O fornecedor não pode marcar `entregue`.

### Cliente conclui a entrega

```http
PATCH /api/solicitacoes-compra/128/concluir?empresaCompradoraId=1
Authorization: Bearer <token>
```

O pedido passa a `entregue`, ganha a data de conclusão e os produtos entram no estoque do cliente uma única vez.

### Venda no PDV

```http
POST /api/pdv/vendas
Authorization: Bearer <token>
Content-Type: application/json

{
  "barracaId": 4,
  "chaveVenda": "a3f1c2e0-...",
  "formaPagamento": "dinheiro",
  "valorRecebido": 50.00,
  "clienteNome": "Maria",
  "itens": [ { "produtoId": 1011, "quantidade": 6 } ]
}
```

Repetir a mesma `chaveVenda` devolve a venda já registrada, sem baixar o estoque de novo.

### Upload de foto

```http
POST /api/produtos/upload
Authorization: Bearer <token>
Content-Type: multipart/form-data

file=<foto.jpg>
```

```json
{ "imagemUrl": "/uploads/produtos/0d7b6c1e-5c2f-4f0e-9a51-3b8f2d1c9e77.jpg" }
```

Depois, envie esse `imagemUrl` no `POST` ou `PUT` do produto. Arquivo que não é JPEG, PNG ou WebP volta com `400`.
