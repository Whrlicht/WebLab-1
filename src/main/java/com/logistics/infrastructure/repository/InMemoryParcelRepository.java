package com.logistics.infrastructure.repository;

import com.logistics.domain.model.Parcel;
import com.logistics.domain.repository.ParcelRepository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 内存实现的包裹仓库（用于测试和演示）
 */
public class InMemoryParcelRepository implements ParcelRepository {
    private final Map<String, Parcel> parcelsByWaybillNumber = new HashMap<>();
    
    @Override
    public Optional<Parcel> findByWaybillNumber(String waybillNumber) {
        return Optional.ofNullable(parcelsByWaybillNumber.get(waybillNumber));
    }
    
    @Override
    public void save(Parcel parcel) {
        parcelsByWaybillNumber.put(parcel.getWaybill().getWaybillNumber(), parcel);
    }
    
    @Override
    public List<Parcel> findAll() {
        return new ArrayList<>(parcelsByWaybillNumber.values());
    }
}

