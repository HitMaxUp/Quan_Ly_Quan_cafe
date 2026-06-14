package com.brewmaster.shared.dto.request;

import java.io.Serializable;

public class ChangePasswordRequest implements Serializable {
    private static final long serialVersionUID = 1L;

    private String currentPassword;
    private String newPassword;

    public ChangePasswordRequest() {
    }

    public ChangePasswordRequest(String currentPassword, String newPassword) {
        this.currentPassword = currentPassword;
        this.newPassword = newPassword;
    }

    public String getCurrentPassword() {
        return currentPassword;
    }

    public String getNewPassword() {
        return newPassword;
    }
}
