package org.example.miniraporkayit.dto.request;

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

public class RaporSorguRequestDto {
    private String raporKayitNo;
    private String vergiKimlikNo;
    private String tcKimlikNo;
    private LocalDate duzenlemeTarihiBaslangic;
    private LocalDate duzenlemeTarihiBitis;
    private UUID anaRaporTuruId;
    private UUID raporTuruId;
    private DurumEnum durum;
}
