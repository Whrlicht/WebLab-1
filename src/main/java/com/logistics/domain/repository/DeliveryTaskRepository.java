package com.logistics.domain.repository;

import com.logistics.domain.model.DeliveryTask;
import com.logistics.domain.model.Parcel;

import java.util.List;
import java.util.Optional;

/**
 * 派送任务仓库接口
 */
public interface DeliveryTaskRepository {
    /**
     * 保存派送任务
     */
    void save(DeliveryTask task);
    
    /**
     * 根据任务ID查找派送任务
     */
    Optional<DeliveryTask> findById(String taskId);
    
    /**
     * 查找包含指定包裹的派送任务
     */
    Optional<DeliveryTask> findByParcel(Parcel parcel);
    
    /**
     * 查找所有派送任务
     */
    List<DeliveryTask> findAll();
    
    /**
     * 根据派送员ID查找派送任务
     */
    List<DeliveryTask> findByDeliveryPersonId(String deliveryPersonId);
}

