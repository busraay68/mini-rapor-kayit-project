package org.example.miniraporkayit.dto.request;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor

public class RaporKayitRequestDto{

    @Pattern(regexp = "\\d{10}", message = "Vergi Kimlik No 10 haneli olmalıdır.")
    private String vergiKimlikNo;

    @Pattern(regexp = "\\d{11}", message = "T.C. Kimlik No 11 haneli olmalıdır.")
    private String tcKimlikNo;

    @NotBlank(message = "Ad Soyad / Ünvan zorunludur.")
    private String unvan;

    @NotNull(message = "Vergi kodu zorunludur.")
    private UUID vergiKoduId;

    @NotNull(message = "Ana rapor türü zorunludur.")
    private UUID anaRaporTuruId;

    @NotNull(message = "Rapor türü zorunludur.")
    private UUID raporTuruId;

    @NotNull(message = "Düzenleme tarihi zorunludur.")
    @PastOrPresent(message = "Düzenleme tarihi ileri bir tarih olamaz.")
    private LocalDate duzenlemeTarihi;

    @PastOrPresent(message = "Rapor tarihi ileri bir tarih olamaz.")
    private LocalDate raporTarihi;

    @Size(max = 50, message = "Rapor numarası en fazla 50 karakter olabilir.")
    private String raporNumarasi;

    @Size(max = 255, message = "Açıklama en fazla 255 karakter olabilir.")
    private String aciklama;

}
