package com.logistics.domain.model;

/**
 * 网点类型枚举
 */
public enum BranchType {
    ORIGIN_BRANCH("Origin Branch"),
    DESTINATION_BRANCH("Destination Branch"),
    TRANSFER_STATION("Transfer Station");

    private final String description;

    BranchType(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}

