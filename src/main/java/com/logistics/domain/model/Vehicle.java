package com.logistics.domain.model;

import java.util.Objects;

/**
 * 车辆实体
 */
public class Vehicle {
    private final String vehicleId;
    private final String licensePlate;
    private final String vehicleType;
    private final double capacity; // 载重容量（吨）
    private final double volumeCapacity; // 体积容量（立方米）
    private Branch currentLocation;
    private VehicleStatus status;

    public enum VehicleStatus {
        AVAILABLE("Available"),
        IN_TRANSIT("In Transit"),
        MAINTENANCE("Maintenance");

        private final String description;

        VehicleStatus(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    public Vehicle(String vehicleId, String licensePlate, String vehicleType, 
                  double capacity, double volumeCapacity, Branch currentLocation) {
        this.vehicleId = vehicleId;
        this.licensePlate = licensePlate;
        this.vehicleType = vehicleType;
        this.capacity = capacity;
        this.volumeCapacity = volumeCapacity;
        this.currentLocation = currentLocation;
        this.status = VehicleStatus.AVAILABLE;
    }
    
    /**
     * 兼容旧构造方法，默认体积容量为重量容量的1000倍（假设密度为1吨/立方米）
     */
    public Vehicle(String vehicleId, String licensePlate, String vehicleType, 
                  double capacity, Branch currentLocation) {
        this(vehicleId, licensePlate, vehicleType, capacity, capacity * 1000, currentLocation);
    }

    public String getVehicleId() {
        return vehicleId;
    }

    public String getLicensePlate() {
        return licensePlate;
    }

    public String getVehicleType() {
        return vehicleType;
    }

    public double getCapacity() {
        return capacity;
    }
    
    public double getVolumeCapacity() {
        return volumeCapacity;
    }

    public Branch getCurrentLocation() {
        return currentLocation;
    }

    public VehicleStatus getStatus() {
        return status;
    }

    public boolean checkCapacity(double totalWeight) {
        return totalWeight <= capacity;
    }
    
    /**
     * 检查体积容量
     */
    public boolean checkVolumeCapacity(double totalVolume) {
        return totalVolume <= volumeCapacity;
    }
    
    /**
     * 同时检查重量和体积容量
     */
    public boolean checkCapacity(double totalWeight, double totalVolume) {
        return checkCapacity(totalWeight) && checkVolumeCapacity(totalVolume);
    }

    public void updateLocation(Branch location) {
        this.currentLocation = location;
    }

    public void updateStatus(VehicleStatus status) {
        this.status = status;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Vehicle vehicle = (Vehicle) o;
        return Objects.equals(vehicleId, vehicle.vehicleId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(vehicleId);
    }

    @Override
    public String toString() {
        return licensePlate + " (" + vehicleType + ", " + capacity + "t, " + volumeCapacity + "m3)";
    }
}

