package org.example.miniraporkayit.dto.request;

import org.example.miniraporkayit.constant.MessageConstants;
import jakarta.validation.constraints.*;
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

    @Pattern(regexp = "\\d{10}", message = MessageConstants.VALIDATION_VKN_UZUNLUK)
    private String vergiKimlikNo;

    @ValidTckn
    private String tcKimlikNo;

    @NotBlank(message = MessageConstants.VALIDATION_UNVAN_ZORUNLU)
    private String unvan;

    @NotNull(message = MessageConstants.VALIDATION_VERGI_KODU_ZORUNLU)
    private UUID vergiKoduId;

    @NotNull(message = MessageConstants.VALIDATION_ANA_RAPOR_TURU_ZORUNLU)
    private UUID anaRaporTuruId;

    @NotNull(message = MessageConstants.VALIDATION_RAPOR_TURU_ZORUNLU)
    private UUID raporTuruId;

    @NotNull(message = MessageConstants.VALIDATION_DUZENLEME_TARIHI_ZORUNLU)
    @PastOrPresent(message = MessageConstants.VALIDATION_DUZENLEME_TARIHI_GELECEK)
    private LocalDate duzenlemeTarihi;

    @NotNull(message = MessageConstants.VALIDATION_RAPOR_TARIHI_ZORUNLU)
    @PastOrPresent(message = MessageConstants.VALIDATION_RAPOR_TARIHI_GELECEK)
    private LocalDate raporTarihi;

    @NotBlank(message = MessageConstants.VALIDATION_RAPOR_NUMARASI_ZORUNLU)
    @Size(max = 50, message = MessageConstants.VALIDATION_RAPOR_NUMARASI_UZUNLUK)
    private String raporNumarasi;

    @Size(max = 255, message = MessageConstants.VALIDATION_ACIKLAMA_UZUNLUK)
    private String aciklama;

}
