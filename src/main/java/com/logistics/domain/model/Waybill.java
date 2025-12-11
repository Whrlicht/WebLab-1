package com.logistics.domain.model;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * 运单值对象
 */
public class Waybill {
    private final String waybillNumber;
    private final SenderInfo sender;
    private final ReceiverInfo receiver;
    private final ParcelInfo parcelInfo;
    private final LocalDateTime createdAt;
    private final Branch originBranch;
    private final Branch destinationBranch;

    public Waybill(String waybillNumber, SenderInfo sender, ReceiverInfo receiver,
                   ParcelInfo parcelInfo, LocalDateTime createdAt,
                   Branch originBranch, Branch destinationBranch) {
        this.waybillNumber = waybillNumber;
        this.sender = sender;
        this.receiver = receiver;
        this.parcelInfo = parcelInfo;
        this.createdAt = createdAt;
        this.originBranch = originBranch;
        this.destinationBranch = destinationBranch;
    }

    public String getWaybillNumber() {
        return waybillNumber;
    }

    public SenderInfo getSender() {
        return sender;
    }

    public ReceiverInfo getReceiver() {
        return receiver;
    }

    public ParcelInfo getParcelInfo() {
        return parcelInfo;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public Branch getOriginBranch() {
        return originBranch;
    }

    public Branch getDestinationBranch() {
        return destinationBranch;
    }

    public boolean validate() {
        return waybillNumber != null && !waybillNumber.isEmpty() &&
               sender != null && receiver != null &&
               parcelInfo != null && originBranch != null &&
               destinationBranch != null;
    }

    public static String generateWaybillNumber() {
        // 生成运单号：日期 + 随机数
        return "WB" + LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMddHHmmss")) +
               String.format("%04d", (int)(Math.random() * 10000));
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Waybill waybill = (Waybill) o;
        return Objects.equals(waybillNumber, waybill.waybillNumber);
    }

    @Override
    public int hashCode() {
        return Objects.hash(waybillNumber);
    }
}

