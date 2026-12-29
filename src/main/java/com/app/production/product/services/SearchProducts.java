package com.app.production.product.services;

import com.app.production.product.*;
import com.app.production.product.dto.*;
import com.app.production.common.*;
import jakarta.persistence.criteria.Predicate;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
@Service
@RequiredArgsConstructor
public class SearchProducts {
    private final ProductRepository repo;
    public Page<Product> search(ProductSearchCriteria c) {
        return repo.findAll((r, q, b) -> {
            List<Predicate> p = new ArrayList<>(); if (c.getSearch() != null &&
                ! c.getSearch().isBlank()) {
                String n = Paging.like(c.getSearch());
                p.add(b.or(
                b.like(b.lower(r.get("productName")), n),
                b.like(b.lower(r.get("company").get("name")), n),
                b.like(b.lower(r.get("category").get("name")), n)
                ));
            }
            if (c.getProductName() != null) p.add(b.like(b.lower(r.get("productName")),
                Paging.like(c.getProductName())));
            if (c.getCompanyId() != null) p.add(b.equal(r.get("company").get("id"),
                c.getCompanyId()));
            if (c.getCategoryId() != null) p.add(b.equal(r.get("category").get("id"),
                c.getCategoryId()));
            return b.and(p.toArray(Predicate[]::new));
        }
        , Paging.pageable(c, Set.of("id", "productName")));
    }
}
