package com.stock4event.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class AssinaturaRequestDTO {

    @NotNull(message = "Informe a empresa.")
    private Long empresaId;

    /** "cliente", "fornecedor" ou "ambos". */
    @NotBlank(message = "Escolha um plano.")
    @Size(max = 20)
    private String plano;

    /** "mensal" ou "anual". */
    @NotBlank(message = "Escolha mensal ou anual.")
    @Size(max = 10)
    private String ciclo;

    /** "pix", "credito", "debito" ou "boleto" (pagamento simulado). */
    @NotBlank(message = "Escolha a forma de pagamento.")
    @Size(max = 20)
    private String metodoPagamento;
}
