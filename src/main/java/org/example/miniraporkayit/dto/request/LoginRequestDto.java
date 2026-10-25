package org.example.miniraporkayit.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor

public class LoginRequestDto {

    @NotBlank(message = "Kullanıcı kodu veya TCKN boş olamaz")
    private String kullaniciKoduOrTc;

    @NotBlank(message = "Şifre boş olamaz")
    private String sifre;

}
