package com.app.production.productionOrder;

import java.util.Map;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/** How many orders are at each step, in one query, for the sidebar. */
@RestController
@RequiredArgsConstructor
public class OrderCountController {
    private final ProductionOrderRepository orders;

    @GetMapping("/api/order-counts")
    public Map<String, Long> counts() {
        return orders.countByStatus().stream()
            .collect(Collectors.toMap(row -> String.valueOf(row[0]), row -> (Long) row[1]));
    }
}
