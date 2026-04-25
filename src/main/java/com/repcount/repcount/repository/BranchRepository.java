package com.repcount.repcount.repository;

import com.repcount.repcount.model.Branch;
import com.repcount.repcount.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BranchRepository extends JpaRepository<Branch, Long> {

    List<Branch> findByOwner(User owner);

    List<Branch> findByOwnerId(Long ownerId);
}