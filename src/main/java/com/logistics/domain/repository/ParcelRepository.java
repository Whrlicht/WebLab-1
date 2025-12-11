package com.logistics.domain.repository;

import com.logistics.domain.model.Parcel;

import java.util.List;
import java.util.Optional;

/**
 * 包裹仓库接口
 */
public interface ParcelRepository {
    /**
     * 根据运单号查找包裹
     */
    Optional<Parcel> findByWaybillNumber(String waybillNumber);
    
    /**
     * 保存包裹
     */
    void save(Parcel parcel);
    
    /**
     * 查找所有包裹
     */
    List<Parcel> findAll();
}

