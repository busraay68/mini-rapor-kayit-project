package org.example.miniraporkayit.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor

public class LoginResponseDto {

    private String token;
    private String kullaniciKodu;
    private String ad;
    private String soyad;
    private String rol;
}
