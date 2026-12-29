package com.app.production.salesOrder;

import com.app.production.productionOrder.dto.ProductionOrderResponseDTO;
import com.app.production.productionOrder.utils.ProductionOrderMapper;
import com.app.production.salesOrder.dto.SalesOrderRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/sales-orders")
@RequiredArgsConstructor
public class SalesOrderController {
    private final CreateSalesOrder create;
    private final ProductionOrderMapper mapper;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProductionOrderResponseDTO create(@Valid @RequestBody SalesOrderRequest request) {
        return mapper.response(create.create(request));
    }
}
