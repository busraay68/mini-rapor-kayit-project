package org.example.miniraporkayit.dto.request;

import org.example.miniraporkayit.constant.MessageConstants;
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

    @NotBlank(message = MessageConstants.VALIDATION_KULLANICI_KODU_ZORUNLU)
    private String kullaniciKodu;

    @NotBlank(message = MessageConstants.VALIDATION_SIFRE_ZORUNLU)
    private String sifre;
}
