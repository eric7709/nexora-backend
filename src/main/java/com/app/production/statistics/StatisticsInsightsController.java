package com.app.production.statistics;

import com.app.production.billOfMaterials.BillOfMaterialsRepository;
import com.app.production.materialRequest.MaterialRequestRepository;
import com.app.production.materialRequest.MaterialRequestStatus;
import com.app.production.payment.PaymentRepository;
import com.app.production.productionOrder.ProductionOrder;
import com.app.production.productionOrder.ProductionOrderRepository;
import com.app.production.productionOrder.enums.OrderStatus;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

/** New against returning revenue, and what each order in a date range makes. */
@RestController
@RequestMapping("/api/statistics")
@RequiredArgsConstructor
public class StatisticsInsightsController {
    private final ProductionOrderRepository orders;
    private final PaymentRepository payments;
    private final BillOfMaterialsRepository boms;
    private final MaterialRequestRepository requests;

    public record Group(long customers, long orders, BigDecimal revenue) {}
    /** cost is null until the order has a bill of materials. */
    public record Line(Long orderId, Long customerId, String customer, BigDecimal sales, BigDecimal cost, BigDecimal owed) {}
    public record Insights(Group newCustomers, Group returningCustomers, List<Line> orders,
                           List<Line> carriedOver) {}

    @GetMapping("/insights")
    @PreAuthorize("hasAnyRole('MD', 'OPERATIONS')")
    @Transactional(readOnly = true)
    public Insights insights(@RequestParam String from, @RequestParam String to) {
        LocalDate start = LocalDate.parse(from), end = LocalDate.parse(to);
        // Older orders have no creation date, so their first payment stands in for it.
        Map<Long, LocalDateTime> paidAt = new HashMap<>();
        payments.findAll().forEach(p -> paidAt.merge(p.getOrderId(), p.getCreatedAt(), (a, b) -> a.isBefore(b) ? a : b));

        List<ProductionOrder> all = orders.findAll().stream()
            .filter(o -> o.getOrderStatus() != OrderStatus.REJECTED)
            .sorted(Comparator.comparing((ProductionOrder o) -> o.getCreatedAt() != null ? o.getCreatedAt()
                : paidAt.getOrDefault(o.getId(), LocalDateTime.MIN)).thenComparing(ProductionOrder::getId)).toList();

        Map<Long, BigDecimal> costs = new HashMap<>();
        boms.findAll().forEach(b -> b.getItems().forEach(i -> costs.merge(b.getProductionOrder().getId(),
            cost(i.getQuantity(), i.getEstimatedUnitCost()), BigDecimal::add)));
        requests.findAll().stream().filter(r -> r.getStatus() == MaterialRequestStatus.PAID)
            .forEach(r -> r.getItems().forEach(i -> costs.computeIfPresent(r.getOrderId(),
                (id, sum) -> sum.add(cost(i.getQuantity(), i.getEstimatedUnitCost())))));

        Set<Long> seen = new HashSet<>();
        Tally fresh = new Tally(), returning = new Tally();
        List<Line> lines = new ArrayList<>(), carried = new ArrayList<>();
        for (ProductionOrder o : all) {
            Long customer = o.getCustomer().getId();
            boolean first = seen.add(customer);
            LocalDateTime at = o.getCreatedAt() != null ? o.getCreatedAt() : paidAt.get(o.getId());
            if (at == null || at.toLocalDate().isAfter(end)) continue;
            Line line = new Line(o.getId(), customer, o.getCustomer().getFullName(), o.getTotal(), costs.get(o.getId()),
                o.getTotal().subtract(o.getAmountPaid()).max(BigDecimal.ZERO));
            if (at.toLocalDate().isBefore(start)) {
                // Placed earlier and still not fully delivered.
                if (o.getOrderStatus() != OrderStatus.PRODUCTS_DELIVERED) carried.add(line);
                continue;
            }
            (first ? fresh : returning).add(customer, o.getTotal());
            lines.add(line);
        }
        return new Insights(fresh.group(), returning.group(), lines, carried);
    }

    private static BigDecimal cost(BigDecimal quantity, BigDecimal unitCost) {
        return unitCost == null ? BigDecimal.ZERO : quantity.multiply(unitCost);
    }

    private static class Tally {
        private final Set<Long> customers = new HashSet<>();
        private long orders;
        private BigDecimal revenue = BigDecimal.ZERO;

        void add(Long customer, BigDecimal value) {
            customers.add(customer);
            orders++;
            revenue = revenue.add(value);
        }

        Group group() {
            return new Group(customers.size(), orders, revenue);
        }
    }
}
