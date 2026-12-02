package com.stock4event.backend.controller;

import com.stock4event.backend.dto.SimulacaoCompraRequestDTO;
import com.stock4event.backend.dto.SimulacaoCompraResponseDTO;
import com.stock4event.backend.dto.SolicitacaoCompraRequestDTO;
import com.stock4event.backend.dto.SolicitacaoCompraResponseDTO;
import com.stock4event.backend.dto.StatusSolicitacaoRequestDTO;
import com.stock4event.backend.service.SolicitacaoCompraService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/solicitacoes-compra")
@CrossOrigin(origins = "*")
public class SolicitacaoCompraController {

    @Autowired private SolicitacaoCompraService solicitacaoCompraService;

    @GetMapping
    public List<SolicitacaoCompraResponseDTO> listar(
            @RequestParam Long empresaCompradoraId) {
        return solicitacaoCompraService.listarPorComprador(empresaCompradoraId);
    }

    @PostMapping
    public ResponseEntity<SolicitacaoCompraResponseDTO> criar(
            @Valid @RequestBody SolicitacaoCompraRequestDTO dto) {
        return ResponseEntity.status(201).body(solicitacaoCompraService.criar(dto));
    }

    /** Frete, desconto do plano e total de um pedido, antes de criar (não grava nada). */
    @PostMapping("/simular")
    public SimulacaoCompraResponseDTO simular(@Valid @RequestBody SimulacaoCompraRequestDTO dto) {
        return solicitacaoCompraService.simular(dto);
    }

    @GetMapping("/{id}")
    public SolicitacaoCompraResponseDTO obter(
            @PathVariable Long id,
            @RequestParam Long empresaCompradoraId) {
        return solicitacaoCompraService.obterPorId(id, empresaCompradoraId);
    }

    /** Pedidos recebidos pelo fornecedor. */
    @GetMapping("/recebidas")
    public List<SolicitacaoCompraResponseDTO> listarRecebidas(@RequestParam Long empresaFornecedoraId) {
        return solicitacaoCompraService.listarRecebidas(empresaFornecedoraId);
    }

    @PatchMapping("/{id}/status")
    public SolicitacaoCompraResponseDTO atualizarStatus(
            @PathVariable Long id,
            @Valid @RequestBody StatusSolicitacaoRequestDTO dto) {
        return solicitacaoCompraService.atualizarStatus(id, dto.getEmpresaFornecedoraId(), dto.getStatus());
    }

    /** Cliente confirma que recebeu (ou retirou) o pedido: último passo da logística. */
    @PatchMapping("/{id}/concluir")
    public SolicitacaoCompraResponseDTO concluir(
            @PathVariable Long id,
            @RequestParam Long empresaCompradoraId) {
        return solicitacaoCompraService.concluirPeloComprador(id, empresaCompradoraId);
    }

    @PatchMapping("/{id}/cancelar")
    public SolicitacaoCompraResponseDTO cancelar(
            @PathVariable Long id,
            @RequestParam Long empresaCompradoraId) {
        return solicitacaoCompraService.cancelarPeloComprador(id, empresaCompradoraId);
    }
}
