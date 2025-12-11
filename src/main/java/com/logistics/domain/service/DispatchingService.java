package com.logistics.domain.service;

import com.logistics.domain.model.*;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 调度服务
 */
public class DispatchingService {
    
    /**
     * 调度运输任务
     */
    public TransportTask scheduleTransportTask(List<Parcel> parcels, Branch origin, 
                                               Branch destination, TransportRoute route) {
        String taskId = "TT" + System.currentTimeMillis();
        TransportTask task = new TransportTask(taskId, route, origin, destination);
        task.loadParcels(parcels);
        return task;
    }
    
    /**
     * 为运输任务分配车辆和司机（保留原有方法以兼容）
     */
    public void assignVehicleAndDriver(TransportTask task, List<Vehicle> availableVehicles, 
                                       List<Driver> availableDrivers) {
        // 只分配司机，不需要车辆
        assignDriver(task, availableDrivers);
    }
    
    /**
     * 为运输任务分配司机（简化版本，不需要车辆）
     */
    public void assignDriver(TransportTask task, List<Driver> availableDrivers) {
        // Select available driver
        Driver selectedDriver = availableDrivers.stream()
            .filter(d -> d.getStatus() == Driver.DriverStatus.AVAILABLE)
            .findFirst()
            .orElseThrow(() -> new IllegalStateException("No available driver"));
        
        // 只分配司机，vehicle设为null
        task.assignDriver(selectedDriver, LocalDateTime.now().plusHours(1));
    }
    
    /**
     * 根据当日包裹量、路线规划等因素，智能分配司机（第5步：运输调度）
     * 考虑因素：
     * 1. 当日包裹量（workload）：选择当前任务数最少的driver（负载均衡）
     * 2. 路线规划：确保driver负责的路线匹配
     * 3. 包裹数量：考虑任务中的包裹数量，优先分配给负载较轻的driver
     */
    public void assignDriverWithDispatching(TransportTask task, List<Driver> availableDrivers, 
                                            List<TransportTask> allTasks) {
        if (availableDrivers.isEmpty()) {
            throw new IllegalStateException("No available driver");
        }
        
        // 计算每个driver的当前工作量（当日任务数和包裹数）
        Map<Driver, Integer> driverWorkload = new HashMap<>();
        Map<Driver, Long> driverParcelCount = new HashMap<>();
        for (Driver driver : availableDrivers) {
            long currentTaskCount = allTasks.stream()
                .filter(t -> t.getDriver() != null && t.getDriver().equals(driver))
                .filter(t -> t.getStatus() != TaskStatus.COMPLETED)
                .count();
            driverWorkload.put(driver, (int) currentTaskCount);
            
            // 计算当前任务中的包裹总数
            long totalParcels = allTasks.stream()
                .filter(t -> t.getDriver() != null && t.getDriver().equals(driver))
                .filter(t -> t.getStatus() != TaskStatus.COMPLETED)
                .mapToLong(t -> t.getParcels().size())
                .sum();
            driverParcelCount.put(driver, totalParcels);
        }
        
        // 选择策略（第5步：运输调度）：
        // 1. 优先选择当前任务数最少的driver（负载均衡，考虑当日包裹量）
        // 2. 如果任务数相同，选择当前任务中包裹数最少的driver（考虑包裹量）
        // 3. 路线规划已经在getAvailableDrivers中考虑（每个branch对都有固定的driver）
        Driver selectedDriver = availableDrivers.stream()
            .min((d1, d2) -> {
                // 首先比较任务数（当日包裹量）
                int workloadCompare = Integer.compare(
                    driverWorkload.getOrDefault(d1, 0),
                    driverWorkload.getOrDefault(d2, 0)
                );
                if (workloadCompare != 0) {
                    return workloadCompare;
                }
                // 如果任务数相同，比较当前任务中的包裹总数（考虑包裹量）
                long parcels1 = driverParcelCount.getOrDefault(d1, 0L);
                long parcels2 = driverParcelCount.getOrDefault(d2, 0L);
                return Long.compare(parcels1, parcels2);
            })
            .orElseThrow(() -> new IllegalStateException("No available driver"));
        
        // 分配司机
        task.assignDriver(selectedDriver, LocalDateTime.now().plusHours(1));
    }
    
    /**
     * 更新运输任务的路线
     */
    public void updateTransportRoute(TransportTask task, TransportRoute newRoute) {
        task.updateRoute(newRoute);
        // In actual implementation, should notify related driver and branch
        System.out.println("Notified driver " + task.getDriver().getName() + " route updated");
        System.out.println("Notified branch " + task.getDestinationStation().getBranchName() + " route updated");
    }
}

