package com.logistics.domain.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * 运输任务实体（聚合根）
 */
public class TransportTask {
    private final String taskId;
    private TransportRoute route;
    private Vehicle vehicle;
    private Driver driver;
    private final List<Parcel> parcels;
    private TaskStatus status;
    private LocalDateTime scheduledDepartureTime;
    private LocalDateTime actualDepartureTime;
    private LocalDateTime scheduledArrivalTime;
    private LocalDateTime actualArrivalTime;
    private final Branch originStation;
    private final Branch destinationStation;
    
    // 异常预设：在任务创建时预设，在任务执行到指定时间点触发
    private ExceptionType exceptionPreset;
    private long exceptionTriggerDelaySeconds; // 任务开始后多少秒触发异常
    private String exceptionReason;

    public TransportTask(String taskId, TransportRoute route, Branch originStation, 
                        Branch destinationStation) {
        this.taskId = taskId;
        this.route = route;
        this.originStation = originStation;
        this.destinationStation = destinationStation;
        this.parcels = new ArrayList<>();
        this.status = TaskStatus.PENDING;
    }

    public String getTaskId() {
        return taskId;
    }

    public TransportRoute getRoute() {
        return route;
    }

    public Vehicle getVehicle() {
        return vehicle;
    }

    public Driver getDriver() {
        return driver;
    }

    public List<Parcel> getParcels() {
        return new ArrayList<>(parcels);
    }

    public TaskStatus getStatus() {
        return status;
    }

    public LocalDateTime getScheduledDepartureTime() {
        return scheduledDepartureTime;
    }

    public LocalDateTime getActualDepartureTime() {
        return actualDepartureTime;
    }

    public LocalDateTime getScheduledArrivalTime() {
        return scheduledArrivalTime;
    }

    public LocalDateTime getActualArrivalTime() {
        return actualArrivalTime;
    }

    public Branch getOriginStation() {
        return originStation;
    }

    public Branch getDestinationStation() {
        return destinationStation;
    }

    public void loadParcels(List<Parcel> parcelsToLoad) {
        if (status != TaskStatus.PENDING) {
            throw new IllegalStateException("Can only load parcels for pending tasks");
        }
        parcels.addAll(parcelsToLoad);
    }

    public void assignVehicleAndDriver(Vehicle vehicle, Driver driver, LocalDateTime scheduledDepartureTime) {
        if (vehicle.getStatus() != Vehicle.VehicleStatus.AVAILABLE) {
            throw new IllegalStateException("Vehicle not available");
        }
        if (driver.getStatus() != Driver.DriverStatus.AVAILABLE) {
            throw new IllegalStateException("Driver not available");
        }

        // 计算总重量和总体积
        double totalWeight = parcels.stream()
            .mapToDouble(p -> p.getWaybill().getParcelInfo().getWeight())
            .sum();
        
        double totalVolume = parcels.stream()
            .mapToDouble(p -> p.getWaybill().getParcelInfo().getVolume() / 1000000.0) // 将立方厘米转换为立方米
            .sum();
        
        // 同时检查重量和体积容量
        if (!vehicle.checkCapacity(totalWeight, totalVolume)) {
            StringBuilder errorMsg = new StringBuilder("Vehicle capacity insufficient: ");
            boolean hasError = false;
            
            if (totalWeight > vehicle.getCapacity()) {
                errorMsg.append("Weight capacity insufficient (need ").append(totalWeight).append("t, available ").append(vehicle.getCapacity()).append("t)");
                hasError = true;
            }
            
            if (totalVolume > vehicle.getVolumeCapacity()) {
                if (hasError) {
                    errorMsg.append("; ");
                }
                errorMsg.append("Volume capacity insufficient (need ").append(totalVolume).append("m³, available ").append(vehicle.getVolumeCapacity()).append("m³)");
            }
            
            throw new IllegalStateException(errorMsg.toString());
        }

        this.vehicle = vehicle;
        this.driver = driver;
        this.scheduledDepartureTime = scheduledDepartureTime;
        this.scheduledArrivalTime = scheduledDepartureTime.plus(route.getEstimatedDuration());
        
        vehicle.updateStatus(Vehicle.VehicleStatus.IN_TRANSIT);
        driver.acceptTask(taskId);
    }
    
    /**
     * 只分配司机（简化版本，不需要车辆）
     */
    public void assignDriver(Driver driver, LocalDateTime scheduledDepartureTime) {
        if (driver.getStatus() != Driver.DriverStatus.AVAILABLE) {
            throw new IllegalStateException("Driver not available");
        }

        this.vehicle = null; // 不需要车辆
        this.driver = driver;
        this.scheduledDepartureTime = scheduledDepartureTime;
        this.scheduledArrivalTime = scheduledDepartureTime.plus(route.getEstimatedDuration());
        
        driver.acceptTask(taskId);
    }

    public void startTransport() {
        if (status != TaskStatus.PENDING) {
            throw new IllegalStateException("Can only start pending tasks");
        }
        if (driver == null) {
            throw new IllegalStateException("Must assign driver before starting");
        }
        
        this.status = TaskStatus.IN_PROGRESS;
        this.actualDepartureTime = LocalDateTime.now();
        
        // 更新包裹状态
        for (Parcel parcel : parcels) {
            parcel.updateStatus(ParcelStatus.IN_TRANSIT, originStation, "Transport started");
        }
    }

    public void completeTransport() {
        if (status != TaskStatus.IN_PROGRESS) {
            throw new IllegalStateException("Can only complete in-progress transport tasks");
        }
        
        this.status = TaskStatus.COMPLETED;
        this.actualArrivalTime = LocalDateTime.now();
        
        // 更新司机状态（不需要更新车辆）
        if (driver != null) {
            driver.completeTask(taskId);
        }
        
        // 更新包裹状态
        for (Parcel parcel : parcels) {
            parcel.updateStatus(ParcelStatus.ARRIVED, destinationStation, "Arrived at destination");
        }
    }

    public void updateRoute(TransportRoute newRoute) {
        if (status == TaskStatus.COMPLETED) {
            throw new IllegalStateException("Cannot update route for completed tasks");
        }
        this.route = newRoute;
        if (scheduledDepartureTime != null) {
            this.scheduledArrivalTime = scheduledDepartureTime.plus(newRoute.getEstimatedDuration());
        }
        // Trigger route change event (in actual implementation, event publishing mechanism can be used)
        System.out.println("Transport task " + taskId + " route updated: " + newRoute);
    }
    
    /**
     * 替换车辆（用于车辆故障等情况）
     * 在执行中替换车辆，不需要检查司机状态（因为司机已经在执行任务）
     */
    public void replaceVehicle(Vehicle newVehicle) {
        if (newVehicle == null) {
            throw new IllegalArgumentException("New vehicle cannot be null");
        }
        if (newVehicle.getStatus() != Vehicle.VehicleStatus.AVAILABLE) {
            throw new IllegalStateException("New vehicle not available");
        }
        
        // 释放旧车辆（如果存在）
        if (this.vehicle != null) {
            // 旧车辆已经在handleVehicleBreakdownException中被标记为MAINTENANCE
            // 这里不需要再次修改状态
        }
        
        // 分配新车辆
        this.vehicle = newVehicle;
        newVehicle.updateStatus(Vehicle.VehicleStatus.IN_TRANSIT);
        
        System.out.println("Vehicle replaced for task " + taskId + ": " + newVehicle.getVehicleId());
    }
    
    /**
     * 设置异常预设
     */
    public void setExceptionPreset(ExceptionType exceptionType, long triggerDelaySeconds, String reason) {
        this.exceptionPreset = exceptionType;
        this.exceptionTriggerDelaySeconds = triggerDelaySeconds;
        this.exceptionReason = reason;
    }
    
    /**
     * 获取异常预设信息
     */
    public ExceptionType getExceptionPreset() {
        return exceptionPreset;
    }
    
    public long getExceptionTriggerDelaySeconds() {
        return exceptionTriggerDelaySeconds;
    }
    
    public String getExceptionReason() {
        return exceptionReason;
    }
    
    /**
     * 检查是否有异常预设
     */
    public boolean hasExceptionPreset() {
        return exceptionPreset != null;
    }

    public void cancel() {
        if (status == TaskStatus.COMPLETED) {
            throw new IllegalStateException("Cannot cancel completed tasks");
        }
        this.status = TaskStatus.CANCELLED;
        if (vehicle != null) {
            vehicle.updateStatus(Vehicle.VehicleStatus.AVAILABLE);
        }
        if (driver != null) {
            driver.completeTask(taskId);
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        TransportTask that = (TransportTask) o;
        return Objects.equals(taskId, that.taskId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(taskId);
    }

    @Override
    public String toString() {
        return "TransportTask{" +
                "taskId='" + taskId + '\'' +
                ", route=" + route +
                ", parcels=" + parcels.size() + " items" +
                ", status=" + status.getDescription() +
                '}';
    }
}

