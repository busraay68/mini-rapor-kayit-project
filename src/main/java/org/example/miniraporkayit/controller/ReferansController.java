package org.example.miniraporkayit.controller;

import lombok.RequiredArgsConstructor;
import org.example.miniraporkayit.constant.ApiConstants;
import org.example.miniraporkayit.dto.response.AnaRaporTuruResponseDto;
import org.example.miniraporkayit.dto.response.RaporTuruResponseDto;
import org.example.miniraporkayit.dto.response.VergiKoduResponseDto;
import org.example.miniraporkayit.service.AnaRaporTuruService;
import org.example.miniraporkayit.service.RaporTuruService;
import org.example.miniraporkayit.service.VergiKoduService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@CrossOrigin(origins = "http://localhost:4200")
@RestController
@RequestMapping(ApiConstants.API_BASE_URL + ApiConstants.REFERANS)
@RequiredArgsConstructor
public class ReferansController {

    private final AnaRaporTuruService anaRaporTuruService;
    private final RaporTuruService raporTuruService;
    private final VergiKoduService vergiKoduService;

    @GetMapping(ApiConstants.ANA_RAPOR_TURLERI)
    public ResponseEntity<List<AnaRaporTuruResponseDto>> getAnaRaporTurleri() {
        return ResponseEntity.ok(anaRaporTuruService.tumunuGetir());
    }

    @GetMapping(ApiConstants.ANA_RAPOR_TURLERI + "/{anaRaporTuruId}" + ApiConstants.RAPOR_TURLERI)
    public ResponseEntity<List<RaporTuruResponseDto>> getRaporTurleriByAnaTur(@PathVariable UUID anaRaporTuruId) {
        return ResponseEntity.ok(raporTuruService.anaTureGoreGetir(anaRaporTuruId));
    }

    @GetMapping(ApiConstants.VERGI_KODLARI)
    public ResponseEntity<List<VergiKoduResponseDto>> getVergiKodlari() {
        return ResponseEntity.ok(vergiKoduService.tumunuGetir());
    }
}