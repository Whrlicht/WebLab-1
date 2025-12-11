package com.logistics.domain.service;

import com.logistics.domain.model.Branch;
import com.logistics.domain.model.BranchType;
import com.logistics.domain.model.TransportRoute;
import com.logistics.domain.repository.BranchRepository;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

/**
 * 随机路径生成服务（用于出考题）
 */
public class RandomRouteGenerator {
    private final BranchRepository branchRepository;
    private final Random random;
    
    public RandomRouteGenerator(BranchRepository branchRepository) {
        this.branchRepository = branchRepository;
        this.random = new Random();
    }
    
    /**
     * 随机生成从起始网点到目的网点的运输路线
     * 可能包含0-2个中转站
     */
    public TransportRoute generateRandomRoute(Branch originBranch, Branch destinationBranch) {
        List<Branch> intermediateStations = new ArrayList<>();
        
        // 随机决定是否需要中转站（30%概率需要中转）
        boolean needTransfer = random.nextDouble() < 0.3;
        
        if (needTransfer && !originBranch.getAddress().getCity().equals(destinationBranch.getAddress().getCity())) {
            // 跨城市运输，随机选择1-2个中转站
            int transferCount = random.nextInt(2) + 1; // 1 or 2
            
            List<Branch> availableTransferStations = branchRepository.findTransferStations();
            if (!availableTransferStations.isEmpty()) {
                // 随机选择中转站
                for (int i = 0; i < transferCount && i < availableTransferStations.size(); i++) {
                    Branch transfer = availableTransferStations.get(
                        random.nextInt(availableTransferStations.size()));
                    if (!intermediateStations.contains(transfer) && 
                        !transfer.equals(originBranch) && 
                        !transfer.equals(destinationBranch)) {
                        intermediateStations.add(transfer);
                    }
                }
            }
        }
        
        // 计算距离和时长
        double distance = calculateDistance(originBranch, destinationBranch, intermediateStations);
        Duration duration = Duration.ofHours((long)(distance / 60)); // 假设平均速度60km/h
        
        return new TransportRoute(originBranch, destinationBranch, intermediateStations, distance, duration);
    }
    
    /**
     * 随机选择一个目的网点
     */
    public Branch selectRandomDestinationBranch(Branch originBranch) {
        List<Branch> allBranches = branchRepository.findAll();
        List<Branch> possibleDestinations = allBranches.stream()
            .filter(b -> !b.equals(originBranch))
            .filter(b -> b.getBranchType() == BranchType.DESTINATION_BRANCH || 
                        b.getBranchType() == BranchType.TRANSFER_STATION)
            .collect(Collectors.toList());
        
        if (possibleDestinations.isEmpty()) {
            return allBranches.stream()
                .filter(b -> !b.equals(originBranch))
                .findFirst()
                .orElse(originBranch);
        }
        
        return possibleDestinations.get(random.nextInt(possibleDestinations.size()));
    }
    
    private double calculateDistance(Branch from, Branch to, List<Branch> intermediateStations) {
        double totalDistance = 0;
        
        // 起点到第一个中转站
        if (!intermediateStations.isEmpty()) {
            totalDistance += calculateSegmentDistance(from, intermediateStations.get(0));
            
            // 中转站之间的距离
            for (int i = 0; i < intermediateStations.size() - 1; i++) {
                totalDistance += calculateSegmentDistance(
                    intermediateStations.get(i), 
                    intermediateStations.get(i + 1));
            }
            
            // 最后一个中转站到终点
            totalDistance += calculateSegmentDistance(
                intermediateStations.get(intermediateStations.size() - 1), to);
        } else {
            // 直达
            totalDistance = calculateSegmentDistance(from, to);
        }
        
        return totalDistance;
    }
    
    private double calculateSegmentDistance(Branch from, Branch to) {
        if (from.getAddress().getCity().equals(to.getAddress().getCity())) {
            // 同城：30-100km
            return 30 + random.nextDouble() * 70;
        } else {
            // 跨城市：200-1000km
            return 200 + random.nextDouble() * 800;
        }
    }
}

