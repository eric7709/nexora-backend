package com.app.production.batch;

import com.app.production.batch.services.DeleteBatch;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PutMapping;
import com.app.production.batch.services.UpdateBatch;
import com.app.production.batch.dto.UpdateBatchRequest;

import com.app.production.batch.dto.BatchResponse;
import com.app.production.batch.dto.BatchSearchCriteria;
import com.app.production.batch.dto.UpdateBatchProductionRequest;
import com.app.production.batch.dto.UpdateBatchStatusRequest;
import com.app.production.batch.services.GetBatch;
import com.app.production.batch.services.SearchBatches;
import com.app.production.batch.services.UpdateBatchProduction;
import com.app.production.batch.services.UpdateBatchStatus;
import com.app.production.batch.utils.BatchMapper;
import com.app.production.common.PageResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/batches")
@RequiredArgsConstructor
public class BatchController {
    private final UpdateBatch editor;
    private final DeleteBatch remover;
    private final GetBatch get;
    private final SearchBatches search;
    private final UpdateBatchStatus updateStatus;
    private final UpdateBatchProduction updateProduction;
    private final BatchMapper mapper;

    @GetMapping
    public PageResponse<BatchResponse> search(BatchSearchCriteria criteria) {
        Page<Batch> result = search.search(criteria);
        return PageResponse.of(result, mapper::response);
    }

    @GetMapping("/{id}")
    public BatchResponse get(@PathVariable Long id) {
        return mapper.response(get.get(id));
    }

    @PatchMapping("/{id}/production")
    @PreAuthorize("hasAnyRole('MD', 'FACTORY')")
    public BatchResponse updateProduction(
        @PathVariable Long id,
        @Valid @RequestBody UpdateBatchProductionRequest request
    ) {
        return mapper.response(updateProduction.update(id, request));
    }

    @PatchMapping("/{id}/status")
    public BatchResponse updateStatus(
        @PathVariable Long id,
        @Valid @RequestBody UpdateBatchStatusRequest request
    ) {
        return mapper.response(updateStatus.update(id, request.status()));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('MD', 'OPERATIONS', 'PRODUCTION_MANAGER')")
    public BatchResponse update(@PathVariable Long id, @Valid @RequestBody UpdateBatchRequest body) {
        return mapper.response(editor.update(id, body));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAnyRole('MD', 'OPERATIONS', 'PRODUCTION_MANAGER')")
    public void delete(@PathVariable Long id) {
        remover.delete(id);
    }
}
