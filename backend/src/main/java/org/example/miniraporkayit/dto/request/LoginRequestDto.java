package org.example.miniraporkayit.dto.request;

import jakarta.validation.constraints.NotBlank;
import org.example.miniraporkayit.constant.MessageKeyConstants;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class LoginRequestDto {

    @NotBlank(message = MessageKeyConstants.VALIDATION_USER_CODE)
    private String kullaniciKodu;

    @NotBlank(message = MessageKeyConstants.VALIDATION_PASSWORD)
    private String sifre;
}
