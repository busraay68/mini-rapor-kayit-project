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
@RestController
@RequestMapping(ApiConstants.API_BASE_URL + ApiConstants.RAPORLAR)
@RequiredArgsConstructor
@Tag(name = SwaggerConstants.RAPOR_KAYIT_TAG_NAME, description = SwaggerConstants.RAPOR_KAYIT_TAG_DESC)
public class RaporKayitController {
    private final RaporKayitService raporKayitService;

    @GetMapping(ApiConstants.SORGULA)
    @Operation(summary = SwaggerConstants.SORGULA_SUMMARY, description = SwaggerConstants.SORGULA_DESC)
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = SwaggerConstants.SORGULA_200),
            @ApiResponse(responseCode = "400", description = SwaggerConstants.SORGULA_400)
    })
    public ResponseEntity<Page<RaporSorguResponseDto>> raporlariSorgula(
            @Valid @ParameterObject @ModelAttribute RaporSorguRequestDto request,
            @ParameterObject @PageableDefault(size = 10, sort = "duzenlemeTarihi", direction = Sort.Direction.DESC) Pageable pageable) {
        return ResponseEntity.ok(raporKayitService.raporlariSorgula(request, pageable));
    }

    @PostMapping
    @Operation(summary = SwaggerConstants.EKLE_SUMMARY, description = SwaggerConstants.EKLE_DESC)
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = SwaggerConstants.EKLE_201),
            @ApiResponse(responseCode = "400", description = SwaggerConstants.EKLE_400),
            @ApiResponse(responseCode = "404", description = SwaggerConstants.EKLE_404)
    })
    public ResponseEntity<RaporKayitResponseDto> raporEkle(
            @Valid @RequestBody RaporKayitRequestDto request,
            @SessionAttribute("kullaniciId") UUID kullaniciId) {
        return ResponseEntity.status(HttpStatus.CREATED).body(raporKayitService.raporEkle(request, kullaniciId));
    }

    @GetMapping("/{id}")
    @Operation(summary = SwaggerConstants.GORUNTULE_SUMMARY, description = SwaggerConstants.GORUNTULE_DESC)
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = SwaggerConstants.GORUNTULE_200),
            @ApiResponse(responseCode = "404", description = SwaggerConstants.GORUNTULE_404)
    })
    public ResponseEntity<RaporKayitResponseDto> raporGoruntule(@PathVariable UUID id) {
        return ResponseEntity.ok(raporKayitService.raporGoruntule(id));
    }

    @PutMapping("/{id}")
    @Operation(summary = SwaggerConstants.GUNCELLE_SUMMARY, description = SwaggerConstants.GUNCELLE_DESC)
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = SwaggerConstants.GUNCELLE_200),
            @ApiResponse(responseCode = "400", description = SwaggerConstants.GUNCELLE_400),
            @ApiResponse(responseCode = "404", description = SwaggerConstants.GUNCELLE_404),
            @ApiResponse(responseCode = "409", description = SwaggerConstants.GUNCELLE_409)
    })
    public ResponseEntity<RaporKayitResponseDto> raporGuncelle(@PathVariable UUID id,
                                                               @Valid @RequestBody GuncelleRaporKayitRequestDto request) {
        return ResponseEntity.ok(raporKayitService.raporGuncelle(id, request));
    }

    @PostMapping("/{id}/cevap")
    @Operation(summary = SwaggerConstants.CEVAP_SUMMARY, description = SwaggerConstants.CEVAP_DESC)
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = SwaggerConstants.CEVAP_201),
            @ApiResponse(responseCode = "400", description = SwaggerConstants.CEVAP_400),
            @ApiResponse(responseCode = "404", description = SwaggerConstants.CEVAP_404),
            @ApiResponse(responseCode = "409", description = SwaggerConstants.CEVAP_409)
    })
    public ResponseEntity<CevapKayitResponseDto> cevapKayit(@PathVariable UUID id,
                                                            @Valid @RequestBody CevapKayitRequestDto request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(raporKayitService.cevapKayit(id, request));
    }

    @PatchMapping("/{id}/iptal")
    @Operation(summary = SwaggerConstants.IPTAL_SUMMARY, description = SwaggerConstants.IPTAL_DESC)
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = SwaggerConstants.IPTAL_204),
            @ApiResponse(responseCode = "404", description = SwaggerConstants.IPTAL_404),
            @ApiResponse(responseCode = "409", description = SwaggerConstants.IPTAL_409)
    })
    public ResponseEntity<Void> iptalEt(@PathVariable UUID id) {
        raporKayitService.iptalEt(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/tahakkuk")
    @Operation(summary = SwaggerConstants.TAHAKKUK_SUMMARY, description = SwaggerConstants.TAHAKKUK_DESC)
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = SwaggerConstants.TAHAKKUK_200),
            @ApiResponse(responseCode = "404", description = SwaggerConstants.TAHAKKUK_404),
            @ApiResponse(responseCode = "409", description = SwaggerConstants.TAHAKKUK_409)
    })
    public ResponseEntity<TahakkukResponseDto> tahakkukKes(@PathVariable UUID id) {
        return ResponseEntity.ok(raporKayitService.tahakkukKes(id));
    }
}
