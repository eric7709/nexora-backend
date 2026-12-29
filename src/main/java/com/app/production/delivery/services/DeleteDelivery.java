package com.app.production.delivery.services;

import com.app.production.common.BadRequestException;
import com.app.production.delivery.DeliveryRepository;
import com.app.production.delivery.enums.DeliveryStatus;
import com.app.production.common.NotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class DeleteDelivery {
    private final DeliveryRepository deliveries;

    @Transactional
    public void delete(Long id) {
        var e = deliveries.findById(id).orElseThrow(() -> new NotFoundException("Delivery not found"));
        if (e.getStatus() == DeliveryStatus.DISPATCHED || e.getStatus() == DeliveryStatus.DELIVERED) {
            throw new BadRequestException("A dispatched or delivered delivery cannot be deleted");
        }
        if (e.getStatus() != DeliveryStatus.CANCELLED) {
            var order = e.getProductionOrder();
            order.setDeliveryFee(order.getDeliveryFee().subtract(e.getFee()));
            order.recalculateTotal();
            order.refreshPaymentStatus();
        }
        deliveries.delete(e);
    }
}
