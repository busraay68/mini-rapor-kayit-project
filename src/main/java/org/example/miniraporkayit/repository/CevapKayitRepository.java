package org.example.miniraporkayit.repository;

import org.example.miniraporkayit.entity.CevapKayitEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface CevapKayitRepository extends JpaRepository<CevapKayitEntity, UUID> {
}
