package com.app.production.customer;


import com.app.production.customer.dto.*;
import com.app.production.customer.services.*;
import com.app.production.customer.utils.*;
import com.app.production.common.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/api/customers")
@RequiredArgsConstructor
public class CustomerController {
    private final UpdateCustomer editor;
    private final DeleteCustomer remover;
    private final CreateCustomer create;
    private final GetCustomerById get;
    private final SearchCustomers search;
    private final CustomerMapper mapper;
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CustomerResponseDTO create(
    @Valid @RequestBody CustomerRequestDTO d) {
        return mapper.response(create.create(d));
    }
    @GetMapping
    public PageResponse<CustomerResponseDTO> search(CustomerSearchCriteria c) {
        Page<Customer> p = search.search(c);
        return PageResponse.of(p, mapper::response);
    }
    @GetMapping("/{id}")
    public CustomerResponseDTO get(
    @PathVariable Long id) {
        return mapper.response(get.get(id));
    }

    @PutMapping("/{id}")
    public CustomerResponseDTO update(@PathVariable Long id, @Valid @RequestBody CustomerRequestDTO body) {
        return mapper.response(editor.update(id, body));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        remover.delete(id);
    }
}
