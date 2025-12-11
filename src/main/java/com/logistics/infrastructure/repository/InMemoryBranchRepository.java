package com.logistics.infrastructure.repository;

import com.logistics.domain.model.Branch;
import com.logistics.domain.model.BranchType;
import com.logistics.domain.repository.BranchRepository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 内存实现的网点仓库
 */
public class InMemoryBranchRepository implements BranchRepository {
    private final Map<String, Branch> branchesById = new HashMap<>();
    
    @Override
    public void save(Branch branch) {
        branchesById.put(branch.getBranchId(), branch);
    }
    
    @Override
    public Optional<Branch> findById(String branchId) {
        return Optional.ofNullable(branchesById.get(branchId));
    }
    
    @Override
    public List<Branch> findAll() {
        return new ArrayList<>(branchesById.values());
    }
    
    @Override
    public List<Branch> findByCity(String city) {
        return branchesById.values().stream()
            .filter(b -> b.getAddress().getCity().equals(city))
            .collect(Collectors.toList());
    }
    
    @Override
    public List<Branch> findTransferStations() {
        return branchesById.values().stream()
            .filter(b -> b.getBranchType() == BranchType.TRANSFER_STATION)
            .collect(Collectors.toList());
    }
}

