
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
import java.util.UUID;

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
                "Kimlik numarasına ait ünvan bulunamadı."
        ));

        return kimlikMapper.toResponseDto(kimlik);
    }

    @Transactional
    public String unvanBelirle(String vkn, String tckn, String unvan) {

        Optional<KimlikEntity> mevcutKimlik = kimlikAra(vkn, tckn);

        if (mevcutKimlik.isPresent()) {
            return mevcutKimlik.get().getUnvan();
        }

        if (!dolu(unvan)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Yeni kimlik için ünvan girilmelidir."
            );
        }

        KimlikEntity yeniKimlik = KimlikEntity.builder()
                .vergiKimlikNo(dolu(vkn) ? vkn : null)
                .tcKimlikNo(dolu(tckn) ? tckn : null)
                .unvan(unvan.trim())
                .build();

        return kimlikRepository.save(yeniKimlik).getUnvan();
    }

    private Optional<KimlikEntity> kimlikAra(String vkn, String tckn) {

        if (!dolu(vkn) && !dolu(tckn)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "VKN veya TCKN girilmelidir."
            );
        }

        Optional<KimlikEntity> vknKaydi = dolu(vkn)
                ? kimlikRepository.findByVergiKimlikNo(vkn)
                : Optional.empty();

        Optional<KimlikEntity> tcknKaydi = dolu(tckn)
                ? kimlikRepository.findByTcKimlikNo(tckn)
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
            if (dolu(vkn) && dolu(kayit.getVergiKimlikNo())
                    && !vkn.equals(kayit.getVergiKimlikNo())) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Mevcut kaydın VKN bilgisi farklı."
                );
            }

            if (dolu(tckn) && dolu(kayit.getTcKimlikNo())
                    && !tckn.equals(kayit.getTcKimlikNo())) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Mevcut kaydın TCKN bilgisi farklı."
                );
            }
        });

        return kimlik;
    }

    @Transactional
    public String unvanGuncelle(String vkn, String tckn, String unvan) {

        if (!dolu(unvan)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Ünvan zorunludur."
            );
        }

        KimlikEntity kimlik = kimlikAra(vkn, tckn)
                .orElseGet(() -> KimlikEntity.builder().build());

        if (dolu(vkn)) {
            kimlik.setVergiKimlikNo(vkn);
        }

        if (dolu(tckn)) {
            kimlik.setTcKimlikNo(tckn);
        }

        kimlik.setUnvan(unvan.trim());

        return kimlikRepository.save(kimlik).getUnvan();
    }

    private boolean dolu(String deger) {
        return deger != null && !deger.isBlank();
    }
}
