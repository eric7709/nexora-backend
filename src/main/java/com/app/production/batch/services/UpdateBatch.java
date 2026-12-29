package com.app.production.batch.services;

import com.app.production.common.BadRequestException;
import com.app.production.batch.Batch;
import com.app.production.batch.BatchRepository;
import com.app.production.batch.enums.BatchStatus;
import com.app.production.common.NotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import com.app.production.staff.StaffRepository;
import org.springframework.transaction.annotation.Transactional;
import com.app.production.batch.dto.UpdateBatchRequest;

@Service
@RequiredArgsConstructor
public class UpdateBatch {
    private final BatchRepository batches;
    private final StaffRepository staff;

    @Transactional
    public Batch update(Long id, UpdateBatchRequest d) {
        var e = batches.findById(id).orElseThrow(() -> new NotFoundException("Batch not found"));
        if (e.getStatus() == BatchStatus.COMPLETED || e.getStatus() == BatchStatus.CANCELLED) {
            throw new BadRequestException("A completed or cancelled batch cannot be edited");
        }
        if (d.productionStartDate() != null && d.productionEndDate() != null
            && d.productionEndDate().isBefore(d.productionStartDate())) {
            throw new BadRequestException("End date cannot be before start date");
        }
        e.setBatchDate(d.batchDate());
        e.setProductionStartDate(d.productionStartDate());
        e.setProductionEndDate(d.productionEndDate());
        e.setAssignedTo(d.assignedToId() == null ? null : staff.findById(d.assignedToId())
            .orElseThrow(() -> new NotFoundException("Staff not found")));
        return e;
    }
}
