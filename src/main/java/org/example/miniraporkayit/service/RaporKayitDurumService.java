package org.example.miniraporkayit.service;

import org.example.miniraporkayit.entity.RaporKayitEntity;
import org.example.miniraporkayit.enumeration.DurumEnum;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

@Service
public class RaporKayitDurumService {

    private static final Map<DurumEnum, List<DurumEnum>> IZINLI_DURUM_GECISLERI = Map.of(
            DurumEnum.KAYITLI, List.of(
                    DurumEnum.CEVAPLANDI,
                    DurumEnum.IPTAL,
                    DurumEnum.TAHAKKUK_KESILDI
            ),
            DurumEnum.CEVAPLANDI, List.of(),
            DurumEnum.IPTAL, List.of(),
            DurumEnum.TAHAKKUK_KESILDI, List.of()
    );

    public void guncellenebilirOldugunuDogrula(RaporKayitEntity raporKayit) {
        if (raporKayit.getDurum() != DurumEnum.KAYITLI) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Sadece KAYITLI durumdaki raporlar güncellenebilir."
            );
        }
    }

    public void durumGecisiniUygula(RaporKayitEntity raporKayit, DurumEnum yeniDurum) {
        List<DurumEnum> izinliDurumlar = IZINLI_DURUM_GECISLERI.get(raporKayit.getDurum());

        if (!izinliDurumlar.contains(yeniDurum)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Rapor " + raporKayit.getDurum() + " durumundan " + yeniDurum + " durumuna geçirilemez."
            );
        }

        raporKayit.setDurum(yeniDurum);
    }
}
