package org.example.miniraporkayit.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.miniraporkayit.constant.ApiConstants;
import org.example.miniraporkayit.constant.SwaggerConstants;
import org.example.miniraporkayit.dto.request.*;
import org.example.miniraporkayit.dto.response.*;
import org.example.miniraporkayit.service.RaporKayitService;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@CrossOrigin(origins = "http://localhost:4200")
@Tag(name = SwaggerConstants.RAPOR_KAYIT_TAG_NAME, description = SwaggerConstants.RAPOR_KAYIT_TAG_DESC)
@RestController
@RequestMapping(ApiConstants.API_BASE_URL + ApiConstants.RAPORLAR)
@RequiredArgsConstructor
public class RaporKayitController {

    private final RaporKayitService raporKayitService;

    @Operation(summary = SwaggerConstants.SORGULA_SUMMARY, description = SwaggerConstants.SORGULA_DESC)
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = SwaggerConstants.SORGULA_200),
            @ApiResponse(responseCode = "400", description = SwaggerConstants.SORGULA_400)
    })
    @GetMapping(ApiConstants.SORGULA)
    public ResponseEntity<Page<RaporSorguResponseDto>> raporlariSorgula(
            @Valid @ParameterObject @ModelAttribute RaporSorguRequestDto request,
            @ParameterObject @PageableDefault(size = 10, sort = "duzenlemeTarihi", direction = Sort.Direction.DESC) Pageable pageable) {
        return ResponseEntity.ok(raporKayitService.raporlariSorgula(request, pageable));
    }

    @Operation(summary = SwaggerConstants.EKLE_SUMMARY, description = SwaggerConstants.EKLE_DESC)
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = SwaggerConstants.EKLE_201),
            @ApiResponse(responseCode = "400", description = SwaggerConstants.EKLE_400)
    })
    @PostMapping
    public ResponseEntity<RaporKayitResponseDto> raporEkle(@Valid @RequestBody RaporKayitRequestDto request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(raporKayitService.raporEkle(request));
    }

    @Operation(summary = SwaggerConstants.GORUNTULE_SUMMARY, description = SwaggerConstants.GORUNTULE_DESC)
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = SwaggerConstants.GORUNTULE_200),
            @ApiResponse(responseCode = "404", description = SwaggerConstants.GORUNTULE_404)
    })
    @GetMapping("/{id}")
    public ResponseEntity<RaporKayitResponseDto> raporGoruntule(@PathVariable UUID id) {
        return ResponseEntity.ok(raporKayitService.raporGoruntule(id));
    }

    @Operation(summary = SwaggerConstants.GUNCELLE_SUMMARY, description = SwaggerConstants.GUNCELLE_DESC)
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = SwaggerConstants.GUNCELLE_200),
            @ApiResponse(responseCode = "400", description = SwaggerConstants.GUNCELLE_400)
    })
    @PutMapping("/{id}")
    public ResponseEntity<RaporKayitResponseDto> raporGuncelle(
            @PathVariable UUID id,
            @Valid @RequestBody GuncelleRaporKayitRequestDto request) {
        return ResponseEntity.ok(raporKayitService.raporGuncelle(id, request));
    }

    @Operation(summary = SwaggerConstants.CEVAP_SUMMARY, description = SwaggerConstants.CEVAP_DESC)
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = SwaggerConstants.CEVAP_200),
            @ApiResponse(responseCode = "400", description = SwaggerConstants.CEVAP_400)
    })
    @PostMapping("/{id}/cevap")
    public ResponseEntity<CevapKayitResponseDto> cevapKayit(
            @PathVariable UUID id,
            @Valid @RequestBody CevapKayitRequestDto request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(raporKayitService.cevapKayit(id, request));
    }

    @Operation(summary = SwaggerConstants.IPTAL_SUMMARY, description = SwaggerConstants.IPTAL_DESC)
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = SwaggerConstants.IPTAL_200),
            @ApiResponse(responseCode = "400", description = SwaggerConstants.IPTAL_400)
    })
    @PatchMapping("/{id}/iptal")
    public ResponseEntity<Void> iptalEt(@PathVariable UUID id) {
        raporKayitService.iptalEt(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = SwaggerConstants.TAHAKKUK_SUMMARY, description = SwaggerConstants.TAHAKKUK_DESC)
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = SwaggerConstants.TAHAKKUK_200),
            @ApiResponse(responseCode = "400", description = SwaggerConstants.TAHAKKUK_400)
    })
    @PostMapping("/{id}/tahakkuk")
    public ResponseEntity<TahakkukResponseDto> tahakkukKes(@PathVariable UUID id) {
        return ResponseEntity.ok(raporKayitService.tahakkukKes(id));
    }
}