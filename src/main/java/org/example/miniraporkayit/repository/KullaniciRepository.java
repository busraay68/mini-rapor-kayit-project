package org.example.miniraporkayit.repository;

import org.example.miniraporkayit.entity.KullaniciEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface KullaniciRepository extends JpaRepository<KullaniciEntity, UUID> {
    Optional<KullaniciEntity> findByKullaniciKoduOrTcKimlikNo(String kullaniciKodu, String tcKimlikNo);
}
