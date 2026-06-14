package com.brewmaster.shared.dto.response;

import com.brewmaster.shared.enums.PaymentMethod;
import com.brewmaster.shared.enums.PaymentStatus;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public class PaymentResponse implements Serializable {
    private static final long serialVersionUID = 1L;

    private long paymentId;
    private long orderId;
    private PaymentMethod paymentMethod;
    private PaymentStatus status;
    private BigDecimal amount;
    private BigDecimal changeAmount;
    private LocalDateTime paidAt;

    public PaymentResponse() {
    }

    public PaymentResponse(long paymentId, long orderId, PaymentMethod paymentMethod, PaymentStatus status,
                           BigDecimal amount, BigDecimal changeAmount, LocalDateTime paidAt) {
        this.paymentId = paymentId;
        this.orderId = orderId;
        this.paymentMethod = paymentMethod;
        this.status = status;
        this.amount = amount;
        this.changeAmount = changeAmount;
        this.paidAt = paidAt;
    }

    public long getPaymentId() {
        return paymentId;
    }

    public String getPaymentCode() {
        return "PAY-" + paymentId;
    }

    public long getOrderId() {
        return orderId;
    }

    public String getOrderCode() {
        return "BM-" + orderId;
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
