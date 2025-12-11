package com.logistics.domain.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * 派送任务实体（聚合根）
 */
public class DeliveryTask {
    private final String taskId;
    private DeliveryPerson deliveryPerson;
    private final List<Parcel> parcels;
    private final String deliveryArea;
    private TaskStatus status;
    private LocalDate scheduledDate;
    private DeliveryRoute deliveryRoute;
    
    // 异常预设：在任务创建时预设，在任务执行到指定时间点触发
    private ExceptionType exceptionPreset;
    private long exceptionTriggerDelaySeconds; // 任务开始后多少秒触发异常
    private String exceptionReason;

    public DeliveryTask(String taskId, String deliveryArea, LocalDate scheduledDate) {
        this.taskId = taskId;
        this.deliveryArea = deliveryArea;
        this.scheduledDate = scheduledDate;
        this.parcels = new ArrayList<>();
        this.status = TaskStatus.PENDING;
    }

    public String getTaskId() {
        return taskId;
    }

    public DeliveryPerson getDeliveryPerson() {
        return deliveryPerson;
    }

    public List<Parcel> getParcels() {
        return new ArrayList<>(parcels);
    }

    public String getDeliveryArea() {
        return deliveryArea;
    }

    public TaskStatus getStatus() {
        return status;
    }

    public LocalDate getScheduledDate() {
        return scheduledDate;
    }

    public DeliveryRoute getDeliveryRoute() {
        return deliveryRoute;
    }

    public void addParcels(List<Parcel> parcelsToAdd) {
        parcels.addAll(parcelsToAdd);
    }

    public void assignDeliveryPerson(DeliveryPerson deliveryPerson) {
        // 派送员可以接受多个任务，不需要检查状态
        this.deliveryPerson = deliveryPerson;
        deliveryPerson.acceptTask(taskId);
    }

    public void setDeliveryRoute(DeliveryRoute deliveryRoute) {
        this.deliveryRoute = deliveryRoute;
    }

    public void startDelivery() {
        if (status != TaskStatus.PENDING) {
            throw new IllegalStateException("Can only start pending tasks");
        }
        if (deliveryPerson == null) {
            throw new IllegalStateException("Must assign delivery person before starting");
        }
        this.status = TaskStatus.IN_PROGRESS;
        
        // 更新包裹状态
        for (Parcel parcel : parcels) {
            parcel.updateStatus(ParcelStatus.OUT_FOR_DELIVERY, 
                              deliveryPerson.getAssignedBranch(), 
                              "Delivery started");
        }
    }

    public void completeDelivery(Parcel parcel, String signature) {
        if (status != TaskStatus.IN_PROGRESS) {
            throw new IllegalStateException("Can only complete in-progress delivery tasks");
        }
        if (!parcels.contains(parcel)) {
            throw new IllegalArgumentException("Parcel does not belong to this delivery task");
        }
        
        parcel.updateStatus(ParcelStatus.DELIVERED, 
                          deliveryPerson.getAssignedBranch(), 
                          "Delivered");
        parcel.updateStatus(ParcelStatus.SIGNED, 
                          deliveryPerson.getAssignedBranch(), 
                          "Signed, signer: " + signature);
        
        // 如果所有包裹都已完成，更新任务状态
        boolean allDelivered = parcels.stream()
            .allMatch(p -> p.getCurrentStatus() == ParcelStatus.SIGNED);
        if (allDelivered) {
            this.status = TaskStatus.COMPLETED;
            deliveryPerson.completeTask(taskId);
        }
    }

    public void recordException(Parcel parcel, ExceptionType exceptionType, String reason) {
        if (!parcels.contains(parcel)) {
            throw new IllegalArgumentException("Parcel does not belong to this delivery task");
        }
        parcel.markAsException(exceptionType, reason);
    }
    
    /**
     * 设置异常预设
     */
    public void setExceptionPreset(ExceptionType exceptionType, long triggerDelaySeconds, String reason) {
        this.exceptionPreset = exceptionType;
        this.exceptionTriggerDelaySeconds = triggerDelaySeconds;
        this.exceptionReason = reason;
    }
    
    /**
     * 获取异常预设信息
     */
    public ExceptionType getExceptionPreset() {
        return exceptionPreset;
    }
    
    public long getExceptionTriggerDelaySeconds() {
        return exceptionTriggerDelaySeconds;
    }
    
    public String getExceptionReason() {
        return exceptionReason;
    }
    
    /**
     * 检查是否有异常预设
     */
    public boolean hasExceptionPreset() {
        return exceptionPreset != null;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        DeliveryTask that = (DeliveryTask) o;
        return Objects.equals(taskId, that.taskId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(taskId);
    }

    @Override
    public String toString() {
        return "DeliveryTask{" +
                "taskId='" + taskId + '\'' +
                ", deliveryArea='" + deliveryArea + '\'' +
                ", parcels=" + parcels.size() + " items" +
                ", status=" + status.getDescription() +
                '}';
    }
}

