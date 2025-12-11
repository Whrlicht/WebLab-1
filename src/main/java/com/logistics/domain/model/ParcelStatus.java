package com.logistics.domain.model;

/**
 * 包裹状态枚举
 */
public enum ParcelStatus {
    CREATED("Created"),
    RECEIVED("Received"),
    SORTED("Sorted"),
    IN_TRANSIT("In Transit"),
    ARRIVED("Arrived"),
    OUT_FOR_DELIVERY("Out for Delivery"),
    DELIVERED("Delivered"),
    SIGNED("Signed"),
    EXCEPTION("Exception"),
    RETURNED("Returned");

    private final String description;

    ParcelStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}

