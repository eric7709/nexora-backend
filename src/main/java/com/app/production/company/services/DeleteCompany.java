package com.app.production.company.services;

import com.app.production.common.*;
import com.app.production.company.*;
import com.app.production.product.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class DeleteCompany {
    private final CompanyRepository repo;
    private final ProductRepository products;

    @Transactional
    public void delete(Long id) {
        if (!repo.existsById(id)) throw new NotFoundException("Company not found");
        if (products.existsByCompany_Id(id)) {
            throw new BadRequestException("This company has products, so it cannot be deleted.");
        }
        repo.deleteById(id);
    }
}
