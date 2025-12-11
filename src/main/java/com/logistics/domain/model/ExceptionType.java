package com.logistics.domain.model;

/**
 * 异常类型枚举
 */
public enum ExceptionType {
    SORTING_EXCEPTION("Sorting Exception"),
    TRANSPORT_EXCEPTION("Transport Exception"),
    DELIVERY_EXCEPTION("Delivery Exception");

    private final String description;

    ExceptionType(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}

