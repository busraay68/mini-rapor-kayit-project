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

    public Specification<RaporKayitEntity> filtrele(RaporSorguRequestDto filter) {
        return (root, query, cb) -> {
            List<Predicate> p = new ArrayList<>();
            if (filter.getRaporKayitNo() != null && !filter.getRaporKayitNo().isBlank()) p.add(cb.equal(cb.lower(root.get(RaporKayitEntity_.raporKayitNo)), filter.getRaporKayitNo().trim().toLowerCase()));
            if (filter.getVergiKimlikNo() != null && !filter.getVergiKimlikNo().isBlank()) p.add(cb.equal(cb.trim(root.get(RaporKayitEntity_.vergiKimlikNo)), filter.getVergiKimlikNo().trim()));
            if (filter.getTcKimlikNo() != null && !filter.getTcKimlikNo().isBlank()) p.add(cb.equal(cb.trim(root.get(RaporKayitEntity_.tcKimlikNo)), filter.getTcKimlikNo().trim()));
            if (filter.getDuzenlemeTarihiBaslangic() != null) p.add(cb.greaterThanOrEqualTo(root.get(RaporKayitEntity_.duzenlemeTarihi), filter.getDuzenlemeTarihiBaslangic()));
            if (filter.getDuzenlemeTarihiBitis() != null) p.add(cb.lessThanOrEqualTo(root.get(RaporKayitEntity_.duzenlemeTarihi), filter.getDuzenlemeTarihiBitis()));
            if (filter.getAnaRaporTuruId() != null) p.add(cb.equal(root.get(RaporKayitEntity_.anaRaporTuruId).get(AnaRaporTuruEntity_.id), filter.getAnaRaporTuruId()));
            if (filter.getRaporTuruId() != null) p.add(cb.equal(root.get(RaporKayitEntity_.raporTuruId).get(RaporTuruEntity_.id), filter.getRaporTuruId()));
            if (filter.getDurum() != null) p.add(cb.equal(root.get(RaporKayitEntity_.durum), filter.getDurum()));
            return cb.and(p.toArray(Predicate[]::new));
        };
    }
}