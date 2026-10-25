package org.example.miniraporkayit.repository;

import org.example.miniraporkayit.entity.VergiKoduEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface VergiKoduRepository extends JpaRepository<VergiKoduEntity, UUID> {
}
