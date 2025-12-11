package com.logistics.domain.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * 包裹实体（聚合根）
 */
public class Parcel {
    private final String parcelId;
    private final Waybill waybill;
    private ParcelStatus currentStatus;
    private Branch currentLocation;
    private ExceptionInfo exceptionInfo;
    private final List<TrackingRecord> trackingHistory;

    public Parcel(String parcelId, Waybill waybill, Branch originBranch) {
        this.parcelId = parcelId;
        this.waybill = waybill;
        this.currentStatus = ParcelStatus.CREATED;
        this.currentLocation = originBranch;
        this.trackingHistory = new ArrayList<>();
        this.addTrackingRecord(new TrackingRecord(
            LocalDateTime.now(),
            ParcelStatus.CREATED,
            originBranch.getBranchName(),
            "Parcel created",
            "System"
        ));
    }

    public String getParcelId() {
        return parcelId;
    }

    public Waybill getWaybill() {
        return waybill;
    }

    public ParcelStatus getCurrentStatus() {
        return currentStatus;
    }

    public Branch getCurrentLocation() {
        return currentLocation;
    }

    public ExceptionInfo getExceptionInfo() {
        return exceptionInfo;
    }

    public List<TrackingRecord> getTrackingHistory() {
        return new ArrayList<>(trackingHistory);
    }

    public void updateStatus(ParcelStatus newStatus, Branch location, String description) {
        // 如果当前是异常状态且要更新为非异常状态，检查异常是否已解决
        if (currentStatus == ParcelStatus.EXCEPTION && newStatus != ParcelStatus.EXCEPTION) {
            if (exceptionInfo == null || !exceptionInfo.isResolved()) {
                throw new IllegalStateException("Exception status parcel must resolve exception first");
            }
        }

        this.currentStatus = newStatus;
        this.currentLocation = location;
        this.addTrackingRecord(new TrackingRecord(
            LocalDateTime.now(),
            newStatus,
            location.getBranchName(),
            description,
            "系统"
        ));
    }

    public void addTrackingRecord(TrackingRecord record) {
        trackingHistory.add(record);
    }
    
    /**
     * 更新位置但不改变状态（用于异常处理等特殊情况）
     */
    public void updateLocationOnly(Branch newLocation, String description) {
        this.currentLocation = newLocation;
        this.addTrackingRecord(new TrackingRecord(
            LocalDateTime.now(),
            this.currentStatus, // 保持当前状态
            newLocation.getBranchName(),
            description,
            "System"
        ));
    }

    public void markAsException(ExceptionType exceptionType, String reason) {
        this.currentStatus = ParcelStatus.EXCEPTION;
        this.exceptionInfo = new ExceptionInfo(exceptionType, reason, LocalDateTime.now());
        this.addTrackingRecord(new TrackingRecord(
            LocalDateTime.now(),
            ParcelStatus.EXCEPTION,
            currentLocation.getBranchName(),
            "Exception: " + reason,
            "System"
        ));
    }

    public void resolveException(String resolution) {
        if (exceptionInfo == null) {
            throw new IllegalStateException("Parcel has no exception information");
        }
        if (!isResolved()) {
            exceptionInfo.resolve(resolution, LocalDateTime.now());
            // 异常解决后，根据异常类型和当前状态自动恢复到合适的正常状态
            restoreStatusAfterException();
        }
    }
    
    /**
     * 异常解决后，根据异常类型和包裹当前位置恢复状态
     */
    private void restoreStatusAfterException() {
        if (exceptionInfo == null || !exceptionInfo.isResolved()) {
            return;
        }
        
        ExceptionType exceptionType = exceptionInfo.getExceptionType();
        Branch destination = waybill.getDestinationBranch();
        
        switch (exceptionType) {
            case SORTING_EXCEPTION:
                // 分拣异常解决后，恢复到已分拣状态
                if (currentStatus == ParcelStatus.EXCEPTION) {
                    updateStatus(ParcelStatus.SORTED, currentLocation, 
                               "Sorting exception resolved: " + exceptionInfo.getResolution());
                }
                break;
                
            case TRANSPORT_EXCEPTION:
                // 运输异常解决后，根据是否到达目的地恢复状态
                if (currentLocation != null && destination != null && 
                    currentLocation.equals(destination)) {
                    updateStatus(ParcelStatus.ARRIVED, currentLocation, 
                               "Transport exception resolved: " + exceptionInfo.getResolution());
                } else {
                    updateStatus(ParcelStatus.IN_TRANSIT, currentLocation, 
                               "Transport exception resolved: " + exceptionInfo.getResolution());
                }
                break;
                
            case DELIVERY_EXCEPTION:
                // 派送异常解决后，根据情况恢复状态
                if (currentLocation != null && destination != null && 
                    currentLocation.equals(destination)) {
                    // 如果已在目的网点，恢复到已到达状态，等待重新派送
                    updateStatus(ParcelStatus.ARRIVED, currentLocation, 
                               "Delivery exception resolved: " + exceptionInfo.getResolution() + ", waiting for redelivery");
                } else {
                    // Otherwise restore to out for delivery status
                    updateStatus(ParcelStatus.OUT_FOR_DELIVERY, currentLocation, 
                               "Delivery exception resolved: " + exceptionInfo.getResolution());
                }
                break;
        }
    }
    
    /**
     * 检查异常是否已解决
     */
    public boolean isResolved() {
        return exceptionInfo != null && exceptionInfo.isResolved();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Parcel parcel = (Parcel) o;
        return Objects.equals(parcelId, parcel.parcelId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(parcelId);
    }

    @Override
    public String toString() {
        return "Parcel{" +
                "parcelId='" + parcelId + '\'' +
                ", waybillNumber='" + waybill.getWaybillNumber() + '\'' +
                ", status=" + currentStatus.getDescription() +
                ", location=" + currentLocation.getBranchName() +
                '}';
    }
}

