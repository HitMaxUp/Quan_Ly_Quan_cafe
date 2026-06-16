package com.brewmaster.client.util;

import com.brewmaster.shared.enums.PaymentMethod;
import javafx.geometry.Pos;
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

    public static String paymentMethod(PaymentMethod value) {
        if (value == null) {
            return "";
        }
        return switch (value) {
            case CASH -> "Tiền mặt";
            case BANK_TRANSFER -> "Chuyển khoản";
            case CARD -> "Thẻ ngân hàng";
        };
    }

    public static <S> void useMoneyFormat(TableColumn<S, BigDecimal> column) {
        column.setCellFactory(ignored -> new TableCell<>() {
            {
                setAlignment(Pos.CENTER);
            }

            @Override
            protected void updateItem(BigDecimal item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty ? null : money(item));
            }
        });
    }

    public static <S> void useNumberFormat(TableColumn<S, BigDecimal> column) {
        column.setCellFactory(ignored -> new TableCell<>() {
            {
                setAlignment(Pos.CENTER);
            }

            @Override
            protected void updateItem(BigDecimal item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty ? null : number(item));
            }
        });
    }

    public static <S> void useDateTimeFormat(TableColumn<S, LocalDateTime> column) {
        column.setCellFactory(ignored -> new TableCell<>() {
            {
                setAlignment(Pos.CENTER);
            }

            @Override
            protected void updateItem(LocalDateTime item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty ? null : dateTime(item));
            }
        });
    }

    public static <S> void usePaymentMethodFormat(TableColumn<S, PaymentMethod> column) {
        column.setCellFactory(ignored -> new TableCell<>() {
            {
                setAlignment(Pos.CENTER);
            }

            @Override
            protected void updateItem(PaymentMethod item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty ? null : paymentMethod(item));
            }
        });
    }
}
