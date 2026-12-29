package com.app.production.salesOrder;

import com.app.production.payment.PaymentLedger;
import com.app.production.staff.Staff;
import com.app.production.staff.StaffRepository;
import com.app.production.staff.enums.StaffRole;
import com.app.production.common.BadRequestException;
import com.app.production.common.NotFoundException;
import com.app.production.company.Company;
import com.app.production.company.CompanyRepository;
import com.app.production.company.dto.CompanyRequestDTO;
import com.app.production.company.services.CreateCompany;
import com.app.production.customer.Customer;
import com.app.production.customer.CustomerRepository;
import com.app.production.customer.services.CreateCustomer;
import com.app.production.product.Product;
import com.app.production.product.ProductRepository;
import com.app.production.product.dto.ProductRequestDTO;
import com.app.production.product.services.CreateProduct;
import com.app.production.productionOrder.ProductionOrder;
import com.app.production.productionOrder.dto.ProductionOrderItemRequest;
import com.app.production.productionOrder.dto.ProductionOrderRequestDTO;
import com.app.production.productionOrder.services.CreateProductionOrder;
import com.app.production.salesOrder.dto.NewCompany;
import com.app.production.salesOrder.dto.NewProduct;
import com.app.production.salesOrder.dto.ProductLine;
import com.app.production.salesOrder.dto.SalesOrderRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Saves everything in one transaction: any failure rolls back all of it. */
@Service
@RequiredArgsConstructor
public class CreateSalesOrder {
    private final CustomerRepository customers;
    private final CompanyRepository companies;
    private final ProductRepository products;
    private final CreateCustomer createCustomer;
    private final CreateCompany createCompany;
    private final CreateProduct createProduct;
    private final CreateProductionOrder createOrder;
    private final StaffRepository staff;
    private final PaymentLedger ledger;

    @Transactional
    public ProductionOrder create(SalesOrderRequest request) {
        Staff salesPerson = request.salesPersonId() == null ? null
            : staff.findById(request.salesPersonId())
                .filter(s -> s.isActive() && s.getRole() == StaffRole.SALES)
                .orElseThrow(() -> new BadRequestException("Choose an active sales person"));
        Customer customer = customer(request);
        Company company = company(request, customer);

        // One order is for one product; another product means another order.
        ProductLine line = request.product();
        Product product = product(line, company);
        List<ProductionOrderItemRequest> items = List.of(
            new ProductionOrderItemRequest(product.getId(), line.quantity(), line.pricePerUnit()));

        // A receipt alone would mark the order as paid for without meeting the 70% rule.
        if (request.receiptUrl() != null && request.amountPaid().signum() == 0) {
            throw new BadRequestException("Enter the amount shown on the receipt");
        }

        // Delivery details are collected later.
        ProductionOrder order = createOrder.create(new ProductionOrderRequestDTO(
            items, request.amountPaid(), null, customer.getId()), Boolean.TRUE.equals(request.mdCustomer()));
        order.setSalesPerson(salesPerson);
        order.setReceiptUrl(request.receiptUrl());
        ledger.customer(order.getId(), order.getAmountPaid(), request.receiptUrl());
        order.refreshPaymentStatus();
        return order;
    }

    private Customer customer(SalesOrderRequest request) {
        requireExactlyOne(request.customerId() != null, request.newCustomer() != null,
            "customerId", "newCustomer");
        if (request.newCustomer() != null) {
            return createCustomer.create(request.newCustomer());
        }
        return customers.findById(request.customerId())
            .orElseThrow(() -> new NotFoundException("Customer not found"));
    }

    private Company company(SalesOrderRequest request, Customer customer) {
        requireExactlyOne(request.companyId() != null, request.newCompany() != null,
            "companyId", "newCompany");
        NewCompany details = request.newCompany();
        if (details != null) {
            return createCompany.create(new CompanyRequestDTO(details.name(), details.address(),
                details.email(), details.phone(), customer.getId()));
        }
        Company company = companies.findById(request.companyId())
            .orElseThrow(() -> new NotFoundException("Company not found"));
        if (company.getCustomer() == null || !company.getCustomer().getId().equals(customer.getId())) {
            throw new BadRequestException("The company does not belong to this customer");
        }
        return company;
    }

    private Product product(ProductLine line, Company company) {
        requireExactlyOne(line.productId() != null, line.newProduct() != null, "productId", "newProduct");
        NewProduct n = line.newProduct();
        if (n != null) {
            return createProduct.create(new ProductRequestDTO(n.productName(), company.getId(), n.categoryId(),
                n.nafdacNumber(), n.unit(), n.price(), n.measurement(), n.form()));
        }
        Product product = products.findById(line.productId())
            .orElseThrow(() -> new NotFoundException("Product not found"));
        if (!product.getCompany().getId().equals(company.getId())) {
            throw new BadRequestException("The product does not belong to this company");
        }
        return product;
    }

    private void requireExactlyOne(boolean first, boolean second, String firstName, String secondName) {
        if (first == second) {
            throw new BadRequestException("Send exactly one of " + firstName + " or " + secondName);
        }
    }
}
