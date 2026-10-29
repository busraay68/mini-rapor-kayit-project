package org.example.miniraporkayit.repository;

import org.example.miniraporkayit.entity.RaporKayitEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface RaporKayitRepository extends
        JpaRepository<RaporKayitEntity, UUID>,
        JpaSpecificationExecutor<RaporKayitEntity> {

    boolean existsByRaporKayitNoIgnoreCase(String raporKayitNo);
}