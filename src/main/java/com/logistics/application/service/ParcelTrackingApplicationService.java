package com.logistics.application.service;

import com.logistics.domain.model.*;
import com.logistics.domain.repository.TransportTaskRepository;
import com.logistics.domain.service.ParcelTrackingService;
import com.logistics.domain.service.ParcelTrackingService.ParcelTrackingInfo;
import com.logistics.domain.service.RoutePlanningService;

import java.util.Optional;

/**
 * 包裹追踪应用服务
 */
public class ParcelTrackingApplicationService {
    private final ParcelManagementService parcelManagementService;
    private final ParcelTrackingService parcelTrackingService;
    private final TransportTaskRepository transportTaskRepository;
    private final RoutePlanningService routePlanningService;
    
    public ParcelTrackingApplicationService(ParcelManagementService parcelManagementService,
                                           ParcelTrackingService parcelTrackingService,
                                           TransportTaskRepository transportTaskRepository,
                                           RoutePlanningService routePlanningService) {
        this.parcelManagementService = parcelManagementService;
        this.parcelTrackingService = parcelTrackingService;
        this.transportTaskRepository = transportTaskRepository;
        this.routePlanningService = routePlanningService;
    }
    
    /**
     * 根据运单号查询包裹追踪信息（自动查询相关路由和任务信息）
     */
    public Optional<ParcelTrackingInfo> trackParcelByWaybillNumber(String waybillNumber) {
        Optional<Parcel> parcelOpt = parcelManagementService.findParcelByWaybillNumber(waybillNumber);
        if (!parcelOpt.isPresent()) {
            return Optional.empty();
        }
        
        Parcel parcel = parcelOpt.get();
        
        // 自动查询运输任务和路由
        TransportTask transportTask = null;
        TransportRoute route = null;
        
        Optional<TransportTask> transportTaskOpt = transportTaskRepository.findByParcel(parcel);
        if (transportTaskOpt.isPresent()) {
            transportTask = transportTaskOpt.get();
            route = transportTask.getRoute();
        } else {
            // 如果没有找到运输任务，根据当前状态和位置规划路线
            Branch currentLocation = parcel.getCurrentLocation();
            Branch destination = parcel.getWaybill().getDestinationBranch();
            if (currentLocation != null && destination != null) {
                route = routePlanningService.planRoute(currentLocation, destination);
            }
        }
        
        ParcelTrackingInfo info = parcelTrackingService.getTrackingInfo(parcel, route, transportTask);
        return Optional.of(info);
    }
    
    /**
     * 根据运单号查询包裹当前状态
     */
    public Optional<ParcelStatus> getParcelStatusByWaybillNumber(String waybillNumber) {
        Optional<Parcel> parcelOpt = parcelManagementService.findParcelByWaybillNumber(waybillNumber);
        return parcelOpt.map(parcel -> parcelTrackingService.getParcelStatus(parcel));
    }
    
    /**
     * 根据运单号查询包裹
     */
    public Optional<Parcel> findParcelByWaybillNumber(String waybillNumber) {
        return parcelManagementService.findParcelByWaybillNumber(waybillNumber);
    }
}

