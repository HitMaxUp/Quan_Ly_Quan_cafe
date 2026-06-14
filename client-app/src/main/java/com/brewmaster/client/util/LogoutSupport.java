package com.brewmaster.client.util;

import com.brewmaster.client.service.AuthClientException;
import com.brewmaster.client.service.AuthClientService;
import com.brewmaster.client.service.ClientSession;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;

import java.io.IOException;

public final class LogoutSupport {
    private LogoutSupport() {
    }

    public static String logoutToLogin(Node sourceNode) {
        try {
            new AuthClientService().logout();
        } catch (AuthClientException exception) {
            ClientSession.clear();
        }

        try {
            Parent loginRoot = FXMLLoader.load(LogoutSupport.class.getResource("/fxml/login.fxml"));
            sourceNode.getScene().setRoot(loginRoot);
            return null;
        } catch (IOException exception) {
            return "Đã đăng xuất nhưng không thể mở màn hình đăng nhập.";
        }
    }
}
