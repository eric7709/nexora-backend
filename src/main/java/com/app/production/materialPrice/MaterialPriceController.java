package com.app.production.materialPrice;

import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;
import lombok.RequiredArgsConstructor;
import java.util.*;
import java.math.BigDecimal;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.transaction.annotation.Transactional;

@RestController
@RequestMapping("/api/material-prices")
@RequiredArgsConstructor
public class MaterialPriceController {
    private final MaterialPriceRepository prices;

    public record Body(@NotBlank @Size(max = 180) String name, @NotBlank @Size(max = 30) String unit,
                       @NotNull @DecimalMin("0.00") BigDecimal unitCost) {}

    @GetMapping
    @PreAuthorize("hasAnyRole('MD', 'PRODUCTION_MANAGER')")
    public List<MaterialPrice> list() {
        return prices.findAll().stream().sorted(Comparator.comparing(MaterialPrice::getName, String.CASE_INSENSITIVE_ORDER)).toList();
    }

    /** Adds a material, or updates the price of one with the same name. */
    @PostMapping
    @PreAuthorize("hasAnyRole('MD', 'PRODUCTION_MANAGER')")
    public MaterialPrice save(@Valid @RequestBody Body body) {
        MaterialPrice price = prices.findByNameIgnoreCase(body.name().trim()).orElseGet(MaterialPrice::new);
        price.setName(body.name().trim());
        price.setUnit(body.unit().trim());
        price.setUnitCost(body.unitCost());
        return prices.save(price);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('MD', 'PRODUCTION_MANAGER')")
    public void delete(@PathVariable Long id) {
        prices.deleteById(id);
    }
}
