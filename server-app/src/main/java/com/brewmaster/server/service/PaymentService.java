package com.brewmaster.server.service;

import com.brewmaster.server.dao.PaymentDAO;
import com.brewmaster.server.model.NewPayment;
import com.brewmaster.server.model.Payment;
import com.brewmaster.shared.dto.request.PaymentRequest;
import com.brewmaster.shared.dto.response.PaymentResponse;
import com.brewmaster.shared.enums.PaymentMethod;
import com.brewmaster.shared.enums.Role;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.util.List;

public class PaymentService {
    private static final Logger LOGGER = LoggerFactory.getLogger(PaymentService.class);

    private final PaymentDAO paymentDAO;

    public PaymentService(PaymentDAO paymentDAO) {
        this.paymentDAO = paymentDAO;
    }

    public PaymentResponse process(PaymentRequest request, long userId) {
        validatePaymentRequest(request);
        BigDecimal amountReceived = request.getPaymentMethod() == PaymentMethod.CARD
                || request.getPaymentMethod() == PaymentMethod.BANK_TRANSFER
                ? BigDecimal.ZERO
                : request.getAmountReceived();
        PaymentResponse response = toResponse(paymentDAO.process(new NewPayment(
                request.getOrderId(),
                userId,
                request.getPaymentMethod(),
                amountReceived
        )));
        LOGGER.info("Payment completed paymentId={} orderId={} method={} amount={} userId={}",
                response.getPaymentId(), response.getOrderId(), response.getPaymentMethod(), response.getAmount(), userId);
        return response;
    }

    public List<PaymentResponse> history() {
        return paymentDAO.history().stream()
                .map(PaymentService::toResponse)
                .toList();
    }

    public List<PaymentResponse> historyForSession(long userId, Role role) {
        boolean staffScope = role == Role.STAFF;
        return (staffScope ? paymentDAO.historyForUserToday(userId) : paymentDAO.history()).stream()
                .map(PaymentService::toResponse)
                .toList();
    }

    private static void validatePaymentRequest(PaymentRequest request) {
        if (request == null) {
            throw new ValidationException("Dữ liệu thanh toán là bắt buộc.");
        }
        if (request.getOrderId() <= 0) {
            throw new ValidationException("Mã giao là bắt buộc.");
        }
        if (request.getPaymentMethod() == null) {
            throw new ValidationException("Phương thức thanh toán là bắt buộc.");
        }
        if (request.getPaymentMethod() == PaymentMethod.CASH
                && (request.getAmountReceived() == null || request.getAmountReceived().compareTo(BigDecimal.ZERO) < 0)) {
            throw new ValidationException("Tiền khách đưa không được âm.");
        }
    }

    private static PaymentResponse toResponse(Payment payment) {
        return new PaymentResponse(
                payment.getId(),
                payment.getOrderId(),
                payment.getPaymentMethod(),
                payment.getStatus(),
                payment.getAmount(),
                payment.getChangeAmount(),
                payment.getPaidAt()
        );
    }
}
