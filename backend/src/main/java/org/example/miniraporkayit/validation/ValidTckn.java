package org.example.miniraporkayit.validation;

import org.example.miniraporkayit.constant.MessageConstants;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = TcknValidator.class)
@Documented
public @interface ValidTckn {

    String message() default MessageConstants.VALIDATION_TCKN_GECERSIZ;

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
