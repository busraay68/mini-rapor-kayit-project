package org.example.miniraporkayit.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.example.miniraporkayit.enumeration.DurumEnum;

import java.time.LocalDate;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor

public class RaporKayitResponseDto {

    private UUID id;
    private String raporKayitNo;
    private String vergiKimlikNo;
    private String tcKimlikNo;
    private String unvan;
    private LocalDate duzenlemeTarihi;
    private LocalDate raporTarihi;
    private String raporNumarasi;
    private String tahakkukFisNo;
    private DurumEnum durum;
    private String aciklama;

    private String vergiKodu;
    private String vergiAdi;
    private String anaRaporTuruAdi;
    private String raporTuruAdi;
    private CevapKayitResponseDto cevapKayit;
}
