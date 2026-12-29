package com.app.production.batch.services;

import com.app.production.batch.Batch;
import com.app.production.batch.BatchRepository;
import com.app.production.batch.dto.UpdateBatchProductionRequest;
import com.app.production.common.BadRequestException;
import com.app.production.common.NotFoundException;
import com.app.production.notification.services.NotifyRoles;
import com.app.production.staff.enums.StaffRole;
import java.math.BigDecimal;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UpdateBatchProduction {
    private final BatchRepository repository;
    private final NotifyRoles notifyRoles;

    @Transactional
    public Batch update(Long id, UpdateBatchProductionRequest request) {
        Batch batch = repository.findById(id)
            .orElseThrow(() -> new NotFoundException("Batch not found: " + id));
        if (batch.getStatus() == com.app.production.batch.enums.BatchStatus.COMPLETED
            || batch.getStatus() == com.app.production.batch.enums.BatchStatus.CANCELLED) {
            throw new BadRequestException("Production quantity cannot be changed for a completed or cancelled batch");
        }
        if (request.numberProduced().compareTo(batch.getQuantity()) > 0) {
            throw new BadRequestException("Number produced cannot exceed the planned batch quantity");
        }
        // compareTo, so that 5 and 5.000 count as the same quantity.
        boolean changed = batch.getNumberProduced().compareTo(request.numberProduced()) != 0;
        batch.setNumberProduced(request.numberProduced());
        Batch saved = repository.save(batch);
        if (changed) {
            // NotifyRoles always includes the MD.
            notifyRoles.send(new StaffRole[] {StaffRole.OPERATIONS}, "Production quantity updated",
                "Batch " + saved.getBatchNumber() + " (" + saved.getProductionOrderItem().getProduct().getProductName()
                    + "): " + plain(saved.getNumberProduced()) + " of " + plain(saved.getQuantity()) + " produced.",
                "BATCH", saved.getId());
        }
        return saved;
    }

    private static String plain(BigDecimal value) {
        return value.stripTrailingZeros().toPlainString();
    }
}
