package com.app.production.customer.services;

import com.app.production.common.BadRequestException;
import com.app.production.company.CompanyRepository;
import com.app.production.customer.CustomerRepository;
import com.app.production.common.NotFoundException;
import com.app.production.productionOrder.ProductionOrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class DeleteCustomer {
    private final CustomerRepository customers;
    private final CompanyRepository companies;
    private final ProductionOrderRepository orders;

    @Transactional
    public void delete(Long id) {
        var e = customers.findById(id).orElseThrow(() -> new NotFoundException("Customer not found"));
        if (companies.existsByCustomer_Id(id) || orders.existsByCustomer_Id(id)) {
            throw new BadRequestException("This customer has companies or orders, so it cannot be deleted.");
        }
        customers.delete(e);
    }
}
