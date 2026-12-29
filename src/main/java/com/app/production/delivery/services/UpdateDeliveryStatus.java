package com.app.production.delivery.services;

import com.app.production.common.BadRequestException;
import com.app.production.common.NotFoundException;
import com.app.production.delivery.Delivery;
import com.app.production.delivery.DeliveryRepository;
import com.app.production.delivery.enums.DeliveryStatus;
import lombok.RequiredArgsConstructor;
import com.app.production.staff.enums.StaffRole;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.app.production.productionOrder.ProductionOrder;
import com.app.production.productionOrder.enums.OrderDeliveryStatus;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.Set;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;

@Service
@RequiredArgsConstructor
public class UpdateDeliveryStatus {
    private static final Map<DeliveryStatus, Set<DeliveryStatus>> NEXT = Map.of(
        DeliveryStatus.SCHEDULED, Set.of(DeliveryStatus.DISPATCHED, DeliveryStatus.CANCELLED),
        DeliveryStatus.DISPATCHED, Set.of(DeliveryStatus.DELIVERED, DeliveryStatus.FAILED),
        DeliveryStatus.FAILED, Set.of(DeliveryStatus.SCHEDULED, DeliveryStatus.CANCELLED),
        DeliveryStatus.DELIVERED, Set.of(),
        DeliveryStatus.CANCELLED, Set.of()
    );
    private final DeliveryRepository deliveries;
    private final com.app.production.notification.services.NotifyRoles notifyRoles;

    @Transactional
    public Delivery update(Long id, DeliveryStatus requested) {
        Delivery delivery = deliveries.findById(id)
            .orElseThrow(() -> new NotFoundException("Delivery not found: " + id));
        verifyRole(requested);
        if (!NEXT.get(delivery.getStatus()).contains(requested)) {
            throw new BadRequestException(
                "Invalid delivery transition from " + delivery.getStatus() + " to " + requested);
        }
        delivery.setStatus(requested);
        ProductionOrder order = delivery.getProductionOrder();
        if (requested == DeliveryStatus.CANCELLED) {
            order.setDeliveryFee(order.getDeliveryFee().subtract(delivery.getFee()));
            order.recalculateTotal();
            order.refreshPaymentStatus();
        }
        if (requested == DeliveryStatus.DELIVERED) {
            delivery.setDeliveredAt(LocalDateTime.now());
            updateProgress(order);
        }
        if (requested == DeliveryStatus.DISPATCHED) {
            order.setOrderStatus(com.app.production.productionOrder.enums.OrderStatus.PRODUCTS_DISPATCHED);
        } else if (requested != DeliveryStatus.DELIVERED
                && order.getOrderStatus() == com.app.production.productionOrder.enums.OrderStatus.PRODUCTS_DISPATCHED) {
            order.setOrderStatus(order.getDeliveryStatus() == OrderDeliveryStatus.PARTIALLY_DELIVERED
                ? com.app.production.productionOrder.enums.OrderStatus.PRODUCTS_PARTIALLY_DELIVERED : com.app.production.productionOrder.enums.OrderStatus.PRODUCTION_COMPLETED);
        }
        notifyRoles.send(rolesFor(requested),
            "Delivery status updated", "The delivery for order " + order.getId() + " is now "
                + requested.name().toLowerCase() + ".", "DELIVERY", delivery.getId());
        return delivery;
    }

    private void updateProgress(ProductionOrder order) {
        var delivered = deliveries.findByProductionOrder_Id(order.getId()).stream()
            .filter(d -> d.getStatus() == DeliveryStatus.DELIVERED)
            .flatMap(d -> d.getLines().stream())
            .toList();
        boolean complete = order.getItems().stream().allMatch(item -> delivered.stream()
            .filter(line -> line.getOrderItem().getId().equals(item.getId()))
            .map(line -> line.getQuantity())
            .reduce(BigDecimal.ZERO, BigDecimal::add)
            .compareTo(item.getQuantity()) >= 0);
        order.setDeliveryStatus(complete
            ? OrderDeliveryStatus.DELIVERED : OrderDeliveryStatus.PARTIALLY_DELIVERED);
        order.setOrderStatus(complete
            ? com.app.production.productionOrder.enums.OrderStatus.PRODUCTS_DELIVERED : com.app.production.productionOrder.enums.OrderStatus.PRODUCTS_PARTIALLY_DELIVERED);
    }

    /** Sales follows goods on their way to the customer; the delivery officer acts on the rest. */
    private StaffRole[] rolesFor(DeliveryStatus status) {
        return switch (status) {
            case DISPATCHED, DELIVERED -> new StaffRole[] {StaffRole.OPERATIONS, StaffRole.SALES};
            case SCHEDULED, FAILED, CANCELLED -> new StaffRole[] {StaffRole.OPERATIONS, StaffRole.DELIVERY};
        };
    }

    // Operations may cancel; the delivery officer moves the delivery along. MD may do either.
    private void verifyRole(DeliveryStatus status) {
        String role = status == DeliveryStatus.CANCELLED || status == DeliveryStatus.SCHEDULED
            ? "ROLE_OPERATIONS" : "ROLE_DELIVERY";
        boolean allowed = SecurityContextHolder.getContext().getAuthentication().getAuthorities().stream()
            .anyMatch(a -> a.getAuthority().equals(role) || a.getAuthority().equals("ROLE_MD"));
        if (!allowed) {
            throw new AccessDeniedException("You are not allowed to perform this delivery transition");
        }
    }
}
