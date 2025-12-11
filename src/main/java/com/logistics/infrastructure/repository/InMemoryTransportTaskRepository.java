package com.logistics.infrastructure.repository;

import com.logistics.domain.model.Parcel;
import com.logistics.domain.model.TransportTask;
import com.logistics.domain.repository.TransportTaskRepository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 内存实现的运输任务仓库
 */
public class InMemoryTransportTaskRepository implements TransportTaskRepository {
    private final Map<String, TransportTask> tasksById = new HashMap<>();
    private final Map<String, TransportTask> tasksByParcelId = new HashMap<>();
    
    @Override
    public void save(TransportTask task) {
        tasksById.put(task.getTaskId(), task);
        // 建立包裹到任务的映射
        for (Parcel parcel : task.getParcels()) {
            tasksByParcelId.put(parcel.getParcelId(), task);
        }
    }
    
    @Override
    public Optional<TransportTask> findById(String taskId) {
        return Optional.ofNullable(tasksById.get(taskId));
    }
    
    @Override
    public Optional<TransportTask> findByParcel(Parcel parcel) {
        return Optional.ofNullable(tasksByParcelId.get(parcel.getParcelId()));
    }
    
    @Override
    public List<TransportTask> findAll() {
        return new ArrayList<>(tasksById.values());
    }
    
    @Override
    public List<TransportTask> findByDriverId(String driverId) {
        List<TransportTask> result = new ArrayList<>();
        for (TransportTask task : tasksById.values()) {
            if (task.getDriver() != null && task.getDriver().getDriverId().equals(driverId)) {
                result.add(task);
            }
        }
        return result;
    }
}

