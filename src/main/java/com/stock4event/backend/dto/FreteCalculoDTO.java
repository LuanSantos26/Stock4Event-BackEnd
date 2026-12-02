package com.stock4event.backend.dto;

import java.math.BigDecimal;

/**
 * Resultado do cálculo do frete de um pedido (uma distribuidora).
 *
 * @param faixa                "mesma_cidade", "mesmo_estado", "outro_estado" ou "retirada"
 * @param faixaLabel           texto da faixa para mostrar no app
 * @param valorBase            valor da faixa, antes dos paletes
 * @param paletes              paletes fechados no pedido
 * @param adicionalPaletes     R$ 5,00 por palete
 * @param freteGratis          true quando a compra passou do valor do frete grátis
 * @param valor                frete cobrado
 * @param descricao            explicação curta do cálculo
 * @param faltaParaFreteGratis quanto falta em produtos para o frete grátis (só na mesma cidade), ou null
 */
public record FreteCalculoDTO(
        String faixa,
        String faixaLabel,
        BigDecimal valorBase,
        int paletes,
        BigDecimal adicionalPaletes,
        boolean freteGratis,
        BigDecimal valor,
        String descricao,
        BigDecimal faltaParaFreteGratis
) {
}
