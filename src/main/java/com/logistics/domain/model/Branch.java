package com.logistics.domain.model;

import java.util.Objects;

/**
 * 网点实体
 */
public class Branch {
    private final String branchId;
    private final String branchName;
    private final Address address;
    private final BranchType branchType;
    private final int capacity;

    public Branch(String branchId, String branchName, Address address, 
                 BranchType branchType, int capacity) {
        this.branchId = branchId;
        this.branchName = branchName;
        this.address = address;
        this.branchType = branchType;
        this.capacity = capacity;
    }

    public String getBranchId() {
        return branchId;
    }

    public String getBranchName() {
        return branchName;
    }

    public Address getAddress() {
        return address;
    }

    public BranchType getBranchType() {
        return branchType;
    }

    public int getCapacity() {
        return capacity;
    }

    public void receiveParcel(String parcelId) {
        // Business logic for receiving parcel
        System.out.println("Branch " + branchName + " received parcel: " + parcelId);
    }

    public void sortParcel(String parcelId) {
        // Business logic for sorting parcel
        System.out.println("Branch " + branchName + " sorted parcel: " + parcelId);
    }

    public void dispatchParcel(String parcelId) {
        // Business logic for dispatching parcel
        System.out.println("Branch " + branchName + " dispatched parcel: " + parcelId);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Branch branch = (Branch) o;
        return Objects.equals(branchId, branch.branchId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(branchId);
    }

    @Override
    public String toString() {
        return branchName + " (" + branchType.getDescription() + ")";
    }
}

