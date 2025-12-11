package com.logistics.domain.model;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * 追踪记录值对象
 */
public class TrackingRecord {
    private final LocalDateTime timestamp;
    private final ParcelStatus status;
    private final String location;
    private final String description;
    private final String operator;

    public TrackingRecord(LocalDateTime timestamp, ParcelStatus status, 
                         String location, String description, String operator) {
        this.timestamp = timestamp;
        this.status = status;
        this.location = location;
        this.description = description;
        this.operator = operator;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public ParcelStatus getStatus() {
        return status;
    }

    public String getLocation() {
        return location;
    }

    public String getDescription() {
        return description;
    }

    public String getOperator() {
        return operator;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        TrackingRecord that = (TrackingRecord) o;
        return Objects.equals(timestamp, that.timestamp) &&
               status == that.status &&
               Objects.equals(location, that.location) &&
               Objects.equals(description, that.description) &&
               Objects.equals(operator, that.operator);
    }

    @Override
    public int hashCode() {
        return Objects.hash(timestamp, status, location, description, operator);
    }

    @Override
    public String toString() {
        return String.format("[%s] %s - %s (%s)", 
            timestamp, status.getDescription(), location, description);
    }
}

