package com.app.production.category.services;

import com.app.production.category.*;
import com.app.production.category.dto.*;
import com.app.production.common.*;
import jakarta.persistence.criteria.Predicate;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
@Service
@RequiredArgsConstructor
public class SearchCategories {
    private final CategoryRepository repo;
    public Page<Category> search(CategorySearchCriteria c) {
        return repo.findAll((r, q, b) -> {
            List<Predicate> p = new ArrayList<>();
            if (c.getSearch() != null &&
                ! c.getSearch().isBlank()) p.add(b.like(b.lower(r.get("name")), Paging.like(c.getSearch())));
            if (c.getName() != null) p.add(b.like(b.lower(r.get("name")),
                Paging.like(c.getName())));
            if (c.getDescription() != null) p.add(b.like(b.lower(r.get("description")),
                Paging.like(c.getDescription())));
            return b.and(p.toArray(Predicate[]::new));
        }
        , Paging.pageable(c, Set.of("id", "name")));
    }
}
