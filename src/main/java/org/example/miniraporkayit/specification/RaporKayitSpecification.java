package org.example.miniraporkayit.specification;

import jakarta.persistence.criteria.Predicate;
import lombok.experimental.UtilityClass;
import org.example.miniraporkayit.dto.request.RaporSorguRequestDto;
import org.example.miniraporkayit.entity.RaporKayitEntity;
import org.springframework.data.jpa.domain.Specification;

import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Stream;

@UtilityClass
public class RaporKayitSpecification {

    public Specification<RaporKayitEntity> filtrele(RaporSorguRequestDto request) {
        return (root, query, cb) -> cb.and(
                Stream.of(
                        textFilter(request.getRaporKayitNo(), value -> cb.equal(root.get("raporKayitNo"), value)),
                        textFilter(request.getVergiKimlikNo(), value -> cb.equal(root.get("vergiKimlikNo"), value)),
                        textFilter(request.getTcKimlikNo(), value -> cb.equal(root.get("tcKimlikNo"), value)),
                        optionalFilter(request.getDuzenlemeTarihiBaslangic(), value -> cb.greaterThanOrEqualTo(root.get("duzenlemeTarihi"), value)),
                        optionalFilter(request.getDuzenlemeTarihiBitis(), value -> cb.lessThanOrEqualTo(root.get("duzenlemeTarihi"), value)),
                        optionalFilter(request.getAnaRaporTuruId(), value -> cb.equal(root.get("anaRaporTuruId").get("id"), value)),
                        optionalFilter(request.getRaporTuruId(), value -> cb.equal(root.get("raporTuruId").get("id"), value)),
                        optionalFilter(request.getDurum(), value -> cb.equal(root.get("durum"), value))
                ).flatMap(Optional::stream).toArray(Predicate[]::new)
        );
    }

    private Optional<Predicate> textFilter(String value, Function<String, Predicate> predicateFactory) {
        return Optional.ofNullable(value)
                .map(String::trim)
                .filter(text -> !text.isEmpty())
                .map(predicateFactory);
    }

    private <T> Optional<Predicate> optionalFilter(T value, Function<T, Predicate> predicateFactory) {
        return Optional.ofNullable(value).map(predicateFactory);
    }
}