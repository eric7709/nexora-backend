package com.app.production.payment;

import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.RequestParam;
import com.app.production.billOfMaterials.BillOfMaterialsRepository;
import com.app.production.productionOrder.ProductionOrder;
import com.app.production.productionOrder.ProductionOrderRepository;
import com.app.production.productionOrder.enums.OrderStatus;
import com.app.production.common.BadRequestException;
import com.app.production.common.NotFoundException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {
    private final PaymentRepository payments;
    private final ProductionOrderRepository orders;
    private final BillOfMaterialsRepository boms;
    private final PaymentLedger ledger;
    private final com.app.production.fundRequest.FundRequestRepository fundRequests;

    /** recordedAt is null for money taken before each payment was saved separately. */
    public record Row(String id, Long orderId, PaymentType type, String customerName, String productName,
                      BigDecimal amount, String receiptUrl, String recordedBy, LocalDateTime recordedAt,
                      boolean outgoing, String courierName, Long customerId) {}

    /** One page of the history. Search covers customer and product name; dates are inclusive. */
    @GetMapping("/search")
    @PreAuthorize("hasAnyRole('MD', 'ACCOUNTANT', 'OPERATIONS')")
    @Transactional(readOnly = true)
    public com.app.production.common.PageResponse<Row> search(
        @RequestParam(defaultValue = "1") int page,
        @RequestParam(defaultValue = "10") int limit,
        @RequestParam(required = false) PaymentType type,
        @RequestParam(required = false) String search,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to
    ) {
        String text = search == null ? "" : search.trim().toLowerCase();
        List<Row> matches = all().stream()
            .filter(r -> type == null || r.type() == type)
            .filter(r -> r.customerName().toLowerCase().contains(text)
                || r.productName().toLowerCase().contains(text))
            // Older rows have no date, so a date filter leaves them out.
            .filter(r -> from == null || (r.recordedAt() != null && !r.recordedAt().toLocalDate().isBefore(from)))
            .filter(r -> to == null || (r.recordedAt() != null && !r.recordedAt().toLocalDate().isAfter(to)))
            .toList();
        int size = Math.max(1, Math.min(limit, 100));
        int number = Math.max(page, 1);
        int pages = (matches.size() + size - 1) / size;
        List<Row> content = matches.stream().skip((long) (number - 1) * size).limit(size).toList();
        return new com.app.production.common.PageResponse<>(
            content, number, size, matches.size(), pages, number == 1, number >= pages);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('MD', 'ACCOUNTANT', 'OPERATIONS')")
    @Transactional(readOnly = true)
    public List<Row> all() {
        var byId = orders.findAll().stream()
            .collect(Collectors.toMap(ProductionOrder::getId, Function.identity()));
        var saved = payments.findAllByOrderByCreatedAtDesc();
        List<Row> rows = new ArrayList<>();
        for (Payment p : saved) {
            var order = byId.get(p.getOrderId());
            if (order == null) continue;
            rows.add(row(String.valueOf(p.getId()), order, p.getType(), p.getAmount(),
                p.getReceiptUrl(), p.getRecordedBy(), p.getCreatedAt(),
                Boolean.TRUE.equals(p.getOutgoing()), p.getCourierName()));
        }
        for (ProductionOrder order : byId.values()) {
            BigDecimal recorded = saved.stream()
                .filter(p -> p.getOrderId().equals(order.getId()))
                .map(Payment::countedOnOrder).reduce(BigDecimal.ZERO, BigDecimal::add);
            BigDecimal earlier = order.getAmountPaid().subtract(recorded);
            if (earlier.signum() > 0) {
                rows.add(row("earlier-in-" + order.getId(), order, PaymentType.CUSTOMER, earlier,
                    recorded.signum() == 0 ? order.getReceiptUrl() : null, null, null, false, null));
            }
            boolean hasRelease = saved.stream().anyMatch(p -> p.getOrderId().equals(order.getId())
                && p.getType() == PaymentType.DISBURSEMENT && p.getMaterialRequestId() == null);
            if (!hasRelease && order.getFundReceiptUrl() != null) {
                boms.findByProductionOrder_Id(order.getId()).ifPresent(bom -> {
                    BigDecimal amount = bom.getItems().stream()
                        .filter(i -> i.getEstimatedUnitCost() != null)
                        .map(i -> i.getQuantity().multiply(i.getEstimatedUnitCost()))
                        .reduce(BigDecimal.ZERO, BigDecimal::add).setScale(2, RoundingMode.HALF_UP);
                    rows.add(row("earlier-out-" + order.getId(), order, PaymentType.DISBURSEMENT, amount,
                        order.getFundReceiptUrl(), null, null, true, null));
                });
            }
        }
        // Money sent to staff for their fund requests. It belongs to no order.
        for (var request : fundRequests.findAllByStatus(com.app.production.fundRequest.FundRequestStatus.PAID)) {
            String kind = request.getType().name();
            rows.add(new Row("request-" + request.getId(), null, PaymentType.FUND_REQUEST,
                request.getRequester().getFullName(), kind.charAt(0) + kind.substring(1).toLowerCase(),
                request.getPaidAmount(), request.getReceiptUrl(), request.getRespondedBy(),
                request.getRespondedAt(), true, null, null));
        }
        rows.sort(java.util.Comparator.comparing(Row::recordedAt,
            java.util.Comparator.nullsLast(java.util.Comparator.<LocalDateTime>reverseOrder())));
        return rows;
    }

    /** What the customer has paid on one order, with each receipt. */
    @GetMapping("/order/{orderId}")
    @PreAuthorize("hasAnyRole('MD', 'ACCOUNTANT', 'OPERATIONS', 'SALES')")
    @Transactional(readOnly = true)
    public List<Row> forOrder(@PathVariable Long orderId) {
        return all().stream()
            .filter(r -> orderId.equals(r.orderId()) && !r.outgoing() && r.type() != PaymentType.DISBURSEMENT)
            .toList();
    }

    public record DeliveryPayment(@NotNull Long orderId, @NotNull Boolean outgoing,
                                  @NotNull @DecimalMin("0.01") BigDecimal amount,
                                  @Size(max = 180) String courierName,
                                  @Size(max = 500) @Pattern(regexp = "^https://.+") String receiptUrl) {}

    /** Delivery money in from a customer, or out to a courier. */
    @PostMapping("/delivery")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('MD', 'ACCOUNTANT', 'OPERATIONS')")
    @Transactional
    public void delivery(@Valid @RequestBody DeliveryPayment body) {
        var order = orders.findById(body.orderId())
            .orElseThrow(() -> new NotFoundException("Production order not found"));
        if (order.getOrderStatus() == OrderStatus.REJECTED) {
            throw new BadRequestException("This order was rejected");
        }
        if (body.outgoing()) {
            if (body.courierName() == null || body.courierName().isBlank()) {
                throw new BadRequestException("Enter the courier paid");
            }
            ledger.delivery(order.getId(), body.amount(), body.receiptUrl(), true, body.courierName().trim(), null);
            return;
        }
        // A delivery fee already on the order is settled first, so the customer is not asked for it twice.
        BigDecimal applied = order.getDeliveryFee().subtract(ledger.deliveryReceived(order.getId()))
            .min(order.getTotal().subtract(order.getAmountPaid()))
            .min(body.amount())
            .max(BigDecimal.ZERO);
        if (applied.signum() > 0) {
            if (order.getAmountPaid().signum() == 0 && !Boolean.TRUE.equals(order.getMdCustomer())) {
                throw new BadRequestException("Record the first payment on this order first");
            }
            order.setAmountPaid(order.getAmountPaid().add(applied));
            order.refreshPaymentStatus();
        }
        ledger.delivery(order.getId(), body.amount(), body.receiptUrl(), false, null, applied);
    }

    private Row row(String id, ProductionOrder order, PaymentType type, BigDecimal amount,
                    String receiptUrl, String recordedBy, LocalDateTime recordedAt,
                    boolean outgoing, String courierName) {
        String products = order.getItems().stream()
            .map(i -> i.getProduct().getProductName()).collect(Collectors.joining(", "));
        return new Row(id, order.getId(), type, order.getCustomer().getFullName(), products,
            amount, receiptUrl, recordedBy, recordedAt, outgoing, courierName,
            order.getCustomer().getId());
    }
}
