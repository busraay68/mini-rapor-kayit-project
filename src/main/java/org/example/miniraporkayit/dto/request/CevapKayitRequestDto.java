package org.example.miniraporkayit.dto.request;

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
    private String cevapNumarasi;
    private LocalDate cevapTarihi;
    private String sonuc;
}
