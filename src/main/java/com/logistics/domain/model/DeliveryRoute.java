package com.logistics.domain.model;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * 派送路线值对象
 */
public class DeliveryRoute {
    private final List<Address> deliveryPoints;
    private final Duration estimatedDuration;
    private final double totalDistance; // 公里

    public DeliveryRoute(List<Address> deliveryPoints, Duration estimatedDuration, double totalDistance) {
        this.deliveryPoints = deliveryPoints != null ? new ArrayList<>(deliveryPoints) : new ArrayList<>();
        this.estimatedDuration = estimatedDuration;
        this.totalDistance = totalDistance;
    }

    public List<Address> getDeliveryPoints() {
        return new ArrayList<>(deliveryPoints);
    }

    public Duration getEstimatedDuration() {
        return estimatedDuration;
    }

    public double getTotalDistance() {
        return totalDistance;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        DeliveryRoute that = (DeliveryRoute) o;
        return Double.compare(that.totalDistance, totalDistance) == 0 &&
               Objects.equals(deliveryPoints, that.deliveryPoints) &&
               Objects.equals(estimatedDuration, that.estimatedDuration);
    }

    @Override
    public int hashCode() {
        return Objects.hash(deliveryPoints, estimatedDuration, totalDistance);
    }

    @Override
    public String toString() {
        return "Delivery Route: " + deliveryPoints.size() + " delivery points, " +
               "Total Distance: " + totalDistance + "km, " +
               "Estimated Duration: " + estimatedDuration.toHours() + " hours";
    }
}

