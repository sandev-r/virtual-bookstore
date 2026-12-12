package com.sandev.virtualbookstoreapp.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

import static org.springframework.http.HttpStatus.*;

@Getter
public enum ErrorCode {

    USER_NOT_FOUND("USER_NOT_FOUND", "User not found with this %s", NOT_FOUND),
    CHANGE_PASSWORD_MISMATCH("CHANGE_PASSWORD_MISMATCH", "New password and Confirm password mismatch" , BAD_REQUEST ),
    ACCOUNT_ALREADY_DEACTIVATED("ACCOUNT_ALREADY_DEACTIVATED", "Account is already deactivated" , BAD_REQUEST ),
    ACCOUNT_ALREADY_ACTIVATE("ACCOUNT_ALREADY_ACTIVATE", "Account is already activated" , BAD_REQUEST ),
    ACCOUNT_ALREADY_SCHEDULED_FOR_DELETION("ACCOUNT_ALREADY_SCHEDULED_FOR_DELETION","Account is already scheduled for deletion" , BAD_REQUEST ),
    EMAIL_ALREADY_EXISTS("EMAIL_ALREADY_EXISTS", "Email already exists" , BAD_REQUEST ),
    PHONE_NUMBER_ALREADY_EXISTS("PHONE_NUMBER_ALREADY_EXISTS", "Phone number is already  exists" , BAD_REQUEST ),

    REGISTER_PASSWORD_MISMATCH("REGISTER_PASSWORD_MISMATCH", "Password mismatch" , BAD_REQUEST ),
    ERROR_USER_DISABLED("ERROR_USER_DISABLED", "User is disabled %s", UNAUTHORIZED ),
    ERROR_BAD_CREDENTIALS("ERROR_BAD_CREDENTIALS", "Username and / or Password is not correct %s", UNAUTHORIZED ),
    USERNAME_NOT_FOUND("USERNAME_NOT_FOUND", "User not found with this id %s", NOT_FOUND),
    INTERNAL_EXCEPTION("UNHANDLED_EXCEPTION", "Unhandled exception %s", UNAUTHORIZED ),
    EMAIL_MESSAGING_ERROR("EMAIL_MESSAGING_ERROR","Failed to Send Email Message" , SERVICE_UNAVAILABLE),
    TOKEN_NOT_FOUND("TOKEN_NOT_FOUND", "Token/Token Type not found", BAD_REQUEST),
    TOKEN_ALREADY_USED("TOKEN_ALREADY_USED","Token is already used" , UNAUTHORIZED ),
    TOKEN_ALREADY_EXPIRED("TOKEN_ALREADY_EXPIRED","Token is expired" , BAD_REQUEST ),
    EMAIL_ALREADY_VERIFIED("EMAIL_ALREADY_VERIFIED", "Provide Email is already verified" , BAD_REQUEST ),
    BOOK_NOT_FOUND("BOOK_NOT_FOUND", "Book not found with this id %s", NOT_FOUND),
    ACCESS_DENIED("ACCESS_DENIED", "Access Denied", FORBIDDEN),
    VALIDATION_FAILED("VALIDATION_FAILED", "Stock quantity cannot be negative", BAD_REQUEST),
    BAD_REQUEST_BOOK("BAD_REQUEST_BOOK","Book request Error", BAD_REQUEST),
    ORDER_NOT_FOUND("ORDER_NOT_FOUND","Order not found", NOT_FOUND),
    UNAUTHORIZED_ORDER_ACCESS("UNAUTHORIZED_ORDER_ACCESS","Unauthorized user cannot access order", UNAUTHORIZED),
    ORDER_ALREADY_PROCESSED("ORDER_ALREADY_PROCESSED","Order is being already processed", BAD_REQUEST),
    STRIPE_SESSION_ERROR("STRIPE_SESSION_ERROR","Stripe session ended", EARLY_HINTS),
    PAYMENT_NOT_COMPLETED("PAYMENT_NOT_COMPLETED", "Payment yet not completed try again", NOT_ACCEPTABLE),
    STRIPE_VERIFICATION_FAILED("STRIPE_VERIFICATION_FAILED", "Stripe verification failed", NOT_ACCEPTABLE)
    ;



    private final String code;
    private final String message;
    private final HttpStatus status;
    ErrorCode(final String code, final String message, final HttpStatus status){
        this.code = code;
        this.message = message;
        this.status = status;
    }
}
