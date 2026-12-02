package com.stock4event.backend.service;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class PlanoCatalogoTest {

    @Test
    void precosDosTresPlanos() {
        assertEquals(0, new BigDecimal("129.90").compareTo(PlanoCatalogo.CLIENTE.precoMensal()));
        assertEquals(0, new BigDecimal("149.90").compareTo(PlanoCatalogo.FORNECEDOR.precoMensal()));
        assertEquals(0, new BigDecimal("249.90").compareTo(PlanoCatalogo.AMBOS.precoMensal()));
        assertEquals(0, new BigDecimal("2499.00").compareTo(PlanoCatalogo.AMBOS.preco("anual")));
    }

    @Test
    void anualSaiComDoisMesesGratis() {
        assertEquals(0, new BigDecimal("259.80").compareTo(PlanoCatalogo.CLIENTE.economiaAnual()));
        assertEquals(0, new BigDecimal("108.25").compareTo(PlanoCatalogo.CLIENTE.equivalenteMensalAnual()));
        assertEquals(0, new BigDecimal("124.92").compareTo(PlanoCatalogo.FORNECEDOR.equivalenteMensalAnual()));
    }

    @Test
    void soAmbosTemDescontoEPrioridade() {
        assertEquals(5, AssinaturaService.percentual(PlanoCatalogo.AMBOS.descontoCompras()));
        assertTrue(PlanoCatalogo.AMBOS.prioridade());
        assertEquals(0, AssinaturaService.percentual(PlanoCatalogo.CLIENTE.descontoCompras()));
        assertFalse(PlanoCatalogo.FORNECEDOR.prioridade());
    }

    @Test
    void recomendaOPlanoDoTipoDaConta() {
        assertEquals("cliente", PlanoCatalogo.recomendadoPara("CLIENTE").orElseThrow().codigo());
        assertEquals("cliente", PlanoCatalogo.recomendadoPara(null).orElseThrow().codigo());
        assertEquals("fornecedor", PlanoCatalogo.recomendadoPara("DISTRIBUIDOR").orElseThrow().codigo());
        assertEquals("ambos", PlanoCatalogo.recomendadoPara("ambos").orElseThrow().codigo());
    }

    @Test
    void codigoAceitaMaiusculas() {
        assertTrue(PlanoCatalogo.porCodigo(" Ambos ").isPresent());
        assertTrue(PlanoCatalogo.porCodigo("premium").isEmpty());
    }
}
