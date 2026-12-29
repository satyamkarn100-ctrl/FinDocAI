package com.findoc.backend.dto;

public class SigninResponseDto {
    private String email;
    private String message;
    private  String fullName;
    private boolean isEnabled;


    public SigninResponseDto(String email, String message, String fullName, boolean isEnabled) {
        this.email = email;
        this.message = message;
        this.fullName = fullName;
        this.isEnabled = isEnabled;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public boolean isEnabled() {
        return isEnabled;
    }

    public void setEnabled(boolean enabled) {
        isEnabled = enabled;
    }
}
