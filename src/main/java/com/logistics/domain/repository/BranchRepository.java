package com.logistics.domain.repository;

import com.logistics.domain.model.Branch;

import java.util.List;
import java.util.Optional;

/**
 * 网点仓库接口
 */
public interface BranchRepository {
    /**
     * 保存网点
     */
    void save(Branch branch);
    
    /**
     * 根据ID查找网点
     */
    Optional<Branch> findById(String branchId);
    
    /**
     * 查找所有网点
     */
    List<Branch> findAll();
    
    /**
     * 根据城市查找网点
     */
    List<Branch> findByCity(String city);
    
    /**
     * 查找中转站
     */
    List<Branch> findTransferStations();
}

