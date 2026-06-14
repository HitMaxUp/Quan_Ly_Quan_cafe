package com.brewmaster.server.security;

import com.brewmaster.shared.enums.Permission;
import com.brewmaster.shared.enums.Role;

import java.util.EnumSet;
import java.util.List;

public class RoleValidator {
    public List<String> permissionsFor(Role role) {
        if (role == null) {
            throw new IllegalArgumentException("Vai trò là bắt buộc.");
        }
        return switch (role) {
            case ADMIN -> names(EnumSet.allOf(Permission.class));
            case MANAGER -> names(EnumSet.of(
                    Permission.DASHBOARD_VIEW,
                    Permission.TABLE_VIEW,
                    Permission.ORDER_CREATE,
                    Permission.ORDER_UPDATE,
                    Permission.ORDER_CHECKOUT,
                    Permission.MENU_VIEW,
                    Permission.MENU_MANAGE,
                    Permission.TABLE_MANAGE,
                    Permission.INVENTORY_MANAGE,
                    Permission.REPORT_VIEW,
                    Permission.CSV_IMPORT,
                    Permission.CSV_EXPORT
            ));
            case STAFF -> names(EnumSet.of(
                    Permission.TABLE_VIEW,
                    Permission.ORDER_CREATE,
                    Permission.ORDER_UPDATE,
                    Permission.ORDER_CHECKOUT,
                    Permission.MENU_VIEW
            ));
        };
    }

    private static List<String> names(EnumSet<Permission> permissions) {
        return permissions.stream().map(Enum::name).toList();
    }
}
