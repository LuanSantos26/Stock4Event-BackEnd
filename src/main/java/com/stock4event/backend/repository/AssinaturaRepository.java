package com.stock4event.backend.repository;

import com.stock4event.backend.entity.Assinatura;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AssinaturaRepository extends JpaRepository<Assinatura, Long> {
    Optional<Assinatura> findFirstByEmpresaIdAndStatusOrderByIdDesc(Long empresaId, String status);
    List<Assinatura> findByEmpresaIdAndStatus(Long empresaId, String status);
}
