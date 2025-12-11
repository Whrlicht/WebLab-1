package com.logistics.infrastructure.repository;

import com.logistics.domain.model.DeliveryTask;
import com.logistics.domain.model.Parcel;
import com.logistics.domain.repository.DeliveryTaskRepository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 内存实现的派送任务仓库
 */
public class InMemoryDeliveryTaskRepository implements DeliveryTaskRepository {
    private final Map<String, DeliveryTask> tasksById = new HashMap<>();
    private final Map<String, DeliveryTask> tasksByParcelId = new HashMap<>();
    
    @Override
    public void save(DeliveryTask task) {
        tasksById.put(task.getTaskId(), task);
        // 建立包裹到任务的映射
        for (Parcel parcel : task.getParcels()) {
            tasksByParcelId.put(parcel.getParcelId(), task);
        }
    }
    
    @Override
    public Optional<DeliveryTask> findById(String taskId) {
        return Optional.ofNullable(tasksById.get(taskId));
    }
    
    @Override
    public Optional<DeliveryTask> findByParcel(Parcel parcel) {
        return Optional.ofNullable(tasksByParcelId.get(parcel.getParcelId()));
    }
    
    @Override
    public List<DeliveryTask> findAll() {
        return new ArrayList<>(tasksById.values());
    }
    
    @Override
    public List<DeliveryTask> findByDeliveryPersonId(String deliveryPersonId) {
        List<DeliveryTask> result = new ArrayList<>();
        for (DeliveryTask task : tasksById.values()) {
            if (task.getDeliveryPerson() != null && 
                task.getDeliveryPerson().getDeliveryPersonId().equals(deliveryPersonId)) {
                result.add(task);
            }
        }
        return result;
    }
}

