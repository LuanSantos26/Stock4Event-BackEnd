package com.stock4event.backend.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/** Itens de uma distribuidora na sacola, para calcular frete, desconto e total antes de pagar. */
@Data
public class SimulacaoCompraRequestDTO {

    @NotNull
    private Long empresaCompradoraId;

    @NotNull
    private Long empresaFornecedoraId;

    /** Obrigatório quando tipoEntrega = "entrega". */
    private Long enderecoEntregaId;

    /** "entrega" (padrão) ou "retirada". */
    @Size(max = 10)
    private String tipoEntrega;

    @Valid
    private List<ItemSolicitacaoRequestDTO> itens = new ArrayList<>();
}
