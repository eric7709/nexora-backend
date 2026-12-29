package com.app.production.delivery.services;

import com.app.production.common.BadRequestException;
import com.app.production.common.NotFoundException;
import com.app.production.delivery.Delivery;
import com.app.production.delivery.DeliveryRepository;
import com.app.production.delivery.enums.DeliveryStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.app.production.batch.BatchRepository;
import com.app.production.batch.enums.BatchStatus;
import com.app.production.delivery.DeliveryLine;
import com.app.production.delivery.dto.CreateDeliveryRequest;
import com.app.production.notification.services.NotifyRoles;
import com.app.production.productionOrder.ProductionOrder;
import com.app.production.productionOrder.ProductionOrderItem;
import com.app.production.productionOrder.ProductionOrderRepository;
import com.app.production.staff.enums.StaffRole;
import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class CreateDelivery {
    private final DeliveryRepository deliveries;
    private final ProductionOrderRepository orders;
    private final BatchRepository batches;
    private final NotifyRoles notifyRoles;

    @Transactional
    public Delivery create(CreateDeliveryRequest request) {
        ProductionOrder order = orders.findById(request.productionOrderId())
            .orElseThrow(() -> new NotFoundException("Production order not found"));
        var existing = deliveries.findByProductionOrder_Id(order.getId());

        Delivery delivery = new Delivery();
        delivery.setProductionOrder(order);
        delivery.setAddress(request.address());
        delivery.setScheduledDate(request.scheduledDate());
        delivery.setFee(request.fee());

        Set<Long> seen = new HashSet<>();
        for (var requested : request.lines()) {
            if (!seen.add(requested.orderItemId())) {
                throw new BadRequestException("Each order item can appear only once in a delivery");
            }
            ProductionOrderItem item = order.getItems().stream()
                .filter(i -> i.getId().equals(requested.orderItemId()))
                .findFirst()
                .orElseThrow(() -> new BadRequestException("The item does not belong to this order"));

            BigDecimal produced = batches.findByProductionOrderItem_Id(item.getId()).stream()
                .filter(batch -> batch.getStatus() == BatchStatus.COMPLETED)
                .map(batch -> batch.getNumberProduced())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
            BigDecimal allocated = existing.stream()
                .filter(d -> d.getStatus() != DeliveryStatus.CANCELLED)
                .flatMap(d -> d.getLines().stream())
                .filter(line -> line.getOrderItem().getId().equals(item.getId()))
                .map(DeliveryLine::getQuantity)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
            BigDecimal available = produced.min(item.getQuantity()).subtract(allocated);
            if (requested.quantity().compareTo(available) > 0) {
                throw new BadRequestException("Only " + available.max(BigDecimal.ZERO)
                    + " is ready to deliver for item " + item.getId());
            }

            DeliveryLine line = new DeliveryLine();
            line.setDelivery(delivery);
            line.setOrderItem(item);
            line.setQuantity(requested.quantity());
            delivery.getLines().add(line);
        }

        Delivery saved = deliveries.save(delivery);
        order.setDeliveryFee(order.getDeliveryFee().add(request.fee()));
        order.recalculateTotal();
        order.refreshPaymentStatus();
        notifyRoles.send(new StaffRole[] {StaffRole.DELIVERY}, "Delivery scheduled",
            "A delivery has been scheduled for order " + order.getId() + ".", "DELIVERY", saved.getId());
        return saved;
    }
}
