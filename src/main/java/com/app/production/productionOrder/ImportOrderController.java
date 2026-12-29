package com.app.production.productionOrder;

import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;
import lombok.RequiredArgsConstructor;
import java.util.*;
import java.math.BigDecimal;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.transaction.annotation.Transactional;
import com.app.production.common.BadRequestException;
import com.app.production.customer.CustomerRepository;
import com.app.production.product.ProductRepository;
import com.app.production.payment.Payment;
import com.app.production.payment.PaymentRepository;
import com.app.production.payment.PaymentType;
import com.app.production.productionOrder.enums.OrderStatus;
import com.app.production.productionOrder.enums.OrderDeliveryStatus;
import java.time.LocalDate;
import java.security.Principal;

/** One-time migration of orders from an older system. No notifications or approval steps. */
@RestController
@RequiredArgsConstructor
public class ImportOrderController {
    private final ProductionOrderRepository orders;
    private final CustomerRepository customers;
    private final ProductRepository products;
    private final PaymentRepository payments;

    public record PastOrder(@NotNull Long customerId, @NotNull Long productId,
                            @NotNull @DecimalMin("0.001") BigDecimal quantity, @DecimalMin("0.00") BigDecimal pricePerUnit,
                            @NotNull @DecimalMin("0.00") BigDecimal amountPaid, @NotNull @PastOrPresent LocalDate orderDate,
                            boolean delivered) {}
    public record Result(boolean added) {}

    @PostMapping("/api/imports/orders")
    @PreAuthorize("hasRole('MD')")
    @Transactional
    public Result importOrder(@Valid @RequestBody PastOrder body, Principal principal) {
        ProductionOrder order = new ProductionOrder();
        order.setCustomer(customers.findById(body.customerId()).orElseThrow(() -> new BadRequestException("Customer not found")));
        var product = products.findById(body.productId()).orElseThrow(() -> new BadRequestException("Product not found"));
        ProductionOrderItem item = new ProductionOrderItem();
        item.setProduct(product);
        item.setQuantity(body.quantity());
        item.setPricePerUnit(body.pricePerUnit() != null ? body.pricePerUnit() : product.getPrice());
        order.addItem(item);
        order.recalculateTotal();
        order.setTotal(order.getTotal().setScale(2, java.math.RoundingMode.HALF_UP));
        order.setCreatedAt(body.orderDate().atTime(12, 0));
        if (body.amountPaid().compareTo(order.getTotal()) > 0) throw new BadRequestException("Amount paid is more than the total");
        if (orders.existsByCustomerIdAndCreatedAtAndTotal(body.customerId(), order.getCreatedAt(), order.getTotal())) {
            return new Result(false);
        }
        order.setAmountPaid(body.amountPaid());
        order.refreshPaymentStatus();
        if (body.delivered()) {
            order.setOrderStatus(OrderStatus.PRODUCTS_DELIVERED);
            order.setDeliveryStatus(OrderDeliveryStatus.DELIVERED);
        }
        // The real step times are unknown, so keep them out of the speed statistics.
        order.getStatusTimes().clear();
        ProductionOrder saved = orders.save(order);
        if (body.amountPaid().signum() > 0) {
            Payment payment = new Payment();
            payment.setOrderId(saved.getId());
            payment.setType(PaymentType.CUSTOMER);
            payment.setAmount(body.amountPaid());
            payment.setAppliedToOrder(body.amountPaid());
            payment.setRecordedBy(principal.getName());
            payment.setCreatedAt(order.getCreatedAt());
            payments.save(payment);
        }
        return new Result(true);
    }
}
