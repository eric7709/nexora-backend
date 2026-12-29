package com.app.production.purchase;


import com.app.production.purchase.dto.*;
import com.app.production.purchase.services.*;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/purchases")
@RequiredArgsConstructor
public class PurchaseController {
    private final EditPurchase editor;
    private final DeletePurchase remover;
    private final CreatePurchase create;
    private final GetPurchasesByOrder getByOrder;
    private final UpdatePurchase update;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('MD', 'PRODUCTION_MANAGER', 'PROCUREMENT')")
    public PurchaseResponse create(@Valid @RequestBody CreatePurchaseRequest request) {
        return response(create.create(request));
    }

    @GetMapping("/production-order/{orderId}")
    public List<PurchaseResponse> getByOrder(@PathVariable Long orderId) {
        return getByOrder.get(orderId).stream().map(this::response).toList();
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasAnyRole('MD', 'PROCUREMENT')")
    public PurchaseResponse update(@PathVariable Long id,
        @Valid @RequestBody UpdatePurchaseRequest request) {
        return response(update.update(id, request));
    }

    private PurchaseResponse response(Purchase purchase) {
        return new PurchaseResponse(purchase.getId(), purchase.getProductionOrder().getId(), purchase.getMaterialName(), purchase.getQuantity(),
            purchase.getUnit(), purchase.getEstimatedCost(), purchase.getActualCost(),
            purchase.getSupplierName(), purchase.getPurchaseDate(), purchase.getStatus());
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('MD', 'PRODUCTION_MANAGER', 'PROCUREMENT')")
    public PurchaseResponse update(@PathVariable Long id, @Valid @RequestBody EditPurchaseRequest body) {
        return response(editor.update(id, body));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAnyRole('MD', 'PRODUCTION_MANAGER', 'PROCUREMENT')")
    public void delete(@PathVariable Long id) {
        remover.delete(id);
    }
}
