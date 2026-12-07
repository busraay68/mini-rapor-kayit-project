package org.example.miniraporkayit.service;
import org.example.miniraporkayit.constant.ExceptionCodeConstants;
import org.example.miniraporkayit.constant.MessageConstants;

import lombok.RequiredArgsConstructor;
import org.example.miniraporkayit.dto.request.KimlikRequestDto;
import org.example.miniraporkayit.dto.response.KimlikResponseDto;
import org.example.miniraporkayit.entity.KimlikEntity;
import org.example.miniraporkayit.exception.BusinessRuleException;
import org.example.miniraporkayit.mapper.KimlikMapper;
import org.example.miniraporkayit.repository.KimlikRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class KimlikService {
    private final KimlikRepository kimlikRepository;
    private final KimlikMapper kimlikMapper;

    public KimlikResponseDto getUnvanByKimlikNo(KimlikRequestDto request) {
        return kimlikBul(request.getVergiKimlikNo(), request.getTcKimlikNo());
    }

    public KimlikResponseDto kimlikBelirle(String vkn, String tckn, String unvan) {
        return kimlikBul(vkn, tckn);
    }

    public KimlikResponseDto kimlikGuncelle(String vkn, String tckn, String unvan) {
        return kimlikBul(vkn, tckn);
    }

    private KimlikResponseDto kimlikBul(String vkn, String tckn) {
        KimlikEntity kayit = kimlikAra(vkn, tckn)
                .orElseThrow(() -> BusinessRuleException.bulunamadi(ExceptionCodeConstants.KIMLIK_BULUNAMADI, MessageConstants.KIMLIK_BULUNAMADI));
        if (dolu(kayit.getTcKimlikNo()) && !dolu(kayit.getVergiKimlikNo())) {

            throw new IllegalStateException(MessageConstants.KIMLIK_MASTER_VKN_EKSIK);
        }
        if (!dolu(kayit.getUnvan())) {
            throw new IllegalStateException(MessageConstants.KIMLIK_MASTER_UNVAN_EKSIK);
        }
        KimlikResponseDto response = kimlikMapper.toResponseDto(kayit);
        if (response == null || !dolu(response.getUnvan())
                || (dolu(kayit.getVergiKimlikNo()) && !dolu(response.getVergiKimlikNo()))
                || (dolu(kayit.getTcKimlikNo()) && !dolu(response.getTcKimlikNo()))) {
            throw new IllegalStateException(MessageConstants.KIMLIK_RESPONSE_DONUSUM_HATASI);
        }
        return response;
    }

    private Optional<KimlikEntity> kimlikAra(String vkn, String tckn) {
        String temizVkn = temizle(vkn);
        String temizTckn = temizle(tckn);
        if (!dolu(temizVkn) && !dolu(temizTckn)) {
            throw BusinessRuleException.alan(ExceptionCodeConstants.KIMLIK_NUMARASI_ZORUNLU, "vergiKimlikNo", MessageConstants.VKN_TCKN_ZORUNLU);
        }
        Optional<KimlikEntity> vknKaydi = dolu(temizVkn)
                ? kimlikRepository.findByVergiKimlikNo(temizVkn) : Optional.empty();
        Optional<KimlikEntity> tcknKaydi = dolu(temizTckn)
                ? kimlikRepository.findByTcKimlikNo(temizTckn) : Optional.empty();

        if (vknKaydi.isPresent() && tcknKaydi.isPresent()
                && !vknKaydi.get().getId().equals(tcknKaydi.get().getId())) {
            throw BusinessRuleException.alan(ExceptionCodeConstants.KIMLIK_NUMARALARI_ESLESMIYOR, "tcKimlikNo", MessageConstants.KIMLIK_NUMARALARI_ESLESMIYOR);
        }
        Optional<KimlikEntity> kayit = vknKaydi.or(() -> tcknKaydi);
        kayit.ifPresent(k -> {
            if (dolu(temizVkn) && !temizVkn.equals(temizle(k.getVergiKimlikNo()))) {
                throw BusinessRuleException.alan(ExceptionCodeConstants.VKN_KIMLIKLE_ESLESMIYOR, "vergiKimlikNo", MessageConstants.VKN_KIMLIKLE_ESLESMIYOR);
            }
            if (dolu(temizTckn) && !temizTckn.equals(temizle(k.getTcKimlikNo()))) {
                throw BusinessRuleException.alan(ExceptionCodeConstants.TCKN_KIMLIKLE_ESLESMIYOR, "tcKimlikNo", MessageConstants.TCKN_KIMLIKLE_ESLESMIYOR);
            }
        });
        return kayit;
    }

    private String temizle(String deger) {
        return dolu(deger) ? deger.trim() : null;
    }

    private boolean dolu(String deger) {
        return deger != null && !deger.isBlank();
    }
}
