package org.example.miniraporkayit.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import org.example.miniraporkayit.constant.MessageKeyConstants;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.example.miniraporkayit.enumeration.DurumEnum;
import org.example.miniraporkayit.validation.ValidTckn;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor

public class RaporSorguRequestDto {
    private String raporKayitNo;

    @Pattern(regexp = "\\d{10}", message = MessageKeyConstants.VALIDATION_VKN_LENGTH)
    private String vergiKimlikNo;

    @ValidTckn
    private String tcKimlikNo;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    @Schema(type = "string", format = "date", example = "2026-10-01")
    private LocalDate duzenlemeTarihiBaslangic;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    @Schema(type = "string", format = "date", example = "2026-10-22")
    private LocalDate duzenlemeTarihiBitis;

    private UUID anaRaporTuruId;
    private UUID raporTuruId;
    private DurumEnum durum;
}
