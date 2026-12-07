package org.example.miniraporkayit.repository;

import org.example.miniraporkayit.entity.AnaRaporTuruEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface AnaRaporTuruRepository extends JpaRepository<AnaRaporTuruEntity, UUID> {
}
