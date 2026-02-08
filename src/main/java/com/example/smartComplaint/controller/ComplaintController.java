package com.example.smartComplaint.controller;
import com.example.smartComplaint.entity.Complaint;
import com.example.smartComplaint.service.ComplaintService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.example.smartComplaint.dto.*;

import java.util.List;

@RestController
@RequestMapping("/api/complaints")
public class ComplaintController {

    private final ComplaintService complaintService;

    public ComplaintController(ComplaintService complaintService) {
        this.complaintService = complaintService;
    }

    @PostMapping
    public ResponseEntity<String> raiseComplaint(
            @Valid @RequestBody ComplaintRequest request) {

        complaintService.createComplaint(request);
        return ResponseEntity.ok("Complaint registered successfully");
    }

    @GetMapping("/user/{userId}")
    public List<Complaint> getUserComplaints(@PathVariable Long userId) {
        return complaintService.getUserComplaints(userId);
    }

    @GetMapping("/admin/{adminId}")
    public List<Complaint> getAllComplaints(@PathVariable Long adminId) {
        return complaintService.getAllComplaints(adminId);
    }

    @PostMapping("/status")
    public String updateStatus(@RequestBody UpdateStatusRequest request) {
        complaintService.updateComplaintStatus(request);
        return "Complaint status updated";
    }

    @PostMapping("/assign")
    public String assignComplaint(@RequestBody AssignComplaintRequest request) {
        complaintService.assignComplaintToStaff(request);
        return "Complaint assigned to staff";
    }

    @GetMapping("/staff/{staffId}")
    public List<Complaint> getStaffComplaints(@PathVariable Long staffId) {
        return complaintService.getStaffComplaints(staffId);
    }

    @PostMapping("/staff/status")
    public String staffUpdateStatus(@RequestBody StaffUpdateStatusRequest request) {
        complaintService.staffUpdateComplaintStatus(request);
        return "Complaint status updated by staff";
    }

}
