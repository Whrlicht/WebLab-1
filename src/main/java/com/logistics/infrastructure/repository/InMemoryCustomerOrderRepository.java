package com.logistics.infrastructure.repository;

import com.logistics.domain.model.Parcel;
import com.logistics.domain.repository.CustomerOrderRepository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 内存实现的客户订单仓库
 */
public class InMemoryCustomerOrderRepository implements CustomerOrderRepository {
    // 客户ID -> 订单列表
    private final Map<String, List<Parcel>> customerOrders = new HashMap<>();
    // 运单号 -> 客户ID
    private final Map<String, String> waybillToCustomer = new HashMap<>();
    
    @Override
    public void saveCustomerOrder(String customerId, Parcel parcel) {
        customerOrders.computeIfAbsent(customerId, k -> new ArrayList<>()).add(parcel);
        waybillToCustomer.put(parcel.getWaybill().getWaybillNumber(), customerId);
    }
    
    @Override
    public List<Parcel> findOrdersByCustomerId(String customerId) {
        return new ArrayList<>(customerOrders.getOrDefault(customerId, new ArrayList<>()));
    }
    
    @Override
    public Optional<String> findCustomerIdByWaybillNumber(String waybillNumber) {
        return Optional.ofNullable(waybillToCustomer.get(waybillNumber));
    }
    
    @Override
    public List<Parcel> findAllOrders() {
        List<Parcel> allOrders = new ArrayList<>();
        customerOrders.values().forEach(allOrders::addAll);
        return allOrders;
    }
}

