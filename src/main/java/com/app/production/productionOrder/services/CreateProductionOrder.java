package com.app.production.productionOrder.services;

import com.app.production.productionOrder.ProductionOrderItem;
import com.app.production.productionOrder.dto.ProductionOrderItemRequest;

import com.app.production.common.BadRequestException;
import com.app.production.common.NotFoundException;
import com.app.production.customer.CustomerRepository;
import com.app.production.notification.services.NotifyRoles;
import com.app.production.productionOrder.ProductionOrder;
import com.app.production.productionOrder.ProductionOrderRepository;
import com.app.production.productionOrder.dto.ProductionOrderRequestDTO;
import com.app.production.product.ProductRepository;
import com.app.production.staff.enums.StaffRole;
import java.math.BigDecimal;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CreateProductionOrder {
    private final ProductionOrderRepository repository;
    private final CustomerRepository customers;
    private final ProductRepository products;
    private final NotifyRoles notifyRoles;

    @Transactional
    public ProductionOrder create(ProductionOrderRequestDTO request) {
        return create(request, false);
    }

    @Transactional
    public ProductionOrder create(ProductionOrderRequestDTO request, boolean mdCustomer) {
        ProductionOrder order = new ProductionOrder();
        order.setCustomer(customers.findById(request.customerId())
            .orElseThrow(() -> new NotFoundException("Customer not found")));
        order.setDeliveryAddress(request.deliveryAddress());

        if (request.items().size() != 1) {
            throw new BadRequestException("An order takes one product");
        }
        ProductionOrderItemRequest line = request.items().get(0);
        var product = products.findById(line.productId())
            .orElseThrow(() -> new NotFoundException("Product not found: " + line.productId()));
        ProductionOrderItem item = new ProductionOrderItem();
        item.setProduct(product);
        item.setQuantity(line.quantity());
        item.setPricePerUnit(line.pricePerUnit() != null ? line.pricePerUnit() : product.getPrice());
        order.addItem(item);
        order.recalculateTotal();

        BigDecimal total = order.getTotal();
        if (request.amountPaid().compareTo(total) > 0) {
            throw new BadRequestException("Amount paid cannot exceed total");
        }
        if (mdCustomer) {
            order.setMdCustomer(true);
            // Any later part payment is accepted too, without the 70% minimum.
            order.setLowDepositApproved(true);
        }
        // Only the MD's own customer may pay less, whoever is entering the order.
        if (!mdCustomer && request.amountPaid().signum() > 0) FirstPaymentRule.require(order, request.amountPaid());
        order.setAmountPaid(request.amountPaid());
        order.refreshPaymentStatus();

        ProductionOrder saved = repository.save(order);
        notifyRoles.send(
            new StaffRole[] {StaffRole.OPERATIONS, StaffRole.PRODUCTION_MANAGER, StaffRole.ACCOUNTANT},
            "New production order",
            "A new production order has been created for "
                + saved.getCustomer().getFullName() + ".",
            "PRODUCTION_ORDER",
            saved.getId()
        );
        return saved;
    }
}
