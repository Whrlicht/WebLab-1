package com.logistics.domain.model;

import java.util.Objects;

/**
 * 收件人信息值对象
 */
public class ReceiverInfo {
    private final String name;
    private final String phone;
    private final Address address;

    public ReceiverInfo(String name, String phone, Address address) {
        this.name = name;
        this.phone = phone;
        this.address = address;
    }

    public String getName() {
        return name;
    }

    public String getPhone() {
        return phone;
    }

    public Address getAddress() {
        return address;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ReceiverInfo that = (ReceiverInfo) o;
        return Objects.equals(name, that.name) &&
               Objects.equals(phone, that.phone) &&
               Objects.equals(address, that.address);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, phone, address);
    }
}

