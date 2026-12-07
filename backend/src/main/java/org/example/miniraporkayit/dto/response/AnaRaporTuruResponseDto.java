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

public class AnaRaporTuruResponseDto {

    private UUID id;
    private String kod;
    private String ad;
}
