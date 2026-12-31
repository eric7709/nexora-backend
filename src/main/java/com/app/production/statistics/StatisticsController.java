package com.app.production.statistics;

import com.app.production.payment.Payment;
import com.app.production.payment.PaymentRepository;
import com.app.production.productionOrder.ProductionOrder;
import com.app.production.productionOrder.ProductionOrderRepository;
import com.app.production.productionOrder.enums.OrderStatus;
import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/statistics")
@RequiredArgsConstructor
public class StatisticsController {
    private final ProductionOrderRepository orders;
    private final PaymentRepository payments;
    private final com.app.production.delivery.DeliveryRepository deliveries;
    private final com.app.production.workOrder.WorkOrderRepository workOrders;

    public record Due(Long orderId, String customer, String product, BigDecimal quantity, Long customerId) {}
    public record Dashboard(long orders, BigDecimal sales, long paymentCount, BigDecimal paymentTotal,
                            List<Due> toDeliver, List<Due> toStart) {}

    @GetMapping("/dashboard")
    @PreAuthorize("hasAnyRole('MD', 'OPERATIONS')")
    @Transactional(readOnly = true)
    public Dashboard dashboard(@RequestParam String from, @RequestParam String to) {
        LocalDate start = LocalDate.parse(from), end = LocalDate.parse(to);
        var placed = orders.findAll().stream()
            .filter(o -> o.getOrderStatus() != OrderStatus.REJECTED && within(o.getCreatedAt(), start, end))
            .toList();
        // Money coming in only: not material funds or courier payments.
        var received = payments.findAll().stream()
            .filter(p -> p.getType() != com.app.production.payment.PaymentType.DISBURSEMENT
                && !Boolean.TRUE.equals(p.getOutgoing()) && within(p.getCreatedAt(), start, end))
            .toList();
        var toDeliver = deliveries.findAll().stream()
            .filter(d -> (d.getStatus() == com.app.production.delivery.enums.DeliveryStatus.SCHEDULED
                || d.getStatus() == com.app.production.delivery.enums.DeliveryStatus.DISPATCHED)
                && within(d.getScheduledDate(), start, end))
            .flatMap(d -> d.getLines().stream().map(line -> due(d.getProductionOrder(),
                line.getOrderItem().getProduct().getProductName(), line.getQuantity())))
            .toList();
        var toStart = workOrders.findAll().stream()
            .filter(w -> w.getProductionOrder().getOrderStatus() != OrderStatus.REJECTED
                && within(w.getStartDate(), start, end))
            .flatMap(w -> w.getProductionOrder().getItems().stream().map(item -> due(w.getProductionOrder(),
                item.getProduct().getProductName(), item.getQuantity())))
            .toList();
        return new Dashboard(placed.size(),
            placed.stream().map(ProductionOrder::getTotal).reduce(BigDecimal.ZERO, BigDecimal::add),
            received.size(),
            received.stream().map(Payment::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add),
            toDeliver, toStart);
    }

    private static Due due(ProductionOrder order, String product, BigDecimal quantity) {
        return new Due(order.getId(), order.getCustomer().getFullName(), product, quantity, order.getCustomer().getId());
    }

    private static boolean within(LocalDate date, LocalDate from, LocalDate to) {
        return date != null && !date.isBefore(from) && !date.isAfter(to);
    }

    public record Row(String id, String name, long count, BigDecimal revenue) {}
    public record Time(String name, long count, double hours) {}
    public record Period(long orders, BigDecimal revenue, List<Row> categories, List<Row> customers,
                         List<Row> salesPeople, List<Row> forms, List<Row> products, List<Row> companies,
                         List<Time> roles, List<Time> turnaround) {}
    public record Stats(Period current, Period previous, Period today, Period lastMonthDay) {}

    @GetMapping
    @PreAuthorize("hasAnyRole('MD', 'OPERATIONS')")
    @Transactional(readOnly = true)
    public Stats get(@RequestParam String from, @RequestParam String to) {
        LocalDate start = LocalDate.parse(from), end = LocalDate.parse(to), now = LocalDate.now();
        LocalDate lastEnd = end.minusMonths(1);
        if (end.getDayOfMonth() == end.lengthOfMonth()) lastEnd = lastEnd.withDayOfMonth(lastEnd.lengthOfMonth());

        List<ProductionOrder> all = orders.findAll().stream()
            .filter(o -> o.getOrderStatus() != OrderStatus.REJECTED).toList();
        // Older orders have no creation date, so their first payment stands in for it.
        Map<Long, LocalDateTime> created = new HashMap<>();
        for (Payment p : payments.findAll()) {
            created.merge(p.getOrderId(), p.getCreatedAt(), (a, b) -> a.isBefore(b) ? a : b);
        }
        for (ProductionOrder o : all) if (o.getCreatedAt() != null) created.put(o.getId(), o.getCreatedAt());

        return new Stats(period(all, created, start, end), period(all, created, start.minusMonths(1), lastEnd),
            period(all, created, now, now), period(all, created, now.minusMonths(1), now.minusMonths(1)));
    }

    private static boolean within(LocalDateTime at, LocalDate from, LocalDate to) {
        return at != null && !at.toLocalDate().isBefore(from) && !at.toLocalDate().isAfter(to);
    }

    private Period period(List<ProductionOrder> all, Map<Long, LocalDateTime> created, LocalDate from, LocalDate to) {
        var categories = new HashMap<String, Row>();
        var customers = new HashMap<String, Row>();
        var sales = new HashMap<String, Row>();
        var forms = new HashMap<String, Row>();
        var products = new HashMap<String, Row>();
        var companies = new HashMap<String, Row>();
        var roles = new HashMap<String, List<Double>>();
        var turnaround = new HashMap<String, List<Double>>();
        long count = 0;
        BigDecimal revenue = BigDecimal.ZERO;

        for (ProductionOrder o : all) {
            if (within(created.get(o.getId()), from, to)) {
                count++;
                revenue = revenue.add(o.getTotal());
                add(customers, o.getCustomer().getId(), o.getCustomer().getFullName(), o.getTotal());
                if (o.getSalesPerson() != null) {
                    add(sales, o.getSalesPerson().getId(), o.getSalesPerson().getFullName(), o.getTotal());
                }
                for (var item : o.getItems()) {
                    var product = item.getProduct();
                    BigDecimal value = item.lineTotal();
                    add(products, product.getId(), product.getProductName(), value);
                    add(companies, product.getCompany().getId(), product.getCompany().getName(), value);
                    var category = product.getCategory();
                    add(categories, category == null ? 0 : category.getId(),
                        category == null ? "No category" : category.getName(), value);
                    String form = product.getForm() == null ? "Not set" : product.getForm().name();
                    add(forms, form, form, value);
                }
            }
            // A step's time runs from the step before it to when it was reached.
            LocalDateTime previous = o.getCreatedAt();
            for (var step : o.getStatusTimes().entrySet().stream().sorted(Map.Entry.comparingByValue()).toList()) {
                String role = roleFor(step.getKey());
                if (role == null) continue;
                if (previous != null && within(step.getValue(), from, to)) {
                    roles.computeIfAbsent(role, k -> new ArrayList<>()).add(hours(previous, step.getValue()));
                }
                previous = step.getValue();
            }
            LocalDateTime delivered = o.getStatusTimes().get(OrderStatus.PRODUCTS_DELIVERED);
            if (o.getCreatedAt() != null && within(delivered, from, to)) {
                for (var item : o.getItems()) {
                    turnaround.computeIfAbsent(item.getProduct().getProductName(), k -> new ArrayList<>())
                        .add(hours(o.getCreatedAt(), delivered));
                }
            }
        }
        return new Period(count, revenue, list(categories), list(customers), list(sales), list(forms),
            list(products), list(companies), times(roles), times(turnaround));
    }

    private static void add(Map<String, Row> rows, Object id, String name, BigDecimal value) {
        rows.merge(String.valueOf(id), new Row(String.valueOf(id), name, 1, value),
            (a, b) -> new Row(a.id(), a.name(), a.count() + 1, a.revenue().add(b.revenue())));
    }

    private static List<Row> list(Map<String, Row> rows) {
        return List.copyOf(rows.values());
    }

    private static double hours(LocalDateTime from, LocalDateTime to) {
        return Duration.between(from, to).toMinutes() / 60.0;
    }

    /** Quickest first. */
    private static List<Time> times(Map<String, List<Double>> values) {
        return values.entrySet().stream()
            .map(e -> new Time(e.getKey(), e.getValue().size(),
                e.getValue().stream().mapToDouble(Double::doubleValue).average().orElse(0)))
            .sorted(Comparator.comparingDouble(Time::hours))
            .collect(Collectors.toList());
    }

    /** The role responsible for reaching each step. */
    private static String roleFor(OrderStatus status) {
        return switch (status) {
            case PAYMENT_ACCEPTED, PAYMENT_DISBURSED -> "Accountant";
            case WORK_ORDER_ISSUED -> "Admin (MD)";
            case BATCHES_CREATED, PRODUCTS_DISPATCHED -> "Operations";
            case BOM_PREPARED, BOM_SENT_TO_ACCOUNTANT -> "Production manager";
            case MATERIALS_PURCHASED -> "Procurement";
            case PRODUCTION_STARTED, PRODUCTION_COMPLETED -> "Factory";
            case PRODUCTS_PARTIALLY_DELIVERED, PRODUCTS_DELIVERED -> "Delivery";
            case REJECTED, ORDER_RECEIVED -> null;
        };
    }
}
