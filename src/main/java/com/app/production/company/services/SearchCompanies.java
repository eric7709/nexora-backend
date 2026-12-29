package com.app.production.company.services;

import com.app.production.company.*;
import com.app.production.company.dto.*;
import com.app.production.common.*;
import jakarta.persistence.criteria.Predicate;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
@Service
@RequiredArgsConstructor
public class SearchCompanies {
    private final CompanyRepository repo;
    public Page<Company> search(CompanySearchCriteria c) {
        return repo.findAll((r, q, b) -> {
            List<Predicate> p = new ArrayList<>(); if (c.getSearch() != null &&
                ! c.getSearch().isBlank()) {
                String n = Paging.like(c.getSearch());
                p.add(b.or(
                b.like(b.lower(r.get("name")), n),
                b.like(b.lower(r.get("address")), n),
                b.like(b.lower(r.get("email")), n),
                b.like(r.get("phone"), n)
                ));
            }
            if (c.getName() != null) p.add(b.like(b.lower(r.get("name")),
                Paging.like(c.getName())));
            if (c.getAddress() != null) p.add(b.like(b.lower(r.get("address")),
                Paging.like(c.getAddress())));
            if (c.getEmail() != null) p.add(b.like(b.lower(r.get("email")),
                Paging.like(c.getEmail())));
            if (c.getPhone() != null) p.add(b.like(r.get("phone"), Paging.like(c.getPhone())));
            if (c.getCustomerId() != null) p.add(b.equal(r.get("customer").get("id"),
                c.getCustomerId()));
            return b.and(p.toArray(Predicate[]::new));
        }
        , Paging.pageable(c, Set.of("id", "name", "address", "email", "phone")));
    }
}
