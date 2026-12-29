package com.app.production.company;

import com.app.production.company.dto.*;
import com.app.production.company.services.*;
import com.app.production.company.utils.*;
import com.app.production.common.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/api/companies")
@RequiredArgsConstructor
public class CompanyController {
    private final CreateCompany create;
    private final GetCompanyById get;
    private final SearchCompanies search;
    private final CompanyMapper mapper;
    private final UpdateCompany update;
    private final DeleteCompany remove;

    @PutMapping("/{id}")
    public CompanyResponseDTO update(@PathVariable Long id, @Valid @RequestBody CompanyRequestDTO d) {
        return mapper.response(update.update(id, d));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        remove.delete(id);
    }
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CompanyResponseDTO create(
    @Valid @RequestBody CompanyRequestDTO d) {
        return mapper.response(create.create(d));
    }
    @GetMapping
    public PageResponse<CompanyResponseDTO> search(CompanySearchCriteria c) {
        Page<Company> p = search.search(c);
        return PageResponse.of(p, mapper::response);
    }
    @GetMapping("/{id}")
    public CompanyResponseDTO get(
    @PathVariable Long id) {
        return mapper.response(get.get(id));
    }
}
