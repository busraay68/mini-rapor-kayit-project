package org.example.miniraporkayit.dto.response;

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

public class CevapKayitResponseDto {

    private UUID id;
    private String cevapNumarasi;
    private LocalDate cevapTarihi;
    private String sonuc;
}
