package org.example.miniraporkayit.repository;

import org.example.miniraporkayit.entity.CevapKayitEntity;
import org.example.miniraporkayit.entity.RaporKayitEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface CevapKayitRepository extends JpaRepository<CevapKayitEntity, UUID> {

    boolean existsByRaporKayitId(RaporKayitEntity raporKayit);

    Optional<CevapKayitEntity> findByRaporKayitId(RaporKayitEntity raporKayit);
}
