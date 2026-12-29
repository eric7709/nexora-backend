package com.app.production.insights;

import com.app.production.fundRequest.FundRequestRepository;
import com.app.production.notification.services.NotifyRoles;
import com.app.production.payment.PaymentRepository;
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
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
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
    private final PaymentRepository payments;
    private final FundRequestRepository fundRequests;
    private final NotifyRoles notifyRoles;

    public record Alert(Long orderId, String customer, String step, String level, String reason) {}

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
                alerts.add(new Alert(order.getId(), order.getCustomer().getFullName(), words(status), level, reason));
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

    /** What the assistant is allowed to read. No passwords, phone numbers or emails. */
    @Transactional(readOnly = true)
    public Map<String, Object> snapshot() {
        Map<Long, LocalDate> due = dueDates();
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("today", LocalDate.now().toString());
        data.put("orders", orders.findAll().stream()
            .sorted(Comparator.comparing(ProductionOrder::getId).reversed()).limit(300)
            .map(o -> row("id", o.getId(), "customer", o.getCustomer().getFullName(),
                "products", o.getItems().stream().map(i -> i.getProduct().getProductName())
                    .collect(Collectors.joining(", ")),
                "step", words(o.getOrderStatus()), "daysInStep", idleDays(o), "created", text(o.getCreatedAt()),
                "total", o.getTotal(), "paid", o.getAmountPaid(), "productionDue", text(due.get(o.getId()))))
            .toList());
        data.put("payments", payments.findAllByOrderByCreatedAtDesc().stream().limit(500)
            .map(p -> row("orderId", p.getOrderId(), "type", p.getType().name(), "amount", p.getAmount(),
                "moneyOut", Boolean.TRUE.equals(p.getOutgoing()), "date", text(p.getCreatedAt())))
            .toList());
        data.put("fundRequests", fundRequests.findAll().stream()
            .sorted(Comparator.comparing((com.app.production.fundRequest.FundRequest f) -> f.getId()).reversed())
            .limit(500)
            .map(f -> row("staff", f.getRequester().getFullName(), "type", f.getType().name(),
                "status", f.getStatus().name(), "asked", f.getAmount(), "paid", f.getPaidAmount(),
                "requested", text(f.getCreatedAt()), "answered", text(f.getRespondedAt())))
            .toList());
        return data;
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

    private static String text(Object value) {
        return value == null ? null : value.toString();
    }

    private static Map<String, Object> row(Object... pairs) {
        Map<String, Object> map = new LinkedHashMap<>();
        for (int i = 0; i < pairs.length; i += 2) map.put((String) pairs[i], pairs[i + 1]);
        return map;
    }
}
