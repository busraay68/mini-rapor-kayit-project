package org.example.miniraporkayit.dto.request;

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

public class GuncelleRaporKayitRequestDto {

    @Pattern(regexp = "\\d{10}", message = "Vergi Kimlik No 10 haneli olmalıdır.")
    private String vergiKimlikNo;

    @ValidTckn
    private String tcKimlikNo;

    @NotBlank
    private String unvan;

    @NotNull
    private UUID vergiKoduId;

    @NotNull
    private UUID anaRaporTuruId;

    @NotNull
    private UUID raporTuruId;

    @NotNull
    @PastOrPresent(message = "Düzenleme tarihi ileri bir tarih olamaz.")
    private LocalDate duzenlemeTarihi;

    @NotNull
    @PastOrPresent(message = "Rapor tarihi ileri bir tarih olamaz.")
    private LocalDate raporTarihi;

    @NotBlank(message = "Rapor numarası zorunludur.")
    @Size(max = 50)
    private String raporNumarasi;

    @Size(max = 255, message = "Açıklama en fazla 255 karakter olabilir.")
    private String aciklama;

}
