package com.app.production.insights;

import com.app.production.notification.services.NotifyRoles;
import com.app.production.productionOrder.ProductionOrder;
import com.app.production.productionOrder.ProductionOrderRepository;
import com.app.production.productionOrder.enums.OrderStatus;
import com.app.production.staff.enums.StaffRole;
import com.app.production.workOrder.WorkOrderRepository;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class InsightData {
    /** An order with no movement for this many days counts as stuck. */
    private static final int STUCK_DAYS = 2;

    private final ProductionOrderRepository orders;
    private final WorkOrderRepository workOrders;
    private final NotifyRoles notifyRoles;

    public record Alert(Long orderId, String customer, String step, String level, String reason, Long customerId) {}

    @Transactional(readOnly = true)
    public List<Alert> delays() {
        Map<Long, LocalDate> due = dueDates();
        LocalDate today = LocalDate.now();
        List<Alert> alerts = new ArrayList<>();
        for (ProductionOrder order : orders.findAll()) {
            OrderStatus status = order.getOrderStatus();
            if (status == OrderStatus.REJECTED || status.isAfter(OrderStatus.PRODUCTION_STARTED)) continue;
            LocalDate end = due.get(order.getId());
            long idle = idleDays(order);
            String level = null;
            String reason = null;
            if (end != null && end.isBefore(today)) {
                level = "LATE";
                reason = "Production was due on " + end;
            } else if (end != null && !end.isAfter(today.plusDays(3))) {
                level = "DUE_SOON";
                reason = "Production is due on " + end;
            } else if (idle >= STUCK_DAYS) {
                level = "STUCK";
                reason = "No movement for " + idle + " days";
            }
            if (level != null) {
                alerts.add(new Alert(order.getId(), order.getCustomer().getFullName(), words(status), level, reason,
                    order.getCustomer().getId()));
            }
        }
        alerts.sort(Comparator.comparing((Alert a) -> List.of("LATE", "DUE_SOON", "STUCK").indexOf(a.level())));
        return alerts;
    }

    /** Once a day, tell the MD how many orders need attention. */
    @Scheduled(cron = "0 0 8 * * *", zone = "Africa/Lagos")
    @Transactional
    public void dailySummary() {
        List<Alert> alerts = delays();
        if (alerts.isEmpty()) return;
        long late = alerts.stream().filter(a -> a.level().equals("LATE")).count();
        notifyRoles.send(new StaffRole[0], "Daily order check",
            alerts.size() + " orders need attention, " + late + " of them late. Open Insights to see them.",
            "INSIGHT", null);
    }

    private Map<Long, LocalDate> dueDates() {
        Map<Long, LocalDate> due = new java.util.HashMap<>();
        workOrders.findAll().forEach(w -> due.put(w.getProductionOrder().getId(), w.getEndDate()));
        return due;
    }

    private static long idleDays(ProductionOrder order) {
        LocalDateTime since = order.getStatusTimes().getOrDefault(order.getOrderStatus(), order.getCreatedAt());
        return since == null ? 0 : ChronoUnit.DAYS.between(since, LocalDateTime.now());
    }

    private static String words(OrderStatus status) {
        return status.name().replace('_', ' ').toLowerCase();
    }
}
