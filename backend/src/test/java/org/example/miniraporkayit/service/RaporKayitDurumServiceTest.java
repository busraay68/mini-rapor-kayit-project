package org.example.miniraporkayit.service;

import org.example.miniraporkayit.constant.ExceptionCodeConstants;
import org.example.miniraporkayit.entity.RaporKayitEntity;
import org.example.miniraporkayit.enumeration.DurumEnum;
import org.example.miniraporkayit.exception.BusinessRuleException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class RaporKayitDurumServiceTest {

    private final RaporKayitDurumService raporKayitDurumService = new RaporKayitDurumService();

    @Test
    void kayitliRaporCevaplanabilmeli() {
        var rapor = new RaporKayitEntity();
        rapor.setDurum(DurumEnum.KAYITLI);

        raporKayitDurumService.durumGecisiniUygula(rapor, DurumEnum.CEVAPLANDI);

        assertEquals(DurumEnum.CEVAPLANDI, rapor.getDurum());
    }

    @Test
    void kayitliRaporIptalEdilebilmeli() {
        var rapor = new RaporKayitEntity();
        rapor.setDurum(DurumEnum.KAYITLI);

        raporKayitDurumService.durumGecisiniUygula(rapor, DurumEnum.IPTAL);

        assertEquals(DurumEnum.IPTAL, rapor.getDurum());
    }

    @Test
    void kayitliRaporTahakkukDurumunaGecebilmeli() {
        var rapor = new RaporKayitEntity();
        rapor.setDurum(DurumEnum.KAYITLI);

        raporKayitDurumService.durumGecisiniUygula(rapor, DurumEnum.TAHAKKUK_KESILDI);

        assertEquals(DurumEnum.TAHAKKUK_KESILDI, rapor.getDurum());
    }

    @Test
    void cevaplananRaporGuncellenememeli() {
        var rapor = new RaporKayitEntity();
        rapor.setDurum(DurumEnum.CEVAPLANDI);

        var hata = assertThrows(BusinessRuleException.class,
                () -> raporKayitDurumService.guncellenebilirOldugunuDogrula(rapor));

        assertEquals(ExceptionCodeConstants.RAPOR_GUNCELLEME_DURUMU_UYGUN_DEGIL, hata.getKod());
    }

    @Test
    void iptalEdilenRaporTekrarIptalEdilememeli() {
        var rapor = new RaporKayitEntity();
        rapor.setDurum(DurumEnum.IPTAL);

        var hata = assertThrows(BusinessRuleException.class,
                () -> raporKayitDurumService.iptalEdilebilirOldugunuDogrula(rapor));

        assertEquals(ExceptionCodeConstants.RAPOR_IPTAL_DURUMU_UYGUN_DEGIL, hata.getKod());
    }
}

