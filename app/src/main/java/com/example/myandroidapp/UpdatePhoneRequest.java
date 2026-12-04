package com.example.myandroidapp;

public class UpdatePhoneRequest {
    private String phone;
    private String currentPassword;

    public UpdatePhoneRequest(String phone, String currentPassword) {
        this.phone = phone;
        this.currentPassword = currentPassword;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getCurrentPassword() {
        return currentPassword;
    }

    public void setCurrentPassword(String currentPassword) {
        this.currentPassword = currentPassword;
    }
}
