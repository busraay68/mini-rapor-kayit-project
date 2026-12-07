package org.example.miniraporkayit.service;
import org.example.miniraporkayit.constant.ExceptionCodeConstants;
import org.example.miniraporkayit.constant.MessageConstants;

import lombok.RequiredArgsConstructor;
import org.example.miniraporkayit.exception.BusinessRuleException;
import org.example.miniraporkayit.dto.response.VergiKoduResponseDto;
import org.example.miniraporkayit.entity.VergiKoduEntity;
import org.example.miniraporkayit.repository.VergiKoduRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class VergiKoduService {

    private final VergiKoduRepository vergiKoduRepository;

    public List<VergiKoduResponseDto> tumunuGetir() {
        return vergiKoduRepository.findAll().stream()
                .map(entity -> new VergiKoduResponseDto(entity.getId(), entity.getKod(), entity.getAd()))
                .collect(Collectors.toList());
    }

    public VergiKoduEntity entityBul(UUID id) {
        return vergiKoduRepository.findById(id)
                .orElseThrow(() -> BusinessRuleException.dogrulama(ExceptionCodeConstants.GECERSIZ_VERGI_KODU, MessageConstants.GECERSIZ_VERGI_KODU));
    }
}