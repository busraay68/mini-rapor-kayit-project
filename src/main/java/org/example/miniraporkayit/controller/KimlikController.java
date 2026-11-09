package org.example.miniraporkayit.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.example.miniraporkayit.constant.ApiConstants;
import org.example.miniraporkayit.constant.SwaggerConstants;
import org.example.miniraporkayit.dto.request.KimlikRequestDto;
import org.example.miniraporkayit.dto.response.KimlikResponseDto;
import org.example.miniraporkayit.service.KimlikService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(ApiConstants.API_BASE_URL + ApiConstants.KIMLIK)
@RequiredArgsConstructor
@Tag(name = SwaggerConstants.KIMLIK_TAG_NAME, description = SwaggerConstants.KIMLIK_TAG_DESC)
public class KimlikController {

    private final KimlikService kimlikService;

    @GetMapping(ApiConstants.SORGULA)
    @Operation(summary = SwaggerConstants.KIMLIK_SORGULA_SUMMARY,
            description = SwaggerConstants.KIMLIK_SORGULA_DESC)
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = SwaggerConstants.KIMLIK_SORGULA_200),
            @ApiResponse(responseCode = "400", description = "İş kuralı ihlali (İkisi birden boş veya ikisi birden dolu olamaz)"),
            @ApiResponse(responseCode = "404", description = SwaggerConstants.KIMLIK_SORGULA_404)
    })
    public ResponseEntity<?> sorgula(@ParameterObject @Valid KimlikRequestDto request) {

        boolean isVknBlank = request.getVergiKimlikNo() == null || request.getVergiKimlikNo().isBlank();
        boolean isTcknBlank = request.getTcKimlikNo() == null || request.getTcKimlikNo().isBlank();

        if (isVknBlank && isTcknBlank) {
            return ResponseEntity.badRequest().body("VKN veya TCKN'den biri mutlaka girilmelidir.");
        }

        if (!isVknBlank && !isTcknBlank) {
            return ResponseEntity.badRequest().body("VKN ve TCKN aynı anda girilemez. Lütfen sorgulama için sadece birini kullanınız.");
        }

        KimlikResponseDto response = kimlikService.getUnvanByKimlikNo(request);
        return ResponseEntity.ok(response);
    }
}