package com.brewmaster.server.model;

import com.brewmaster.shared.enums.PaymentMethod;
import com.brewmaster.shared.enums.PaymentStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Payment {
    private final long id;
    private final long orderId;
    private final PaymentMethod paymentMethod;
    private final PaymentStatus status;
    private final BigDecimal amount;
    private final BigDecimal changeAmount;
    private final LocalDateTime paidAt;

    public Payment(long id, long orderId, PaymentMethod paymentMethod, PaymentStatus status,
                   BigDecimal amount, BigDecimal changeAmount, LocalDateTime paidAt) {
        this.id = id;
        this.orderId = orderId;
        this.paymentMethod = paymentMethod;
        this.status = status;
        this.amount = amount;
        this.changeAmount = changeAmount;
        this.paidAt = paidAt;
    }

    public long getId() {
        return id;
    }

    public long getOrderId() {
        return orderId;
    }

    public PaymentMethod getPaymentMethod() {
        return paymentMethod;
    }

    public PaymentStatus getStatus() {
        return status;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public BigDecimal getChangeAmount() {
        return changeAmount;
    }

    public LocalDateTime getPaidAt() {
        return paidAt;
    }
}
