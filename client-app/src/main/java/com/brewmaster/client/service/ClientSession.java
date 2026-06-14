package com.brewmaster.client.service;

import com.brewmaster.shared.dto.response.LoginResponse;

public final class ClientSession {
    private static LoginResponse currentUser;

    private ClientSession() {
    }

    public static void setCurrentUser(LoginResponse loginResponse) {
        currentUser = loginResponse;
    }

    public static LoginResponse getCurrentUser() {
        return currentUser;
    }

    public static String getAuthToken() {
        return currentUser == null ? null : currentUser.getAuthToken();
    }

    public static boolean hasPermission(String permission) {
        return currentUser != null && currentUser.getPermissions().contains(permission);
    }

    public static void clear() {
        currentUser = null;
    }
}
