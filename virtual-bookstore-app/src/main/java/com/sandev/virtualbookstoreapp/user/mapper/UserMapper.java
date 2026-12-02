package com.sandev.virtualbookstoreapp.user.mapper;


import com.sandev.virtualbookstoreapp.auth.dto.request.RegistrationRequest;
import com.sandev.virtualbookstoreapp.user.entity.User;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class UserMapper {
    private final PasswordEncoder passwordEncoder;
//    public void mergeUserInfo(final User savedUser, final ProfileUpdateRequest request){
//        if(StringUtils.isNotBlank(request.getFirstName()) &&
//        !savedUser.getFirstName().equals(request.getFirstName())){
//            savedUser.setFirstName(request.getFirstName());
//        }
//        if(StringUtils.isNotBlank(request.getLastName())  &&
//        !savedUser.getLastName().equals(request.getLastName())){
//            savedUser.setLastName(request.getLastName());
//        }
//
//        if(request.getDateOfBirth() != null &&
//        !Objects.equals(request.getDateOfBirth(), savedUser.getDateOfBirth())){
//            savedUser.setDateOfBirth(request.getDateOfBirth());
//        }
//    }

    public User toUser(RegistrationRequest registrationRequest) {
        return User.builder()
                .firstName(registrationRequest.getFirstname())
                .lastName(registrationRequest.getLastname())
                .email(registrationRequest.getEmail())
                .phoneNumber(registrationRequest.getPhoneNumber())
                .password(this.passwordEncoder.encode(registrationRequest.getPassword()))
                .isAccountEnabled(true)
                .isAccountLocked(false)
                .isCredentialsExpired(false)
                .isEmailVerified(false)
                .isPhoneVerified(false)
                .build();
    }
}
