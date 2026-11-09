package org.example.miniraporkayit.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = TcknValidator.class)
@Documented
public @interface ValidTckn {

    String message() default "Geçersiz T.C. Kimlik Numarası";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
