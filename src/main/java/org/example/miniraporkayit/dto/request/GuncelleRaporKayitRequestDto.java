package org.example.miniraporkayit.dto.request;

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

    private String vergiKimlikNo;
    private String tcKimlikNo;
    private String unvan;
    private UUID vergiKoduId;
    private UUID anaRaporTuruId;
    private UUID raporTuruId;
    private LocalDate duzenlemeTarihi;
    private String aciklama;

}
