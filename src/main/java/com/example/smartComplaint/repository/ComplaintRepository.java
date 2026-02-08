package com.example.smartComplaint.repository;

import com.example.smartComplaint.entity.Complaint;
import com.example.smartComplaint.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ComplaintRepository extends JpaRepository<Complaint, Long> {

    List<Complaint> findByUser(User user);
    List<Complaint> findByStaffId(Long staffId);
    List<Complaint> findByUserId(Long userId);
}

