package com.app.production.delivery.services;

import com.app.production.common.BadRequestException;
import com.app.production.delivery.Delivery;
import com.app.production.delivery.DeliveryRepository;
import com.app.production.delivery.enums.DeliveryStatus;
import com.app.production.common.NotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.app.production.delivery.dto.UpdateDeliveryRequest;

@Service
@RequiredArgsConstructor
public class UpdateDelivery {
    private final DeliveryRepository deliveries;

    @Transactional
    public Delivery update(Long id, UpdateDeliveryRequest d) {
        var e = deliveries.findById(id).orElseThrow(() -> new NotFoundException("Delivery not found"));
        if (e.getStatus() != DeliveryStatus.SCHEDULED && e.getStatus() != DeliveryStatus.FAILED) {
            throw new BadRequestException("Only a scheduled or failed delivery can be edited");
        }
        var order = e.getProductionOrder();
        order.setDeliveryFee(order.getDeliveryFee().subtract(e.getFee()).add(d.fee()));
        order.recalculateTotal();
        order.refreshPaymentStatus();
        e.setAddress(d.address());
        e.setScheduledDate(d.scheduledDate());
        e.setFee(d.fee());
        return e;
    }
}
