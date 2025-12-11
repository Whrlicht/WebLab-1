package com.logistics.domain.model;

import java.util.Objects;

/**
 * 系统管理员实体
 */
public class SystemAdministrator {
    private final String administratorId;
    private final String name;
    private final String phone;
    private final String email;

    public SystemAdministrator(String administratorId, String name, String phone, String email) {
        this.administratorId = administratorId;
        this.name = name;
        this.phone = phone;
        this.email = email;
    }

    public String getAdministratorId() {
        return administratorId;
    }

    public String getName() {
        return name;
    }

    public String getPhone() {
        return phone;
    }

    public String getEmail() {
        return email;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        SystemAdministrator that = (SystemAdministrator) o;
        return Objects.equals(administratorId, that.administratorId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(administratorId);
    }

    @Override
    public String toString() {
        return "SystemAdministrator{" +
                "administratorId='" + administratorId + '\'' +
                ", name='" + name + '\'' +
                ", phone='" + phone + '\'' +
                ", email='" + email + '\'' +
                '}';
    }
}

