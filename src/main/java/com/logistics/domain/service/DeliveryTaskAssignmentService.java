package com.logistics.domain.service;

import com.logistics.domain.model.*;
import java.time.Duration;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 派送任务分配服务
 */
public class DeliveryTaskAssignmentService {
    
    /**
     * 将到达目的网点的包裹分配给派送员
     */
    public List<DeliveryTask> assignDeliveryTasks(List<Parcel> parcels, Branch destinationBranch) {
        // 按区域分组包裹（简化实现：按区县分组）
        List<DeliveryTask> tasks = new ArrayList<>();
        
        parcels.stream()
            .collect(Collectors.groupingBy(
                p -> p.getWaybill().getReceiver().getAddress().getDistrict()
            ))
            .forEach((district, districtParcels) -> {
                String taskId = "DT" + System.currentTimeMillis() + district.hashCode();
                DeliveryTask task = new DeliveryTask(taskId, district + " Delivery Task", LocalDate.now());
                task.addParcels(districtParcels);
                
                // 生成派送路线
                DeliveryRoute route = generateDeliveryRoute(districtParcels);
                task.setDeliveryRoute(route);
                
                tasks.add(task);
            });
        
        return tasks;
    }
    
    /**
     * 生成派送路线
     */
    public DeliveryRoute generateDeliveryRoute(List<Parcel> parcels) {
        List<Address> deliveryPoints = parcels.stream()
            .map(p -> p.getWaybill().getReceiver().getAddress())
            .collect(Collectors.toList());
        
        // 简化的距离和时长估算
        double totalDistance = deliveryPoints.size() * 5.0; // 假设每个派送点之间5公里
        Duration estimatedDuration = Duration.ofHours(deliveryPoints.size() / 2); // 假设每小时派送2个包裹
        
        return new DeliveryRoute(deliveryPoints, estimatedDuration, totalDistance);
    }
}

