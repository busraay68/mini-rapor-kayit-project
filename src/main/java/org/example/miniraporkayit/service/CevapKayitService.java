package org.example.miniraporkayit.service;

import lombok.RequiredArgsConstructor;
import org.example.miniraporkayit.dto.request.CevapKayitRequestDto;
import org.example.miniraporkayit.dto.response.CevapKayitResponseDto;
import org.example.miniraporkayit.entity.CevapKayitEntity;
import org.example.miniraporkayit.entity.RaporKayitEntity;
import org.example.miniraporkayit.mapper.CevapKayitMapper;
import org.example.miniraporkayit.repository.CevapKayitRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CevapKayitService {

    private final CevapKayitRepository cevapKayitRepository;
    private final CevapKayitMapper cevapKayitMapper;

    @Transactional
    public CevapKayitResponseDto cevapOlustur(CevapKayitRequestDto request, RaporKayitEntity raporKayit) {
        CevapKayitEntity cevapKayit = cevapKayitMapper.toCevapKayitEntity(request, raporKayit);
        CevapKayitEntity kaydedilenCevap = cevapKayitRepository.save(cevapKayit);
        return cevapKayitMapper.toCevapKayitResponse(kaydedilenCevap);
    }
}