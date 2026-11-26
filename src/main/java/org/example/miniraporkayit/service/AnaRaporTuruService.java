package org.example.miniraporkayit.service;
import org.example.miniraporkayit.constant.ExceptionCodeConstants;
import org.example.miniraporkayit.constant.MessageConstants;
import lombok.RequiredArgsConstructor;
import org.example.miniraporkayit.exception.BusinessRuleException;
import org.example.miniraporkayit.dto.response.AnaRaporTuruResponseDto;
import org.example.miniraporkayit.entity.AnaRaporTuruEntity;
import org.example.miniraporkayit.repository.AnaRaporTuruRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AnaRaporTuruService {

    private final AnaRaporTuruRepository anaRaporTuruRepository;

    public List<AnaRaporTuruResponseDto> tumunuGetir() {
        return anaRaporTuruRepository.findAll().stream()
                .map(entity -> new AnaRaporTuruResponseDto(entity.getId(), entity.getKod(), entity.getAd()))
                .collect(Collectors.toList());
    }

    public AnaRaporTuruEntity entityBul(UUID id) {
        return anaRaporTuruRepository.findById(id)
                .orElseThrow(() -> BusinessRuleException.dogrulama(ExceptionCodeConstants.GECERSIZ_ANA_RAPOR_TURU, MessageConstants.GECERSIZ_ANA_RAPOR_TURU));
    }
}