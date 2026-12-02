package com.stock4event.backend.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** Plano assinado por uma empresa. Só uma assinatura fica "ativa" por vez. */
@Entity
@Table(name = "assinaturas")
@Data
public class Assinatura {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "empresa_id", nullable = false)
    private Empresa empresa;

    /** "cliente", "fornecedor" ou "ambos". */
    @Column(nullable = false, length = 20)
    private String plano;

    /** "mensal" ou "anual". */
    @Column(nullable = false, length = 10)
    private String ciclo;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal valor;

    @Column(name = "metodo_pagamento", length = 20)
    private String metodoPagamento;

    /** Pagamento simulado: "aprovado" (Pix e cartão) ou "pendente" (boleto). */
    @Column(name = "status_pagamento", length = 20)
    private String statusPagamento;

    /** "ativa" ou "cancelada". */
    @Column(nullable = false, length = 20)
    private String status = "ativa";

    @CreationTimestamp
    @Column(name = "iniciada_em", updatable = false)
    private LocalDateTime iniciadaEm;

    @Column(name = "valida_ate")
    private LocalDate validaAte;

    @Column(name = "cancelada_em")
    private LocalDateTime canceladaEm;
}
