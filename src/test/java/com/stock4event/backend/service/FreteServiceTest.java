package com.stock4event.backend.service;

import com.stock4event.backend.dto.FreteCalculoDTO;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class FreteServiceTest {

    private static BigDecimal reais(String valor) {
        return new BigDecimal(valor);
    }

    @Test
    void mesmaCidadeCobraSeteReais() {
        FreteCalculoDTO frete = FreteService.calcular("Caruaru", "PE", "Caruaru", "PE", 0, reais("120.00"));
        assertEquals(FreteService.MESMA_CIDADE, frete.faixa());
        assertEquals(0, reais("7.00").compareTo(frete.valor()));
        assertFalse(frete.freteGratis());
        assertEquals(0, reais("380.00").compareTo(frete.faltaParaFreteGratis()));
    }

    @Test
    void cidadeComAcentoOuMaiusculaEhAMesma() {
        FreteCalculoDTO frete = FreteService.calcular("São José do Egito", "pe", " sao jose  do egito ", "PE", 0, reais("10"));
        assertEquals(FreteService.MESMA_CIDADE, frete.faixa());
    }

    @Test
    void mesmoEstadoCobraQuinzeReais() {
        FreteCalculoDTO frete = FreteService.calcular("Caruaru", "PE", "Recife", "PE", 0, reais("900.00"));
        assertEquals(FreteService.MESMO_ESTADO, frete.faixa());
        assertEquals(0, reais("15.00").compareTo(frete.valor()));
        assertFalse(frete.freteGratis(), "Frete grátis só vale na mesma cidade");
        assertNull(frete.faltaParaFreteGratis());
    }

    @Test
    void outroEstadoCobraTrintaReais() {
        FreteCalculoDTO frete = FreteService.calcular("Caruaru", "PE", "João Pessoa", "PB", 0, reais("50.00"));
        assertEquals(FreteService.OUTRO_ESTADO, frete.faixa());
        assertEquals(0, reais("30.00").compareTo(frete.valor()));
    }

    @Test
    void cadaPaleteSomaCincoReais() {
        FreteCalculoDTO frete = FreteService.calcular("Caruaru", "PE", "Recife", "PE", 3, reais("200.00"));
        assertEquals(3, frete.paletes());
        assertEquals(0, reais("15.00").compareTo(frete.adicionalPaletes()));
        assertEquals(0, reais("30.00").compareTo(frete.valor()));
        assertTrue(frete.descricao().contains("3 paletes"));
    }

    @Test
    void mesmaCidadeAcimaDeQuinhentosEhGratisMesmoComPaletes() {
        FreteCalculoDTO frete = FreteService.calcular("Caruaru", "PE", "Caruaru", "PE", 4, reais("500.00"));
        assertTrue(frete.freteGratis());
        assertEquals(0, BigDecimal.ZERO.compareTo(frete.valor()));
        assertNull(frete.faltaParaFreteGratis());
    }

    @Test
    void semUfDeDestinoContaComoOutroEstado() {
        FreteCalculoDTO frete = FreteService.calcular("Caruaru", "PE", "Caruaru", null, 0, reais("10"));
        assertEquals(FreteService.OUTRO_ESTADO, frete.faixa());
    }

    @Test
    void retiradaNaoTemFrete() {
        FreteCalculoDTO frete = FreteService.retirada(2);
        assertEquals(FreteService.RETIRADA, frete.faixa());
        assertEquals(0, BigDecimal.ZERO.compareTo(frete.valor()));
        assertEquals(2, frete.paletes());
    }
}
