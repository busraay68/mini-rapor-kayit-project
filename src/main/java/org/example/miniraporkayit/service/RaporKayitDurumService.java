package org.example.miniraporkayit.service;
import org.example.miniraporkayit.constant.ExceptionCodeConstants;
import org.example.miniraporkayit.constant.MessageConstants;

import org.example.miniraporkayit.entity.RaporKayitEntity;
import org.example.miniraporkayit.enumeration.DurumEnum;
import org.example.miniraporkayit.exception.BusinessRuleException;
import org.springframework.stereotype.Service;


@Service
public class RaporKayitDurumService {

    public void guncellenebilirOldugunuDogrula(RaporKayitEntity raporKayit) {
        if (raporKayit.getDurum() != DurumEnum.KAYITLI) {
            throw BusinessRuleException.cakisma(ExceptionCodeConstants.RAPOR_GUNCELLEME_DURUMU_UYGUN_DEGIL, MessageConstants.RAPOR_GUNCELLEME_DURUMU_UYGUN_DEGIL);
        }
    }

    public void iptalEdilebilirOldugunuDogrula(RaporKayitEntity raporKayit) {
        if (raporKayit.getDurum() != DurumEnum.KAYITLI) {
            throw BusinessRuleException.cakisma(ExceptionCodeConstants.RAPOR_IPTAL_DURUMU_UYGUN_DEGIL, MessageConstants.RAPOR_IPTAL_DURUMU_UYGUN_DEGIL);
        }
    }

    public void durumGecisiniUygula(RaporKayitEntity raporKayit, DurumEnum hedefDurum) {
        DurumEnum mevcutDurum = raporKayit.getDurum();

        boolean izinli = switch (hedefDurum) {
            case CEVAPLANDI, IPTAL ->
                    mevcutDurum == DurumEnum.KAYITLI;

            case TAHAKKUK_KESILDI -> mevcutDurum == DurumEnum.KAYITLI;

            default -> false;
        };

        if (!izinli) {
            throw BusinessRuleException.cakisma(ExceptionCodeConstants.GECERSIZ_DURUM_GECISI, MessageConstants.GECERSIZ_DURUM_GECISI);
        }

        raporKayit.setDurum(hedefDurum);
    }
}
