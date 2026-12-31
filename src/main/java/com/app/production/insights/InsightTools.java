package com.app.production.insights;

import com.app.production.company.Company;
import com.app.production.fundRequest.FundRequest;
import com.app.production.fundRequest.FundRequestRepository;
import com.app.production.payment.Payment;
import com.app.production.payment.PaymentRepository;
import com.app.production.payment.PaymentType;
import com.app.production.productionOrder.ProductionOrder;
import com.app.production.productionOrder.ProductionOrderItem;
import com.app.production.productionOrder.ProductionOrderRepository;
import com.app.production.productionOrder.enums.OrderStatus;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** The read-only lookups the assistant may call. No passwords, phone numbers or emails. */
@Service
@RequiredArgsConstructor
public class InsightTools {
    private static final int MAX_ROWS = 100;

    private final ProductionOrderRepository orders;
    private final PaymentRepository payments;
    private final FundRequestRepository fundRequests;
    private final InsightData data;
    private final InsightQuery query;

    /** What Gemini is told it can call. */
    public List<Map<String, Object>> declarations() {
        return List.of(
            tool("sales_by_sales_person",
                "Order count, order value and amount paid for each sales person, for orders created in a period. Rejected orders are left out.",
                "from", "to"),
            tool("top_companies",
                "Companies ranked by order value for orders created in a period, with each one's order count. Rejected orders are left out.",
                "from", "to"),
            tool("search_orders",
                "Orders with count, total value, amount paid and balance owed. Use owingOnly for who owes money. All filters are optional.",
                "from", "to", "customer", "salesPerson", "step", "owingOnly"),
            tool("money_movements",
                "Money received and paid out in a period, grouped by type.",
                "from", "to"),
            tool("fund_spending",
                "Staff fund requests (airtime, refunds, transport, supplies) with totals. All filters are optional.",
                "from", "to", "staff", "type", "status"),
            tool("delayed_orders", "Orders that are late, due soon or stuck right now."),
            tool("describe_database", "The tables and columns you may query. Call this before run_query."),
            tool("run_query", "Run one PostgreSQL SELECT for anything the other lookups do not cover.", "sql"));
    }

    @Transactional(readOnly = true)
    public Map<String, Object> run(String name, Map<String, String> args) {
        return switch (name) {
            case "sales_by_sales_person" -> sales(args);
            case "top_companies" -> companies(args);
            case "search_orders" -> searchOrders(args);
            case "money_movements" -> money(args);
            case "fund_spending" -> funds(args);
            case "delayed_orders" -> Map.of("orders", data.delays());
            case "describe_database" -> query.describe();
            case "run_query" -> query.run(args.get("sql"));
            default -> Map.of("error", "Unknown lookup: " + name);
        };
    }

    private Map<String, Object> sales(Map<String, String> args) {
        Map<String, List<ProductionOrder>> bySeller = orders.findAll().stream()
            .filter(o -> o.getOrderStatus() != OrderStatus.REJECTED)
            .filter(o -> inPeriod(o.getCreatedAt(), args))
            .collect(Collectors.groupingBy(InsightTools::seller));
        List<Map<String, Object>> rows = bySeller.entrySet().stream()
            .map(e -> row("salesPerson", e.getKey(), "orders", e.getValue().size(),
                "orderValue", sum(e.getValue(), ProductionOrder::getTotal),
                "amountPaid", sum(e.getValue(), ProductionOrder::getAmountPaid)))
            .toList();
        return row("salesPeople", rows);
    }

    private Map<String, Object> companies(Map<String, String> args) {
        Map<Company, List<ProductionOrderItem>> byCompany = orders.findAll().stream()
            .filter(o -> o.getOrderStatus() != OrderStatus.REJECTED)
            .filter(o -> inPeriod(o.getCreatedAt(), args))
            .flatMap(o -> o.getItems().stream())
            .collect(Collectors.groupingBy(i -> i.getProduct().getCompany()));
        List<Map<String, Object>> rows = byCompany.entrySet().stream()
            .map(e -> row("company", e.getKey().getName(),
                "orders", e.getValue().stream().map(i -> i.getProductionOrder().getId()).distinct().count(),
                "orderValue", sum(e.getValue(), ProductionOrderItem::lineTotal)))
            .sorted((a, b) -> ((BigDecimal) b.get("orderValue")).compareTo((BigDecimal) a.get("orderValue")))
            .toList();
        return row("deliveryFeesLeftOut", true, "companies", rows);
    }

    private Map<String, Object> searchOrders(Map<String, String> args) {
        boolean owingOnly = Boolean.parseBoolean(args.get("owingOnly"));
        List<ProductionOrder> found = orders.findAll().stream()
            .filter(o -> inPeriod(o.getCreatedAt(), args))
            .filter(o -> matches(o.getCustomer().getFullName(), args.get("customer")))
            .filter(o -> matches(seller(o), args.get("salesPerson")))
            .filter(o -> matches(words(o.getOrderStatus()), args.get("step")))
            .filter(o -> !owingOnly
                || (o.getOrderStatus() != OrderStatus.REJECTED && balance(o).signum() > 0))
            .sorted(Comparator.comparing(ProductionOrder::getId).reversed())
            .toList();
        List<ProductionOrder> active = found.stream()
            .filter(o -> o.getOrderStatus() != OrderStatus.REJECTED).toList();
        return row("matches", found.size(),
            "totalsLeaveOutRejected", true,
            "orderValue", sum(active, ProductionOrder::getTotal),
            "amountPaid", sum(active, ProductionOrder::getAmountPaid),
            "balanceOwed", sum(active, InsightTools::balance),
            "rowsShown", Math.min(found.size(), MAX_ROWS),
            "orders", found.stream().limit(MAX_ROWS)
                .map(o -> row("id", o.getId(), "customer", o.getCustomer().getFullName(),
                    "salesPerson", seller(o),
                    "products", o.getItems().stream().map(i -> i.getProduct().getProductName())
                        .collect(Collectors.joining(", ")),
                    "step", words(o.getOrderStatus()), "created", String.valueOf(o.getCreatedAt()),
                    "total", o.getTotal(), "balance", balance(o)))
                .toList());
    }

    private Map<String, Object> money(Map<String, String> args) {
        Map<String, List<Payment>> groups = payments.findAll().stream()
            .filter(p -> inPeriod(p.getCreatedAt(), args))
            .collect(Collectors.groupingBy(p -> (isOut(p) ? "OUT " : "IN ") + p.getType().name()));
        return row("groups", groups.entrySet().stream()
            .map(e -> row("group", e.getKey(), "count", e.getValue().size(),
                "amount", sum(e.getValue(), Payment::getAmount)))
            .toList());
    }

    private Map<String, Object> funds(Map<String, String> args) {
        List<FundRequest> found = fundRequests.findAll().stream()
            .filter(f -> inPeriod(f.getCreatedAt(), args))
            .filter(f -> matches(f.getRequester().getFullName(), args.get("staff")))
            .filter(f -> matches(f.getType().name(), args.get("type")))
            .filter(f -> matches(f.getStatus().name(), args.get("status")))
            .sorted(Comparator.comparing(FundRequest::getId).reversed())
            .toList();
        return row("matches", found.size(),
            "asked", sum(found, FundRequest::getAmount),
            "paid", sum(found, FundRequest::getPaidAmount),
            "rowsShown", Math.min(found.size(), MAX_ROWS),
            "requests", found.stream().limit(MAX_ROWS)
                .map(f -> row("staff", f.getRequester().getFullName(), "type", f.getType().name(),
                    "status", f.getStatus().name(), "asked", f.getAmount(), "paid", f.getPaidAmount(),
                    "description", f.getDescription(), "requested", String.valueOf(f.getCreatedAt())))
                .toList());
    }

    private static Map<String, Object> tool(String name, String description, String... inputs) {
        if (inputs.length == 0) return row("name", name, "description", description);
        Map<String, Object> properties = new LinkedHashMap<>();
        for (String input : inputs) {
            String hint = switch (input) {
                case "from", "to" -> "Date as YYYY-MM-DD, inclusive. Leave out for no limit.";
                case "owingOnly" -> "true to list only orders with money still owed";
                case "step" -> "Order step, for example production started";
                case "type" -> "AIRTIME, REFUND, TRANSPORT, SUPPLIES or OTHER";
                case "status" -> "PENDING, PAID or REJECTED";
                case "sql" -> "A single SELECT statement";
                default -> "Part of a name";
            };
            properties.put(input, Map.of("type", "STRING", "description", hint));
        }
        return row("name", name, "description", description,
            "parameters", Map.of("type", "OBJECT", "properties", properties));
    }

    private static boolean inPeriod(LocalDateTime time, Map<String, String> args) {
        String from = args.get("from");
        String to = args.get("to");
        boolean noFrom = from == null || from.isBlank();
        boolean noTo = to == null || to.isBlank();
        if (noFrom && noTo) return true;
        if (time == null) return false;
        LocalDate day = time.toLocalDate();
        return (noFrom || !day.isBefore(LocalDate.parse(from)))
            && (noTo || !day.isAfter(LocalDate.parse(to)));
    }

    private static boolean matches(String value, String wanted) {
        return wanted == null || wanted.isBlank() || value.toLowerCase().contains(wanted.trim().toLowerCase());
    }

    private static boolean isOut(Payment p) {
        return p.getType() == PaymentType.DISBURSEMENT || p.getType() == PaymentType.FUND_REQUEST
            || Boolean.TRUE.equals(p.getOutgoing());
    }

    private static String seller(ProductionOrder o) {
        return o.getSalesPerson() == null ? "Not recorded" : o.getSalesPerson().getFullName();
    }

    private static BigDecimal balance(ProductionOrder o) {
        return o.getTotal().subtract(o.getAmountPaid()).max(BigDecimal.ZERO);
    }

    private static <T> BigDecimal sum(List<T> items, Function<T, BigDecimal> value) {
        return items.stream().map(value).filter(v -> v != null).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private static String words(OrderStatus status) {
        return status.name().replace('_', ' ').toLowerCase();
    }

    private static Map<String, Object> row(Object... pairs) {
        Map<String, Object> map = new LinkedHashMap<>();
        for (int i = 0; i < pairs.length; i += 2) map.put((String) pairs[i], pairs[i + 1]);
        return map;
    }
}
