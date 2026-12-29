package com.app.production.batch.services;

import com.app.production.batch.Batch;
import com.app.production.batch.BatchRepository;
import com.app.production.batch.dto.UpdateBatchProductionRequest;
import com.app.production.common.BadRequestException;
import com.app.production.common.NotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UpdateBatchProduction {
    private final BatchRepository repository;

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
        batch.setNumberProduced(request.numberProduced());
        return repository.save(batch);
    }
}
