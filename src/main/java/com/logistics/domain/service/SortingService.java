package com.logistics.domain.service;

import com.logistics.domain.model.Branch;
import com.logistics.domain.model.Parcel;
import com.logistics.domain.model.ParcelStatus;
import com.logistics.domain.model.TransportRoute;
import java.util.List;

/**
 * 分拣服务
 */
public class SortingService {
    
    /**
     * 根据路径规划结果和当前站点，确定包裹的下一步流向
     */
    public Branch sortParcel(Parcel parcel, Branch currentBranch, TransportRoute route) {
        // 检查是否存在分拣异常
        if (checkSortingException(parcel)) {
            throw new IllegalStateException("Parcel has sorting exception, cannot sort");
        }
        
        Branch nextStation;
        
        // 如果当前站点是起始站点
        if (currentBranch.equals(route.getOrigin())) {
            // 如果有中转站，返回第一个中转站；否则返回目的站点
            List<Branch> intermediateStations = route.getIntermediateStations();
            if (!intermediateStations.isEmpty()) {
                nextStation = intermediateStations.get(0);
            } else {
                nextStation = route.getDestination();
            }
        } else {
            // 如果当前站点是中转站
            nextStation = route.getNextStation(currentBranch);
            if (nextStation == null) {
                // 如果当前站点是目的站点
                nextStation = route.getDestination();
            }
        }
        
        // 分拣完成后，更新包裹状态为已分拣
        parcel.updateStatus(ParcelStatus.SORTED, currentBranch, "Parcel sorted, next station: " + nextStation.getBranchName());
        
        return nextStation;
    }
    
    /**
     * 检查包裹是否存在分拣异常
     */
    public boolean checkSortingException(Parcel parcel) {
        // 检查地址是否清晰
        if (parcel.getWaybill().getReceiver().getAddress().getDetailAddress() == null ||
            parcel.getWaybill().getReceiver().getAddress().getDetailAddress().trim().isEmpty()) {
            return true;
        }
        
        // 检查目的地是否明确
        if (parcel.getWaybill().getDestinationBranch() == null) {
            return true;
        }
        
        // 这里可以添加更多检查逻辑，比如标签是否损坏等
        // 由于是简化实现，这里只检查基本信息
        
        return false;
    }
}

