package com.stock4event.backend.dto;

import java.math.BigDecimal;
import java.util.List;

public record PlanoDTO(
        String codigo,
        String nome,
        String publico,
        BigDecimal precoMensal,
        BigDecimal precoAnual,
        BigDecimal equivalenteMensalAnual,
        BigDecimal economiaAnual,
        List<String> beneficios,
        int descontoComprasPercentual,
        boolean prioridade,
        boolean destaque,
        /** Combina com o tipo da conta (só uma sugestão: qualquer conta assina qualquer plano). */
        boolean recomendado
) {
}
