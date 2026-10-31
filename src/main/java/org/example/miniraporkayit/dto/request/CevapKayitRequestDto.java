package org.example.miniraporkayit.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.example.miniraporkayit.entity.RaporKayitEntity;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor

public class CevapKayitRequestDto {
    private String raporKayitId;

    @NotBlank(message = "Cevap numarası zorunludur.")
    @Size(max = 20, message = "Cevap numarası en fazla 20 karakter olabilir.")
    private String cevapNumarasi;

    @NotNull(message = "Cevap tarihi zorunludur.")
    @PastOrPresent(message = "Cevap tarihi bugünden ileri olamaz.")
    private LocalDate cevapTarihi;

    @NotBlank(message = "Sonuç zorunludur.")
    @Size(max = 255, message = "Sonuç en fazla 255 karakter olabilir.")
    private String sonuc;
}
