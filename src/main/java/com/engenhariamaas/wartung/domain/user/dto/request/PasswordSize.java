package com.engenhariamaas.wartung.domain.user.dto.request;

import jakarta.validation.Constraint;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.nio.charset.StandardCharsets;

/** Senha nova com no mínimo 4 caracteres e no máximo 72 bytes, pois o BCrypt ignora em silêncio o que passa disso e a senha valeria só pelos primeiros 72. */
@Documented
@Constraint(validatedBy = PasswordSize.Validator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface PasswordSize {

    String message() default "Password must have at least 4 characters and at most 72 bytes (accented characters count as more than one)";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};

    class Validator implements ConstraintValidator<PasswordSize, String> {

        private static final int MIN_LENGTH = 4;
        private static final int BCRYPT_MAX_BYTES = 72;

        @Override
        public boolean isValid(String value, ConstraintValidatorContext context) {
            return value == null
                    || (value.length() >= MIN_LENGTH && value.getBytes(StandardCharsets.UTF_8).length <= BCRYPT_MAX_BYTES);
        }
    }
}
