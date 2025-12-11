package com.logistics.domain.service;

import com.logistics.domain.model.Parcel;
import com.logistics.domain.service.ExceptionHandlingService.DeliveryExceptionType;

import java.util.Random;

/**
 * 随机异常生成服务（用于出考题）
 */
public class RandomExceptionGenerator {
    private final Random random;
    private final ExceptionHandlingService exceptionHandlingService;
    
    public RandomExceptionGenerator(ExceptionHandlingService exceptionHandlingService) {
        this.random = new Random();
        this.exceptionHandlingService = exceptionHandlingService;
    }
    
    /**
     * 随机生成异常（用于测试）
     * @param parcel 包裹
     * @param exceptionProbability 异常概率（0.0-1.0）
     */
    public void generateRandomException(Parcel parcel, double exceptionProbability) {
        if (random.nextDouble() >= exceptionProbability) {
            return; // 不生成异常
        }
        
        // 随机选择异常类型
        int exceptionType = random.nextInt(3);
        
        switch (exceptionType) {
            case 0:
                // 分拣异常
                generateSortingException(parcel);
                break;
            case 1:
                // 运输异常
                generateTransportException(parcel);
                break;
            case 2:
                // 派送异常
                generateDeliveryException(parcel);
                break;
        }
    }
    
    private void generateSortingException(Parcel parcel) {
        String[] reasons = {
            "Address unclear",
            "Label damaged",
            "Destination unclear",
            "Package information incomplete"
        };
        String reason = reasons[random.nextInt(reasons.length)];
        exceptionHandlingService.handleSortingException(parcel, reason);
    }
    
    private void generateTransportException(Parcel parcel) {
        String[] reasons = {
            "Weather conditions",
            "Traffic control",
            "Road conditions abnormal",
            "Vehicle breakdown"
        };
        String reason = reasons[random.nextInt(reasons.length)];
        exceptionHandlingService.handleTransportException(parcel, reason);
    }
    
    private void generateDeliveryException(Parcel parcel) {
        DeliveryExceptionType[] types = DeliveryExceptionType.values();
        DeliveryExceptionType type = types[random.nextInt(types.length)];
        
        String[] reasons = {
            "Recipient not available",
            "Address error",
            "Package damaged",
            "Contact information incorrect"
        };
        String reason = reasons[random.nextInt(reasons.length)];
        exceptionHandlingService.handleDeliveryException(parcel, type, reason);
    }
}

