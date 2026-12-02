package com.stock4event.backend.service;

import com.stock4event.backend.dto.FreteCalculoDTO;
import com.stock4event.backend.entity.EnderecoEntrega;
import com.stock4event.backend.entity.Empresa;
import com.stock4event.backend.repository.EnderecoEntregaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.NumberFormat;
import java.text.Normalizer;
import java.util.Locale;

/**
 * Frete por região + paletes, calculado no servidor.
 *
 * <ul>
 *   <li>Mesma cidade da distribuidora: R$ 7,00</li>
 *   <li>Mesmo estado: R$ 15,00</li>
 *   <li>Outro estado: R$ 30,00</li>
 *   <li>Mais R$ 5,00 por palete fechado</li>
 *   <li>Grátis na mesma cidade quando os produtos somam R$ 500,00 ou mais</li>
 *   <li>Retirada no local: sem frete</li>
 * </ul>
 *
 * A origem é o endereço principal da distribuidora. Sem endereço cadastrado, vale a cidade padrão
 * ({@code stock4event.frete.cidade-padrao} / {@code stock4event.frete.uf-padrao}, Caruaru-PE).
 */
@Service
public class FreteService {

    public static final String MESMA_CIDADE = "mesma_cidade";
    public static final String MESMO_ESTADO = "mesmo_estado";
    public static final String OUTRO_ESTADO = "outro_estado";
    public static final String RETIRADA = "retirada";

    public static final BigDecimal FRETE_MESMA_CIDADE = new BigDecimal("7.00");
    public static final BigDecimal FRETE_MESMO_ESTADO = new BigDecimal("15.00");
    public static final BigDecimal FRETE_OUTRO_ESTADO = new BigDecimal("30.00");
    public static final BigDecimal ADICIONAL_POR_PALETE = new BigDecimal("5.00");
    public static final BigDecimal FRETE_GRATIS_A_PARTIR_DE = new BigDecimal("500.00");

    private static final BigDecimal ZERO = BigDecimal.ZERO.setScale(2);
    private static final Locale PT_BR = Locale.forLanguageTag("pt-BR");

    @Autowired private EnderecoEntregaRepository enderecoRepository;

    @Value("${stock4event.frete.cidade-padrao:Caruaru}")
    private String cidadePadrao = "Caruaru";

    @Value("${stock4event.frete.uf-padrao:PE}")
    private String ufPadrao = "PE";

    /** Frete de entrega: da distribuidora até o endereço do cliente. */
    public FreteCalculoDTO calcularEntrega(Empresa fornecedora, EnderecoEntrega destino, int paletes, BigDecimal subtotalProdutos) {
        EnderecoEntrega origem = fornecedora == null || fornecedora.getId() == null ? null
                : enderecoRepository.findByEmpresaIdOrderByPrincipalDescApelidoAsc(fornecedora.getId())
                        .stream().findFirst().orElse(null);
        String cidadeOrigem = origem != null && temTexto(origem.getCidade()) ? origem.getCidade() : cidadePadrao;
        String ufOrigem = origem != null && temTexto(origem.getUf()) ? origem.getUf() : ufPadrao;
        return calcular(
                cidadeOrigem, ufOrigem,
                destino != null ? destino.getCidade() : null,
                destino != null ? destino.getUf() : null,
                paletes, subtotalProdutos);
    }

    /** Retirada no galpão da distribuidora: não tem frete. */
    public static FreteCalculoDTO retirada(int paletes) {
        return new FreteCalculoDTO(RETIRADA, label(RETIRADA), ZERO, Math.max(0, paletes), ZERO, false, ZERO,
                "Retirada no local: sem frete", null);
    }

    /** Regra do frete, sem banco: usada pelo serviço e pelos testes. */
    public static FreteCalculoDTO calcular(
            String cidadeOrigem, String ufOrigem,
            String cidadeDestino, String ufDestino,
            int paletes, BigDecimal subtotalProdutos) {

        String uo = uf(ufOrigem);
        String ud = uf(ufDestino);
        String co = normalizar(cidadeOrigem);
        String cd = normalizar(cidadeDestino);

        String faixa;
        BigDecimal base;
        if (!ud.isEmpty() && ud.equals(uo) && !cd.isEmpty() && cd.equals(co)) {
            faixa = MESMA_CIDADE;
            base = FRETE_MESMA_CIDADE;
        } else if (!ud.isEmpty() && ud.equals(uo)) {
            faixa = MESMO_ESTADO;
            base = FRETE_MESMO_ESTADO;
        } else {
            faixa = OUTRO_ESTADO;
            base = FRETE_OUTRO_ESTADO;
        }

        int p = Math.max(0, paletes);
        BigDecimal adicional = ADICIONAL_POR_PALETE.multiply(BigDecimal.valueOf(p)).setScale(2, RoundingMode.HALF_UP);
        BigDecimal subtotal = subtotalProdutos != null ? subtotalProdutos : BigDecimal.ZERO;

        boolean mesmaCidade = MESMA_CIDADE.equals(faixa);
        boolean gratis = mesmaCidade && subtotal.compareTo(FRETE_GRATIS_A_PARTIR_DE) >= 0;
        BigDecimal valor = gratis ? ZERO : base.add(adicional).setScale(2, RoundingMode.HALF_UP);
        BigDecimal falta = mesmaCidade && !gratis
                ? FRETE_GRATIS_A_PARTIR_DE.subtract(subtotal).setScale(2, RoundingMode.HALF_UP)
                : null;

        String descricao;
        if (gratis) {
            descricao = "Frete grátis: compra a partir de " + moeda(FRETE_GRATIS_A_PARTIR_DE) + " na mesma cidade";
        } else {
            descricao = label(faixa) + ": " + moeda(base);
            if (p > 0) {
                descricao += " + " + p + (p == 1 ? " palete" : " paletes") + " × " + moeda(ADICIONAL_POR_PALETE);
            }
        }

        return new FreteCalculoDTO(faixa, label(faixa), base.setScale(2, RoundingMode.HALF_UP), p, adicional,
                gratis, valor, descricao, falta);
    }

    public static String label(String faixa) {
        if (faixa == null) return "Entrega";
        return switch (faixa) {
            case MESMA_CIDADE -> "Mesma cidade";
            case MESMO_ESTADO -> "Mesmo estado";
            case OUTRO_ESTADO -> "Outro estado";
            case RETIRADA -> "Retirada no local";
            default -> "Entrega";
        };
    }

    /** "São José" e "sao jose " viram a mesma cidade. */
    static String normalizar(String texto) {
        if (texto == null) return "";
        String semAcento = Normalizer.normalize(texto, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        return semAcento.trim().replaceAll("\\s+", " ").toLowerCase(Locale.ROOT);
    }

    private static String uf(String uf) {
        return uf == null ? "" : uf.trim().toUpperCase(Locale.ROOT);
    }

    private static boolean temTexto(String s) {
        return s != null && !s.isBlank();
    }

    private static String moeda(BigDecimal valor) {
        return NumberFormat.getCurrencyInstance(PT_BR).format(valor).replace(' ', ' ');
    }
}
