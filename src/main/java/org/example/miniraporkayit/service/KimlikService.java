package org.example.miniraporkayit.service;

import lombok.RequiredArgsConstructor;
import org.example.miniraporkayit.dto.request.KimlikRequestDto;
import org.example.miniraporkayit.dto.response.KimlikResponseDto;
import org.example.miniraporkayit.entity.KimlikEntity;
import org.example.miniraporkayit.mapper.KimlikMapper;
import org.example.miniraporkayit.repository.KimlikRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class KimlikService {

    private final KimlikRepository kimlikRepository;
    private final KimlikMapper kimlikMapper;

    @Transactional(readOnly = true)
    public KimlikResponseDto getUnvanByKimlikNo(KimlikRequestDto request) {
        KimlikEntity kimlik = kimlikAra(
                request.getVergiKimlikNo(),
                request.getTcKimlikNo()
        ).orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Kimlik numarasına ait kayıt bulunamadı."
        ));

        vknZorunlulugunuDogrula(kimlik.getVergiKimlikNo(), kimlik.getTcKimlikNo());
        return kimlikMapper.toResponseDto(kimlik);
    }

    @Transactional
    public KimlikResponseDto kimlikBelirle(String vkn, String tckn, String unvan) {
        KimlikEntity kimlik = kimlikHazirla(vkn, tckn, unvan);
        return kimlikMapper.toResponseDto(kimlikRepository.save(kimlik));
    }

    @Transactional
    public KimlikResponseDto kimlikGuncelle(String vkn, String tckn, String unvan) {
        if (!dolu(unvan)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Ünvan zorunludur.");
        }

        KimlikEntity kimlik = kimlikHazirla(vkn, tckn, unvan);
        kimlik.setUnvan(unvan.trim());

        return kimlikMapper.toResponseDto(kimlikRepository.save(kimlik));
    }

    @Transactional
    public String unvanBelirle(String vkn, String tckn, String unvan) {
        return kimlikBelirle(vkn, tckn, unvan).getUnvan();
    }

    @Transactional
    public String unvanGuncelle(String vkn, String tckn, String unvan) {
        return kimlikGuncelle(vkn, tckn, unvan).getUnvan();
    }

    private KimlikEntity kimlikHazirla(String vkn, String tckn, String unvan) {
        String temizVkn = temizle(vkn);
        String temizTckn = temizle(tckn);

        KimlikEntity kimlik = kimlikAra(temizVkn, temizTckn)
                .orElseGet(() -> {
                    if (!dolu(unvan)) {
                        throw new ResponseStatusException(
                                HttpStatus.BAD_REQUEST,
                                "Yeni kimlik için ünvan girilmelidir."
                        );
                    }
                    return KimlikEntity.builder()
                            .unvan(unvan.trim())
                            .build();
                });

        if (!dolu(kimlik.getVergiKimlikNo())) {
            kimlik.setVergiKimlikNo(temizVkn);
        }

        if (!dolu(kimlik.getTcKimlikNo())) {
            kimlik.setTcKimlikNo(temizTckn);
        }

        vknZorunlulugunuDogrula(kimlik.getVergiKimlikNo(), kimlik.getTcKimlikNo());
        return kimlik;
    }

    private Optional<KimlikEntity> kimlikAra(String vkn, String tckn) {
        String temizVkn = temizle(vkn);
        String temizTckn = temizle(tckn);

        if (!dolu(temizVkn) && !dolu(temizTckn)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "VKN veya TCKN girilmelidir.");
        }

        Optional<KimlikEntity> vknKaydi = dolu(temizVkn)
                ? kimlikRepository.findByVergiKimlikNo(temizVkn)
                : Optional.empty();

        Optional<KimlikEntity> tcknKaydi = dolu(temizTckn)
                ? kimlikRepository.findByTcKimlikNo(temizTckn)
                : Optional.empty();

        if (vknKaydi.isPresent() && tcknKaydi.isPresent()
                && !vknKaydi.get().getId().equals(tcknKaydi.get().getId())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "VKN ve TCKN farklı kimlik kayıtlarında bulunuyor."
            );
        }

        Optional<KimlikEntity> kimlik = vknKaydi.or(() -> tcknKaydi);

        kimlik.ifPresent(kayit -> {
            if (dolu(temizVkn) && dolu(kayit.getVergiKimlikNo())
                    && !temizVkn.equals(temizle(kayit.getVergiKimlikNo()))) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Mevcut kaydın VKN bilgisi farklı."
                );
            }

            if (dolu(temizTckn) && dolu(kayit.getTcKimlikNo())
                    && !temizTckn.equals(temizle(kayit.getTcKimlikNo()))) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Mevcut kaydın TCKN bilgisi farklı."
                );
            }
        });

        return kimlik;
    }

    private void vknZorunlulugunuDogrula(String vkn, String tckn) {
        if (dolu(tckn) && !dolu(vkn)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "TCKN bulunan kayıtlarda VKN de bulunmalıdır."
            );
        }
    }

    private String temizle(String deger) {
        return dolu(deger) ? deger.trim() : null;
    }

    private boolean dolu(String deger) {
        return deger != null && !deger.isBlank();
    }
}
