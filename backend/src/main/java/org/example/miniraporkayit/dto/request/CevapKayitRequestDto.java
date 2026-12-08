package org.example.miniraporkayit.dto.request;

import jakarta.validation.constraints.NotBlank;
import org.example.miniraporkayit.constant.MessageKeyConstants;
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

    @NotBlank(message = MessageKeyConstants.VALIDATION_CEVAP_NUMARASI_REQUIRED)
    @Size(max = 20, message = MessageKeyConstants.VALIDATION_CEVAP_NUMARASI_MAX_LENGTH)
    private String cevapNumarasi;

    @NotNull(message = MessageKeyConstants.VALIDATION_CEVAP_TARIHI_REQUIRED)
    @PastOrPresent(message = MessageKeyConstants.VALIDATION_CEVAP_TARIHI_FUTURE)
    private LocalDate cevapTarihi;

    @NotBlank(message = MessageKeyConstants.VALIDATION_SONUC_REQUIRED)
    @Size(max = 255, message = MessageKeyConstants.VALIDATION_SONUC_MAX_LENGTH)
    private String sonuc;
}
