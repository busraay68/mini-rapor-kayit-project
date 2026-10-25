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

public class KullaniciResponseDto {
    private UUID id;
    private String kullaniciKodu;
}
