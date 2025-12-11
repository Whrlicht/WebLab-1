package com.logistics.domain.service;

import com.logistics.domain.model.Branch;
import java.util.*;
import java.util.Objects;

/**
 * 不可用路径管理服务
 * 记录两个站点之间不可用的路径
 */
public class UnavailableRouteService {
    // 存储不可用的路径对 (from, to) -> reason
    private final Map<RoutePair, String> unavailableRoutes = new HashMap<>();
    
    /**
     * 路径对（值对象）
     */
    public static class RoutePair {
        private final Branch from;
        private final Branch to;
        
        public RoutePair(Branch from, Branch to) {
            this.from = from;
            this.to = to;
        }
        
        public Branch getFrom() {
            return from;
        }
        
        public Branch getTo() {
            return to;
        }
        
        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            RoutePair routePair = (RoutePair) o;
            return Objects.equals(from, routePair.from) &&
                   Objects.equals(to, routePair.to);
        }
        
        @Override
        public int hashCode() {
            return Objects.hash(from, to);
        }
        
        @Override
        public String toString() {
            return from.getBranchName() + " -> " + to.getBranchName();
        }
    }
    
    /**
     * 标记路径为不可用
     */
    public void markRouteUnavailable(Branch from, Branch to, String reason) {
        RoutePair route = new RoutePair(from, to);
        unavailableRoutes.put(route, reason);
        System.out.println("Route marked as unavailable: " + route + " - Reason: " + reason);
    }
    
    /**
     * 检查路径是否可用
     */
    public boolean isRouteAvailable(Branch from, Branch to) {
        RoutePair route = new RoutePair(from, to);
        return !unavailableRoutes.containsKey(route);
    }
    
    /**
     * 获取路径不可用的原因
     */
    public Optional<String> getUnavailableReason(Branch from, Branch to) {
        RoutePair route = new RoutePair(from, to);
        return Optional.ofNullable(unavailableRoutes.get(route));
    }
    
    /**
     * 标记路径为可用（恢复路径）
     */
    public void markRouteAvailable(Branch from, Branch to) {
        RoutePair route = new RoutePair(from, to);
        unavailableRoutes.remove(route);
        System.out.println("Route marked as available: " + route);
    }
    
    /**
     * 获取所有不可用的路径
     */
    public Map<RoutePair, String> getAllUnavailableRoutes() {
        return new HashMap<>(unavailableRoutes);
    }
    
    /**
     * 检查路径段是否在不可用列表中
     * 用于检查路径规划中的每个路径段
     */
    public boolean containsUnavailableSegment(List<Branch> path) {
        if (path == null || path.size() < 2) {
            return false;
        }
        
        for (int i = 0; i < path.size() - 1; i++) {
            Branch from = path.get(i);
            Branch to = path.get(i + 1);
            if (!isRouteAvailable(from, to)) {
                return true;
            }
        }
        
        return false;
    }
}

