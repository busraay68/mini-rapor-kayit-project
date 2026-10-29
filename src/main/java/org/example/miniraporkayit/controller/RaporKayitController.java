package org.example.miniraporkayit.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.example.miniraporkayit.constant.ApiConstants;
import org.example.miniraporkayit.constant.SwaggerConstants;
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
    public ResponseEntity<List<RaporSorguResponseDto>> raporlariSorgula(
            @ParameterObject @ModelAttribute RaporSorguRequestDto request) {

        List<RaporSorguResponseDto> response = raporKayitService.raporlariSorgula(request);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = SwaggerConstants.EKLE_SUMMARY, description = SwaggerConstants.EKLE_DESC)
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = SwaggerConstants.EKLE_201),
            @ApiResponse(responseCode = "400", description = SwaggerConstants.EKLE_400)
    })
    @PostMapping
    public ResponseEntity<RaporKayitResponseDto> raporEkle(
            @RequestBody RaporKayitRequestDto request) {

        RaporKayitResponseDto response = raporKayitService.raporEkle(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}