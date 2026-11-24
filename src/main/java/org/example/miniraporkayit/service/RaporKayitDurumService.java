package org.example.miniraporkayit.service;

import org.example.miniraporkayit.entity.RaporKayitEntity;
import org.example.miniraporkayit.enumeration.DurumEnum;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.example.miniraporkayit.constant.MessageConstants;

@Service
public class RaporKayitDurumService {

    public void guncellenebilirOldugunuDogrula(
            RaporKayitEntity raporKayit) {

        if (raporKayit.getDurum() != DurumEnum.KAYITLI) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    MessageConstants.DURUM_GECISI_HATASI
            );
        }
    }

    public void durumGecisiniUygula(
            RaporKayitEntity raporKayit,
            DurumEnum hedefDurum) {

        boolean izinli = raporKayit.getDurum() == DurumEnum.KAYITLI
                && hedefDurum != DurumEnum.KAYITLI;

        if (!izinli) {
            ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    MessageConstants.BEKLENMEYEN_HATA
            );
        }

        raporKayit.setDurum(hedefDurum);
    }
}
