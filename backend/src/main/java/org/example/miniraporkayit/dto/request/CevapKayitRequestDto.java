package org.example.miniraporkayit.dto.request;

import org.example.miniraporkayit.constant.MessageConstants;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor

public class CevapKayitRequestDto {
    private String raporKayitId;

    @NotBlank(message = MessageConstants.VALIDATION_CEVAP_NUMARASI_ZORUNLU)
    @Size(max = 20, message = MessageConstants.VALIDATION_CEVAP_NUMARASI_UZUNLUK)
    private String cevapNumarasi;

    @NotNull(message = MessageConstants.VALIDATION_CEVAP_TARIHI_ZORUNLU)
    @PastOrPresent(message = MessageConstants.VALIDATION_CEVAP_TARIHI_GELECEK)
    private LocalDate cevapTarihi;

    @NotBlank(message = MessageConstants.VALIDATION_SONUC_ZORUNLU)
    @Size(max = 255, message = MessageConstants.VALIDATION_SONUC_UZUNLUK)
    private String sonuc;
}
