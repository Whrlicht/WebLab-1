package com.logistics.domain.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * 司机实体
 */
public class Driver {
    private final String driverId;
    private final String name;
    private final String phone;
    private final String licenseNumber;
    private DriverStatus status;
    private final List<String> currentTaskIds;

    public enum DriverStatus {
        AVAILABLE("Available"),
        IN_TRANSIT("In Transit"),
        REST("Rest");

        private final String description;

        DriverStatus(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    public Driver(String driverId, String name, String phone, String licenseNumber) {
        this.driverId = driverId;
        this.name = name;
        this.phone = phone;
        this.licenseNumber = licenseNumber;
        this.status = DriverStatus.AVAILABLE;
        this.currentTaskIds = new ArrayList<>();
    }

    public String getDriverId() {
        return driverId;
    }

    public String getName() {
        return name;
    }

    public String getPhone() {
        return phone;
    }

    public String getLicenseNumber() {
        return licenseNumber;
    }

    public DriverStatus getStatus() {
        return status;
    }

    public List<String> getCurrentTaskIds() {
        return new ArrayList<>(currentTaskIds);
    }

    public void acceptTask(String taskId) {
        currentTaskIds.add(taskId);
        status = DriverStatus.IN_TRANSIT;
    }

    public void completeTask(String taskId) {
        currentTaskIds.remove(taskId);
        if (currentTaskIds.isEmpty()) {
            status = DriverStatus.AVAILABLE;
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Driver driver = (Driver) o;
        return Objects.equals(driverId, driver.driverId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(driverId);
    }

    @Override
    public String toString() {
        return name + " (" + phone + ")";
    }
}

