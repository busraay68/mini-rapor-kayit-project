package org.example.miniraporkayit.dto.request;

import org.example.miniraporkayit.constant.MessageConstants;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.example.miniraporkayit.validation.ValidTckn;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor

public class KimlikRequestDto {

    @Pattern(regexp = "\\d{10}", message = MessageConstants.VALIDATION_VKN_UZUNLUK)
    private String vergiKimlikNo;

    @ValidTckn
    private String tcKimlikNo;
}
