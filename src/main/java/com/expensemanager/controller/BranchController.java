package com.expensemanager.controller;


import com.expensemanager.entity.Branch;
import com.expensemanager.service.BranchService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/branches")
public class BranchController {
    private final BranchService branchService;
    public BranchController(BranchService branchService){
        this.branchService=branchService;
    }
    @GetMapping
    public List<Branch> getAllBranches(){
        return branchService.getAllBranches();
    }
    @GetMapping("/{id}")
    public Branch getBranchById(@PathVariable Long id){
        return branchService.getBranchById(id);

    }
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Branch createBranch(@RequestBody Branch branch){
        return branchService.createBranch(branch);
    }
    @PutMapping("/{id}")
    public Branch updateBranch(@PathVariable Long id,@RequestBody Branch branch){
        return branchService.updateBranch(id,branch);
    }
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteBranch(@PathVariable Long id){
        branchService.deleteBranch(id);
    }

}
