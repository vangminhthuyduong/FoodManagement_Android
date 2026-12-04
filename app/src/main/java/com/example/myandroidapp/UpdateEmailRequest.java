package com.example.myandroidapp;

public class UpdateEmailRequest {
    private String email;
    private String currentPassword;

    public UpdateEmailRequest(String email, String currentPassword) {
        this.email = email;
        this.currentPassword = currentPassword;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getCurrentPassword() {
        return currentPassword;
    }

    public void setCurrentPassword(String currentPassword) {
        this.currentPassword = currentPassword;
    }
}
