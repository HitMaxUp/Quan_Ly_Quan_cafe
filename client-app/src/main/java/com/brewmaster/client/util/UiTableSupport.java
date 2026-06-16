package com.brewmaster.client.util;

import javafx.scene.control.TableView;

public final class UiTableSupport {
    private static final String CENTER_COLUMN_STYLE = "-fx-alignment: CENTER;";

    private UiTableSupport() {
    }

    public static void fitColumns(TableView<?> tableView) {
        tableView.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
        tableView.getColumns().forEach(column -> column.setStyle(CENTER_COLUMN_STYLE));
    }
}
