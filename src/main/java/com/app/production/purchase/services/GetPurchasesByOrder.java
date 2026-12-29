package com.app.production.purchase.services;

import com.app.production.purchase.Purchase;
import com.app.production.purchase.PurchaseRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class GetPurchasesByOrder {
    private final PurchaseRepository repository;

    public List<Purchase> get(Long orderId) {
        return repository.findByProductionOrder_IdOrderByIdAsc(orderId);
    }
}
