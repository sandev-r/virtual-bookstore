package com.sandev.virtualbookstoreapp.auth.dto.request;


import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RefreshRequest {
    @NotBlank
    private String refreshToken;
}
