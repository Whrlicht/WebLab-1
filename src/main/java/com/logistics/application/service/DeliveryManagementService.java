package com.logistics.application.service;

import com.logistics.domain.model.*;
import com.logistics.domain.repository.DeliveryTaskRepository;
import com.logistics.domain.service.DeliveryTaskAssignmentService;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 派送管理应用服务
 */
public class DeliveryManagementService {
    private final DeliveryTaskAssignmentService deliveryTaskAssignmentService;
    private final DeliveryTaskRepository deliveryTaskRepository;
    
    public DeliveryManagementService(DeliveryTaskAssignmentService deliveryTaskAssignmentService,
                                     DeliveryTaskRepository deliveryTaskRepository) {
        this.deliveryTaskAssignmentService = deliveryTaskAssignmentService;
        this.deliveryTaskRepository = deliveryTaskRepository;
    }
    
    /**
     * 创建并分配派送任务
     */
    public List<DeliveryTask> createAndAssignDeliveryTasks(List<Parcel> parcels, Branch branch,
                                                           List<DeliveryPerson> availableDeliveryPersons) {
        // 分配派送任务
        List<DeliveryTask> tasks = deliveryTaskAssignmentService.assignDeliveryTasks(parcels, branch);
        
        // 为每个任务分配派送员（简化实现：轮流分配）
        int personIndex = 0;
        for (DeliveryTask task : tasks) {
            if (!availableDeliveryPersons.isEmpty()) {
                DeliveryPerson person = availableDeliveryPersons.get(personIndex % availableDeliveryPersons.size());
                task.assignDeliveryPerson(person);
                personIndex++;
            }
        }
        
        // 保存所有派送任务
        for (DeliveryTask task : tasks) {
            deliveryTaskRepository.save(task);
        }
        
        return tasks;
    }
    
    /**
     * 创建并分配派送任务（根据负载均衡）
     */
    public List<DeliveryTask> createAndAssignDeliveryTasksWithLoadBalancing(List<Parcel> parcels, Branch branch,
                                                                             List<DeliveryPerson> deliveryPersons) {
        // 如果没有派送员，无法创建任务
        if (deliveryPersons.isEmpty()) {
            return new ArrayList<>();
        }
        
        // 分配派送任务
        List<DeliveryTask> tasks = deliveryTaskAssignmentService.assignDeliveryTasks(parcels, branch);
        
        // 为每个任务分配派送员（根据当前任务数，选择负载最轻的）
        for (DeliveryTask task : tasks) {
            // 选择当前任务数最少的派送员
            DeliveryPerson selectedPerson = deliveryPersons.stream()
                .min((dp1, dp2) -> Integer.compare(
                    dp1.getCurrentTaskIds().size(),
                    dp2.getCurrentTaskIds().size()))
                .orElse(deliveryPersons.get(0));
            
            task.assignDeliveryPerson(selectedPerson);
        }
        
        // 保存所有派送任务
        for (DeliveryTask task : tasks) {
            deliveryTaskRepository.save(task);
        }
        
        return tasks;
    }
    
    /**
     * 获取派送员的派送任务队列
     */
    public List<DeliveryTask> getDeliveryPersonTasks(DeliveryPerson deliveryPerson, 
                                                     List<DeliveryTask> allTasks) {
        return allTasks.stream()
            .filter(task -> deliveryPerson.equals(task.getDeliveryPerson()))
            .filter(task -> task.getStatus() != TaskStatus.COMPLETED)
            .collect(Collectors.toList());
    }
    
    /**
     * 完成派送
     */
    public void completeDelivery(DeliveryTask task, Parcel parcel, String signature) {
        task.completeDelivery(parcel, signature);
    }
}

