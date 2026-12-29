package com.app.production.common;

import lombok.Getter;
import lombok.Setter;
@Getter
@Setter
public class SearchCriteria {
    private int page = 1;
    private int limit = 20;
    private String sortBy = "id";
    private String sortDirection = "desc";
    private String search;
}
