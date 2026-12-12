package com.sandev.virtualbookstoreapp.payment.impl;

import com.sandev.virtualbookstoreapp.exception.BusinessException;
import com.sandev.virtualbookstoreapp.order.dto.response.OrderResponseDTO;
import com.sandev.virtualbookstoreapp.order.entity.Order;
import com.sandev.virtualbookstoreapp.order.entity.OrderStatus;
import com.sandev.virtualbookstoreapp.order.mapper.OrderMapper;
import com.sandev.virtualbookstoreapp.order.repository.OrderRepository;
import com.sandev.virtualbookstoreapp.payment.service.PaymentService;
import com.stripe.Stripe;
import com.stripe.model.checkout.Session;
import com.stripe.param.checkout.SessionCreateParams;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Map;

import static com.sandev.virtualbookstoreapp.exception.ErrorCode.*;

@Service
@RequiredArgsConstructor
public class PaymentServiceImpl implements PaymentService {

    private final OrderRepository orderRepository;
    private final OrderMapper orderMapper;

    @Value("${stripe.secret.key}")
    private String stripeSecretKey;

    @PostConstruct
    public void init() {
        Stripe.apiKey = stripeSecretKey;
    }

    @Override
    @Transactional
    public Map<String, String> createCheckoutSession(String orderId, String userEmail) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new BusinessException(ORDER_NOT_FOUND));

        if (!order.getUser().getEmail().equalsIgnoreCase(userEmail)) {
            throw new BusinessException(UNAUTHORIZED_ORDER_ACCESS);
        }
        if (order.getStatus() != OrderStatus.PENDING) {
            throw new BusinessException(ORDER_ALREADY_PROCESSED);
        }

        long amountInCents = order.getTotalAmount()
                .multiply(BigDecimal.valueOf(100))
                .setScale(0, RoundingMode.HALF_UP)
                .longValueExact();

        try {
            SessionCreateParams params = SessionCreateParams.builder()
                    .setMode(SessionCreateParams.Mode.PAYMENT)
                    .setCustomerEmail(userEmail)
                    .setSuccessUrl("http://localhost:8080/dashboard?session_id={CHECKOUT_SESSION_ID}&order_id=" + order.getId())
                    .setCancelUrl("http://localhost:8080/dashboard?payment_cancelled=true")
                    .addLineItem(
                            SessionCreateParams.LineItem.builder()
                                    .setQuantity(1L)
                                    .setPriceData(
                                            SessionCreateParams.LineItem.PriceData.builder()
                                                    .setCurrency("usd")
                                                    .setUnitAmount(amountInCents)
                                                    .setProductData(
                                                            SessionCreateParams.LineItem.PriceData.ProductData.builder()
                                                                    .setName("Virtual Bookstore Order #" + order.getId().substring(0, 8).toUpperCase())
                                                                    .build()
                                                    )
                                                    .build()
                                    )
                                    .build()
                    )
                    .build();

            Session session = Session.create(params);
            return Map.of("checkoutUrl", session.getUrl(), "sessionId", session.getId());
        } catch (Exception e) {
            throw new BusinessException(STRIPE_SESSION_ERROR,e.getMessage());
        }
    }

    @Override
    @Transactional
    public OrderResponseDTO verifyAndMarkPaid(String orderId, String sessionId, String userEmail) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new BusinessException(ORDER_NOT_FOUND));

        if (!order.getUser().getEmail().equalsIgnoreCase(userEmail)) {
            throw new BusinessException(UNAUTHORIZED_ORDER_ACCESS);
        }

        try {
            Session session = Session.retrieve(sessionId);
            if (!"paid".equalsIgnoreCase(session.getPaymentStatus())) {
                throw new BusinessException(PAYMENT_NOT_COMPLETED);
            }
        } catch (BusinessException be) {
            throw be;
        } catch (Exception e) {
            throw new BusinessException(STRIPE_VERIFICATION_FAILED,e.getMessage());
        }

        order.setStatus(OrderStatus.PAID);
        Order saved = orderRepository.save(order);
        return orderMapper.mapToResponse(saved);
    }
}