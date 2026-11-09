package org.example.miniraporkayit.repository;

import org.example.miniraporkayit.entity.KimlikEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface KimlikRepository extends JpaRepository<KimlikEntity, UUID> {

    Optional<KimlikEntity> findByVergiKimlikNo(String vkn);
    Optional<KimlikEntity> findByTcKimlikNo(String tckn);

}
