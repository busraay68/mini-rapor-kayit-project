package org.example.miniraporkayit.query;

import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.types.Predicate;
import com.querydsl.core.types.dsl.BooleanExpression;
import lombok.experimental.UtilityClass;
import org.example.miniraporkayit.dto.request.RaporSorguRequestDto;
import org.example.miniraporkayit.entity.QRaporKayitEntity;
import org.example.miniraporkayit.enumeration.DurumEnum;

@UtilityClass
public class RaporKayitQuery {

    private final QRaporKayitEntity raporKayit = QRaporKayitEntity.raporKayitEntity;

    public Predicate filtrele(RaporSorguRequestDto request) {
        BooleanBuilder builder = new BooleanBuilder();

        if (request == null) {
            return builder;
        }

        addExpression(builder, raporKayitNo(request.getRaporKayitNo()));
        addExpression(builder, vergiKimlikNo(request.getVergiKimlikNo()));
        addExpression(builder, tcKimlikNo(request.getTcKimlikNo()));
        addExpression(builder, duzenlemeTarihiBaslangic(request.getDuzenlemeTarihiBaslangic()));
        addExpression(builder, duzenlemeTarihiBitis(request.getDuzenlemeTarihiBitis()));
        addExpression(builder, anaRaporTuruId(request.getAnaRaporTuruId()));
        addExpression(builder, raporTuruId(request.getRaporTuruId()));
        addExpression(builder, durum(request.getDurum()));

        return builder;
    }

    private void addExpression(BooleanBuilder builder, BooleanExpression expression) {
        if (expression != null) {
            builder.and(expression);
        }
    }

    private BooleanExpression raporKayitNo(String value) {
        return value == null || value.isBlank()
                ? null
                : raporKayit.raporKayitNo.equalsIgnoreCase(value);
    }

    private BooleanExpression vergiKimlikNo(String value) {
        return value == null || value.isBlank()
                ? null
                : raporKayit.vergiKimlikNo.eq(value);
    }

    private BooleanExpression tcKimlikNo(String value) {
        return value == null || value.isBlank()
                ? null
                : raporKayit.tcKimlikNo.eq(value);
    }

    private BooleanExpression duzenlemeTarihiBaslangic(java.time.LocalDate value) {
        return value == null
                ? null
                : raporKayit.duzenlemeTarihi.goe(value);
    }

    private BooleanExpression duzenlemeTarihiBitis(java.time.LocalDate value) {
        return value == null
                ? null
                : raporKayit.duzenlemeTarihi.loe(value);
    }

    private BooleanExpression anaRaporTuruId(java.util.UUID value) {
        return value == null
                ? null
                : raporKayit.anaRaporTuruId.id.eq(value);
    }

    private BooleanExpression raporTuruId(java.util.UUID value) {
        return value == null
                ? null
                : raporKayit.raporTuruId.id.eq(value);
    }

    private BooleanExpression durum(DurumEnum value) {
        return value == null
                ? null
                : raporKayit.durum.eq(value);
    }
}