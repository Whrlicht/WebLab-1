package com.logistics.domain.model;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * 运输路线值对象
 */
public class TransportRoute {
    private final Branch origin;
    private final Branch destination;
    private final List<Branch> intermediateStations;
    private final double estimatedDistance; // 公里
    private final Duration estimatedDuration;
    private final RouteType routeType;

    public enum RouteType {
        DIRECT("Direct"),
        TRANSFER("Transfer");

        private final String description;

        RouteType(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    public TransportRoute(Branch origin, Branch destination, 
                         List<Branch> intermediateStations,
                         double estimatedDistance, Duration estimatedDuration) {
        this.origin = origin;
        this.destination = destination;
        this.intermediateStations = intermediateStations != null ? 
            new ArrayList<>(intermediateStations) : new ArrayList<>();
        this.estimatedDistance = estimatedDistance;
        this.estimatedDuration = estimatedDuration;
        this.routeType = intermediateStations.isEmpty() ? RouteType.DIRECT : RouteType.TRANSFER;
    }

    public Branch getOrigin() {
        return origin;
    }

    public Branch getDestination() {
        return destination;
    }

    public List<Branch> getIntermediateStations() {
        return new ArrayList<>(intermediateStations);
    }

    public double getEstimatedDistance() {
        return estimatedDistance;
    }

    public Duration getEstimatedDuration() {
        return estimatedDuration;
    }

    public RouteType getRouteType() {
        return routeType;
    }

    public Branch getNextStation(Branch currentStation) {
        if (currentStation.equals(origin)) {
            return intermediateStations.isEmpty() ? destination : intermediateStations.get(0);
        }
        int index = intermediateStations.indexOf(currentStation);
        if (index >= 0 && index < intermediateStations.size() - 1) {
            return intermediateStations.get(index + 1);
        }
        if (index == intermediateStations.size() - 1) {
            return destination;
        }
        return null;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        TransportRoute that = (TransportRoute) o;
        return Double.compare(that.estimatedDistance, estimatedDistance) == 0 &&
               Objects.equals(origin, that.origin) &&
               Objects.equals(destination, that.destination) &&
               Objects.equals(intermediateStations, that.intermediateStations);
    }

    @Override
    public int hashCode() {
        return Objects.hash(origin, destination, intermediateStations, estimatedDistance);
    }

    @Override
    public String toString() {
        StringBuilder route = new StringBuilder(origin.getBranchName());
        for (Branch station : intermediateStations) {
            route.append(" -> ").append(station.getBranchName());
        }
        route.append(" -> ").append(destination.getBranchName());
        return route.toString();
    }
}

