package com.app.production.batch.services;

import com.app.production.batch.Batch;
import com.app.production.batch.BatchRepository;
import com.app.production.common.NotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class GetBatch {
    private final BatchRepository repository;

    public Batch get(Long id) {
        return repository.findById(id)
            .orElseThrow(() -> new NotFoundException("Batch not found: " + id));
    }
}
