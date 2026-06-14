package com.brewmaster.server.model;

import com.brewmaster.shared.enums.PaymentMethod;

import java.math.BigDecimal;

public class NewPayment {
    private final long orderId;
    private final long userId;
    private final PaymentMethod paymentMethod;
    private final BigDecimal amountReceived;

    public NewPayment(long orderId, long userId, PaymentMethod paymentMethod, BigDecimal amountReceived) {
        this.orderId = orderId;
        this.userId = userId;
        this.paymentMethod = paymentMethod;
        this.amountReceived = amountReceived;
    }

    public long getOrderId() {
        return orderId;
    }

    public long getUserId() {
        return userId;
    }

    public PaymentMethod getPaymentMethod() {
        return paymentMethod;
    }

    public BigDecimal getAmountReceived() {
        return amountReceived;
    }
}
