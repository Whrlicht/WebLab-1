package com.logistics.domain.service;

import com.logistics.domain.model.*;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 包裹追踪服务
 */
public class ParcelTrackingService {
    
    /**
     * 根据运单号查询包裹当前状态
     */
    public ParcelStatus getParcelStatus(Parcel parcel) {
        return parcel.getCurrentStatus();
    }
    
    /**
     * 获取包裹的完整追踪历史
     */
    public List<TrackingRecord> getTrackingHistory(Parcel parcel) {
        return parcel.getTrackingHistory();
    }
    
    /**
     * 获取包裹当前位置
     */
    public Branch getCurrentLocation(Parcel parcel) {
        return parcel.getCurrentLocation();
    }
    
    /**
     * 获取包裹下一站
     */
    public Branch getNextStation(Parcel parcel, TransportRoute route) {
        if (route == null) {
            return null;
        }
        return route.getNextStation(parcel.getCurrentLocation());
    }
    
    /**
     * 获取预计到达时间
     */
    public LocalDateTime getEstimatedArrivalTime(Parcel parcel, TransportTask transportTask) {
        if (transportTask == null) {
            return null;
        }
        return transportTask.getScheduledArrivalTime();
    }
    
    /**
     * 获取包裹追踪信息（综合查询）
     */
    public ParcelTrackingInfo getTrackingInfo(Parcel parcel, TransportRoute route, TransportTask transportTask) {
        return new ParcelTrackingInfo(
            parcel.getCurrentStatus(),
            parcel.getTrackingHistory(),
            parcel.getCurrentLocation(),
            route != null ? route.getNextStation(parcel.getCurrentLocation()) : null,
            transportTask != null ? transportTask.getScheduledArrivalTime() : null
        );
    }
    
    /**
     * 包裹追踪信息值对象
     */
    public static class ParcelTrackingInfo {
        private final ParcelStatus currentStatus;
        private final List<TrackingRecord> trackingHistory;
        private final Branch currentLocation;
        private final Branch nextStation;
        private final LocalDateTime estimatedArrivalTime;
        
        public ParcelTrackingInfo(ParcelStatus currentStatus, List<TrackingRecord> trackingHistory,
                                  Branch currentLocation, Branch nextStation, LocalDateTime estimatedArrivalTime) {
            this.currentStatus = currentStatus;
            this.trackingHistory = trackingHistory;
            this.currentLocation = currentLocation;
            this.nextStation = nextStation;
            this.estimatedArrivalTime = estimatedArrivalTime;
        }
        
        public ParcelStatus getCurrentStatus() {
            return currentStatus;
        }
        
        public List<TrackingRecord> getTrackingHistory() {
            return trackingHistory;
        }
        
        public Branch getCurrentLocation() {
            return currentLocation;
        }
        
        public Branch getNextStation() {
            return nextStation;
        }
        
        public LocalDateTime getEstimatedArrivalTime() {
            return estimatedArrivalTime;
        }
    }
}

