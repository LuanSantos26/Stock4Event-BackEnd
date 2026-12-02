# Banco de dados

O banco é PostgreSQL, com 20 tabelas e 30 chaves estrangeiras. O Hibernate cria e atualiza as tabelas a partir das entidades Java em `entity/` (`spring.jpa.hibernate.ddl-auto=update`), e o `data.sql` cria o perfil "Admin" e ajusta colunas de versões antigas.

[← Voltar ao README](../README.md)

Convenções:

- toda tabela tem `id` BIGINT gerado automaticamente como chave primária;
- dinheiro usa NUMERIC(10,2) e quantidades usam NUMERIC(10,3), sempre calculados com `BigDecimal`;
- colunas em snake_case; datas de criação e alteração preenchidas pelo Hibernate.

## Diagrama entidade-relacionamento

O diagrama mostra as chaves e algumas colunas de cada tabela. A lista completa está no [dicionário de dados](#dicionário-de-dados).

```mermaid
erDiagram
    empresas {
        bigint id PK
        varchar nome
        varchar cnpj UK
        varchar tipo
    }
    perfis {
        bigint id PK
        varchar nome UK
    }
    usuarios {
        bigint id PK
        varchar nome
        varchar email UK
        varchar senha_hash
        bigint perfil_id FK
        bigint empresa_id FK
    }
    produtos {
        bigint id PK
        bigint empresa_id FK
        varchar nome
        numeric preco_venda
        varchar imagem_url
        numeric estoque
        numeric preco_palete
        varchar codigo_barras
    }
    solicitacoes_compra {
        bigint id PK
        bigint empresa_compradora_id FK
        bigint empresa_fornecedora_id FK
        bigint usuario_solicitante_id FK
        numeric valor_total
        varchar status
        varchar tipo_entrega
        numeric taxa_entrega
        varchar frete_faixa
        numeric desconto_plano
        boolean prioridade
        bigint pedido_id FK
        timestamp concluido_em
    }
    assinaturas {
        bigint id PK
        bigint empresa_id FK
        varchar plano
        varchar ciclo
        numeric valor
        varchar status
        date valida_ate
    }
    itens_solicitacao_compra {
        bigint id PK
        bigint solicitacao_id FK
        bigint produto_id FK
        numeric quantidade
        numeric subtotal
        varchar tipo_venda
    }
    pedido {
        bigint id PK
        varchar tipo
        bigint barraca_id FK
        bigint operador_id FK
        bigint empresa_compradora_id FK
        bigint empresa_fornecedora_id FK
        bigint endereco_entrega_id FK
        numeric valor_total
        varchar status
    }
    itens_pedido {
        bigint id PK
        bigint pedido_id FK
        bigint produto_id FK
        numeric quantidade
        numeric subtotal
    }
    pagamentos {
        bigint id PK
        bigint pedido_id FK
        varchar metodo
        numeric valor
        varchar status
    }
    vendas_pdv {
        bigint id PK
        bigint pedido_id FK
        varchar chave_venda UK
        numeric troco
    }
    eventos {
        bigint id PK
        bigint empresa_id FK
        varchar nome
        date data_inicio
        date data_fim
    }
    barracas {
        bigint id PK
        bigint evento_id FK
        varchar nome
        bigint responsavel_id FK
        integer ativa
    }
    estoque_barraca {
        bigint id PK
        bigint barraca_id FK
        bigint produto_id FK
        numeric quantidade
    }
    enderecos_entrega {
        bigint id PK
        bigint empresa_id FK
        varchar cidade
        varchar cep
        boolean principal
    }
    dados_bancarios {
        bigint id PK
        bigint empresa_id FK
        varchar banco_nome
        varchar agencia
        varchar conta
        varchar chave_pix
    }
    chaves_pix_salvas {
        bigint id PK
        bigint empresa_id FK
        varchar tipo_chave
        varchar chave_mascarada
    }
    cartoes_pagamento_salvos {
        bigint id PK
        bigint empresa_id FK
        varchar bandeira
        varchar numero_mascarado
    }
    formas_pagamento_salvas {
        bigint id PK
        bigint empresa_id FK
        varchar tipo
        boolean principal
    }
    caminhoneiros {
        bigint id PK
        bigint empresa_id FK
        varchar nome
        varchar veiculo
        varchar status
    }
    entregas_logistica {
        bigint id PK
        bigint caminhoneiro_id FK
        varchar nome_cliente
        varchar status
    }
    perfis ||--o{ usuarios : "perfil_id"
    empresas ||--o{ usuarios : "empresa_id"
    empresas ||--o{ produtos : "empresa_id"
    empresas ||--o{ solicitacoes_compra : "empresa_compradora_id"
    empresas ||--o{ assinaturas : "empresa_id"
    empresas ||--o{ solicitacoes_compra : "empresa_fornecedora_id"
    usuarios ||--o{ solicitacoes_compra : "usuario_solicitante_id"
    pedido |o--o{ solicitacoes_compra : "pedido_id"
    solicitacoes_compra ||--o{ itens_solicitacao_compra : "solicitacao_id"
    produtos ||--o{ itens_solicitacao_compra : "produto_id"
    barracas |o--o{ pedido : "barraca_id"
    usuarios ||--o{ pedido : "operador_id"
    empresas |o--o{ pedido : "empresa_compradora_id"
    empresas |o--o{ pedido : "empresa_fornecedora_id"
    enderecos_entrega |o--o{ pedido : "endereco_entrega_id"
    pedido ||--o{ itens_pedido : "pedido_id"
    produtos ||--o{ itens_pedido : "produto_id"
    pedido ||--o{ pagamentos : "pedido_id"
    pedido ||--o| vendas_pdv : "pedido_id"
    empresas ||--o{ eventos : "empresa_id"
    eventos ||--o{ barracas : "evento_id"
    usuarios ||--o{ barracas : "responsavel_id"
    barracas ||--o{ estoque_barraca : "barraca_id"
    produtos ||--o{ estoque_barraca : "produto_id"
    empresas ||--o{ enderecos_entrega : "empresa_id"
    empresas ||--o| dados_bancarios : "empresa_id"
    empresas ||--o{ chaves_pix_salvas : "empresa_id"
    empresas ||--o{ cartoes_pagamento_salvos : "empresa_id"
    empresas ||--o{ formas_pagamento_salvas : "empresa_id"
    empresas ||--o{ caminhoneiros : "empresa_id"
    caminhoneiros ||--o{ entregas_logistica : "caminhoneiro_id"
```

**Como ler:**

- `||--o{` é um para muitos: uma empresa tem muitos produtos, usuários, pedidos e endereços; um pedido tem muitos itens e pagamentos.
- `||--o|` é um para um: cada venda do PDV pertence a um pedido, e cada empresa tem no máximo um registro de dados bancários.
- `|o--o{` é uma chave opcional, como `pedido.barraca_id` (só vendas do PDV têm quiosque).
- `solicitacoes_compra` e `pedido` apontam duas vezes para `empresas`: a compradora e a fornecedora.
- Ao criar um pedido do marketplace, `solicitacoes_compra.pedido_id` aponta para o pedido interno (tipo `marketplace`) que alimenta o financeiro do fornecedor.

## Tabelas

| Tabela | O que guarda | Liga-se a |
| --- | --- | --- |
| [`empresas`](#empresas) | Empresas cadastradas, identificadas pelo CNPJ. O tipo indica CLIENTE, DISTRIBUIDOR ou AMBOS. | — |
| [`perfis`](#perfis) | Perfis de acesso dos usuários (o data.sql cria o perfil "Admin"). | — |
| [`usuarios`](#usuarios) | Pessoas que entram no app. Cada usuário pertence a uma empresa e tem um perfil. | perfis, empresas |
| [`produtos`](#produtos) | Catálogo de cada empresa, com preço, estoque, palete, foto e código de barras. | empresas |
| [`solicitacoes_compra`](#solicitacoes_compra) | Pedido de compra do marketplace entre a empresa compradora e a fornecedora, com entrega, pagamento e etapa atual. | empresas, usuarios, pedido |
| [`itens_solicitacao_compra`](#itens_solicitacao_compra) | Itens de cada pedido do marketplace, comprados por unidade ou por palete. | solicitacoes_compra, produtos |
| [`pedido`](#pedido) | Pedido interno: venda no PDV (tipo pdv) ou espelho de uma compra do marketplace (tipo marketplace). | barracas, usuarios, empresas, enderecos_entrega |
| [`itens_pedido`](#itens_pedido) | Itens de cada pedido interno. | pedido, produtos |
| [`pagamentos`](#pagamentos) | Pagamentos de um pedido, com método, valor e status. | pedido |
| [`vendas_pdv`](#vendas_pdv) | Dados que só a venda no PDV usa: chave única, valor recebido, troco e cliente. | pedido |
| [`eventos`](#eventos) | Eventos da empresa, com datas e status. | empresas |
| [`barracas`](#barracas) | Quiosques e barracas de um evento, cada um com um responsável. | eventos, usuarios |
| [`estoque_barraca`](#estoque_barraca) | Saldo de cada produto em cada quiosque ou barraca. | barracas, produtos |
| [`enderecos_entrega`](#enderecos_entrega) | Endereços de entrega da empresa; um deles é o principal. | empresas |
| [`dados_bancarios`](#dados_bancarios) | Conta bancária e chave PIX em que a empresa recebe. No máximo uma por empresa. | empresas |
| [`chaves_pix_salvas`](#chaves_pix_salvas) | Chaves PIX salvas para pagar, guardadas mascaradas. | empresas |
| [`cartoes_pagamento_salvos`](#cartoes_pagamento_salvos) | Cartões salvos, só com bandeira, final e número mascarado. | empresas |
| [`formas_pagamento_salvas`](#formas_pagamento_salvas) | Formas de pagamento preferidas da empresa. | empresas |
| [`caminhoneiros`](#caminhoneiros) | Motoristas da distribuidora, com veículo, rota e status. | empresas |
| [`entregas_logistica`](#entregas_logistica) | Entregas vinculadas a cada caminhoneiro. | caminhoneiros |
| [`assinaturas`](#assinaturas) | Plano assinado pela empresa (Cliente, Fornecedor ou Ambos), mensal ou anual. Só uma fica ativa. | empresas |

## Dicionário de dados


### empresas

Empresas cadastradas, identificadas pelo CNPJ. O tipo indica CLIENTE, DISTRIBUIDOR ou AMBOS.

| Coluna | Tipo | Restrições |
| --- | --- | --- |
| `id` | BIGINT | PK, gerada automaticamente |
| `nome` | VARCHAR(150) | obrigatória |
| `cnpj` | VARCHAR(18) | obrigatória, única |
| `telefone` | VARCHAR(20) | opcional |
| `tipo` | VARCHAR(20) | opcional, CLIENTE, DISTRIBUIDOR ou AMBOS |
| `descricao` | VARCHAR(300) | opcional |
| `logo_url` | VARCHAR(500) | opcional |
| `capa_url` | VARCHAR(500) | opcional |
| `criado_em` | TIMESTAMP | opcional, preenchida na criação |
### perfis

Perfis de acesso dos usuários (o data.sql cria o perfil "Admin").

| Coluna | Tipo | Restrições |
| --- | --- | --- |
| `id` | BIGINT | PK, gerada automaticamente |
| `nome` | VARCHAR(50) | obrigatória, única |
| `descricao` | VARCHAR(200) | opcional |
### usuarios

Pessoas que entram no app. Cada usuário pertence a uma empresa e tem um perfil.

| Coluna | Tipo | Restrições |
| --- | --- | --- |
| `id` | BIGINT | PK, gerada automaticamente |
| `nome` | VARCHAR(100) | obrigatória |
| `email` | VARCHAR(150) | obrigatória, única, e-mail válido |
| `senha_hash` | VARCHAR(255) | obrigatória, hash BCrypt |
| `perfil_id` | BIGINT | FK → perfis.id, obrigatória |
| `empresa_id` | BIGINT | FK → empresas.id, obrigatória |
| `ativo` | INTEGER | obrigatória, 1 ativo, 0 inativo |
| `perfil_uso` | VARCHAR(30) | opcional |
| `cpf` | VARCHAR(14) | opcional |
| `criado_em` | TIMESTAMP | opcional, preenchida na criação |
### produtos

Catálogo de cada empresa, com preço, estoque, palete, foto e código de barras.

| Coluna | Tipo | Restrições |
| --- | --- | --- |
| `id` | BIGINT | PK, gerada automaticamente |
| `empresa_id` | BIGINT | FK → empresas.id, obrigatória |
| `nome` | VARCHAR(300) | obrigatória |
| `preco_venda` | NUMERIC(10,2) | obrigatória, mínimo 0 |
| `unidade` | VARCHAR(20) | obrigatória |
| `descricao` | VARCHAR(500) | opcional |
| `imagem_url` | VARCHAR(500) | opcional, /uploads/produtos/... ou endereço https |
| `ativo` | INTEGER | obrigatória |
| `estoque` | NUMERIC(10,3) | opcional, mínimo 0 |
| `codigo` | VARCHAR(40) | obrigatória, única, código do catálogo, gerado pela API |
| `codigo_origem` | VARCHAR(40) | opcional |
| `preco_palete` | NUMERIC(10,2) | opcional, mínimo 0 |
| `unidades_por_palete` | INTEGER | opcional |
| `codigo_barras` | VARCHAR(14) | opcional, EAN-8, UPC-A, EAN-13 ou GTIN-14 |
### solicitacoes_compra

Pedido de compra do marketplace entre a empresa compradora e a fornecedora, com entrega, pagamento e etapa atual.

| Coluna | Tipo | Restrições |
| --- | --- | --- |
| `id` | BIGINT | PK, gerada automaticamente |
| `empresa_compradora_id` | BIGINT | FK → empresas.id, obrigatória |
| `empresa_fornecedora_id` | BIGINT | FK → empresas.id, obrigatória |
| `usuario_solicitante_id` | BIGINT | FK → usuarios.id, obrigatória |
| `valor_total` | NUMERIC(10,2) | obrigatória |
| `status` | VARCHAR(20) | obrigatória, etapa do pedido |
| `observacao` | VARCHAR(500) | opcional |
| `metodo_pagamento` | VARCHAR(20) | opcional |
| `endereco_resumo` | VARCHAR(300) | opcional |
| `cep` | VARCHAR(9) | opcional |
| `logradouro` | VARCHAR(150) | opcional |
| `numero` | VARCHAR(20) | opcional |
| `complemento` | VARCHAR(80) | opcional |
| `bairro` | VARCHAR(80) | opcional |
| `cidade` | VARCHAR(80) | opcional |
| `uf` | VARCHAR(2) | opcional |
| `tipo_entrega` | VARCHAR(10) | opcional, entrega ou retirada |
| `taxa_entrega` | NUMERIC(10,2) | opcional, frete calculado pelo servidor |
| `frete_faixa` | VARCHAR(20) | opcional, mesma_cidade, mesmo_estado, outro_estado ou retirada |
| `desconto_plano` | NUMERIC(10,2) | opcional, 5% dos produtos com o plano Ambos |
| `prioridade` | BOOLEAN | opcional, comprador com plano Ambos |
| `pedido_id` | BIGINT | FK → pedido.id, opcional |
| `criado_em` | TIMESTAMP | opcional, preenchida na criação |
| `concluido_em` | TIMESTAMP | opcional |
| `estoque_comprador_creditado` | BOOLEAN | obrigatória |
### itens_solicitacao_compra

Itens de cada pedido do marketplace, comprados por unidade ou por palete.

| Coluna | Tipo | Restrições |
| --- | --- | --- |
| `id` | BIGINT | PK, gerada automaticamente |
| `solicitacao_id` | BIGINT | FK → solicitacoes_compra.id, obrigatória |
| `produto_id` | BIGINT | FK → produtos.id, obrigatória |
| `quantidade` | NUMERIC(10,3) | obrigatória, mínimo 0,001 |
| `preco_unitario` | NUMERIC(10,2) | obrigatória |
| `subtotal` | NUMERIC(10,2) | obrigatória |
| `tipo_venda` | VARCHAR(10) | opcional, unidade ou palete |
| `quantidade_paletes` | INTEGER | opcional |
| `preco_palete` | NUMERIC(10,2) | opcional |
### pedido

Pedido interno: venda no PDV (tipo pdv) ou espelho de uma compra do marketplace (tipo marketplace).

| Coluna | Tipo | Restrições |
| --- | --- | --- |
| `id` | BIGINT | PK, gerada automaticamente |
| `tipo` | VARCHAR(20) | obrigatória, pdv ou marketplace |
| `barraca_id` | BIGINT | FK → barracas.id, opcional |
| `operador_id` | BIGINT | FK → usuarios.id, obrigatória |
| `empresa_compradora_id` | BIGINT | FK → empresas.id, opcional |
| `empresa_fornecedora_id` | BIGINT | FK → empresas.id, opcional |
| `endereco_entrega_id` | BIGINT | FK → enderecos_entrega.id, opcional |
| `endereco_resumo` | VARCHAR(300) | opcional |
| `cep` | VARCHAR(9) | opcional |
| `logradouro` | VARCHAR(150) | opcional |
| `numero` | VARCHAR(20) | opcional |
| `complemento` | VARCHAR(80) | opcional |
| `bairro` | VARCHAR(80) | opcional |
| `cidade` | VARCHAR(80) | opcional |
| `uf` | VARCHAR(2) | opcional |
| `metodo_pagamento` | VARCHAR(20) | opcional |
| `taxa_entrega` | NUMERIC(10,2) | opcional |
| `observacao` | VARCHAR(500) | opcional |
| `valor_total` | NUMERIC(10,2) | obrigatória |
| `status` | VARCHAR(20) | obrigatória |
| `criado_em` | TIMESTAMP | opcional, preenchida na criação |
### itens_pedido

Itens de cada pedido interno.

| Coluna | Tipo | Restrições |
| --- | --- | --- |
| `id` | BIGINT | PK, gerada automaticamente |
| `pedido_id` | BIGINT | FK → pedido.id, obrigatória |
| `produto_id` | BIGINT | FK → produtos.id, obrigatória |
| `quantidade` | NUMERIC(10,3) | obrigatória, mínimo 0,001 |
| `preco_unitario` | NUMERIC(10,2) | obrigatória |
| `subtotal` | NUMERIC(10,2) | obrigatória |
### pagamentos

Pagamentos de um pedido, com método, valor e status.

| Coluna | Tipo | Restrições |
| --- | --- | --- |
| `id` | BIGINT | PK, gerada automaticamente |
| `pedido_id` | BIGINT | FK → pedido.id, obrigatória |
| `metodo` | VARCHAR(20) | obrigatória |
| `valor` | NUMERIC(10,2) | obrigatória, mínimo 0,01 |
| `status` | VARCHAR(20) | obrigatória |
| `referencia_pagamento` | VARCHAR(120) | opcional |
### vendas_pdv

Dados que só a venda no PDV usa: chave única, valor recebido, troco e cliente.

| Coluna | Tipo | Restrições |
| --- | --- | --- |
| `id` | BIGINT | PK, gerada automaticamente |
| `pedido_id` | BIGINT | FK → pedido.id, obrigatória, única |
| `chave_venda` | VARCHAR(64) | obrigatória, única, evita venda duplicada |
| `valor_recebido` | NUMERIC(10,2) | opcional |
| `troco` | NUMERIC(10,2) | opcional |
| `cliente_nome` | VARCHAR(120) | opcional |
| `cliente_documento` | VARCHAR(14) | opcional |
### eventos

Eventos da empresa, com datas e status.

| Coluna | Tipo | Restrições |
| --- | --- | --- |
| `id` | BIGINT | PK, gerada automaticamente |
| `empresa_id` | BIGINT | FK → empresas.id, obrigatória |
| `nome` | VARCHAR(150) | obrigatória |
| `data_inicio` | DATE | obrigatória |
| `data_fim` | DATE | obrigatória |
| `status` | VARCHAR(20) | obrigatória |
### barracas

Quiosques e barracas de um evento, cada um com um responsável.

| Coluna | Tipo | Restrições |
| --- | --- | --- |
| `id` | BIGINT | PK, gerada automaticamente |
| `evento_id` | BIGINT | FK → eventos.id, obrigatória |
| `nome` | VARCHAR(100) | obrigatória |
| `responsavel_id` | BIGINT | FK → usuarios.id, obrigatória |
| `ativa` | INTEGER | obrigatória |
### estoque_barraca

Saldo de cada produto em cada quiosque ou barraca.

| Coluna | Tipo | Restrições |
| --- | --- | --- |
| `id` | BIGINT | PK, gerada automaticamente |
| `barraca_id` | BIGINT | FK → barracas.id, obrigatória |
| `produto_id` | BIGINT | FK → produtos.id, obrigatória |
| `quantidade` | NUMERIC(10,3) | obrigatória |
| `atualizado_em` | TIMESTAMP | opcional, atualizada a cada alteração |
### enderecos_entrega

Endereços de entrega da empresa; um deles é o principal.

| Coluna | Tipo | Restrições |
| --- | --- | --- |
| `id` | BIGINT | PK, gerada automaticamente |
| `empresa_id` | BIGINT | FK → empresas.id, obrigatória |
| `apelido` | VARCHAR(80) | obrigatória |
| `logradouro` | VARCHAR(150) | obrigatória |
| `numero` | VARCHAR(20) | obrigatória |
| `complemento` | VARCHAR(80) | opcional |
| `bairro` | VARCHAR(80) | obrigatória |
| `cidade` | VARCHAR(80) | obrigatória |
| `uf` | VARCHAR(2) | obrigatória |
| `cep` | VARCHAR(9) | obrigatória |
| `principal` | BOOLEAN | obrigatória |
### dados_bancarios

Conta bancária e chave PIX em que a empresa recebe. No máximo uma por empresa.

| Coluna | Tipo | Restrições |
| --- | --- | --- |
| `id` | BIGINT | PK, gerada automaticamente |
| `empresa_id` | BIGINT | FK → empresas.id, obrigatória, única |
| `banco_codigo` | VARCHAR(3) | obrigatória |
| `banco_nome` | VARCHAR(80) | obrigatória |
| `agencia` | VARCHAR(10) | obrigatória |
| `conta` | VARCHAR(20) | obrigatória |
| `tipo_conta` | VARCHAR(20) | obrigatória |
| `titular` | VARCHAR(120) | obrigatória |
| `documento` | VARCHAR(14) | obrigatória |
| `tipo_chave_pix` | VARCHAR(20) | opcional |
| `chave_pix` | VARCHAR(120) | opcional |
| `atualizado_em` | TIMESTAMP | opcional, atualizada a cada alteração |
### chaves_pix_salvas

Chaves PIX salvas para pagar, guardadas mascaradas.

| Coluna | Tipo | Restrições |
| --- | --- | --- |
| `id` | BIGINT | PK, gerada automaticamente |
| `empresa_id` | BIGINT | FK → empresas.id, obrigatória |
| `apelido` | VARCHAR(80) | obrigatória |
| `tipo_chave` | VARCHAR(20) | obrigatória |
| `chave_mascarada` | VARCHAR(60) | obrigatória |
| `ultimos_digitos` | VARCHAR(4) | obrigatória |
| `criado_em` | TIMESTAMP | opcional, preenchida na criação |
### cartoes_pagamento_salvos

Cartões salvos, só com bandeira, final e número mascarado.

| Coluna | Tipo | Restrições |
| --- | --- | --- |
| `id` | BIGINT | PK, gerada automaticamente |
| `empresa_id` | BIGINT | FK → empresas.id, obrigatória |
| `tipo` | VARCHAR(20) | obrigatória |
| `apelido` | VARCHAR(80) | opcional |
| `bandeira` | VARCHAR(40) | obrigatória |
| `ultimos_digitos` | VARCHAR(4) | obrigatória |
| `numero_mascarado` | VARCHAR(24) | obrigatória |
| `validade` | VARCHAR(5) | obrigatória |
| `titular` | VARCHAR(120) | obrigatória |
| `criado_em` | TIMESTAMP | opcional, preenchida na criação |
### formas_pagamento_salvas

Formas de pagamento preferidas da empresa.

| Coluna | Tipo | Restrições |
| --- | --- | --- |
| `id` | BIGINT | PK, gerada automaticamente |
| `empresa_id` | BIGINT | FK → empresas.id, obrigatória |
| `tipo` | VARCHAR(20) | obrigatória |
| `apelido` | VARCHAR(80) | obrigatória |
| `principal` | BOOLEAN | obrigatória |
### caminhoneiros

Motoristas da distribuidora, com veículo, rota e status.

| Coluna | Tipo | Restrições |
| --- | --- | --- |
| `id` | BIGINT | PK, gerada automaticamente |
| `empresa_id` | BIGINT | FK → empresas.id, obrigatória |
| `nome` | VARCHAR(120) | obrigatória |
| `veiculo` | VARCHAR(80) | obrigatória |
| `rota` | VARCHAR(150) | obrigatória |
| `status` | VARCHAR(30) | obrigatória |
| `criado_em` | TIMESTAMP | opcional, preenchida na criação |
### entregas_logistica

Entregas vinculadas a cada caminhoneiro.

| Coluna | Tipo | Restrições |
| --- | --- | --- |
| `id` | BIGINT | PK, gerada automaticamente |
| `caminhoneiro_id` | BIGINT | FK → caminhoneiros.id, obrigatória |
| `nome_cliente` | VARCHAR(120) | obrigatória |
| `cidade` | VARCHAR(80) | obrigatória |
| `rota` | VARCHAR(150) | obrigatória |
| `status` | VARCHAR(30) | obrigatória |
| `criado_em` | TIMESTAMP | opcional, preenchida na criação |

### assinaturas

Plano assinado pela empresa. Assinar outro plano cancela o anterior; o pagamento é simulado.

| Coluna | Tipo | Restrições |
| --- | --- | --- |
| `id` | BIGINT | PK, gerada automaticamente |
| `empresa_id` | BIGINT | FK → empresas.id, obrigatória |
| `plano` | VARCHAR(20) | obrigatória, cliente, fornecedor ou ambos |
| `ciclo` | VARCHAR(10) | obrigatória, mensal ou anual |
| `valor` | NUMERIC(10,2) | obrigatória |
| `metodo_pagamento` | VARCHAR(20) | opcional |
| `status_pagamento` | VARCHAR(20) | opcional, aprovado ou pendente |
| `status` | VARCHAR(20) | obrigatória, ativa ou cancelada |
| `iniciada_em` | TIMESTAMP | opcional, preenchida na criação |
| `valida_ate` | DATE | opcional |
| `cancelada_em` | TIMESTAMP | opcional |
