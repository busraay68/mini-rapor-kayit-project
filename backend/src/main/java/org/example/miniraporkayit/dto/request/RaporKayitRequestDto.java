package org.example.miniraporkayit.dto.request;

import jakarta.validation.constraints.*;
import org.example.miniraporkayit.constant.MessageKeyConstants;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.example.miniraporkayit.validation.ValidTckn;

import java.time.LocalDate;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor

public class RaporKayitRequestDto{

    @Pattern(regexp = "\\d{10}", message = MessageKeyConstants.VALIDATION_VKN_LENGTH)
    private String vergiKimlikNo;

    @ValidTckn
    private String tcKimlikNo;

    @NotBlank(message = MessageKeyConstants.VALIDATION_UNVAN_REQUIRED)
    private String unvan;

    @NotNull(message = MessageKeyConstants.VALIDATION_VERGI_KODU_ID_REQUIRED)
    private UUID vergiKoduId;

    @NotNull(message = MessageKeyConstants.VALIDATION_ANA_RAPOR_TURU_ID_REQUIRED)
    private UUID anaRaporTuruId;

    @NotNull(message = MessageKeyConstants.VALIDATION_RAPOR_TURU_ID_REQUIRED)
    private UUID raporTuruId;

    @NotNull(message = MessageKeyConstants.VALIDATION_DUZENLEME_TARIHI_REQUIRED)
    @PastOrPresent(message = MessageKeyConstants.VALIDATION_DUZENLEME_TARIHI_FUTURE)
    private LocalDate duzenlemeTarihi;

    @NotNull(message = MessageKeyConstants.VALIDATION_RAPOR_TARIHI_REQUIRED)
    @PastOrPresent(message = MessageKeyConstants.VALIDATION_RAPOR_TARIHI_FUTURE)
    private LocalDate raporTarihi;

    @NotBlank(message = MessageKeyConstants.VALIDATION_RAPOR_NUMARASI_REQUIRED)
    @Size(max = 50, message = MessageKeyConstants.VALIDATION_RAPOR_NUMARASI_MAX_LENGTH)
    private String raporNumarasi;

    @Size(max = 255, message = MessageKeyConstants.VALIDATION_ACIKLAMA_MAX_LENGTH)
    private String aciklama;

}
