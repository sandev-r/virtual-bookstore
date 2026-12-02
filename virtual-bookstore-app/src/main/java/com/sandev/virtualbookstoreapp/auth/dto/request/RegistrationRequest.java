package com.sandev.virtualbookstoreapp.auth.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RegistrationRequest {

    @NotBlank(message = "VALIDATION.REGISTRATION.FIRSTNAME.NOT_BLANK")
    @Size(
            min = 1,
            max = 50,
            message = "VALIDATION.REGISTRATION.FIRSTNAME.SIZE"
    )
    @Pattern(
            regexp = "^[\\p{L} '-]+$",
            message = "VALIDATION.REGISTRATION.FIRSTNAME.PATTERN"
    )
//    @Schema(example = "Sandev")
    private String firstname;
    @NotBlank(message = "VALIDATION.REGISTRATION.LASTNAME.NOT_BLANK")
    @Size(
            min = 1,
            max = 50,
            message = "VALIDATION.REGISTRATION.LASTNAME.SIZE"
    )
    @Pattern(
            regexp = "^[\\p{L} '-]+$",
            message = "VALIDATION.REGISTRATION.LASTNAME.PATTERN"
    )
//    @Schema(example = "Madara")
    private String lastname;
    @Email
    @NotBlank(message = "VALIDATION.REGISTRATION.EMAIL.NOT_BLANK")
    // TODO  a customValidation annotation called @NonDisposableEmail(message = "VALIDATION.REGISTRATION.EMAIL.DISPOSABLE") for avoid the temporary email login
//    @NonDisposableMail(message = "VALIDATION.REGISTRATION.EMAIL.DISPOSABLE")
//    @Schema(example = "sandev@mail.com")
    private String email;
    @NotBlank(message = "VALIDATION.REGISTRATION.PHONENUMBER.NOT_BLANK")
    @Pattern(
            regexp = "^\\+?[0-9]{10,13}$",
            message = "VALIDATION.REGISTRATION.PHONENUMBER.PATTERN"
    )
//    @Schema(example = "+919095575428")
    private String phoneNumber;
    @NotBlank(message = "VALIDATION.REGISTRATION.PASSWORD.NOT_BLANK")
    @Size(
            min = 5,
            max = 70,
            message = "VALIDATION.REGISTRATION.PASSWORD.SIZE"
    )
    @Pattern(
            regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,}$",
            message = "VALIDATION.REGISTRATION.PASSWORD.WEAK"
    )
//    @Schema(example = "<PASSWORD>")
    private String password;
    @NotBlank(message = "VALIDATION.REGISTRATION.PASSWORD.NOT_BLANK")
    @Size(
            min = 5,
            max = 70,
            message = "VALIDATION.REGISTRATION.PASSWORD.SIZE"
    )
//    @Schema(example = "<CONFIRM PASSWORD>")
    private String confirmPassword;
}
