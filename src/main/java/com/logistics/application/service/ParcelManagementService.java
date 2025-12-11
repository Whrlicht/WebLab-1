package com.logistics.application.service;

import com.logistics.domain.model.*;
import com.logistics.domain.repository.ParcelRepository;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

/**
 * 包裹管理应用服务
 */
public class ParcelManagementService {
    private final ParcelRepository parcelRepository;
    
    public ParcelManagementService(ParcelRepository parcelRepository) {
        this.parcelRepository = parcelRepository;
    }
    
    /**
     * 创建包裹
     */
    public Parcel createParcel(SenderInfo senderInfo, ReceiverInfo receiverInfo, 
                              ParcelInfo parcelInfo, Branch originBranch, Branch destinationBranch) {
        // 生成运单号
        String waybillNumber = Waybill.generateWaybillNumber();
        
        // 创建运单
        Waybill waybill = new Waybill(
            waybillNumber,
            senderInfo,
            receiverInfo,
            parcelInfo,
            LocalDateTime.now(),
            originBranch,
            destinationBranch
        );
        
        // 验证运单信息
        if (!waybill.validate()) {
            throw new IllegalArgumentException("Waybill information incomplete");
        }
        
        // 创建包裹
        String parcelId = "P" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        Parcel parcel = new Parcel(parcelId, waybill, originBranch);
        
        // After parcel creation, update to received status
        parcel.updateStatus(ParcelStatus.RECEIVED, originBranch, "Parcel received");
        
        // 保存包裹到仓库
        parcelRepository.save(parcel);
        
        System.out.println("Parcel created: " + parcelId + ", Waybill Number: " + waybillNumber);
        return parcel;
    }
    
    /**
     * 根据运单号查询包裹
     */
    public Optional<Parcel> findParcelByWaybillNumber(String waybillNumber) {
        return parcelRepository.findByWaybillNumber(waybillNumber);
    }
    
    /**
     * 更新包裹状态
     */
    public void updateParcelStatus(Parcel parcel, ParcelStatus newStatus, Branch location, String description) {
        parcel.updateStatus(newStatus, location, description);
        parcelRepository.save(parcel);
    }
}

