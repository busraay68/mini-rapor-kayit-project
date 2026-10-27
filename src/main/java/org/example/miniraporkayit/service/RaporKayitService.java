
package org.example.miniraporkayit.service;

import lombok.RequiredArgsConstructor;
import org.example.miniraporkayit.dto.request.RaporKayitRequestDto;
import org.example.miniraporkayit.dto.request.RaporSorguRequestDto;
import org.example.miniraporkayit.dto.response.RaporKayitResponseDto;
import org.example.miniraporkayit.dto.response.RaporSorguResponseDto;
import org.example.miniraporkayit.entity.RaporKayitEntity;
import org.example.miniraporkayit.mapper.RaporKayitMapper;
import org.example.miniraporkayit.repository.RaporKayitRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RaporKayitService {

    private final RaporKayitRepository raporKayitRepository;
    private final RaporKayitMapper raporKayitMapper;

    public List<RaporSorguResponseDto> raporlariSorgula(
            RaporSorguRequestDto request) {

        List<RaporKayitEntity> entities =
                raporKayitRepository.raporlariDinamikFiltrele(request);

        return raporKayitMapper.toSorguResponseList(entities);
    }

    public RaporKayitResponseDto raporEkle(
            RaporKayitRequestDto request) {

        RaporKayitEntity entity =
                raporKayitMapper.toRaporKayitEntity(request);

        RaporKayitEntity savedEntity =
                raporKayitRepository.save(entity);

        return raporKayitMapper.toKayitResponse(savedEntity);
    }
}
