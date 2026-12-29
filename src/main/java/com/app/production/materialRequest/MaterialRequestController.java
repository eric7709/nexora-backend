package com.app.production.materialRequest;

import com.app.production.billOfMaterials.BillOfMaterialsRepository;
import com.app.production.common.BadRequestException;
import com.app.production.common.NotFoundException;
import com.app.production.notification.services.NotifyRoles;
import com.app.production.payment.PaymentLedger;
import com.app.production.productionOrder.ProductionOrderRepository;
import com.app.production.productionOrder.enums.OrderStatus;
import com.app.production.staff.enums.StaffRole;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/material-requests")
@RequiredArgsConstructor
public class MaterialRequestController {
    private static final Set<OrderStatus> OPEN = Set.of(
        OrderStatus.PAYMENT_DISBURSED, OrderStatus.MATERIALS_PURCHASED, OrderStatus.PRODUCTION_STARTED);

    private final MaterialRequestRepository requests;
    private final ProductionOrderRepository orders;
    private final BillOfMaterialsRepository boms;
    private final PaymentLedger ledger;
    private final NotifyRoles notifyRoles;

    public record Create(@NotNull Long productionOrderId, @NotEmpty List<@Valid MaterialRequestItem> items) {}
    public record Respond(@NotNull Boolean approve, @Size(max = 500) String receiptUrl, @Size(max = 500) String reason) {}
    public record Response(Long id, Long orderId, MaterialRequestStatus status, List<MaterialRequestItem> items,
                           BigDecimal total, String receiptUrl, String rejectionReason, LocalDateTime createdAt,
                           LocalDateTime purchasedAt) {}

    @GetMapping
    @Transactional(readOnly = true)
    public List<Response> list(@RequestParam(required = false) Long orderId) {
        var found = orderId == null ? requests.findAllByOrderByIdDesc() : requests.findByOrderIdOrderByIdDesc(orderId);
        return found.stream().map(this::response).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('MD', 'PRODUCTION_MANAGER')")
    @Transactional
    public Response create(@Valid @RequestBody Create body) {
        var order = orders.findById(body.productionOrderId())
            .orElseThrow(() -> new NotFoundException("Production order not found"));
        if (!boms.existsByProductionOrder_Id(order.getId()) || !OPEN.contains(order.getOrderStatus())) {
            throw new BadRequestException("Materials can be added after funds are sent and before production is completed");
        }
        MaterialRequest request = new MaterialRequest();
        request.setOrderId(order.getId());
        request.getItems().addAll(body.items());
        requests.save(request);
        notifyRoles.send(new StaffRole[] {StaffRole.ACCOUNTANT}, "Additional materials requested",
            "Order " + order.getId() + " needs more materials.", "PRODUCTION_ORDER", order.getId());
        return response(request);
    }

    @PatchMapping("/{id}/respond")
    @PreAuthorize("hasAnyRole('MD', 'ACCOUNTANT')")
    @Transactional
    public Response respond(@PathVariable Long id, @Valid @RequestBody Respond body) {
        MaterialRequest request = requests.findById(id)
            .orElseThrow(() -> new NotFoundException("Material request not found"));
        if (request.getStatus() != MaterialRequestStatus.PENDING) {
            throw new BadRequestException("This request has already been answered");
        }
        if (body.approve()) {
            if (body.receiptUrl() == null || !body.receiptUrl().startsWith("https://")) {
                throw new BadRequestException("Upload the receipt of the money sent");
            }
            request.setStatus(MaterialRequestStatus.PAID);
            request.setReceiptUrl(body.receiptUrl());
            ledger.disbursement(request.getOrderId(), request.total(), body.receiptUrl(), request.getId());
        } else {
            if (body.reason() == null || body.reason().isBlank()) {
                throw new BadRequestException("Give a reason for rejecting");
            }
            request.setStatus(MaterialRequestStatus.REJECTED);
            request.setRejectionReason(body.reason().trim());
        }
        notifyRoles.send(new StaffRole[] {StaffRole.PRODUCTION_MANAGER}, "Additional materials answered",
            "The request for order " + request.getOrderId() + " was "
                + (body.approve() ? "paid." : "rejected."), "PRODUCTION_ORDER", request.getOrderId());
        if (body.approve()) {
            notifyRoles.send(new StaffRole[] {StaffRole.PROCUREMENT}, "Additional materials funded",
                "Extra materials for order " + request.getOrderId() + " are ready to buy.",
                "PRODUCTION_ORDER", request.getOrderId());
        }
        return response(request);
    }

    @PatchMapping("/{id}/purchased")
    @PreAuthorize("hasAnyRole('MD', 'PROCUREMENT')")
    @Transactional
    public Response purchased(@PathVariable Long id) {
        MaterialRequest request = requests.findById(id)
            .orElseThrow(() -> new NotFoundException("Material request not found"));
        if (request.getStatus() != MaterialRequestStatus.PAID || request.getPurchasedAt() != null) {
            throw new BadRequestException("Only a paid request that has not been purchased can be marked");
        }
        request.setPurchasedAt(LocalDateTime.now());
        notifyRoles.send(new StaffRole[] {StaffRole.FACTORY, StaffRole.PRODUCTION_MANAGER}, "Additional materials purchased",
            "The extra materials for order " + request.getOrderId() + " have been bought.",
            "PRODUCTION_ORDER", request.getOrderId());
        return response(request);
    }

    private Response response(MaterialRequest r) {
        return new Response(r.getId(), r.getOrderId(), r.getStatus(), List.copyOf(r.getItems()), r.total(),
            r.getReceiptUrl(), r.getRejectionReason(), r.getCreatedAt(),
            r.getPurchasedAt());
    }
}
