package org.example.miniraporkayit.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor

public class RaporTuruResponseDto {

    private UUID id;
    private String kod;
    private String ad;
    private AnaRaporTuruResponseDto anaRaporTuru;
}
