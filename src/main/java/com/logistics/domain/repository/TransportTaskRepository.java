package com.logistics.domain.repository;

import com.logistics.domain.model.Parcel;
import com.logistics.domain.model.TransportTask;

import java.util.List;
import java.util.Optional;

/**
 * 运输任务仓库接口
 */
public interface TransportTaskRepository {
    /**
     * 保存运输任务
     */
    void save(TransportTask task);
    
    /**
     * 根据任务ID查找运输任务
     */
    Optional<TransportTask> findById(String taskId);
    
    /**
     * 查找包含指定包裹的运输任务
     */
    Optional<TransportTask> findByParcel(Parcel parcel);
    
    /**
     * 查找所有运输任务
     */
    List<TransportTask> findAll();
    
    /**
     * 根据司机ID查找运输任务
     */
    List<TransportTask> findByDriverId(String driverId);
}

