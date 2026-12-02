package com.stock4event.backend.dto;

import com.stock4event.backend.entity.ItemSolicitacaoCompra;
import com.stock4event.backend.entity.SolicitacaoCompra;
import com.stock4event.backend.service.FreteService;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Getter
public class SolicitacaoCompraResponseDTO {

    private final Long id;
    private final Long pedidoId;
    private final Long fornecedorId;
    private final String fornecedorNome;
    private final Long compradorId;
    private final String compradorNome;
    private final String status;
    private final BigDecimal valorTotal;
    private final String observacao;
    private final String metodoPagamento;
    private final String enderecoResumo;
    private final BigDecimal taxaEntrega;
    /** Faixa do frete (mesma_cidade, mesmo_estado, outro_estado, retirada) e o texto dela. */
    private final String freteFaixa;
    private final String freteFaixaLabel;
    /** Soma dos produtos, antes do desconto e do frete. */
    private final BigDecimal subtotalProdutos;
    private final BigDecimal descontoPlano;
    private final boolean prioridade;
    private final String tipoEntrega;
    private final LocalDateTime criadoEm;
    private final List<ItemSolicitacaoResponseDTO> itens;
    private final String statusLabel;
    private final List<StatusPedidoDTO> etapas;
    private final Integer previsaoEntregaMinutos;
    private final String previsaoEntregaLabel;

    public SolicitacaoCompraResponseDTO(
            SolicitacaoCompra solicitacao,
            List<ItemSolicitacaoCompra> itens,
            String statusLabel,
            List<StatusPedidoDTO> etapas,
            Integer previsaoEntregaMinutos,
            String previsaoEntregaLabel) {
        this.id = solicitacao.getId();
        this.pedidoId = solicitacao.getPedido() != null ? solicitacao.getPedido().getId() : null;
        this.fornecedorId = solicitacao.getEmpresaFornecedora().getId();
        this.fornecedorNome = solicitacao.getEmpresaFornecedora().getNome();
        this.compradorId = solicitacao.getEmpresaCompradora().getId();
        this.compradorNome = solicitacao.getEmpresaCompradora().getNome();
        this.status = solicitacao.getStatus();
        this.valorTotal = solicitacao.getValorTotal();
        this.observacao = solicitacao.getObservacao();
        this.metodoPagamento = solicitacao.getMetodoPagamento();
        this.enderecoResumo = solicitacao.getEnderecoResumo();
        this.taxaEntrega = solicitacao.getTaxaEntrega();
        this.tipoEntrega = solicitacao.getTipoEntrega() != null ? solicitacao.getTipoEntrega() : "entrega";
        this.freteFaixa = solicitacao.getFreteFaixa() != null
                ? solicitacao.getFreteFaixa()
                : ("retirada".equals(this.tipoEntrega) ? FreteService.RETIRADA : null);
        this.freteFaixaLabel = this.freteFaixa != null ? FreteService.label(this.freteFaixa) : null;
        this.subtotalProdutos = itens.stream()
                .map(ItemSolicitacaoCompra::getSubtotal)
                .filter(java.util.Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        this.descontoPlano = solicitacao.getDescontoPlano() != null ? solicitacao.getDescontoPlano() : BigDecimal.ZERO;
        this.prioridade = Boolean.TRUE.equals(solicitacao.getPrioridade());
        this.criadoEm = solicitacao.getCriadoEm();
        this.itens = itens.stream().map(ItemSolicitacaoResponseDTO::new).toList();
        this.statusLabel = statusLabel;
        this.etapas = etapas;
        this.previsaoEntregaMinutos = previsaoEntregaMinutos;
        this.previsaoEntregaLabel = previsaoEntregaLabel;
    }

    public SolicitacaoCompraResponseDTO(
            SolicitacaoCompra solicitacao,
            List<ItemSolicitacaoCompra> itens,
            String statusLabel,
            List<StatusPedidoDTO> etapas) {
        this(solicitacao, itens, statusLabel, etapas, null, null);
    }

    public SolicitacaoCompraResponseDTO(SolicitacaoCompra solicitacao, List<ItemSolicitacaoCompra> itens) {
        this(solicitacao, itens, null, List.of());
    }
}
