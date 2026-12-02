package com.stock4event.backend.controller;

import com.stock4event.backend.dto.AssinaturaDTO;
import com.stock4event.backend.dto.AssinaturaRequestDTO;
import com.stock4event.backend.dto.PlanoDTO;
import com.stock4event.backend.service.AssinaturaService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Planos (Cliente, Fornecedor, Ambos) e a assinatura da empresa. */
@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class PlanoController {

    @Autowired private AssinaturaService assinaturaService;

    /** Os três planos. Com empresaId, marca o recomendado e os que a conta pode assinar. */
    @GetMapping("/planos")
    public List<PlanoDTO> listar(@RequestParam(required = false) Long empresaId) {
        return assinaturaService.listarPlanos(empresaId);
    }

    /** Assinatura em vigor da empresa (204 quando não tem). */
    @GetMapping("/assinaturas/atual")
    public ResponseEntity<AssinaturaDTO> atual(@RequestParam Long empresaId) {
        return assinaturaService.atual(empresaId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.noContent().build());
    }

    @PostMapping("/assinaturas")
    public ResponseEntity<AssinaturaDTO> assinar(@Valid @RequestBody AssinaturaRequestDTO dto) {
        return ResponseEntity.status(201).body(assinaturaService.assinar(dto));
    }

    @PatchMapping("/assinaturas/{id}/cancelar")
    public AssinaturaDTO cancelar(@PathVariable Long id, @RequestParam Long empresaId) {
        return assinaturaService.cancelar(id, empresaId);
    }
}
