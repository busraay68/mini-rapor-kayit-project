package org.example.miniraporkayit.dto.request;

import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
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

public class GuncelleRaporKayitRequestDto {

    @Pattern(regexp = "\\d{10}", message = "Vergi Kimlik No 10 haneli olmalıdır.")
    private String vergiKimlikNo;

    @Pattern(regexp = "\\d{11}", message = "T.C. Kimlik No 11 haneli olmalıdır.")
    private String tcKimlikNo;
    private String unvan;
    private UUID vergiKoduId;
    private UUID anaRaporTuruId;
    private UUID raporTuruId;

    @PastOrPresent(message = "Düzenleme tarihi ileri bir tarih olamaz.")
    private LocalDate duzenlemeTarihi;

    @Size(max = 255, message = "Açıklama en fazla 255 karakter olabilir.")
    private String aciklama;

}
