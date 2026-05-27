package com.audifarma.clientes.infrastructure.adapter.out.persistence.repository;

import com.audifarma.clientes.infrastructure.adapter.out.persistence.entity.DireccionEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DireccionJpaRepository extends JpaRepository<DireccionEntity, Long> {
}
