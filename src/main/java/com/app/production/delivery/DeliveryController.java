package com.app.production.delivery;

import com.app.production.delivery.services.DeleteDelivery;
import com.app.production.delivery.services.UpdateDelivery;

import com.app.production.common.PageResponse;
import com.app.production.common.Paging;
import com.app.production.delivery.dto.*;
import com.app.production.delivery.services.CreateDelivery;
import com.app.production.delivery.services.UpdateDeliveryStatus;
import jakarta.persistence.criteria.Predicate;
import jakarta.validation.Valid;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/deliveries")
@RequiredArgsConstructor
public class DeliveryController {
    private final UpdateDelivery editor;
    private final DeleteDelivery remover;
    private final CreateDelivery create;
    private final UpdateDeliveryStatus updateStatus;
    private final DeliveryRepository deliveries;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('MD', 'OPERATIONS')")
    public DeliveryResponse create(@Valid @RequestBody CreateDeliveryRequest request) {
        return response(create.create(request));
    }

    @PatchMapping("/{id}/status")
    public DeliveryResponse status(@PathVariable Long id, @Valid @RequestBody UpdateDeliveryStatusRequest request) {
        return response(updateStatus.update(id, request.status()));
    }

    @GetMapping
    public PageResponse<DeliveryResponse> search(DeliverySearchCriteria c) {
        var page = deliveries.findAll((root, query, builder) -> {
            List<Predicate> p = new ArrayList<>();
            if (c.getSearch() != null && !c.getSearch().isBlank()) {
                p.add(builder.like(builder.lower(root.get("address")), Paging.like(c.getSearch())));
            }
            if (c.getProductionOrderId() != null) {
                p.add(builder.equal(root.get("productionOrder").get("id"), c.getProductionOrderId()));
            }
            if (c.getStatus() != null) p.add(builder.equal(root.get("status"), c.getStatus()));
            if (c.getFromDate() != null) p.add(builder.greaterThanOrEqualTo(root.get("scheduledDate"), c.getFromDate()));
            if (c.getToDate() != null) p.add(builder.lessThanOrEqualTo(root.get("scheduledDate"), c.getToDate()));
            if (c.getMinFee() != null) p.add(builder.greaterThanOrEqualTo(root.get("fee"), c.getMinFee()));
            if (c.getMaxFee() != null) p.add(builder.lessThanOrEqualTo(root.get("fee"), c.getMaxFee()));
            return builder.and(p.toArray(Predicate[]::new));
        }, Paging.pageable(c, Set.of("id", "scheduledDate", "status", "fee")));
        return PageResponse.of(page, this::response);
    }

    private DeliveryResponse response(Delivery d) {
        return new DeliveryResponse(d.getId(), d.getProductionOrder().getId(), d.getAddress(),
            d.getScheduledDate(), d.getFee(), d.getStatus(), d.getDeliveredAt(),
            d.getLines().stream().map(line -> new DeliveryResponse.Line(
                line.getOrderItem().getId(),
                line.getOrderItem().getProduct().getProductName(),
                line.getQuantity())).toList());
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('MD', 'OPERATIONS')")
    public DeliveryResponse update(@PathVariable Long id, @Valid @RequestBody UpdateDeliveryRequest body) {
        return response(editor.update(id, body));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAnyRole('MD', 'OPERATIONS')")
    public void delete(@PathVariable Long id) {
        remover.delete(id);
    }
}
