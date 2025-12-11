package com.logistics.domain.model;

import java.util.Objects;

/**
 * 包裹信息值对象
 */
public class ParcelInfo {
    private final double weight; // 重量（kg）
    private final double length; // 长度（cm）
    private final double width;  // 宽度（cm）
    private final double height; // 高度（cm）
    private final String description; // 物品描述

    public ParcelInfo(double weight, double length, double width, 
                     double height, String description) {
        this.weight = weight;
        this.length = length;
        this.width = width;
        this.height = height;
        this.description = description;
    }

    public double getWeight() {
        return weight;
    }

    public double getLength() {
        return length;
    }

    public double getWidth() {
        return width;
    }

    public double getHeight() {
        return height;
    }

    public String getDescription() {
        return description;
    }

    public double getVolume() {
        return length * width * height;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ParcelInfo that = (ParcelInfo) o;
        return Double.compare(that.weight, weight) == 0 &&
               Double.compare(that.length, length) == 0 &&
               Double.compare(that.width, width) == 0 &&
               Double.compare(that.height, height) == 0 &&
               Objects.equals(description, that.description);
    }

    @Override
    public int hashCode() {
        return Objects.hash(weight, length, width, height, description);
    }
}

