package org.example.miniraporkayit.repository;

import org.example.miniraporkayit.entity.RaporTuruEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface RaporTuruRepository extends JpaRepository<RaporTuruEntity, UUID> {
    List<RaporTuruEntity> findByAnaRaporTuruId_Id(UUID anaRaporTuruId);
}
