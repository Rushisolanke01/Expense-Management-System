package com.expensemanager.service;
import com.expensemanager.entity.Branch;
import com.expensemanager.repository.BranchRepository;
import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;


@Service
public class BranchService {

    private final BranchRepository branchRepository;
    public BranchService(BranchRepository branchRepository){
        this.branchRepository = branchRepository;


    }
    public List<Branch>getAllBranches(){
        return branchRepository.findAll();
    }
    public Branch getBranchById(Long id){
        return branchRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Branch not found"));

    }
    public Branch createBranch(Branch branch){
        branch.setId(null);
        return branchRepository.save(branch);
    }
    public Branch updateBranch(Long id,Branch branch){
        Branch existingBranch = getBranchById(id);
        existingBranch.setBranchName(branch.getBranchName());
        existingBranch.setLocation(branch.getLocation());
        return branchRepository.save(existingBranch);

    }
    public void deleteBranch(Long id){
        Branch branch= getBranchById(id);
        branchRepository.delete(branch);
    }
}


