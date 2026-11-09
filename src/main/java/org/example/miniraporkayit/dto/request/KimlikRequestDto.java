package org.example.miniraporkayit.dto.request;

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

    @Pattern(regexp = "\\d{10}", message = "Vergi Kimlik No 10 haneli olmalıdır.")
    private String vergiKimlikNo;

    @ValidTckn
    private String tcKimlikNo;
}
