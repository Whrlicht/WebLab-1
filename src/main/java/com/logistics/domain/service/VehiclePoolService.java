package com.logistics.domain.service;

import com.logistics.domain.model.Branch;
import com.logistics.domain.model.Vehicle;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 车辆池管理服务
 * 为每个站点管理可用车辆
 */
public class VehiclePoolService {
    // 站点 -> 车辆列表
    private final Map<Branch, List<Vehicle>> vehiclePools = new HashMap<>();
    
    /**
     * 为站点添加车辆
     */
    public void addVehicleToPool(Branch branch, Vehicle vehicle) {
        vehiclePools.computeIfAbsent(branch, k -> new ArrayList<>()).add(vehicle);
        vehicle.updateLocation(branch);
    }
    
    /**
     * 从站点获取可用车辆
     */
    public List<Vehicle> getAvailableVehicles(Branch branch) {
        List<Vehicle> vehicles = vehiclePools.getOrDefault(branch, new ArrayList<>());
        return vehicles.stream()
            .filter(v -> v.getStatus() == Vehicle.VehicleStatus.AVAILABLE)
            .collect(Collectors.toList());
    }
    
    /**
     * 从站点获取所有车辆（包括不可用的）
     */
    public List<Vehicle> getAllVehicles(Branch branch) {
        return new ArrayList<>(vehiclePools.getOrDefault(branch, new ArrayList<>()));
    }
    
    /**
     * 分配车辆（将车辆状态设为IN_TRANSIT）
     */
    public Vehicle assignVehicle(Branch branch, double requiredWeight, double requiredVolume) {
        List<Vehicle> availableVehicles = getAvailableVehicles(branch);
        
        // 找到满足容量要求的车辆
        Optional<Vehicle> suitableVehicle = availableVehicles.stream()
            .filter(v -> v.checkCapacity(requiredWeight, requiredVolume))
            .findFirst();
        
        if (suitableVehicle.isPresent()) {
            Vehicle vehicle = suitableVehicle.get();
            vehicle.updateStatus(Vehicle.VehicleStatus.IN_TRANSIT);
            return vehicle;
        }
        
        return null;
    }
    
    /**
     * 释放车辆（将车辆状态设为AVAILABLE）
     */
    public void releaseVehicle(Vehicle vehicle) {
        if (vehicle != null) {
            vehicle.updateStatus(Vehicle.VehicleStatus.AVAILABLE);
        }
    }
    
    /**
     * 车辆故障，将车辆状态设为MAINTENANCE
     */
    public void reportVehicleBreakdown(Vehicle vehicle) {
        if (vehicle != null) {
            vehicle.updateStatus(Vehicle.VehicleStatus.MAINTENANCE);
        }
    }
    
    /**
     * 车辆维修完成，将车辆状态设为AVAILABLE
     */
    public void completeVehicleMaintenance(Vehicle vehicle) {
        if (vehicle != null) {
            vehicle.updateStatus(Vehicle.VehicleStatus.AVAILABLE);
        }
    }
    
    /**
     * 更新车辆位置
     */
    public void updateVehicleLocation(Vehicle vehicle, Branch newLocation) {
        if (vehicle != null) {
            vehicle.updateLocation(newLocation);
            // 如果车辆可用，将其添加到新站点的车辆池
            if (vehicle.getStatus() == Vehicle.VehicleStatus.AVAILABLE) {
                addVehicleToPool(newLocation, vehicle);
            }
        }
    }
}

