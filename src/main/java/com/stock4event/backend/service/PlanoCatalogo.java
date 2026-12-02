package com.stock4event.backend.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * Os três planos de assinatura do Stock4event: um para cada perfil.
 * O anual custa 10 mensalidades (2 meses grátis).
 */
public final class PlanoCatalogo {

    private PlanoCatalogo() {
    }

    public record Plano(
            String codigo,
            String nome,
            String publico,
            BigDecimal precoMensal,
            BigDecimal precoAnual,
            List<String> beneficios,
            BigDecimal descontoCompras,
            boolean prioridade
    ) {
        /** Quanto o anual sai por mês. */
        public BigDecimal equivalenteMensalAnual() {
            return precoAnual.divide(BigDecimal.valueOf(12), 2, RoundingMode.HALF_UP);
        }

        /** 12 mensalidades menos o anual. */
        public BigDecimal economiaAnual() {
            return precoMensal.multiply(BigDecimal.valueOf(12)).subtract(precoAnual).setScale(2, RoundingMode.HALF_UP);
        }

        public BigDecimal preco(String ciclo) {
            return "anual".equals(ciclo) ? precoAnual : precoMensal;
        }
    }

    public static final Plano CLIENTE = new Plano(
            "cliente", "Cliente", "Para quem compra",
            new BigDecimal("129.90"), new BigDecimal("1299.00"),
            List.of(
                    "Todas as distribuidoras em um só app",
                    "Compra por unidade ou palete",
                    "Retirada no galpão sem frete",
                    "Acompanha e confirma a entrega",
                    "Estoque por quiosque e PDV com Pix"),
            BigDecimal.ZERO, false);

    public static final Plano FORNECEDOR = new Plano(
            "fornecedor", "Fornecedor", "Para a distribuidora",
            new BigDecimal("149.90"), new BigDecimal("1499.00"),
            List.of(
                    "Vitrine dos produtos para os clientes",
                    "Aviso de cada novo pedido",
                    "Etapas da entrega com um toque",
                    "Confirmação de entrega pelo cliente",
                    "Relatórios em PDF ou planilha"),
            BigDecimal.ZERO, false);

    public static final Plano AMBOS = new Plano(
            "ambos", "Ambos", "Para quem compra e vende",
            new BigDecimal("249.90"), new BigDecimal("2499.00"),
            List.of(
                    "Tudo do plano Cliente",
                    "Tudo do plano Fornecedor",
                    "Um só login para comprar e vender",
                    "5% de desconto nas compras",
                    "Prioridade em pedidos, entregas e atendimento"),
            new BigDecimal("0.05"), true);

    private static final List<Plano> TODOS = List.of(CLIENTE, FORNECEDOR, AMBOS);

    public static List<Plano> todos() {
        return TODOS;
    }

    public static Optional<Plano> porCodigo(String codigo) {
        if (codigo == null) return Optional.empty();
        String c = codigo.trim().toLowerCase(Locale.ROOT);
        return TODOS.stream().filter(p -> p.codigo().equals(c)).findFirst();
    }

    /** Plano que combina com o tipo da conta (só uma sugestão: qualquer conta pode assinar qualquer plano). */
    public static Optional<Plano> recomendadoPara(String tipoEmpresa) {
        return switch (normalizarTipo(tipoEmpresa)) {
            case "CLIENTE", "COMPRADOR" -> Optional.of(CLIENTE);
            case "DISTRIBUIDOR" -> Optional.of(FORNECEDOR);
            case "AMBOS" -> Optional.of(AMBOS);
            default -> Optional.empty();
        };
    }

    static String normalizarTipo(String tipoEmpresa) {
        return tipoEmpresa == null || tipoEmpresa.isBlank() ? "COMPRADOR" : tipoEmpresa.trim().toUpperCase(Locale.ROOT);
    }
}
