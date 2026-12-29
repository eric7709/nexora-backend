package com.app.production.customer.services;

import com.app.production.customer.*;
import com.app.production.customer.dto.*;
import com.app.production.common.*;
import jakarta.persistence.criteria.Predicate;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
@Service
@RequiredArgsConstructor
public class SearchCustomers {
    private final CustomerRepository repo;
    public Page<Customer> search(CustomerSearchCriteria c) {
        return repo.findAll((r, q, b) -> {
            List<Predicate> p = new ArrayList<>(); if (c.getSearch() != null &&
                ! c.getSearch().isBlank()) {
                String n = Paging.like(c.getSearch());
                p.add(b.or(b.like(b.lower(r.get("fullName")), n),
                    b.like(b.lower(r.get("phone")), n), b.like(b.lower(r.get("email")),
                n)));
            }
            if (c.getFullName() != null) p.add(b.like(b.lower(r.get("fullName")),
                Paging.like(c.getFullName())));
            if (c.getPhone() != null) p.add(b.like(r.get("phone"), Paging.like(c.getPhone())));
            if (c.getEmail() != null) p.add(b.like(b.lower(r.get("email")),
                Paging.like(c.getEmail())));
            if (c.getTitle() != null) p.add(b.equal(r.get("title"), c.getTitle()));
            return b.and(p.toArray(Predicate[]::new));
        }
        , Paging.pageable(c, Set.of("id", "fullName", "phone", "email", "title")));
    }
}
