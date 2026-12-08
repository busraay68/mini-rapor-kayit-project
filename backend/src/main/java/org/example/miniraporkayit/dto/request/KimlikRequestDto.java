package org.example.miniraporkayit.dto.request;

import jakarta.validation.constraints.Pattern;
import org.example.miniraporkayit.constant.MessageKeyConstants;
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

    @Pattern(regexp = "\\d{10}", message = MessageKeyConstants.VALIDATION_VKN_LENGTH)
    private String vergiKimlikNo;

    @ValidTckn
    private String tcKimlikNo;
}
