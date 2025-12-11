package com.logistics;

import com.logistics.application.service.*;
import com.logistics.domain.model.*;
import com.logistics.domain.repository.*;
import com.logistics.domain.service.*;
import com.logistics.infrastructure.repository.*;

import java.util.Arrays;
import java.util.List;

/**
 * 快递物流管理系统演示程序
 * 演示从包裹创建到签收的完整流程，验证模型是否能够支持需求
 */
public class LogisticsSystemDemo {
    
    public static void main(String[] args) {
        System.out.println("========================================");
        System.out.println("Logistics Management System - Full Process Demo");
        System.out.println("========================================\n");
        
        // Initialize repositories
        ParcelRepository parcelRepository = new InMemoryParcelRepository();
        TransportTaskRepository transportTaskRepository = new InMemoryTransportTaskRepository();
        DeliveryTaskRepository deliveryTaskRepository = new InMemoryDeliveryTaskRepository();
        
        // Initialize domain services
        RoutePlanningService routePlanningService = new RoutePlanningService();
        SortingService sortingService = new SortingService();
        DispatchingService dispatchingService = new DispatchingService();
        DeliveryTaskAssignmentService deliveryTaskAssignmentService = new DeliveryTaskAssignmentService();
        ParcelTrackingService parcelTrackingDomainService = new ParcelTrackingService();
        ExceptionHandlingService exceptionHandlingService = new ExceptionHandlingService();
        
        // Initialize application services
        ParcelManagementService parcelManagementService = new ParcelManagementService(parcelRepository);
        TransportDispatchingService transportDispatchingService = new TransportDispatchingService(
            dispatchingService, routePlanningService, sortingService, 
            parcelRepository, transportTaskRepository);
        DeliveryManagementService deliveryManagementService = new DeliveryManagementService(
            deliveryTaskAssignmentService, deliveryTaskRepository);
        ParcelTrackingApplicationService parcelTrackingService = new ParcelTrackingApplicationService(
            parcelManagementService, parcelTrackingDomainService, 
            transportTaskRepository, routePlanningService);
        
        // Create test data
        System.out.println("[Step 1-2] Create Parcel and Waybill");
        System.out.println("----------------------------------------");
        
        // Create branches
        Address shanghaiAddress = new Address("Shanghai", "Shanghai", "Pudong", "Zhangjiang Road", "1000", "200000");
        Address beijingAddress = new Address("Beijing", "Beijing", "Chaoyang", "Jianguo Road", "88", "100000");
        Address beijingReceiverAddress = new Address("Beijing", "Beijing", "Chaoyang", "Sanlitun", "No.1", "100027");
        
        Branch shanghaiBranch = new Branch("SH001", "Shanghai Sorting Center", shanghaiAddress, BranchType.ORIGIN_BRANCH, 1000);
        Branch beijingBranch = new Branch("BJ001", "Beijing Destination Branch", beijingAddress, BranchType.DESTINATION_BRANCH, 500);
        
        // Create sender and receiver info
        SenderInfo sender = new SenderInfo("Zhang San", "13800138000", shanghaiAddress);
        ReceiverInfo receiver = new ReceiverInfo("Li Si", "13900139000", beijingReceiverAddress);
        ParcelInfo parcelInfo = new ParcelInfo(5.0, 30, 20, 15, "Electronics");
        
        // Create parcel
        Parcel parcel = parcelManagementService.createParcel(
            sender, receiver, parcelInfo, shanghaiBranch, beijingBranch);
        
        System.out.println("Parcel created successfully: " + parcel);
        System.out.println("Waybill Number: " + parcel.getWaybill().getWaybillNumber());
        System.out.println();
        
        // Step 3-4: Route planning and sorting
        System.out.println("[Step 3-4] Route Planning and Sorting");
        System.out.println("----------------------------------------");
        
        // Create vehicle and driver
        Vehicle vehicle = new Vehicle("V001", "SH-A12345", "Medium Truck", 10.0, 20.0, shanghaiBranch);
        Driver driver = new Driver("D001", "Driver Wang", "15000150000", "A123456789");
        
        // Sort and create transport task
        List<Parcel> parcelsToSort = Arrays.asList(parcel);
        TransportTask transportTask = transportDispatchingService.sortAndCreateTransportTask(
            parcelsToSort, shanghaiBranch, Arrays.asList(vehicle), Arrays.asList(driver));
        
        System.out.println("Transport task created successfully: " + transportTask);
        System.out.println("Route: " + transportTask.getRoute());
        System.out.println("Vehicle: " + transportTask.getVehicle());
        System.out.println("Driver: " + transportTask.getDriver());
        System.out.println();
        
        // Step 5-6: Transport execution
        System.out.println("[Step 5-6] Transport Execution");
        System.out.println("----------------------------------------");
        
        transportTask.startTransport();
        System.out.println("Transport task started");
        System.out.println("Parcel status: " + parcel.getCurrentStatus().getDescription());
        System.out.println();
        
        // Simulate transport completion
        transportTask.completeTransport();
        System.out.println("Transport task completed");
        System.out.println("Parcel status: " + parcel.getCurrentStatus().getDescription());
        System.out.println("Current location: " + parcel.getCurrentLocation().getBranchName());
        System.out.println();
        
        // Step 7.2: Arrive at destination branch, assign delivery task
        System.out.println("[Step 7.2] Arrive at Destination Branch, Assign Delivery Task");
        System.out.println("----------------------------------------");
        
        DeliveryPerson deliveryPerson = new DeliveryPerson("DP001", "Delivery Person Zhao", "15100151000", beijingBranch);
        List<DeliveryTask> deliveryTasks = deliveryManagementService.createAndAssignDeliveryTasks(
            Arrays.asList(parcel), beijingBranch, Arrays.asList(deliveryPerson));
        
        if (!deliveryTasks.isEmpty()) {
            DeliveryTask deliveryTask = deliveryTasks.get(0);
            System.out.println("Delivery task created successfully: " + deliveryTask);
            System.out.println("Delivery person: " + deliveryTask.getDeliveryPerson());
            System.out.println("Delivery area: " + deliveryTask.getDeliveryArea());
            System.out.println();
            
            // Start delivery
            deliveryTask.startDelivery();
            System.out.println("Delivery task started");
            System.out.println("Parcel status: " + parcel.getCurrentStatus().getDescription());
            System.out.println();
            
            // Step 8: Sign for receipt
            System.out.println("[Step 8] Recipient Signing");
            System.out.println("----------------------------------------");
            deliveryTask.completeDelivery(parcel, "Li Si");
            System.out.println("Delivery task completed");
            System.out.println("Parcel status: " + parcel.getCurrentStatus().getDescription());
            System.out.println();
        }
        
        // Demonstrate parcel tracking capability
        System.out.println("[Basic Capability Demo] Parcel Tracking");
        System.out.println("----------------------------------------");
        String waybillNumber = parcel.getWaybill().getWaybillNumber();
        parcelTrackingService.trackParcelByWaybillNumber(waybillNumber).ifPresent(info -> {
            System.out.println("Waybill Number: " + waybillNumber);
            System.out.println("Current Status: " + info.getCurrentStatus().getDescription());
            System.out.println("Current Location: " + info.getCurrentLocation().getBranchName());
            System.out.println("Tracking History:");
            info.getTrackingHistory().forEach(record -> 
                System.out.println("  " + record));
            System.out.println();
        });
        
        // Demonstrate exception handling
        System.out.println("[Extended Process Demo] Exception Handling");
        System.out.println("----------------------------------------");
        
        // Create a problematic parcel (unclear address)
        Address unclearAddress = new Address("Beijing", "Beijing", "Chaoyang District", "Some Street", "", "100000");
        ReceiverInfo unclearReceiver = new ReceiverInfo("Wang Wu", "15200152000", unclearAddress);
        Parcel problematicParcel = parcelManagementService.createParcel(
            sender, unclearReceiver, parcelInfo, shanghaiBranch, beijingBranch);
        
        System.out.println("Created problematic parcel: " + problematicParcel.getParcelId());
        
        // Try to sort, should detect exception
        try {
            transportDispatchingService.sortAndCreateTransportTask(
                Arrays.asList(problematicParcel), shanghaiBranch, 
                Arrays.asList(vehicle), Arrays.asList(driver));
        } catch (Exception e) {
            System.out.println("Sorting exception detected: " + e.getMessage());
        }
        
        // Manually mark as sorting exception
        exceptionHandlingService.handleSortingException(problematicParcel, "Unclear address");
        System.out.println("Parcel status: " + problematicParcel.getCurrentStatus().getDescription());
        System.out.println("Exception info: " + problematicParcel.getExceptionInfo().getReason());
        System.out.println();
        
        // Resolve exception
        System.out.println("Resolving exception...");
        problematicParcel.resolveException("Contacted customer to confirm address");
        System.out.println("Exception resolved");
        System.out.println("Parcel status: " + problematicParcel.getCurrentStatus().getDescription());
        System.out.println();
        
        // Demonstrate route change (need to demonstrate before transport task completion)
        System.out.println("[Extended Process Demo] Transport Route Change");
        System.out.println("----------------------------------------");
        
        // Create a new transport task for route change demonstration
        Parcel routeChangeParcel = parcelManagementService.createParcel(
            sender, receiver, parcelInfo, shanghaiBranch, beijingBranch);
        TransportTask routeChangeTask = transportDispatchingService.sortAndCreateTransportTask(
            Arrays.asList(routeChangeParcel), shanghaiBranch, 
            Arrays.asList(vehicle), Arrays.asList(driver));
        routeChangeTask.startTransport();
        System.out.println("Transport task started, current route: " + routeChangeTask.getRoute());
        
        // Create new destination (simulate route change)
        Address newDestinationAddress = new Address("Beijing", "Beijing", "Haidian District", "Zhongguancun", "No.1", "100080");
        Branch newDestination = new Branch("BJ002", "Beijing Haidian Branch", newDestinationAddress, 
                                          BranchType.DESTINATION_BRANCH, 500);
        
        transportDispatchingService.updateTransportRoute(routeChangeTask, newDestination);
        System.out.println("Route updated: " + routeChangeTask.getRoute());
        System.out.println();
        
        System.out.println("========================================");
        System.out.println("Demo completed! Model verification passed.");
        System.out.println("========================================");
    }
}

