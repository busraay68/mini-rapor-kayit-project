package org.example.miniraporkayit.repository;

import org.example.miniraporkayit.dto.request.RaporSorguRequestDto;
import org.example.miniraporkayit.entity.RaporKayitEntity;
import org.example.miniraporkayit.enumeration.DurumEnum;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Repository
public interface RaporKayitRepository
        extends JpaRepository<RaporKayitEntity, UUID> {

    boolean existsByRaporKayitNoIgnoreCase(String raporKayitNo);

    @Query("SELECT r FROM RaporKayitEntity r WHERE " +
            "(:raporKayitNo IS NULL OR :raporKayitNo = '' OR r.raporKayitNo = :raporKayitNo) AND " +
            "(:vergiKimlikNo IS NULL OR :vergiKimlikNo = '' OR r.vergiKimlikNo = :vergiKimlikNo) AND " +
            "(:tcKimlikNo IS NULL OR :tcKimlikNo = '' OR r.tcKimlikNo = :tcKimlikNo) AND " +
            "(:baslangic IS NULL OR r.duzenlemeTarihi >= :baslangic) AND " +
            "(:bitis IS NULL OR r.duzenlemeTarihi <= :bitis) AND " +
            "(:anaRaporTuruId IS NULL OR r.raporTuruId.anaRaporTuruId.id = :anaRaporTuruId) AND " +
            "(:raporTuruId IS NULL OR r.raporTuruId.id = :raporTuruId) AND " +
            "(:durum IS NULL OR r.durum = :durum)")
    List<RaporKayitEntity> raporlariDinamikFiltrele(
            @Param("raporKayitNo") String raporKayitNo,
            @Param("vergiKimlikNo") String vergiKimlikNo,
            @Param("tcKimlikNo") String tcKimlikNo,
            @Param("baslangic") LocalDate baslangic,
            @Param("bitis") LocalDate bitis,
            @Param("anaRaporTuruId") UUID anaRaporTuruId,
            @Param("raporTuruId") UUID raporTuruId,
            @Param("durum") DurumEnum durum
    );

    default List<RaporKayitEntity> raporlariDinamikFiltrele(
            RaporSorguRequestDto request) {

        return raporlariDinamikFiltrele(
                request.getRaporKayitNo(),
                request.getVergiKimlikNo(),
                request.getTcKimlikNo(),
                request.getDuzenlemeTarihiBaslangic(),
                request.getDuzenlemeTarihiBitis(),
                request.getAnaRaporTuruId(),
                request.getRaporTuruId(),
                request.getDurum()
        );
    }
}