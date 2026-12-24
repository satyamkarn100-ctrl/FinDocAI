package com.findoc.backend.dto;

public class signupResponseDto {
    private String email;
    private boolean enabled;
    private String message;

    public signupResponseDto() {
    }

    public signupResponseDto(String email, boolean enabled, String message) {
        this.email = email;
        this.enabled = enabled;
        this.message = message;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
