package com.brewmaster.client.util;

import javafx.scene.control.TableView;

public final class UiTableSupport {
    private UiTableSupport() {
    }

    public static void fitColumns(TableView<?> tableView) {
        tableView.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
    }
}
