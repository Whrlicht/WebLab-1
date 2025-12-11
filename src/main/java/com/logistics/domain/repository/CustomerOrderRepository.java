package com.logistics.domain.repository;

import com.logistics.domain.model.Parcel;

import java.util.List;
import java.util.Optional;

/**
 * 客户订单仓库接口
 */
public interface CustomerOrderRepository {
    /**
     * 保存客户订单关联
     */
    void saveCustomerOrder(String customerId, Parcel parcel);
    
    /**
     * 根据客户ID查找所有订单
     */
    List<Parcel> findOrdersByCustomerId(String customerId);
    
    /**
     * 根据运单号查找订单（用于验证客户所有权）
     */
    Optional<String> findCustomerIdByWaybillNumber(String waybillNumber);
    
    /**
     * 查找所有订单
     */
    List<Parcel> findAllOrders();
}

