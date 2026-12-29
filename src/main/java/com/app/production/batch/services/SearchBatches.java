package com.app.production.batch.services;

import com.app.production.batch.Batch;
import com.app.production.batch.BatchRepository;
import com.app.production.batch.dto.BatchSearchCriteria;
import com.app.production.common.Paging;
import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SearchBatches {
    private final BatchRepository repository;

    public Page<Batch> search(BatchSearchCriteria criteria) {
        return repository.findAll((root, query, builder) -> {
            List<Predicate> predicates = new ArrayList<>();
            // A batch is only in production once a work order has been issued for it.
            predicates.add(builder.isNotNull(root.get("workOrder")));
            if (criteria.getSearch() != null && !criteria.getSearch().isBlank()) {
                String search = Paging.like(criteria.getSearch());
                predicates.add(builder.or(
                    builder.like(builder.lower(root.get("batchNumber")), search),
                    builder.like(builder.lower(root.get("design")), search),
                    builder.like(builder.lower(root.get("productionOrderItem").get("product").get("productName")), search),
                    builder.like(builder.lower(root.get("productionOrderItem").get("productionOrder").get("customer").get("fullName")), search)
                ));
            }
            if (criteria.getBatchNumber() != null && !criteria.getBatchNumber().isBlank()) {
                predicates.add(builder.like(builder.lower(root.get("batchNumber")),
                    Paging.like(criteria.getBatchNumber())));
            }
            if (criteria.getCustomerName() != null && !criteria.getCustomerName().isBlank()) {
                predicates.add(builder.like(builder.lower(root.get("productionOrderItem").get("productionOrder").get("customer").get("fullName")),
                    Paging.like(criteria.getCustomerName())));
            }
            if (criteria.getPhone() != null && !criteria.getPhone().isBlank()) {
                predicates.add(builder.like(builder.lower(root.get("productionOrderItem").get("productionOrder").get("customer").get("phone")),
                    Paging.like(criteria.getPhone())));
            }
            if (criteria.getProductName() != null && !criteria.getProductName().isBlank()) {
                predicates.add(builder.like(builder.lower(root.get("productionOrderItem").get("product").get("productName")),
                    Paging.like(criteria.getProductName())));
            }
            if (criteria.getStatus() != null) {
                predicates.add(builder.equal(root.get("status"), criteria.getStatus()));
            }
            if (criteria.getProductionOrderId() != null) {
                predicates.add(builder.equal(root.get("productionOrderItem").get("productionOrder").get("id"), criteria.getProductionOrderId()));
            }
            if (criteria.getFromDate() != null) {
                predicates.add(builder.greaterThanOrEqualTo(root.get("batchDate"), criteria.getFromDate()));
            }
            if (criteria.getToDate() != null) {
                predicates.add(builder.lessThanOrEqualTo(root.get("batchDate"), criteria.getToDate()));
            }
            if (criteria.getExactTotal() != null) {
                predicates.add(builder.equal(root.get("total"), criteria.getExactTotal()));
            }
            if (criteria.getMinTotal() != null) {
                predicates.add(builder.greaterThanOrEqualTo(root.get("total"), criteria.getMinTotal()));
            }
            if (criteria.getMaxTotal() != null) {
                predicates.add(builder.lessThanOrEqualTo(root.get("total"), criteria.getMaxTotal()));
            }
            if (criteria.getExactQuantity() != null) {
                predicates.add(builder.equal(root.get("quantity"), criteria.getExactQuantity()));
            }
            if (criteria.getMinQuantity() != null) {
                predicates.add(builder.greaterThanOrEqualTo(root.get("quantity"), criteria.getMinQuantity()));
            }
            if (criteria.getMaxQuantity() != null) {
                predicates.add(builder.lessThanOrEqualTo(root.get("quantity"), criteria.getMaxQuantity()));
            }
            if (criteria.getMinNumberProduced() != null) {
                predicates.add(builder.greaterThanOrEqualTo(root.get("numberProduced"), criteria.getMinNumberProduced()));
            }
            if (criteria.getMaxNumberProduced() != null) {
                predicates.add(builder.lessThanOrEqualTo(root.get("numberProduced"), criteria.getMaxNumberProduced()));
            }
            return builder.and(predicates.toArray(Predicate[]::new));
        }, Paging.pageable(criteria, Set.of(
            "id", "batchNumber", "batchDate", "productionStartDate", "productionEndDate",
            "status", "quantity", "numberProduced", "total"
        )));
    }
}
