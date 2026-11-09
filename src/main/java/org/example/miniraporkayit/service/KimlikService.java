package org.example.miniraporkayit.service;

import lombok.RequiredArgsConstructor;
import org.example.miniraporkayit.dto.request.KimlikRequestDto;
import org.example.miniraporkayit.dto.response.KimlikResponseDto;
import org.example.miniraporkayit.entity.KimlikEntity;
import org.example.miniraporkayit.mapper.KimlikMapper;
import org.example.miniraporkayit.repository.KimlikRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class KimlikService {

    private final KimlikRepository kimlikRepository;
    private final KimlikMapper kimlikMapper;

    @Transactional(readOnly = true)
    public KimlikResponseDto getUnvanByKimlikNo(KimlikRequestDto request) {
        Optional<KimlikEntity> kimlikOpt = Optional.empty();

        if (request.getVergiKimlikNo() != null && !request.getVergiKimlikNo().isBlank()) {
            kimlikOpt = kimlikRepository.findByVergiKimlikNo(request.getVergiKimlikNo());
        } else if (request.getTcKimlikNo() != null && !request.getTcKimlikNo().isBlank()) {
            kimlikOpt = kimlikRepository.findByTcKimlikNo(request.getTcKimlikNo());
        }

        return kimlikOpt.map(kimlikMapper::toResponseDto)
                .orElseThrow(() -> new RuntimeException("Verilen kimlik numarasına ait unvan bulunamadı."));
    }

    @Transactional
    public void kaydetVeyaGuncelle(String vkn, String tckn, String unvan) {
        if ((vkn == null || vkn.isBlank()) && (tckn == null || tckn.isBlank())) return;
        if (unvan == null || unvan.isBlank()) return;

        Optional<KimlikEntity> kimlikOpt = Optional.empty();
        if (vkn != null && !vkn.isBlank()) {
            kimlikOpt = kimlikRepository.findByVergiKimlikNo(vkn);
        } else if (tckn != null && !tckn.isBlank()) {
            kimlikOpt = kimlikRepository.findByTcKimlikNo(tckn);
        }

        if (kimlikOpt.isPresent()) {
            KimlikEntity mevcutKimlik = kimlikOpt.get();

            if (!unvan.equals(mevcutKimlik.getUnvan())) {
                mevcutKimlik.setUnvan(unvan);
                kimlikRepository.save(mevcutKimlik);
            }
        } else {

            KimlikEntity yeniKimlik = KimlikEntity.builder()
                    .id(UUID.randomUUID())
                    .vergiKimlikNo((vkn != null && !vkn.isBlank()) ? vkn : null)
                    .tcKimlikNo((tckn != null && !tckn.isBlank()) ? tckn : null)
                    .unvan(unvan)
                    .build();

            kimlikRepository.save(yeniKimlik);
        }
    }
}