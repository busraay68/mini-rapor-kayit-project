package org.example.miniraporkayit.service;

import lombok.RequiredArgsConstructor;
import org.example.miniraporkayit.dto.response.AnaRaporTuruResponseDto;
import org.example.miniraporkayit.entity.AnaRaporTuruEntity;
import org.example.miniraporkayit.repository.AnaRaporTuruRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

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
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Ana rapor türü bulunamadı."));
    }
}