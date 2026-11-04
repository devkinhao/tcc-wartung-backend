package com.engenhariamaas.wartung.domain;

import com.engenhariamaas.wartung.controllers.auth.dto.ResetPasswordRequestDTO;
import com.engenhariamaas.wartung.domain.address.dto.request.AddressRequestDTO;
import com.engenhariamaas.wartung.domain.config.dto.request.EmailSettingsUpdateRequestDTO;
import com.engenhariamaas.wartung.domain.customer.dto.request.CustomerCreateRequestDTO;
import com.engenhariamaas.wartung.domain.customer.dto.request.CustomerUpdateContactsRequestDTO;
import com.engenhariamaas.wartung.domain.customer.dto.request.CustomerUpdateGeneralRequestDTO;
import com.engenhariamaas.wartung.domain.customer.enums.AbvtexSealType;
import com.engenhariamaas.wartung.domain.user.dto.request.UserCreateRequestDTO;
import com.engenhariamaas.wartung.domain.user.dto.request.UserPasswordUpdateRequestDTO;
import com.engenhariamaas.wartung.domain.user.dto.request.UserResetPasswordRequestDTO;
import com.engenhariamaas.wartung.domain.user.dto.request.UserUpdateRequestDTO;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;

import java.util.Set;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;

/** O limite de cada campo de texto é o da coluna da entidade; estourar deve voltar como 400 com o campo, não como erro de banco. */
class RequestDtoSizeValidationTest {

    private static final String VALID_ZIP = "89000-000";
    private static final String VALID_CNPJ = "12.345.678/0001-90";

    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    private Set<String> invalidFields(Object dto) {
        return validator.validate(dto).stream()
                .map(ConstraintViolation::getPropertyPath)
                .map(Object::toString)
                .collect(Collectors.toSet());
    }

    private static String chars(int length) {
        return "a".repeat(length);
    }

    /** E-mail válido com exatamente o tamanho pedido; a parte local do @Email não passa de 64 caracteres. */
    private static String email(int length) {
        int local = Math.min(60, length - 6);
        int domain = length - local - 1;
        return chars(local) + "@" + "x".repeat(domain - 4) + ".com";
    }

    @Test
    void addressAcceptsFieldsAtColumnLimit() {
        AddressRequestDTO dto = new AddressRequestDTO(chars(100), chars(75), chars(75), chars(20), VALID_ZIP, 1L);

        assertThat(invalidFields(dto)).isEmpty();
    }

    @Test
    void addressRejectsFieldsOverColumnLimit() {
        AddressRequestDTO dto = new AddressRequestDTO(chars(101), chars(76), chars(76), chars(21), VALID_ZIP, 1L);

        assertThat(invalidFields(dto)).containsExactlyInAnyOrder("street", "complement", "neighborhood", "number");
    }

    @Test
    void customerCreateRejectsNamesAndEmailOverColumnLimit() {
        AddressRequestDTO address = new AddressRequestDTO("Rua A", null, null, null, VALID_ZIP, 1L);
        CustomerCreateRequestDTO dto = new CustomerCreateRequestDTO(
                chars(101), chars(101), VALID_CNPJ, null, null, email(76), AbvtexSealType.NAO_POSSUI, address);

        assertThat(invalidFields(dto)).containsExactlyInAnyOrder("fantasyName", "legalName", "email");
    }

    @Test
    void customerCreateAcceptsNamesAndEmailAtColumnLimit() {
        AddressRequestDTO address = new AddressRequestDTO("Rua A", null, null, null, VALID_ZIP, 1L);
        CustomerCreateRequestDTO dto = new CustomerCreateRequestDTO(
                chars(100), chars(100), VALID_CNPJ, null, null, email(75), AbvtexSealType.NAO_POSSUI, address);

        assertThat(invalidFields(dto)).isEmpty();
    }

    @Test
    void customerUpdateRejectsNamesAndEmailOverColumnLimit() {
        CustomerUpdateGeneralRequestDTO general = new CustomerUpdateGeneralRequestDTO(
                chars(101), chars(101), VALID_CNPJ, true, AbvtexSealType.NAO_POSSUI);
        CustomerUpdateContactsRequestDTO contacts = new CustomerUpdateContactsRequestDTO(null, null, email(76));

        assertThat(invalidFields(general)).containsExactlyInAnyOrder("fantasyName", "legalName");
        assertThat(invalidFields(contacts)).containsExactly("email");
    }

    @Test
    void userCreateRejectsFieldsOverColumnLimit() {
        UserCreateRequestDTO dto = new UserCreateRequestDTO(
                "maria", "senha", chars(51), null, email(51), null, chars(11), chars(61), null);

        assertThat(invalidFields(dto)).containsExactlyInAnyOrder("fullName", "email", "creaNumber", "profession");
    }

    @Test
    void userCreateAcceptsFieldsAtColumnLimit() {
        UserCreateRequestDTO dto = new UserCreateRequestDTO(
                "maria", "senha", chars(50), null, email(50), "(47) 99999-1234", chars(10), chars(60), null);

        assertThat(invalidFields(dto)).isEmpty();
    }

    @Test
    void userCreateRejectsMalformedMobilePhone() {
        UserCreateRequestDTO dto = new UserCreateRequestDTO(
                "maria", "senha", "Maria", null, null, "47999991234", null, null, null);

        assertThat(invalidFields(dto)).containsExactly("mobilePhone");
    }

    @Test
    void userUpdateRejectsFieldsOverColumnLimit() {
        UserUpdateRequestDTO dto = new UserUpdateRequestDTO(chars(51), null, email(51), null, chars(11), chars(61));

        assertThat(invalidFields(dto)).containsExactlyInAnyOrder("fullName", "email", "creaNumber", "profession");
    }

    @Test
    void emailSettingsRejectsFieldsOverColumnLimit() {
        EmailSettingsUpdateRequestDTO dto = new EmailSettingsUpdateRequestDTO(
                chars(101), 587, chars(101), chars(101), email(101), false);

        assertThat(invalidFields(dto)).containsExactlyInAnyOrder("host", "username", "password", "fromAddress");
    }

    @Test
    void emailSettingsAcceptsFieldsAtColumnLimit() {
        EmailSettingsUpdateRequestDTO dto = new EmailSettingsUpdateRequestDTO(
                chars(100), 587, chars(100), chars(100), email(100), false);

        assertThat(invalidFields(dto)).isEmpty();
    }

    @Test
    void newPasswordAcceptsUpTo72Bytes() {
        assertThat(invalidFields(new UserResetPasswordRequestDTO(chars(72)))).isEmpty();
        // "ç" ocupa 2 bytes em UTF-8.
        assertThat(invalidFields(new UserResetPasswordRequestDTO("ç".repeat(36)))).isEmpty();
    }

    @Test
    void newPasswordRejectsMoreThan72Bytes() {
        assertThat(invalidFields(new UserResetPasswordRequestDTO(chars(73)))).containsExactly("newPassword");
        assertThat(invalidFields(new UserResetPasswordRequestDTO("ç".repeat(37)))).containsExactly("newPassword");
        assertThat(invalidFields(new UserPasswordUpdateRequestDTO("atual", chars(73)))).containsExactly("newPassword");
        assertThat(invalidFields(new ResetPasswordRequestDTO("token", chars(73)))).containsExactly("newPassword");
        assertThat(invalidFields(new UserCreateRequestDTO(
                "maria", chars(73), "Maria", null, null, null, null, null, null))).containsExactly("password");
    }

    @Test
    void newPasswordRejectsLessThanFourCharacters() {
        assertThat(invalidFields(new UserResetPasswordRequestDTO("abc"))).containsExactly("newPassword");
        assertThat(invalidFields(new UserResetPasswordRequestDTO("abcd"))).isEmpty();
        assertThat(invalidFields(new UserPasswordUpdateRequestDTO("atual", "abc"))).containsExactly("newPassword");
        assertThat(invalidFields(new ResetPasswordRequestDTO("token", "abc"))).containsExactly("newPassword");
        assertThat(invalidFields(new UserCreateRequestDTO(
                "maria", "abc", "Maria", null, null, null, null, null, null))).containsExactly("password");
    }

    @Test
    void currentPasswordIsNotLimited() {
        assertThat(invalidFields(new UserPasswordUpdateRequestDTO(chars(200), "nova"))).isEmpty();
    }
}
