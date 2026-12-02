package com.stock4event.backend.dto;

import java.math.BigDecimal;

/**
 * Valores de um pedido antes de ele ser criado: os mesmos que o servidor usa ao gravar.
 *
 * @param subtotal           soma dos produtos
 * @param descontoPlano      desconto do plano Ambos (5% dos produtos), ou zero
 * @param descontoPercentual 5 com o plano Ambos ativo, senão 0
 * @param planoDesconto      nome do plano que deu o desconto, ou null
 * @param total              subtotal - desconto + frete
 */
public record SimulacaoCompraResponseDTO(
        Long fornecedorId,
        BigDecimal subtotal,
        int paletes,
        FreteCalculoDTO frete,
        BigDecimal descontoPlano,
        int descontoPercentual,
        String planoDesconto,
        BigDecimal total
) {
}
