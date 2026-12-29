package com.app.production.productionOrder.enums;

/** Where an order is in the workflow, in step order. Separate from payment status. */
public enum OrderStatus {
    REJECTED,
    ORDER_RECEIVED,
    PAYMENT_ACCEPTED,
    WORK_ORDER_ISSUED,
    BATCHES_CREATED,
    BOM_PREPARED,
    BOM_SENT_TO_ACCOUNTANT,
    PAYMENT_DISBURSED,
    MATERIALS_PURCHASED,
    PRODUCTION_STARTED,
    PRODUCTION_COMPLETED,
    PRODUCTS_DISPATCHED,
    PRODUCTS_PARTIALLY_DELIVERED,
    PRODUCTS_DELIVERED;

    public boolean isAfter(OrderStatus other) {
        return ordinal() > other.ordinal();
    }
}
