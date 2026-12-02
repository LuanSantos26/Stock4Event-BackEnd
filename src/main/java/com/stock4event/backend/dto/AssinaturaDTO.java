package com.stock4event.backend.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record AssinaturaDTO(
        Long id,
        Long empresaId,
        String plano,
        String planoNome,
        String ciclo,
        BigDecimal valor,
        String status,
        String metodoPagamento,
        String statusPagamento,
        LocalDateTime iniciadaEm,
        LocalDate validaAte,
        int descontoComprasPercentual,
        boolean prioridade
) {
}
