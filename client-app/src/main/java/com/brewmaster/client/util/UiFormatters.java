package com.brewmaster.client.util;

import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public final class UiFormatters {
    private static final DecimalFormat MONEY_FORMAT = new DecimalFormat("#,##0", DecimalFormatSymbols.getInstance(Locale.US));
    private static final DecimalFormat NUMBER_FORMAT = new DecimalFormat("#,##0.##", DecimalFormatSymbols.getInstance(Locale.US));
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter DATE_TIME_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private UiFormatters() {
    }

    public static String money(BigDecimal value) {
        return value == null ? "0 đ" : MONEY_FORMAT.format(value) + " đ";
    }

    public static String number(BigDecimal value) {
        return value == null ? "0" : NUMBER_FORMAT.format(value);
    }

    public static String date(LocalDate value) {
        return value == null ? "" : DATE_FORMAT.format(value);
    }

    public static String dateTime(LocalDateTime value) {
        return value == null ? "" : DATE_TIME_FORMAT.format(value);
    }

    public static String orderCode(long orderId) {
        return "BM-" + orderId;
    }

    public static <S> void useMoneyFormat(TableColumn<S, BigDecimal> column) {
        column.setCellFactory(ignored -> new TableCell<>() {
            @Override
            protected void updateItem(BigDecimal item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty ? null : money(item));
            }
        });
    }

    public static <S> void useNumberFormat(TableColumn<S, BigDecimal> column) {
        column.setCellFactory(ignored -> new TableCell<>() {
            @Override
            protected void updateItem(BigDecimal item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty ? null : number(item));
            }
        });
    }

    public static <S> void useDateTimeFormat(TableColumn<S, LocalDateTime> column) {
        column.setCellFactory(ignored -> new TableCell<>() {
            @Override
            protected void updateItem(LocalDateTime item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty ? null : dateTime(item));
            }
        });
    }
}
