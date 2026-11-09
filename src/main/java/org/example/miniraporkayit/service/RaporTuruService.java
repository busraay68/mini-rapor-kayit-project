package org.example.miniraporkayit.service;

import lombok.RequiredArgsConstructor;
import org.example.miniraporkayit.dto.response.RaporTuruResponseDto;
import org.example.miniraporkayit.entity.AnaRaporTuruEntity;
import org.example.miniraporkayit.entity.RaporTuruEntity;
import org.example.miniraporkayit.repository.RaporTuruRepository;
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
public class RaporTuruService {

    private final RaporTuruRepository raporTuruRepository;

    public List<RaporTuruResponseDto> anaTureGoreGetir(UUID anaRaporTuruId) {
        return raporTuruRepository.findByAnaRaporTuruId_Id(anaRaporTuruId).stream()
                .map(entity -> new RaporTuruResponseDto(entity.getId(), entity.getKod(), entity.getAd(), null))
                .collect(Collectors.toList());
    }

    public RaporTuruEntity entityBul(UUID id) {
        return raporTuruRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Rapor türü bulunamadı."));
    }

    public void uyumlulukDogrula(RaporTuruEntity raporTuru, AnaRaporTuruEntity anaRaporTuru) {
        if (!raporTuru.getAnaRaporTuruId().getId().equals(anaRaporTuru.getId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Seçilen rapor türü, ana rapor türüyle eşleşmiyor.");
        }
    }
}