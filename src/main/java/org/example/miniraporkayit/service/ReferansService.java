package org.example.miniraporkayit.service;

import lombok.RequiredArgsConstructor;
import org.example.miniraporkayit.dto.response.AnaRaporTuruResponseDto;
import org.example.miniraporkayit.dto.response.RaporTuruResponseDto;
import org.example.miniraporkayit.dto.response.VergiKoduResponseDto;
import org.example.miniraporkayit.repository.AnaRaporTuruRepository;
import org.example.miniraporkayit.repository.RaporTuruRepository;
import org.example.miniraporkayit.repository.VergiKoduRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ReferansService {

    private final RaporTuruRepository raporTuruRepository;
    private final AnaRaporTuruRepository anaRaporTuruRepository;
    private final VergiKoduRepository vergiKoduRepository;

    public List<AnaRaporTuruResponseDto> getAnaRaporTurleri() {
        return anaRaporTuruRepository.findAll().stream()
                .map(entity -> new AnaRaporTuruResponseDto(entity.getId(), entity.getKod(), entity.getAd()))
                .collect(Collectors.toList());
    }

    public List<RaporTuruResponseDto> getRaporTurleriByAnaTur(UUID anaRaporTuruId) {
        return raporTuruRepository.findByAnaRaporTuruId_Id(anaRaporTuruId).stream()
                .map(entity -> new RaporTuruResponseDto(entity.getId(), entity.getKod(), entity.getAd(), null))
                .collect(Collectors.toList());
    }

    public List<VergiKoduResponseDto> getVergiKodlari() {
        return vergiKoduRepository.findAll().stream()
                .map(entity -> new VergiKoduResponseDto(entity.getId(), entity.getKod(), entity.getAd()))
                .collect(Collectors.toList());
    }
}