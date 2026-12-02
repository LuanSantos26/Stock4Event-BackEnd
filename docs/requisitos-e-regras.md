# Requisitos e regras de negócio

O Stock4event tem 26 requisitos funcionais, 15 não funcionais e 16 regras de negócio. As regras são aplicadas no servidor, então valem mesmo que alguém chame a API sem passar pelo app.

[← Voltar ao README](../README.md)

## Requisitos funcionais

| ID | Requisito | Ator | Prioridade |
| --- | --- | --- | --- |
| RF01 | Cadastrar empresa e usuário e fazer login com e-mail e senha | Todos | Alta |
| RF02 | Redefinir a senha pelo e-mail cadastrado | Todos | Média |
| RF03 | Alternar entre os modos cliente e fornecedor numa conta mista | Todos | Média |
| RF04 | Cadastrar, editar e desativar produtos com nome, foto, descrição, preço, estoque e código de barras | Fornecedor | Alta |
| RF05 | Informar o preço por palete fechado e as unidades por palete | Fornecedor | Alta |
| RF06 | Enviar a foto do produto pela câmera ou pela galeria | Fornecedor | Média |
| RF07 | Listar produtos por categoria e por distribuidora, com a vitrine de cada distribuidora | Cliente | Alta |
| RF08 | Adicionar itens à sacola por unidade ou por palete | Cliente | Alta |
| RF09 | Escolher entre entrega no endereço e retirada na distribuidora | Cliente | Alta |
| RF10 | Pagar por PIX, cartão ou boleto e gerar um pedido por distribuidora | Cliente | Alta |
| RF11 | Salvar cartões, chaves PIX e formas de pagamento preferidas | Cliente | Baixa |
| RF12 | Gerenciar endereços de entrega com busca automática pelo CEP | Cliente | Média |
| RF13 | Receber os pedidos e avançar uma etapa por vez até "em rota" ou "pronto para retirada" | Fornecedor | Alta |
| RF14 | Acompanhar as etapas do pedido com previsão de chegada | Cliente | Alta |
| RF15 | Concluir o pedido confirmando a entrega ou a retirada (só o cliente) | Cliente | Alta |
| RF16 | Cancelar o pedido: o cliente até "em separação", o fornecedor até a conclusão | Ambos | Média |
| RF17 | Creditar no estoque do cliente os produtos de um pedido concluído | Sistema | Alta |
| RF18 | Criar quiosques e distribuir o estoque entre eles com preço de venda | Cliente | Alta |
| RF19 | Vender no PDV por código de barras ou toque, com PIX, crédito, débito ou dinheiro com troco | Cliente | Alta |
| RF20 | Notificar o fornecedor apenas sobre pedidos: novo, etapas, conclusão e cancelamento | Fornecedor | Média |
| RF21 | Notificar o cliente sobre compras, promoções e ofertas | Cliente | Média |
| RF22 | Mostrar o resumo financeiro e os gráficos mensais de vendas, compras, lucro e lucro × compras | Ambos | Alta |
| RF23 | Gerar relatório de vendas (fornecedor) ou de compras (cliente) por dia, mês ou ano | Ambos | Alta |
| RF24 | Baixar o relatório em PDF ou em planilha CSV | Ambos | Alta |
| RF25 | Cadastrar dados bancários e chave PIX para recebimento | Fornecedor | Média |
| RF26 | Cadastrar caminhoneiros e acompanhar a logística das entregas | Fornecedor | Média |

## Requisitos não funcionais

| ID | Categoria | Requisito |
| --- | --- | --- |
| RNF01 | Plataforma | O app roda em Android, iOS e navegador a partir de um único código (React Native + Expo SDK 58) |
| RNF02 | Plataforma | A API roda em Java 17 com Spring Boot 3.4 e banco PostgreSQL |
| RNF03 | Segurança | Toda rota exige token JWT, exceto login, registro, cadastro, recuperação de senha e busca de CEP. O token vale 24 horas |
| RNF04 | Segurança | As senhas são guardadas com hash BCrypt, nunca em texto puro |
| RNF05 | Segurança | Cada empresa só acessa os próprios pedidos, produtos e dados; as regras de status são validadas no servidor |
| RNF06 | Integridade | Preços e totais são calculados no servidor com `BigDecimal` e arredondamento HALF_UP |
| RNF07 | Desempenho | As telas principais carregam em até 2 segundos numa conexão 4G (meta ainda não medida) |
| RNF08 | Usabilidade | Interface em português, valores em reais (R$) e datas no formato brasileiro |
| RNF09 | Usabilidade | Ações que não se desfazem, como cancelar ou concluir a entrega, pedem confirmação |
| RNF10 | Armazenamento | Fotos enviadas: JPEG, PNG ou WebP de até 10 MB, com o conteúdo conferido. As fotos oficiais do catálogo ficam no próprio projeto |
| RNF11 | Disponibilidade | A API e o banco sobem em contêineres Docker |
| RNF12 | Manutenibilidade | Código em camadas: controller, service e repository na API; telas, hooks e services no app |
| RNF13 | Documentação | A API publica a documentação interativa OpenAPI (Swagger) em `/swagger` |
| RNF14 | Testabilidade | Carrinho, PDV, etapas do pedido, código de barras, gráficos, relatórios e upload de fotos têm testes automáticos |
| RNF15 | Portabilidade de dados | Relatórios em PDF e em CSV compatível com o Excel em português; dados de demonstração criados sem duplicar |

## Regras de negócio

| ID | Área | Regra |
| --- | --- | --- |
| RN01 | Checkout | Um checkout com itens de várias distribuidoras gera um pedido separado para cada distribuidora |
| RN02 | Palete | Na compra por palete, unidades = paletes × unidades por palete e subtotal = preço do palete × paletes. O item é guardado em unidades |
| RN03 | Palete | O palete só é oferecido quando o produto tem preço de palete e unidades por palete maiores que zero |
| RN04 | Entrega | A retirada no local não paga frete e usa o endereço principal da distribuidora |
| RN04a | Frete | O servidor calcula o frete de cada pedido: R$ 7 na mesma cidade da distribuidora, R$ 15 no mesmo estado, R$ 30 para outro estado, mais R$ 5 por palete. Na mesma cidade é grátis a partir de R$ 500 em produtos. Sem endereço da distribuidora, vale Caruaru-PE |
| RN05 | Pagamento | Formas aceitas: PIX, crédito, débito, boleto e dinheiro. O boleto fica aguardando compensação |
| RN06 | Logística | O fornecedor avança exatamente uma etapa por vez e nunca volta etapas |
| RN07 | Logística | A etapa final ("entregue") só pode ser marcada pelo cliente, e só quando o pedido está "em rota" ou "pronto para retirada" |
| RN08 | Cancelamento | O cliente cancela apenas enquanto o pedido está aguardando ou em separação. Um pagamento aprovado passa a "estornado" |
| RN09 | Estoque | Ao concluir, os produtos são creditados uma única vez no estoque do cliente |
| RN10 | Estoque | Um quiosque só recebe produtos da própria empresa, e nenhum estoque pode ficar negativo |
| RN11 | PDV | O valor recebido em dinheiro não pode ser menor que o total; a diferença vira troco |
| RN12 | PDV | Cada venda tem uma chave única; repetir a chave não duplica a venda |
| RN13 | Código de barras | Aceita EAN-8, UPC-A, EAN-13 e GTIN-14 com dígito verificador correto. Sem código, gera um EAN-13 interno com prefixo 2 |
| RN14 | Notificações | O fornecedor recebe só avisos de pedidos; o cliente, de compras, promoções e ofertas |
| RN15 | Financeiro | O faturamento soma vendas do PDV e do marketplace, sem a taxa de entrega e sem pedidos cancelados |
| RN16 | Relatórios | Contam os pedidos criados no período; os cancelados aparecem na lista, mas ficam fora dos valores |
| RN17 | Planos | Três planos: Cliente R$ 129,90/mês (R$ 1.299/ano), Fornecedor R$ 149,90/mês (R$ 1.499/ano) e Ambos R$ 249,90/mês (R$ 2.499/ano). O anual vale 2 meses grátis |
| RN18 | Planos | Qualquer conta pode assinar qualquer plano; o app só marca como "Recomendado" o que combina com o tipo da conta. A sacola mostra o plano atual e o atalho para escolher um antes de comprar. Uma empresa tem uma assinatura ativa por vez; assinar outro plano cancela o anterior |
| RN19 | Planos | Com o plano Ambos ativo, o comprador ganha 5% de desconto nos produtos e os pedidos dele aparecem primeiro (com o selo Prioridade) para a distribuidora |

## Etapas do pedido

```mermaid
stateDiagram-v2
    [*] --> aguardando_liberacao: cliente finaliza o checkout
    aguardando_liberacao --> em_separacao: fornecedor
    em_separacao --> abastecendo: fornecedor (entrega)
    abastecendo --> em_rota: fornecedor
    em_separacao --> pronto_retirada: fornecedor (retirada)
    em_rota --> entregue: cliente toca em Concluir entrega
    pronto_retirada --> entregue: cliente toca em Concluir retirada
    aguardando_liberacao --> cancelada: cliente ou fornecedor
    em_separacao --> cancelada: cliente ou fornecedor
    abastecendo --> cancelada: fornecedor
    em_rota --> cancelada: fornecedor
    pronto_retirada --> cancelada: fornecedor
    entregue --> [*]
    cancelada --> [*]
```

Em apresentações, `stock4event.pedidos.status-automatico=true` faz as etapas avançarem sozinhas a cada 60 segundos, mas elas param antes de "entregue": a conclusão é sempre do cliente.
