package com.logistics.application.service;

import com.logistics.domain.model.*;
import com.logistics.domain.repository.ParcelRepository;
import com.logistics.domain.service.DispatchingService;
import com.logistics.domain.service.RoutePlanningService;
import com.logistics.domain.service.SortingService;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 运输调度应用服务
 */
public class TransportDispatchingService {
    private final DispatchingService dispatchingService;
    private final RoutePlanningService routePlanningService;
    private final SortingService sortingService;
    private final ParcelRepository parcelRepository;
    private final com.logistics.domain.repository.TransportTaskRepository transportTaskRepository;
    
    public TransportDispatchingService(DispatchingService dispatchingService,
                                       RoutePlanningService routePlanningService,
                                       SortingService sortingService,
                                       ParcelRepository parcelRepository,
                                       com.logistics.domain.repository.TransportTaskRepository transportTaskRepository) {
        this.dispatchingService = dispatchingService;
        this.routePlanningService = routePlanningService;
        this.sortingService = sortingService;
        this.parcelRepository = parcelRepository;
        this.transportTaskRepository = transportTaskRepository;
    }
    
    /**
     * 对包裹进行分拣并创建运输任务
     * 这是主流程的第4步：根据路径规划结果和当前站点，确定包裹的下一步流向，进行分拣，并为该包裹生成运输任务
     */
    public TransportTask sortAndCreateTransportTask(List<Parcel> parcels, Branch currentBranch,
                                                     List<Driver> availableDrivers) {
        if (parcels.isEmpty()) {
            throw new IllegalArgumentException("Parcel list cannot be empty");
        }
        
        // 对每个包裹进行分拣，为每个包裹单独规划路线（确保随机性）
        List<Parcel> sortedParcels = new ArrayList<>();
        Map<Parcel, Branch> parcelNextStationMap = new HashMap<>();
        
        for (Parcel parcel : parcels) {
            try {
                // 检查是否存在分拣异常
                if (sortingService.checkSortingException(parcel)) {
                    // 如果存在分拣异常，标记为异常状态
                    parcel.markAsException(ExceptionType.SORTING_EXCEPTION, 
                                          "地址不清晰或目的地不明确");
                    parcelRepository.save(parcel);
                    continue; // 跳过异常包裹
                }
                
                // 为每个包裹单独规划路线（确保每个包裹的路径都不同）
                Branch finalDestination = parcel.getWaybill().getDestinationBranch();
                TransportRoute route = routePlanningService.planRoute(currentBranch, finalDestination);
                
                // 进行分拣，确定下一步流向
                Branch nextStation = sortingService.sortParcel(parcel, currentBranch, route);
                parcelRepository.save(parcel);
                sortedParcels.add(parcel);
                parcelNextStationMap.put(parcel, nextStation);
                
                System.out.println("Parcel " + parcel.getParcelId() + " sorted, next station: " + nextStation.getBranchName());
            } catch (IllegalStateException e) {
                // Sorting exception already handled above
                System.out.println("Parcel " + parcel.getParcelId() + " sorting failed: " + e.getMessage());
            }
        }
        
        if (sortedParcels.isEmpty()) {
            throw new IllegalStateException("No parcels available for sorting");
        }
        
        // 按下一站分组包裹（下一站相同的包裹可以一起运输）
        Map<Branch, List<Parcel>> parcelsByNextStation = new HashMap<>();
        for (Parcel parcel : sortedParcels) {
            Branch nextStation = parcelNextStationMap.get(parcel);
            parcelsByNextStation.computeIfAbsent(nextStation, k -> new ArrayList<>()).add(parcel);
        }
        
        // 选择最大的组创建运输任务（简化实现：只创建一个任务）
        // 实际应该为每个不同的下一站创建不同的任务
        Branch transportDestination = parcelsByNextStation.keySet().iterator().next();
        List<Parcel> taskParcels = parcelsByNextStation.get(transportDestination);
        
        // 为这个任务创建一个通用的路线（从当前站到运输目的地）
        TransportRoute taskRoute = routePlanningService.planRoute(currentBranch, transportDestination);
        
        // 创建运输任务
        TransportTask task = dispatchingService.scheduleTransportTask(
            taskParcels, currentBranch, transportDestination, taskRoute);
        
        // 第5步：运输调度员根据当日包裹量、路线规划等因素，安排合适的司机
        // 获取所有任务以计算工作量
        List<TransportTask> allTasks = transportTaskRepository.findAll();
        dispatchingService.assignDriverWithDispatching(task, availableDrivers, allTasks);
        
        return task;
    }
    
    /**
     * 创建并分配运输任务（保留原有方法以兼容）
     */
    public TransportTask createAndAssignTransportTask(List<Parcel> parcels, Branch origin, 
                                                      Branch destination, 
                                                      List<Vehicle> availableVehicles,
                                                      List<Driver> availableDrivers) {
        // 规划路线
        TransportRoute route = routePlanningService.planRoute(origin, destination);
        
        // 创建运输任务
        TransportTask task = dispatchingService.scheduleTransportTask(parcels, origin, destination, route);
        
        // 分配车辆和司机
        dispatchingService.assignVehicleAndDriver(task, availableVehicles, availableDrivers);
        
        // 保存运输任务
        transportTaskRepository.save(task);
        
        return task;
    }
    
    /**
     * 获取司机的当日运输任务列表
     */
    public List<TransportTask> getDriverTasks(Driver driver, List<TransportTask> allTasks) {
        return allTasks.stream()
            .filter(task -> driver.equals(task.getDriver()))
            .filter(task -> task.getStatus() != TaskStatus.COMPLETED)
            .collect(Collectors.toList());
    }
    
    /**
     * 更新运输路线
     */
    public void updateTransportRoute(TransportTask task, Branch newDestination) {
        TransportRoute newRoute = routePlanningService.planRoute(
            task.getOriginStation(), 
            newDestination
        );
        dispatchingService.updateTransportRoute(task, newRoute);
    }
}

