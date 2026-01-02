package com.hospital.backend.dto;

public class AuthResponse {
    private boolean success;
    private String message;
    private AuthUser data;

    public static AuthResponse ok(AuthUser user) {
        AuthResponse response = new AuthResponse();
        response.success = true;
        response.message = "ok";
        response.data = user;
        return response;
    }

    public static AuthResponse fail(String message) {
        AuthResponse response = new AuthResponse();
        response.success = false;
        response.message = message;
        response.data = null;
        return response;
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public AuthUser getData() {
        return data;
    }

    public void setData(AuthUser data) {
        this.data = data;
    }
}
