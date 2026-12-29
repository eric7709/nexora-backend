package com.app.production.common;

import java.util.Set;
import org.springframework.data.domain.*;
public final class Paging {
    private Paging() {
    }
    public static Pageable pageable(SearchCriteria c, Set<String> allowed) {
        String sort = c.getSortBy() == null || c.getSortBy().isBlank() ? "id" : c.getSortBy();
        if (! allowed.contains(sort)) throw new BadRequestException("Unsupported sort field: " + sort);
        int page = Math.max(0, c.getPage() - 1), size = Math.min(200, Math.max(1, c.getLimit()));
        Sort.Direction d = "asc".equalsIgnoreCase(c.getSortDirection()) ? Sort.Direction.ASC : Sort.Direction.DESC;
        return PageRequest.of(page, size, Sort.by(d, sort));
    }
    public static String like(String value) {
        return "%" + value.trim().toLowerCase() + "%";
    }
}
