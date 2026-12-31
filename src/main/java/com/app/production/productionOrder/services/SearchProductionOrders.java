package com.app.production.productionOrder.services;

import com.app.production.productionOrder.ProductionOrderItem;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Order;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import java.util.function.Function;

import com.app.production.common.Paging;
import com.app.production.productionOrder.ProductionOrder;
import com.app.production.productionOrder.ProductionOrderRepository;
import com.app.production.productionOrder.dto.ProductionOrderSearchCriteria;
import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SearchProductionOrders {
    private final ProductionOrderRepository repository;

    public Page<ProductionOrder> search(ProductionOrderSearchCriteria criteria) {
        Pageable pageable = Paging.pageable(criteria, Set.of("id", "paymentStatus", "amountPaid", "total"));
        Sort sort = pageable.getSort();
        boolean pinned = criteria.isAwaitingWorkOrderFirst();
        return repository.findAll((root, query, builder) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (criteria.getSearch() != null && !criteria.getSearch().isBlank()) {
                String search = Paging.like(criteria.getSearch());
                predicates.add(builder.or(
                    builder.like(builder.lower(root.get("deliveryAddress")), search),
                    builder.like(builder.lower(root.get("customer").get("fullName")), search),
                    hasItem(root, query, builder, item -> builder.or(
                        builder.like(builder.lower(item.get("product").get("productName")), search)
                    ))
                ));
            }
            if (criteria.getDeliveryStatus() != null) {
                predicates.add(builder.equal(root.get("deliveryStatus"), criteria.getDeliveryStatus()));
            }
            if (criteria.getOrderStatus() != null) {
                predicates.add(builder.equal(root.get("orderStatus"), criteria.getOrderStatus()));
            }
            if (criteria.getPaymentStatus() != null) {
                predicates.add(builder.equal(root.get("paymentStatus"), criteria.getPaymentStatus()));
            }
            if (criteria.isExcludeRejected()) {
                predicates.add(builder.notEqual(root.get("orderStatus"),
                    com.app.production.productionOrder.enums.OrderStatus.REJECTED));
            }
            if (criteria.getPaidFrom() != null || criteria.getPaidTo() != null) {
                Subquery<Long> paid = query.subquery(Long.class);
                var payment = paid.from(com.app.production.payment.Payment.class);
                List<Predicate> match = new ArrayList<>();
                match.add(builder.equal(payment.get("orderId"), root.get("id")));
                match.add(builder.notEqual(payment.get("type"), com.app.production.payment.PaymentType.DISBURSEMENT));
                match.add(builder.or(builder.isNull(payment.get("outgoing")),
                    builder.isFalse(payment.<Boolean>get("outgoing"))));
                if (criteria.getPaidFrom() != null) {
                    match.add(builder.greaterThanOrEqualTo(payment.<java.time.LocalDateTime>get("createdAt"),
                        criteria.getPaidFrom().atStartOfDay()));
                }
                if (criteria.getPaidTo() != null) {
                    match.add(builder.lessThan(payment.<java.time.LocalDateTime>get("createdAt"),
                        criteria.getPaidTo().plusDays(1).atStartOfDay()));
                }
                paid.select(payment.get("id")).where(match.toArray(Predicate[]::new));
                predicates.add(builder.exists(paid));
            }
            if (criteria.getProductId() != null) {
                predicates.add(hasItem(root, query, builder, item -> builder.equal(
                    item.get("product").get("id"), criteria.getProductId())));
            }
            if (criteria.getCustomerId() != null) {
                predicates.add(builder.equal(root.get("customer").get("id"), criteria.getCustomerId()));
            }
            if (criteria.getExactTotal() != null) {
                predicates.add(builder.equal(root.get("total"), criteria.getExactTotal()));
            }
            if (criteria.getMinTotal() != null) {
                predicates.add(builder.greaterThanOrEqualTo(root.get("total"), criteria.getMinTotal()));
            }
            if (criteria.getMaxTotal() != null) {
                predicates.add(builder.lessThanOrEqualTo(root.get("total"), criteria.getMaxTotal()));
            }
            if (criteria.getExactPricePerUnit() != null || criteria.getMinPricePerUnit() != null
                || criteria.getMaxPricePerUnit() != null) {
                // All price conditions must match the same line item.
                predicates.add(hasItem(root, query, builder, item -> {
                    List<Predicate> price = new ArrayList<>();
                    if (criteria.getExactPricePerUnit() != null) {
                        price.add(builder.equal(item.get("pricePerUnit"), criteria.getExactPricePerUnit()));
                    }
                    if (criteria.getMinPricePerUnit() != null) {
                        price.add(builder.greaterThanOrEqualTo(item.get("pricePerUnit"), criteria.getMinPricePerUnit()));
                    }
                    if (criteria.getMaxPricePerUnit() != null) {
                        price.add(builder.lessThanOrEqualTo(item.get("pricePerUnit"), criteria.getMaxPricePerUnit()));
                    }
                    return builder.and(price.toArray(Predicate[]::new));
                }));
            }
            // The count query must not be ordered.
            if (pinned && query.getResultType() != Long.class && query.getResultType() != long.class) {
                List<Order> order = new ArrayList<>();
                order.add(builder.asc(builder.selectCase()
                    .when(builder.equal(root.get("orderStatus"),
                        com.app.production.productionOrder.enums.OrderStatus.PAYMENT_ACCEPTED), 0)
                    .otherwise(1)));
                sort.forEach(s -> order.add(s.isAscending()
                    ? builder.asc(root.get(s.getProperty()))
                    : builder.desc(root.get(s.getProperty()))));
                query.orderBy(order);
            }
            return builder.and(predicates.toArray(Predicate[]::new));
            // A sort on the page request would replace the order set above.
        }, pinned ? PageRequest.of(pageable.getPageNumber(), pageable.getPageSize()) : pageable);
    }

    /** EXISTS subquery: an order with several matching items is still returned once. */
    private Predicate hasItem(Root<ProductionOrder> order, CriteriaQuery<?> query, CriteriaBuilder builder,
                              Function<Root<ProductionOrderItem>, Predicate> condition) {
        Subquery<Long> subquery = query.subquery(Long.class);
        Root<ProductionOrderItem> item = subquery.from(ProductionOrderItem.class);
        subquery.select(item.get("id")).where(
            builder.equal(item.get("productionOrder"), order),
            condition.apply(item));
        return builder.exists(subquery);
    }
}
