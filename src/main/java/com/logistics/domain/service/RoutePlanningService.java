package com.logistics.domain.service;

import com.logistics.domain.model.Branch;
import com.logistics.domain.model.TransportRoute;
import com.logistics.domain.repository.BranchRepository;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

/**
 * 路径规划服务
 */
public class RoutePlanningService {
    private final BranchRepository branchRepository;
    private final Random random;
    private UnavailableRouteService unavailableRouteService;
    
    public RoutePlanningService() {
        // 默认构造函数，需要在使用前设置branchRepository
        this.branchRepository = null;
        this.random = new Random();
    }
    
    public RoutePlanningService(BranchRepository branchRepository) {
        this.branchRepository = branchRepository;
        this.random = new Random();
    }
    
    public void setUnavailableRouteService(UnavailableRouteService unavailableRouteService) {
        this.unavailableRouteService = unavailableRouteService;
    }
    
    /**
     * 规划从起始网点到目的网点的运输路线
     * 可能包含0-2个中转站，增加随机性
     * 会考虑不可用路径，避免使用被标记为不可用的路径段
     */
    public TransportRoute planRoute(Branch originBranch, Branch destinationBranch) {
        // 首先尝试直达路径
        if (unavailableRouteService == null || unavailableRouteService.isRouteAvailable(originBranch, destinationBranch)) {
            // 直达路径可用，检查是否需要中转
            List<Branch> intermediateStations = planRouteWithTransfers(originBranch, destinationBranch);
            if (intermediateStations != null) {
                double totalDistance = calculateTotalDistance(originBranch, destinationBranch, intermediateStations);
                Duration totalDuration = Duration.ZERO;
                return new TransportRoute(originBranch, destinationBranch, intermediateStations, totalDistance, totalDuration);
            }
        }
        
        // 直达路径不可用或需要中转，尝试通过中转站
        return planRouteWithTransfersAvoidingUnavailable(originBranch, destinationBranch);
    }
    
    /**
     * 规划包含中转站的路径（不考虑不可用路径）
     */
    private List<Branch> planRouteWithTransfers(Branch originBranch, Branch destinationBranch) {
        List<Branch> intermediateStations = new ArrayList<>();
        
        // 随机决定是否需要中转站（50%概率需要中转，增加随机性）
        boolean needTransfer = random.nextDouble() < 0.5;
        
        if (needTransfer && branchRepository != null) {
            // 查找可用的中转站
            List<Branch> availableTransferStations = branchRepository.findTransferStations();
            
            if (!availableTransferStations.isEmpty()) {
                // 随机选择1-2个中转站
                int transferCount = random.nextInt(2) + 1; // 1 or 2
                
                // 过滤掉起点和终点
                List<Branch> validTransferStations = availableTransferStations.stream()
                    .filter(b -> !b.equals(originBranch) && !b.equals(destinationBranch))
                    .collect(Collectors.toList());
                
                if (!validTransferStations.isEmpty()) {
                    // 打乱中转站列表，确保随机性
                    List<Branch> shuffledStations = new ArrayList<>(validTransferStations);
                    java.util.Collections.shuffle(shuffledStations, random);
                    
                    // 随机选择1-2个中转站
                    for (int i = 0; i < transferCount && i < shuffledStations.size() && intermediateStations.size() < 2; i++) {
                        Branch transfer = shuffledStations.get(i);
                        if (!intermediateStations.contains(transfer)) {
                            intermediateStations.add(transfer);
                        }
                    }
                }
            }
        }
        
        return intermediateStations;
    }
    
    /**
     * 规划路径，避开不可用的路径段
     */
    private TransportRoute planRouteWithTransfersAvoidingUnavailable(Branch originBranch, Branch destinationBranch) {
        if (branchRepository == null || unavailableRouteService == null) {
            // 如果没有不可用路径服务，使用默认规划
            List<Branch> intermediateStations = planRouteWithTransfers(originBranch, destinationBranch);
            double totalDistance = calculateTotalDistance(originBranch, destinationBranch, intermediateStations);
            Duration totalDuration = Duration.ZERO;
            return new TransportRoute(originBranch, destinationBranch, intermediateStations, totalDistance, totalDuration);
        }
        
        // 查找可用的中转站
        List<Branch> availableTransferStations = branchRepository.findTransferStations();
        List<Branch> validTransferStations = availableTransferStations.stream()
            .filter(b -> !b.equals(originBranch) && !b.equals(destinationBranch))
            .collect(Collectors.toList());
        
        // 尝试找到一条避开不可用路径的路径
        for (int attempts = 0; attempts < 10; attempts++) {
            List<Branch> intermediateStations = new ArrayList<>();
            
            // 随机选择1-2个中转站
            int transferCount = random.nextInt(2) + 1;
            List<Branch> shuffledStations = new ArrayList<>(validTransferStations);
            java.util.Collections.shuffle(shuffledStations, random);
            
            for (int i = 0; i < transferCount && i < shuffledStations.size() && intermediateStations.size() < 2; i++) {
                Branch transfer = shuffledStations.get(i);
                if (!intermediateStations.contains(transfer)) {
                    intermediateStations.add(transfer);
                }
            }
            
            // 构建完整路径
            List<Branch> fullPath = new ArrayList<>();
            fullPath.add(originBranch);
            fullPath.addAll(intermediateStations);
            fullPath.add(destinationBranch);
            
            // 检查路径是否包含不可用段
            if (!unavailableRouteService.containsUnavailableSegment(fullPath)) {
                double totalDistance = calculateTotalDistance(originBranch, destinationBranch, intermediateStations);
                Duration totalDuration = Duration.ZERO;
                return new TransportRoute(originBranch, destinationBranch, intermediateStations, totalDistance, totalDuration);
            }
        }
        
        // 如果找不到完全避开不可用路径的路径，返回一个默认路径（可能需要人工处理）
        System.out.println("Warning: Could not find route avoiding unavailable segments, using default route");
        List<Branch> intermediateStations = planRouteWithTransfers(originBranch, destinationBranch);
        double totalDistance = calculateTotalDistance(originBranch, destinationBranch, intermediateStations);
        Duration totalDuration = Duration.ZERO;
        return new TransportRoute(originBranch, destinationBranch, intermediateStations, totalDistance, totalDuration);
    }
    
    private double calculateTotalDistance(Branch origin, Branch destination, List<Branch> intermediateStations) {
        double totalDistance = 0;
        
        if (intermediateStations.isEmpty()) {
            // 直达
            totalDistance = calculateSegmentDistance(origin, destination);
        } else {
            // 起点到第一个中转站
            totalDistance += calculateSegmentDistance(origin, intermediateStations.get(0));
            
            // 中转站之间的距离
            for (int i = 0; i < intermediateStations.size() - 1; i++) {
                totalDistance += calculateSegmentDistance(
                    intermediateStations.get(i), 
                    intermediateStations.get(i + 1));
            }
            
            // 最后一个中转站到终点
            totalDistance += calculateSegmentDistance(
                intermediateStations.get(intermediateStations.size() - 1), destination);
        }
        
        return totalDistance;
    }
    
    private double calculateSegmentDistance(Branch from, Branch to) {
        // 简化的距离计算，实际应该使用地理坐标计算
        if (from.getAddress().getCity().equals(to.getAddress().getCity())) {
            // 同城：30-100km
            return 30 + random.nextDouble() * 70;
        } else {
            // 跨城市：200-1000km
            return 200 + random.nextDouble() * 800;
        }
    }
}

