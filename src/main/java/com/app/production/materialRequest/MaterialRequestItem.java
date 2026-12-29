package com.app.production.materialRequest;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Embeddable
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class MaterialRequestItem {
    @NotBlank
    @Column(nullable = false, length = 180)
    private String materialName;

    @NotNull @DecimalMin("0.001")
    @Column(nullable = false, precision = 19, scale = 3)
    private BigDecimal quantity;

    @NotBlank
    @Column(nullable = false, length = 40)
    private String unit;

    @NotNull @DecimalMin("0.00")
    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal estimatedUnitCost;
}
