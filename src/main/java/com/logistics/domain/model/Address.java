package com.logistics.domain.model;

import java.util.Objects;

/**
 * 地址值对象
 */
public class Address {
    private final String province;
    private final String city;
    private final String district;
    private final String street;
    private final String detailAddress;
    private final String postalCode;

    public Address(String province, String city, String district, 
                   String street, String detailAddress, String postalCode) {
        this.province = province;
        this.city = city;
        this.district = district;
        this.street = street;
        this.detailAddress = detailAddress;
        this.postalCode = postalCode;
    }

    public String getProvince() {
        return province;
    }

    public String getCity() {
        return city;
    }

    public String getDistrict() {
        return district;
    }

    public String getStreet() {
        return street;
    }

    public String getDetailAddress() {
        return detailAddress;
    }

    public String getPostalCode() {
        return postalCode;
    }

    public String getFullAddress() {
        return province + " - " + city + " - " + district + " - " + street + " - " + detailAddress;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Address address = (Address) o;
        return Objects.equals(province, address.province) &&
               Objects.equals(city, address.city) &&
               Objects.equals(district, address.district) &&
               Objects.equals(street, address.street) &&
               Objects.equals(detailAddress, address.detailAddress) &&
               Objects.equals(postalCode, address.postalCode);
    }

    @Override
    public int hashCode() {
        return Objects.hash(province, city, district, street, detailAddress, postalCode);
    }

    @Override
    public String toString() {
        return getFullAddress();
    }
}

