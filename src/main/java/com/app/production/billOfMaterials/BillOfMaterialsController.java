package com.app.production.billOfMaterials;


import com.app.production.billOfMaterials.dto.*;
import com.app.production.billOfMaterials.services.*;
import jakarta.validation.Valid;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/bills-of-materials")
@RequiredArgsConstructor
public class BillOfMaterialsController {
    private final UpdateBillOfMaterials editor;
    private final DeleteBillOfMaterials remover;
    private final SaveBillOfMaterials save;
    private final GetBillOfMaterials get;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('MD', 'PRODUCTION_MANAGER')")
    public BillOfMaterialsResponse create(@Valid @RequestBody SaveBillOfMaterialsRequest request) {
        return response(save.save(request));
    }

    @GetMapping("/production-order/{orderId}")
    public BillOfMaterialsResponse getByOrder(@PathVariable Long orderId) {
        return response(get.getByOrder(orderId));
    }

    private BillOfMaterialsResponse response(BillOfMaterials bom) {
        return new BillOfMaterialsResponse(bom.getId(), bom.getProductionOrder().getId(), bom.getNotes(), bom.getCreatedAt(),
            bom.getItems().stream().map(item -> new BillOfMaterialsResponse.Item(
                item.getId(), item.getMaterialName(), item.getQuantity(), item.getUnit(),
                item.getEstimatedUnitCost())).collect(Collectors.toList()));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('MD', 'PRODUCTION_MANAGER')")
    public BillOfMaterialsResponse update(@PathVariable Long id, @Valid @RequestBody SaveBillOfMaterialsRequest body) {
        return response(editor.update(id, body));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAnyRole('MD', 'PRODUCTION_MANAGER')")
    public void delete(@PathVariable Long id) {
        remover.delete(id);
    }
}
