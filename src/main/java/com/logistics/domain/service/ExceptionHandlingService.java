package com.logistics.domain.service;

import com.logistics.domain.model.*;
import com.logistics.domain.repository.CustomerOrderRepository;
import java.util.Optional;

/**
 * 异常处理服务
 */
public class ExceptionHandlingService {
    private CustomerOrderRepository customerOrderRepository;
    private UnavailableRouteService unavailableRouteService;
    private VehiclePoolService vehiclePoolService;
    private RoutePlanningService routePlanningService;
    
    public void setCustomerOrderRepository(CustomerOrderRepository customerOrderRepository) {
        this.customerOrderRepository = customerOrderRepository;
    }
    
    public void setUnavailableRouteService(UnavailableRouteService unavailableRouteService) {
        this.unavailableRouteService = unavailableRouteService;
    }
    
    public void setVehiclePoolService(VehiclePoolService vehiclePoolService) {
        this.vehiclePoolService = vehiclePoolService;
    }
    
    public void setRoutePlanningService(RoutePlanningService routePlanningService) {
        this.routePlanningService = routePlanningService;
    }
    
    /**
     * 处理分拣异常
     * 需要将异常信息返回给发起包裹请求的客户，让其重新填写信息
     */
    public void handleSortingException(Parcel parcel, String reason) {
        parcel.markAsException(ExceptionType.SORTING_EXCEPTION, reason);
        System.out.println("Parcel " + parcel.getWaybill().getWaybillNumber() + " marked as sorting exception: " + reason);
        
        // 通知客户重新填写信息
        if (customerOrderRepository != null) {
            Optional<String> customerId = customerOrderRepository.findCustomerIdByWaybillNumber(
                parcel.getWaybill().getWaybillNumber());
            if (customerId.isPresent()) {
                System.out.println("=== NOTIFICATION TO CUSTOMER ===");
                System.out.println("Customer ID: " + customerId.get());
                System.out.println("Waybill Number: " + parcel.getWaybill().getWaybillNumber());
                System.out.println("Exception: Sorting Exception - " + reason);
                System.out.println("Action Required: Please re-enter the parcel information");
                System.out.println("Reason: " + reason);
                System.out.println("Please contact customer service or update the information online.");
                System.out.println("=================================");
            }
        }
    }
    
    /**
     * 处理运输异常（简化版本，用于随机异常生成）
     */
    public void handleTransportException(Parcel parcel, String reason) {
        parcel.markAsException(ExceptionType.TRANSPORT_EXCEPTION, reason);
        System.out.println("Parcel " + parcel.getWaybill().getWaybillNumber() + " marked as transport exception: " + reason);
    }
    
    /**
     * 处理运输异常（完整版本）
     * 分为两大类：
     * 1. 天气、交通管制、道路异常：driver反馈给系统，反馈某两个station之间路径不可用，系统重新规划路径
     * 2. 车辆故障：driver反馈给系统，系统重新分配车辆
     */
    public void handleTransportException(Parcel parcel, TransportTask task, String reason, Branch from, Branch to) {
        parcel.markAsException(ExceptionType.TRANSPORT_EXCEPTION, reason);
        System.out.println("Parcel " + parcel.getWaybill().getWaybillNumber() + " marked as transport exception: " + reason);
        
        // 判断异常类型
        String lowerReason = reason.toLowerCase();
        if (lowerReason.contains("weather") || lowerReason.contains("traffic") || 
            lowerReason.contains("road") || lowerReason.contains("道路") || 
            lowerReason.contains("天气") || lowerReason.contains("交通")) {
            // 天气、交通管制、道路异常：标记路径不可用，重新规划路径
            handleRouteUnavailableException(parcel, task, reason, from, to);
        } else if (lowerReason.contains("vehicle") || lowerReason.contains("breakdown") || 
                   lowerReason.contains("故障") || lowerReason.contains("车辆")) {
            // 车辆故障：重新分配车辆
            handleVehicleBreakdownException(parcel, task, reason);
        } else {
            // 其他运输异常，默认按路径不可用处理
            handleRouteUnavailableException(parcel, task, reason, from, to);
        }
    }
    
    /**
     * 处理路径不可用异常
     */
    private void handleRouteUnavailableException(Parcel parcel, TransportTask task, String reason, Branch from, Branch to) {
        if (unavailableRouteService != null && from != null && to != null) {
            // 标记路径为不可用
            unavailableRouteService.markRouteUnavailable(from, to, reason);
            
            // 重新规划路径
            if (routePlanningService != null && task != null) {
                Branch origin = task.getOriginStation();
                Branch destination = task.getDestinationStation();
                
                // 重新规划路径（会自动避开不可用路径）
                TransportRoute newRoute = routePlanningService.planRoute(origin, destination);
                task.updateRoute(newRoute);
                
                System.out.println("Route replanned for task " + task.getTaskId() + 
                                 ": " + newRoute);
            }
        }
    }
    
    /**
     * 处理车辆故障异常
     */
    private void handleVehicleBreakdownException(Parcel parcel, TransportTask task, String reason) {
        if (vehiclePoolService != null && task != null) {
            Vehicle currentVehicle = task.getVehicle();
            if (currentVehicle != null) {
                // 标记车辆为维修状态
                vehiclePoolService.reportVehicleBreakdown(currentVehicle);
                System.out.println("Vehicle " + currentVehicle.getVehicleId() + " reported breakdown, marked as maintenance");
            }
            
            // 重新分配车辆
            // 注意：任务可能已经在执行中，需要使用replaceVehicle而不是assignVehicleAndDriver
            Branch currentLocation = task.getOriginStation();
            if (currentLocation != null) {
                // 计算所需容量
                double totalWeight = task.getParcels().stream()
                    .mapToDouble(p -> p.getWaybill().getParcelInfo().getWeight())
                    .sum();
                double totalVolume = task.getParcels().stream()
                    .mapToDouble(p -> p.getWaybill().getParcelInfo().getVolume() / 1000000.0)
                    .sum();
                
                // 尝试分配新车辆
                Vehicle newVehicle = vehiclePoolService.assignVehicle(currentLocation, totalWeight, totalVolume);
                if (newVehicle != null) {
                    // 使用replaceVehicle方法替换车辆（适用于执行中的任务）
                    try {
                        task.replaceVehicle(newVehicle);
                        System.out.println("New vehicle assigned: " + newVehicle.getVehicleId());
                    } catch (Exception e) {
                        System.err.println("Error replacing vehicle for task " + task.getTaskId() + ": " + e.getMessage());
                        // 如果替换失败，释放新车辆
                        vehiclePoolService.releaseVehicle(newVehicle);
                    }
                } else {
                    System.out.println("Warning: No available vehicle found at " + currentLocation.getBranchName() + 
                                     " for task " + task.getTaskId() + ". Task will continue without vehicle.");
                }
            }
        }
    }
    
    /**
     * 处理派送异常（简化版本，用于随机异常生成）
     */
    public void handleDeliveryException(Parcel parcel, DeliveryExceptionType exceptionType, String reason) {
        parcel.markAsException(ExceptionType.DELIVERY_EXCEPTION, reason);
        System.out.println("Parcel " + parcel.getWaybill().getWaybillNumber() + " marked as delivery exception: " + 
                         exceptionType.getDescription() + " - " + reason);
    }
    
    /**
     * 处理派送异常（完整版本）
     * 分为三类：
     * 1. 地址错误/联系信息错误：派送员上传给系统，系统通知包裹发起人重新填写地址
     * 2. 收件人不在家：包裹回到起始station，然后重新发起包裹
     * 3. 包裹破损：信息上传给系统，系统通知发起人和接收人，终止派送，标记为配送失败
     */
    public void handleDeliveryException(Parcel parcel, DeliveryExceptionType exceptionType, String reason, Branch originBranch) {
        parcel.markAsException(ExceptionType.DELIVERY_EXCEPTION, reason);
        System.out.println("Parcel " + parcel.getWaybill().getWaybillNumber() + " marked as delivery exception: " + 
                         exceptionType.getDescription() + " - " + reason);
        
        switch (exceptionType) {
            case ADDRESS_ERROR:
            case CONTACT_INFO_ERROR:
                // 地址错误/联系信息错误：通知包裹发起人重新填写地址
                handleAddressOrContactError(parcel, reason);
                break;
            case RECIPIENT_NOT_HOME:
                // 收件人不在家：包裹回到起始station，重新发起包裹
                handleRecipientNotHome(parcel, originBranch);
                break;
            case PACKAGE_DAMAGED:
                // 包裹破损：通知发起人和接收人，终止派送，标记为配送失败
                handlePackageDamaged(parcel);
                break;
        }
    }
    
    /**
     * 处理地址错误或联系信息错误
     */
    private void handleAddressOrContactError(Parcel parcel, String reason) {
        if (customerOrderRepository != null) {
            Optional<String> customerId = customerOrderRepository.findCustomerIdByWaybillNumber(
                parcel.getWaybill().getWaybillNumber());
            if (customerId.isPresent()) {
                System.out.println("=== NOTIFICATION TO CUSTOMER ===");
                System.out.println("Customer ID: " + customerId.get());
                System.out.println("Waybill Number: " + parcel.getWaybill().getWaybillNumber());
                System.out.println("Exception: Delivery Exception - " + reason);
                System.out.println("Action Required: Please update the address or contact information");
                System.out.println("Reason: " + reason);
                System.out.println("Please contact customer service or update the information online.");
                System.out.println("=================================");
            }
        }
    }
    
    /**
     * 处理收件人不在家
     */
    private void handleRecipientNotHome(Parcel parcel, Branch originBranch) {
        if (originBranch != null) {
            // 包裹回到起始station
            // 使用updateLocationOnly方法更新位置但不改变状态（保持EXCEPTION状态）
            parcel.updateLocationOnly(originBranch, 
                                    "Returned to origin station due to recipient not home");
            System.out.println("Parcel " + parcel.getWaybill().getWaybillNumber() + 
                             " returned to origin station: " + originBranch.getBranchName());
            System.out.println("Parcel will be re-initiated for delivery after exception is resolved");
        }
    }
    
    /**
     * 处理包裹破损
     */
    private void handlePackageDamaged(Parcel parcel) {
        // 包裹破损不自动解决，保持EXCEPTION状态
        // 不需要调用updateStatus，因为包裹已经通过markAsException标记为异常状态
        // 只需要添加追踪记录说明配送终止
        parcel.addTrackingRecord(new com.logistics.domain.model.TrackingRecord(
            java.time.LocalDateTime.now(),
            com.logistics.domain.model.ParcelStatus.EXCEPTION,
            parcel.getCurrentLocation().getBranchName(),
            "Delivery terminated due to package damage",
            "System"
        ));
        
        // 通知发起人和接收人
        if (customerOrderRepository != null) {
            Optional<String> customerId = customerOrderRepository.findCustomerIdByWaybillNumber(
                parcel.getWaybill().getWaybillNumber());
            if (customerId.isPresent()) {
                System.out.println("=== NOTIFICATION TO SENDER ===");
                System.out.println("Customer ID: " + customerId.get());
                System.out.println("Waybill Number: " + parcel.getWaybill().getWaybillNumber());
                System.out.println("Exception: Package Damaged");
                System.out.println("Status: Delivery Failed - Package has been damaged");
                System.out.println("Action: Please contact customer service for refund or replacement");
                System.out.println("=================================");
            }
        }
        
        System.out.println("=== NOTIFICATION TO RECIPIENT ===");
        System.out.println("Recipient: " + parcel.getWaybill().getReceiver().getName());
        System.out.println("Waybill Number: " + parcel.getWaybill().getWaybillNumber());
        System.out.println("Exception: Package Damaged");
        System.out.println("Status: Delivery Failed - Package has been damaged");
        System.out.println("Action: Please contact customer service");
        System.out.println("=================================");
        
        System.out.println("Delivery terminated for parcel " + parcel.getWaybill().getWaybillNumber());
    }
    
    /**
     * 解决异常
     */
    public void resolveException(Parcel parcel, String resolution) {
        if (parcel.getExceptionInfo() == null) {
            throw new IllegalStateException("Parcel has no exception information");
        }
        parcel.resolveException(resolution);
        System.out.println("Parcel " + parcel.getWaybill().getWaybillNumber() + " exception resolved: " + resolution);
    }
    
    /**
     * 自动解决异常（除了包裹破损）
     * 默认有足够的资源去解决异常
     */
    public void autoResolveException(Parcel parcel, TransportTask transportTask, DeliveryTask deliveryTask) {
        if (parcel.getExceptionInfo() == null || parcel.getExceptionInfo().isResolved()) {
            return;
        }
        
        ExceptionType exceptionType = parcel.getExceptionInfo().getExceptionType();
        String reason = parcel.getExceptionInfo().getReason();
        String resolution;
        
        switch (exceptionType) {
            case SORTING_EXCEPTION:
                // 分拣异常：自动解决，假设客户已更新信息
                resolution = "Customer information updated and verified. Parcel can proceed with sorting.";
                parcel.resolveException(resolution);
                System.out.println("=== EXCEPTION RESOLVED ===");
                System.out.println("Parcel: " + parcel.getWaybill().getWaybillNumber());
                System.out.println("Exception Type: Sorting Exception");
                System.out.println("Reason: " + reason);
                System.out.println("Resolution: " + resolution);
                System.out.println("Status: Exception resolved, parcel status restored to SORTED");
                System.out.println("==========================");
                
                // 通知客户异常已解决
                if (customerOrderRepository != null) {
                    Optional<String> customerId = customerOrderRepository.findCustomerIdByWaybillNumber(
                        parcel.getWaybill().getWaybillNumber());
                    if (customerId.isPresent()) {
                        System.out.println("=== NOTIFICATION TO CUSTOMER ===");
                        System.out.println("Customer ID: " + customerId.get());
                        System.out.println("Waybill Number: " + parcel.getWaybill().getWaybillNumber());
                        System.out.println("Status: Sorting exception has been resolved");
                        System.out.println("Resolution: " + resolution);
                        System.out.println("Your parcel is now proceeding with sorting.");
                        System.out.println("=================================");
                    }
                }
                break;
                
            case TRANSPORT_EXCEPTION:
                // 运输异常：根据原因自动解决
                String lowerReason = reason.toLowerCase();
                if (lowerReason.contains("weather") || lowerReason.contains("traffic") || 
                    lowerReason.contains("road") || lowerReason.contains("道路") || 
                    lowerReason.contains("天气") || lowerReason.contains("交通")) {
                    // 路径不可用：已重新规划路径
                    resolution = "Route replanned to avoid unavailable segments. Transport can continue.";
                    parcel.resolveException(resolution);
                    System.out.println("=== EXCEPTION RESOLVED ===");
                    System.out.println("Parcel: " + parcel.getWaybill().getWaybillNumber());
                    System.out.println("Exception Type: Transport Exception - Route Unavailable");
                    System.out.println("Reason: " + reason);
                    System.out.println("Resolution: " + resolution);
                    if (transportTask != null) {
                        System.out.println("New Route: " + transportTask.getRoute());
                    }
                    System.out.println("Status: Exception resolved, transport can continue");
                    System.out.println("==========================");
                } else if (lowerReason.contains("vehicle") || lowerReason.contains("breakdown") || 
                          lowerReason.contains("故障") || lowerReason.contains("车辆")) {
                    // 车辆故障：已重新分配车辆
                    resolution = "New vehicle assigned. Transport can continue.";
                    parcel.resolveException(resolution);
                    System.out.println("=== EXCEPTION RESOLVED ===");
                    System.out.println("Parcel: " + parcel.getWaybill().getWaybillNumber());
                    System.out.println("Exception Type: Transport Exception - Vehicle Breakdown");
                    System.out.println("Reason: " + reason);
                    System.out.println("Resolution: " + resolution);
                    if (transportTask != null && transportTask.getVehicle() != null) {
                        System.out.println("New Vehicle: " + transportTask.getVehicle().getVehicleId());
                    }
                    System.out.println("Status: Exception resolved, transport can continue");
                    System.out.println("==========================");
                } else {
                    // 其他运输异常
                    resolution = "Transport exception handled. Transport can continue.";
                    parcel.resolveException(resolution);
                    System.out.println("=== EXCEPTION RESOLVED ===");
                    System.out.println("Parcel: " + parcel.getWaybill().getWaybillNumber());
                    System.out.println("Exception Type: Transport Exception");
                    System.out.println("Reason: " + reason);
                    System.out.println("Resolution: " + resolution);
                    System.out.println("Status: Exception resolved, transport can continue");
                    System.out.println("==========================");
                }
                break;
                
            case DELIVERY_EXCEPTION:
                // 派送异常：根据子类型处理
                if (reason.toLowerCase().contains("damaged") || reason.toLowerCase().contains("破损")) {
                    // 包裹破损：不自动解决
                    System.out.println("=== EXCEPTION CANNOT BE AUTO-RESOLVED ===");
                    System.out.println("Parcel: " + parcel.getWaybill().getWaybillNumber());
                    System.out.println("Exception Type: Delivery Exception - Package Damaged");
                    System.out.println("Reason: " + reason);
                    System.out.println("Status: Requires manual intervention. Delivery terminated.");
                    System.out.println("===========================================");
                    return; // 不解决包裹破损异常
                } else if (reason.toLowerCase().contains("recipient") || 
                          reason.toLowerCase().contains("not home") || 
                          reason.toLowerCase().contains("不在家")) {
                    // 收件人不在家：已返回起始站，重新发起
                    resolution = "Parcel returned to origin station. Will be re-initiated for delivery.";
                    parcel.resolveException(resolution);
                    System.out.println("=== EXCEPTION RESOLVED ===");
                    System.out.println("Parcel: " + parcel.getWaybill().getWaybillNumber());
                    System.out.println("Exception Type: Delivery Exception - Recipient Not Home");
                    System.out.println("Reason: " + reason);
                    System.out.println("Resolution: " + resolution);
                    System.out.println("Status: Exception resolved, parcel returned to origin, will be re-initiated");
                    System.out.println("==========================");
                    
                    // 通知客户异常已解决
                    if (customerOrderRepository != null) {
                        Optional<String> customerId = customerOrderRepository.findCustomerIdByWaybillNumber(
                            parcel.getWaybill().getWaybillNumber());
                        if (customerId.isPresent()) {
                            System.out.println("=== NOTIFICATION TO CUSTOMER ===");
                            System.out.println("Customer ID: " + customerId.get());
                            System.out.println("Waybill Number: " + parcel.getWaybill().getWaybillNumber());
                            System.out.println("Status: Delivery exception has been resolved");
                            System.out.println("Resolution: " + resolution);
                            System.out.println("Your parcel has been returned to origin station and will be re-initiated for delivery.");
                            System.out.println("=================================");
                        }
                    }
                } else {
                    // 地址错误/联系信息错误：假设客户已更新信息
                    resolution = "Customer address/contact information updated and verified. Delivery can proceed.";
                    parcel.resolveException(resolution);
                    System.out.println("=== EXCEPTION RESOLVED ===");
                    System.out.println("Parcel: " + parcel.getWaybill().getWaybillNumber());
                    System.out.println("Exception Type: Delivery Exception - Address/Contact Error");
                    System.out.println("Reason: " + reason);
                    System.out.println("Resolution: " + resolution);
                    System.out.println("Status: Exception resolved, delivery can proceed");
                    System.out.println("==========================");
                    
                    // 通知客户异常已解决
                    if (customerOrderRepository != null) {
                        Optional<String> customerId = customerOrderRepository.findCustomerIdByWaybillNumber(
                            parcel.getWaybill().getWaybillNumber());
                        if (customerId.isPresent()) {
                            System.out.println("=== NOTIFICATION TO CUSTOMER ===");
                            System.out.println("Customer ID: " + customerId.get());
                            System.out.println("Waybill Number: " + parcel.getWaybill().getWaybillNumber());
                            System.out.println("Status: Delivery exception has been resolved");
                            System.out.println("Resolution: " + resolution);
                            System.out.println("Your parcel delivery will proceed with updated information.");
                            System.out.println("=================================");
                        }
                    }
                }
                break;
        }
    }
    
    /**
     * 派送异常类型
     */
    public enum DeliveryExceptionType {
        RECIPIENT_NOT_HOME("Recipient Not Home"),
        ADDRESS_ERROR("Address Error"),
        CONTACT_INFO_ERROR("Contact Information Error"),
        PACKAGE_DAMAGED("Package Damaged");
        
        private final String description;
        
        DeliveryExceptionType(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
}

