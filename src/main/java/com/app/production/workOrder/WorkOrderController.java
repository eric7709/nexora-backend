package com.app.production.workOrder;

import com.app.production.workOrder.services.DeleteWorkOrder;
import com.app.production.workOrder.services.UpdateWorkOrder;

import com.app.production.batch.BatchRepository;
import com.app.production.common.NotFoundException;
import com.app.production.common.PageResponse;
import com.app.production.common.Paging;
import com.app.production.workOrder.dto.*;
import com.app.production.workOrder.services.CreateWorkOrder;
import com.app.production.workOrder.services.CreateWorkOrderBatches;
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
@RequestMapping("/api/work-orders")
@RequiredArgsConstructor
public class WorkOrderController {
    private final UpdateWorkOrder editor;
    private final DeleteWorkOrder remover;
    private final CreateWorkOrder create;
    private final CreateWorkOrderBatches createBatches;
    private final WorkOrderRepository workOrders;
    private final BatchRepository batches;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('MD')")
    public WorkOrderResponse create(@Valid @RequestBody CreateWorkOrderRequest request) {
        return response(create.create(request));
    }

    @PostMapping("/{id}/batches")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('OPERATIONS')")
    public WorkOrderResponse createBatches(@PathVariable Long id) {
        return response(createBatches.create(id));
    }

    @GetMapping("/{id}")
    public WorkOrderResponse get(@PathVariable Long id) {
        return response(workOrders.findById(id)
            .orElseThrow(() -> new NotFoundException("Work order not found: " + id)));
    }

    @GetMapping
    public PageResponse<WorkOrderResponse> search(WorkOrderSearchCriteria c) {
        var page = workOrders.findAll((root, query, builder) -> {
            List<Predicate> p = new ArrayList<>();
            if (c.getSearch() != null && !c.getSearch().isBlank()) {
                p.add(builder.like(builder.lower(
                    root.get("productionOrder").get("customer").get("fullName")), Paging.like(c.getSearch())));
            }
            if (c.getProductionOrderId() != null) {
                p.add(builder.equal(root.get("productionOrder").get("id"), c.getProductionOrderId()));
            }
            if (c.getFromDate() != null) p.add(builder.greaterThanOrEqualTo(root.get("startDate"), c.getFromDate()));
            if (c.getToDate() != null) p.add(builder.lessThanOrEqualTo(root.get("endDate"), c.getToDate()));
            return builder.and(p.toArray(Predicate[]::new));
        }, Paging.pageable(c, Set.of("id", "startDate", "endDate")));
        return PageResponse.of(page, this::response);
    }

    private WorkOrderResponse response(WorkOrder workOrder) {
        return new WorkOrderResponse(workOrder.getId(), workOrder.getProductionOrder().getId(),
            workOrder.getStartDate(), workOrder.getEndDate(),
            batches.findByWorkOrder_IdOrderByIdAsc(workOrder.getId()).stream()
                .map(b -> new WorkOrderResponse.Batch(b.getId(), b.getBatchNumber(),
                    b.getProductionOrderItem().getProduct().getProductName(),
                    b.getQuantity()))
                .toList());
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('MD')")
    public WorkOrderResponse update(@PathVariable Long id, @Valid @RequestBody UpdateWorkOrderRequest body) {
        return response(editor.update(id, body));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('MD')")
    public void delete(@PathVariable Long id) {
        remover.delete(id);
    }
}
