package com.logistics.domain.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * 派送员实体
 */
public class DeliveryPerson {
    private final String deliveryPersonId;
    private final String name;
    private final String phone;
    private final Branch assignedBranch;
    private DeliveryPersonStatus status;
    private final List<String> currentTaskIds;

    public enum DeliveryPersonStatus {
        AVAILABLE("Available"),
        DELIVERING("Delivering"),
        REST("Rest");

        private final String description;

        DeliveryPersonStatus(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    public DeliveryPerson(String deliveryPersonId, String name, String phone, Branch assignedBranch) {
        this.deliveryPersonId = deliveryPersonId;
        this.name = name;
        this.phone = phone;
        this.assignedBranch = assignedBranch;
        this.status = DeliveryPersonStatus.AVAILABLE;
        this.currentTaskIds = new ArrayList<>();
    }

    public String getDeliveryPersonId() {
        return deliveryPersonId;
    }

    public String getName() {
        return name;
    }

    public String getPhone() {
        return phone;
    }

    public Branch getAssignedBranch() {
        return assignedBranch;
    }

    public DeliveryPersonStatus getStatus() {
        return status;
    }

    public List<String> getCurrentTaskIds() {
        return new ArrayList<>(currentTaskIds);
    }

    public void acceptTask(String taskId) {
        currentTaskIds.add(taskId);
        status = DeliveryPersonStatus.DELIVERING;
    }

    public void completeTask(String taskId) {
        currentTaskIds.remove(taskId);
        if (currentTaskIds.isEmpty()) {
            status = DeliveryPersonStatus.AVAILABLE;
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        DeliveryPerson that = (DeliveryPerson) o;
        return Objects.equals(deliveryPersonId, that.deliveryPersonId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(deliveryPersonId);
    }

    @Override
    public String toString() {
        return name + " (" + phone + ")";
    }
}

