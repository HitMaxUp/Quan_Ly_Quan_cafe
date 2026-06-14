package com.brewmaster.shared.dto.request;

import com.brewmaster.shared.enums.PaymentMethod;

import java.io.Serializable;
import java.math.BigDecimal;

public class PaymentRequest implements Serializable {
    private static final long serialVersionUID = 1L;

    private long orderId;
    private PaymentMethod paymentMethod;
    private BigDecimal amountReceived;

    public PaymentRequest() {
    }

    public PaymentRequest(long orderId, PaymentMethod paymentMethod, BigDecimal amountReceived) {
        this.orderId = orderId;
        this.paymentMethod = paymentMethod;
        this.amountReceived = amountReceived;
    }

    public long getOrderId() {
        return orderId;
    }

    public PaymentMethod getPaymentMethod() {
        return paymentMethod;
    }

    public BigDecimal getAmountReceived() {
        return amountReceived;
    }
}
