package com.app.production.productionOrder;

import org.springframework.web.bind.annotation.DeleteMapping;
import com.app.production.productionOrder.services.DeleteProductionOrder;
import org.springframework.web.bind.annotation.PutMapping;
import com.app.production.productionOrder.services.UpdateProductionOrder;
import com.app.production.productionOrder.dto.UpdateProductionOrderRequest;

import com.app.production.productionOrder.services.UpdateOrderStatus;
import com.app.production.productionOrder.dto.UpdateOrderStatusRequest;

import com.app.production.common.PageResponse;
import com.app.production.productionOrder.dto.ProductionOrderResponseDTO;
import com.app.production.productionOrder.dto.ProductionOrderSearchCriteria;
import com.app.production.productionOrder.dto.UpdatePaymentStatusRequest;
import com.app.production.productionOrder.services.GetProductionOrderById;
import com.app.production.productionOrder.services.SearchProductionOrders;
import com.app.production.productionOrder.services.UpdatePaymentStatus;
import com.app.production.productionOrder.utils.ProductionOrderMapper;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/production-orders")
@RequiredArgsConstructor
public class ProductionOrderController {
    private final UpdateProductionOrder editor;
    private final com.app.production.productionOrder.services.RejectOrder rejection;
    private final DeleteProductionOrder remover;
    private final GetProductionOrderById get;
    private final SearchProductionOrders search;
    private final UpdatePaymentStatus payment;
    private final com.app.production.productionOrder.services.ApproveLowDeposit lowDeposit;
    private final UpdateOrderStatus materials;
    private final ProductionOrderMapper mapper;
    private final com.app.production.productionOrder.services.RejectFunds fundRejection;

    @GetMapping
    public PageResponse<ProductionOrderResponseDTO> search(ProductionOrderSearchCriteria criteria) {
        Page<ProductionOrder> result = search.search(criteria);
        return PageResponse.of(result, mapper::response);
    }

    @GetMapping("/{id}")
    public ProductionOrderResponseDTO get(@PathVariable Long id) {
        return mapper.response(get.get(id));
    }

    @PatchMapping("/{id}/payment-status")
    @PreAuthorize("hasAnyRole('MD', 'ACCOUNTANT', 'OPERATIONS', 'SALES')")
    public ProductionOrderResponseDTO payment(
        @PathVariable Long id,
        @Valid @RequestBody UpdatePaymentStatusRequest request
    ) {
        return mapper.response(payment.update(id, request));
    }

    @PatchMapping("/{id}/approve-low-deposit")
    @PreAuthorize("hasRole('MD')")
    public ProductionOrderResponseDTO approveLowDeposit(@PathVariable Long id) {
        return mapper.response(lowDeposit.approve(id));
    }

    @PatchMapping("/{id}/order-status")
    public ProductionOrderResponseDTO orderStatus(
        @PathVariable Long id,
        @Valid @RequestBody UpdateOrderStatusRequest request
    ) {
        return mapper.response(materials.update(id, request.orderStatus(), request.fundReceiptUrl()));
    }

    @PatchMapping("/{id}/reject")
    @PreAuthorize("hasAnyRole('MD', 'OPERATIONS')")
    public ProductionOrderResponseDTO reject(
        @PathVariable Long id,
        @Valid @RequestBody com.app.production.productionOrder.dto.RejectOrderRequest body
    ) {
        return mapper.response(rejection.reject(id, body.reason()));
    }

    @PatchMapping("/{id}/reject-funds")
    @PreAuthorize("hasAnyRole('MD', 'ACCOUNTANT')")
    public ProductionOrderResponseDTO rejectFunds(
        @PathVariable Long id,
        @Valid @RequestBody com.app.production.productionOrder.dto.RejectOrderRequest body
    ) {
        return mapper.response(fundRejection.reject(id, body.reason()));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('MD', 'OPERATIONS', 'SALES')")
    public ProductionOrderResponseDTO update(@PathVariable Long id, @Valid @RequestBody UpdateProductionOrderRequest body) {
        return mapper.response(editor.update(id, body));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('MD')")
    public void delete(@PathVariable Long id) {
        remover.delete(id);
    }
}
