package org.example.miniraporkayit.controller;

import lombok.RequiredArgsConstructor;
import org.example.miniraporkayit.constant.ApiConstants;
import org.example.miniraporkayit.dto.request.RaporKayitRequestDto;
import org.example.miniraporkayit.dto.request.RaporSorguRequestDto;
import org.example.miniraporkayit.dto.response.RaporKayitResponseDto;
import org.example.miniraporkayit.dto.response.RaporSorguResponseDto;
import org.example.miniraporkayit.service.RaporKayitService;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/raporlar")
@RequiredArgsConstructor
public class RaporKayitController {

    private final RaporKayitService raporKayitService;

    @GetMapping(ApiConstants.SORGULA)
    public ResponseEntity<List<RaporSorguResponseDto>> raporlariSorgula(
            @ParameterObject @ModelAttribute RaporSorguRequestDto request) {

        List<RaporSorguResponseDto> response =
                raporKayitService.raporlariSorgula(request);

        return ResponseEntity.ok(response);
    }

    @PostMapping
    public ResponseEntity<RaporKayitResponseDto> raporEkle(
            @RequestBody RaporKayitRequestDto request) {

        RaporKayitResponseDto response =
                raporKayitService.raporEkle(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

}