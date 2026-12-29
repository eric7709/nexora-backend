package com.app.production.delivery.dto;

import com.app.production.delivery.enums.DeliveryStatus;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public record DeliveryResponse(
    Long id, Long productionOrderId, String address, LocalDate scheduledDate,
    BigDecimal fee, DeliveryStatus status, LocalDateTime deliveredAt, List<Line> lines
) {
    public record Line(Long orderItemId, String productName, BigDecimal quantity) {}
}
