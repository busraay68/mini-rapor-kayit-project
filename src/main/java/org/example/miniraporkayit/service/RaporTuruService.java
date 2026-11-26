package org.example.miniraporkayit.service;
import org.example.miniraporkayit.constant.ExceptionCodeConstants;
import org.example.miniraporkayit.constant.MessageConstants;

import lombok.RequiredArgsConstructor;
import org.example.miniraporkayit.exception.BusinessRuleException;
import org.example.miniraporkayit.dto.response.RaporTuruResponseDto;
import org.example.miniraporkayit.entity.AnaRaporTuruEntity;
import org.example.miniraporkayit.entity.RaporTuruEntity;
import org.example.miniraporkayit.repository.RaporTuruRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RaporTuruService {

    private final RaporTuruRepository raporTuruRepository;

    public List<RaporTuruResponseDto> anaTureGoreGetir(UUID anaRaporTuruId) {
        return raporTuruRepository.findByAnaRaporTuruId_Id(anaRaporTuruId).stream()
                .map(entity -> new RaporTuruResponseDto(entity.getId(), entity.getKod(), entity.getAd(), null))
                .collect(Collectors.toList());
    }

    public RaporTuruEntity entityBul(UUID id) {
        return raporTuruRepository.findById(id)
                .orElseThrow(() -> BusinessRuleException.dogrulama(ExceptionCodeConstants.GECERSIZ_RAPOR_TURU, MessageConstants.GECERSIZ_RAPOR_TURU));
    }

    public void uyumlulukDogrula(RaporTuruEntity raporTuru, AnaRaporTuruEntity anaRaporTuru) {
        if (!raporTuru.getAnaRaporTuruId().getId().equals(anaRaporTuru.getId())) {
            throw BusinessRuleException.dogrulama(ExceptionCodeConstants.RAPOR_TURU_ANA_TUR_UYUMSUZ, MessageConstants.RAPOR_TURU_ANA_TUR_UYUMSUZ);
        }
    }
}