package org.example.miniraporkayit.specification;

import jakarta.persistence.criteria.Predicate;
import lombok.experimental.UtilityClass;
import org.example.miniraporkayit.dto.request.RaporSorguRequestDto;
import org.example.miniraporkayit.entity.RaporKayitEntity;
import org.example.miniraporkayit.entity.RaporKayitEntity_;
import org.example.miniraporkayit.entity.AnaRaporTuruEntity_;
import org.example.miniraporkayit.entity.RaporTuruEntity_;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Stream;

@UtilityClass
public class RaporKayitSpecification {

    public Specification<RaporKayitEntity> filtrele(RaporSorguRequestDto f) {
        return (root, query, cb) -> {
            List<Predicate> p = new ArrayList<>();
            if (f.getRaporKayitNo() != null && !f.getRaporKayitNo().isBlank()) p.add(cb.equal(cb.lower(root.get(RaporKayitEntity_.raporKayitNo)), f.getRaporKayitNo().trim().toLowerCase()));
            if (f.getVergiKimlikNo() != null && !f.getVergiKimlikNo().isBlank()) p.add(cb.equal(cb.trim(root.get(RaporKayitEntity_.vergiKimlikNo)), f.getVergiKimlikNo().trim()));
            if (f.getTcKimlikNo() != null && !f.getTcKimlikNo().isBlank()) p.add(cb.equal(cb.trim(root.get(RaporKayitEntity_.tcKimlikNo)), f.getTcKimlikNo().trim()));
            if (f.getDuzenlemeTarihiBaslangic() != null) p.add(cb.greaterThanOrEqualTo(root.get(RaporKayitEntity_.duzenlemeTarihi), f.getDuzenlemeTarihiBaslangic()));
            if (f.getDuzenlemeTarihiBitis() != null) p.add(cb.lessThanOrEqualTo(root.get(RaporKayitEntity_.duzenlemeTarihi), f.getDuzenlemeTarihiBitis()));
            if (f.getAnaRaporTuruId() != null) p.add(cb.equal(root.get(RaporKayitEntity_.anaRaporTuruId).get(AnaRaporTuruEntity_.id), f.getAnaRaporTuruId()));
            if (f.getRaporTuruId() != null) p.add(cb.equal(root.get(RaporKayitEntity_.raporTuruId).get(RaporTuruEntity_.id), f.getRaporTuruId()));
            if (f.getDurum() != null) p.add(cb.equal(root.get(RaporKayitEntity_.durum), f.getDurum()));
            return cb.and(p.toArray(Predicate[]::new));
        };
    }
}