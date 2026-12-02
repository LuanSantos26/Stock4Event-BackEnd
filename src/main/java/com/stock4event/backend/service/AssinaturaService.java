package com.stock4event.backend.service;

import com.stock4event.backend.dto.AssinaturaDTO;
import com.stock4event.backend.dto.AssinaturaRequestDTO;
import com.stock4event.backend.dto.PlanoDTO;
import com.stock4event.backend.entity.Assinatura;
import com.stock4event.backend.entity.Empresa;
import com.stock4event.backend.exception.CadastroException;
import com.stock4event.backend.repository.AssinaturaRepository;
import com.stock4event.backend.repository.EmpresaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * Assinatura dos planos (pagamento simulado, como no checkout).
 * O plano Ambos dá 5% de desconto nas compras e prioridade nos pedidos.
 */
@Service
public class AssinaturaService {

    static final List<String> CICLOS = List.of("mensal", "anual");
    static final List<String> METODOS = List.of("pix", "credito", "debito", "boleto");

    @Autowired private AssinaturaRepository assinaturaRepository;
    @Autowired private EmpresaRepository empresaRepository;

    public List<PlanoDTO> listarPlanos(Long empresaId) {
        String tipo = empresaId != null
                ? empresaRepository.findById(empresaId).map(Empresa::getTipo).orElse(null)
                : null;
        String recomendado = empresaId != null
                ? PlanoCatalogo.recomendadoPara(tipo).map(PlanoCatalogo.Plano::codigo).orElse(null)
                : null;
        return PlanoCatalogo.todos().stream()
                .map(p -> new PlanoDTO(
                        p.codigo(), p.nome(), p.publico(),
                        p.precoMensal(), p.precoAnual(), p.equivalenteMensalAnual(), p.economiaAnual(),
                        p.beneficios(),
                        percentual(p.descontoCompras()),
                        p.prioridade(),
                        p == PlanoCatalogo.AMBOS,
                        p.codigo().equals(recomendado)))
                .toList();
    }

    public Optional<AssinaturaDTO> atual(Long empresaId) {
        return ativa(empresaId).map(this::toDTO);
    }

    @Transactional
    public AssinaturaDTO assinar(AssinaturaRequestDTO dto) {
        Empresa empresa = empresaRepository.findById(dto.getEmpresaId())
                .orElseThrow(() -> new CadastroException(HttpStatus.BAD_REQUEST, "Empresa não encontrada."));
        PlanoCatalogo.Plano plano = PlanoCatalogo.porCodigo(dto.getPlano())
                .orElseThrow(() -> new CadastroException(HttpStatus.BAD_REQUEST, "Plano inválido."));
        String ciclo = minusculo(dto.getCiclo());
        if (!CICLOS.contains(ciclo)) {
            throw new CadastroException(HttpStatus.BAD_REQUEST, "Escolha mensal ou anual.");
        }
        String metodo = minusculo(dto.getMetodoPagamento());
        if (!METODOS.contains(metodo)) {
            throw new CadastroException(HttpStatus.BAD_REQUEST, "Forma de pagamento inválida.");
        }
        // Troca de plano: a assinatura anterior é cancelada.
        for (Assinatura anterior : assinaturaRepository.findByEmpresaIdAndStatus(empresa.getId(), "ativa")) {
            anterior.setStatus("cancelada");
            anterior.setCanceladaEm(LocalDateTime.now());
            assinaturaRepository.save(anterior);
        }

        Assinatura assinatura = new Assinatura();
        assinatura.setEmpresa(empresa);
        assinatura.setPlano(plano.codigo());
        assinatura.setCiclo(ciclo);
        assinatura.setValor(plano.preco(ciclo));
        assinatura.setMetodoPagamento(metodo);
        assinatura.setStatusPagamento("boleto".equals(metodo) ? "pendente" : "aprovado");
        assinatura.setStatus("ativa");
        LocalDate hoje = LocalDate.now();
        assinatura.setValidaAte("anual".equals(ciclo) ? hoje.plusYears(1) : hoje.plusMonths(1));
        return toDTO(assinaturaRepository.save(assinatura));
    }

    @Transactional
    public AssinaturaDTO cancelar(Long id, Long empresaId) {
        Assinatura assinatura = assinaturaRepository.findById(id)
                .orElseThrow(() -> new CadastroException(HttpStatus.NOT_FOUND, "Assinatura não encontrada."));
        if (!assinatura.getEmpresa().getId().equals(empresaId)) {
            throw new CadastroException(HttpStatus.BAD_REQUEST, "Assinatura não pertence à empresa informada.");
        }
        if (!"cancelada".equals(assinatura.getStatus())) {
            assinatura.setStatus("cancelada");
            assinatura.setCanceladaEm(LocalDateTime.now());
            assinatura = assinaturaRepository.save(assinatura);
        }
        return toDTO(assinatura);
    }

    /** Plano em vigor: assinatura ativa e dentro da validade. */
    public Optional<PlanoCatalogo.Plano> planoAtivo(Long empresaId) {
        return ativa(empresaId).flatMap(a -> PlanoCatalogo.porCodigo(a.getPlano()));
    }

    /** Desconto do plano sobre o valor dos produtos (5% no Ambos), com 2 casas. */
    public BigDecimal descontoCompras(Long empresaId, BigDecimal subtotalProdutos) {
        if (subtotalProdutos == null) return BigDecimal.ZERO.setScale(2);
        BigDecimal percentual = planoAtivo(empresaId).map(PlanoCatalogo.Plano::descontoCompras).orElse(BigDecimal.ZERO);
        return subtotalProdutos.multiply(percentual).setScale(2, RoundingMode.HALF_UP);
    }

    public boolean temPrioridade(Long empresaId) {
        return planoAtivo(empresaId).map(PlanoCatalogo.Plano::prioridade).orElse(false);
    }

    private Optional<Assinatura> ativa(Long empresaId) {
        if (empresaId == null) return Optional.empty();
        LocalDate hoje = LocalDate.now();
        return assinaturaRepository.findFirstByEmpresaIdAndStatusOrderByIdDesc(empresaId, "ativa")
                .filter(a -> a.getValidaAte() == null || !a.getValidaAte().isBefore(hoje));
    }

    private AssinaturaDTO toDTO(Assinatura a) {
        PlanoCatalogo.Plano plano = PlanoCatalogo.porCodigo(a.getPlano()).orElse(null);
        return new AssinaturaDTO(
                a.getId(),
                a.getEmpresa().getId(),
                a.getPlano(),
                plano != null ? plano.nome() : a.getPlano(),
                a.getCiclo(),
                a.getValor(),
                a.getStatus(),
                a.getMetodoPagamento(),
                a.getStatusPagamento(),
                a.getIniciadaEm(),
                a.getValidaAte(),
                plano != null ? percentual(plano.descontoCompras()) : 0,
                plano != null && plano.prioridade());
    }

    static int percentual(BigDecimal fracao) {
        return fracao == null ? 0 : fracao.movePointRight(2).setScale(0, RoundingMode.HALF_UP).intValue();
    }

    private static String minusculo(String s) {
        return s == null ? "" : s.trim().toLowerCase(Locale.ROOT);
    }
}
