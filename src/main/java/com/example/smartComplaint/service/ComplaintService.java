package com.example.smartComplaint.service;
import com.example.smartComplaint.entity.Complaint;
import com.example.smartComplaint.entity.ComplaintStatus;
import com.example.smartComplaint.entity.User;
import com.example.smartComplaint.exception.BadRequestException;
import com.example.smartComplaint.repository.ComplaintRepository;
import com.example.smartComplaint.repository.UserRepository;
import org.springframework.stereotype.Service;
import com.example.smartComplaint.dto.*;

import java.util.List;

@Service
public class ComplaintService {

    private final ComplaintRepository complaintRepository;
    private final UserRepository userRepository;

    public ComplaintService(ComplaintRepository complaintRepository,
                            UserRepository userRepository) {
        this.complaintRepository = complaintRepository;
        this.userRepository = userRepository;
    }

    public void createComplaint(ComplaintRequest request) {

        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new BadRequestException("User not found"));

        Complaint complaint = new Complaint();
        complaint.setCategory(request.getCategory());
        complaint.setDescription(request.getDescription());
        complaint.setPriority(request.getPriority());
        complaint.setStatus(ComplaintStatus.OPEN); // default
        complaint.setUser(user);

        complaintRepository.save(complaint);
    }

    public List<Complaint> getUserComplaints(Long userId) {
        return complaintRepository.findByUserId(userId);
    }

    public List<Complaint> getAllComplaints(Long adminId) {

        User admin = userRepository.findById(adminId)
                .orElseThrow(() -> new BadRequestException("Admin not found"));

        if (!admin.getRole().getName().equalsIgnoreCase("ADMIN")) {
            throw new BadRequestException("Access denied");
        }

        return complaintRepository.findAll();
    }

    public void updateComplaintStatus(UpdateStatusRequest request) {

        User admin = userRepository.findById(request.getAdminId())
                .orElseThrow(() -> new BadRequestException("Admin not found"));


        if (!admin.getRole().getName().equalsIgnoreCase("ADMIN")) {
            throw new BadRequestException("Only admin can update status");
        }

        Complaint complaint = complaintRepository.findById(request.getComplaintId())
                .orElseThrow(() -> new BadRequestException("Complaint not found"));

        ComplaintStatus status;
        try {
            status = ComplaintStatus.valueOf(request.getStatus().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new BadRequestException("Invalid status value");
        }

        complaint.setStatus(status);

        complaintRepository.save(complaint);
    }

    public void assignComplaintToStaff(AssignComplaintRequest request) {

        User admin = userRepository.findById(request.getAdminId())
                .orElseThrow(() -> new BadRequestException("Admin not found"));

        if (!admin.getRole().getName().equals("ADMIN")) {
            throw new BadRequestException("Only admin can assign complaints");
        }

        User staff = userRepository.findById(request.getStaffId())
                .orElseThrow(() -> new BadRequestException("Staff not found"));

        if (!staff.getRole().getName().equals("STAFF")) {
            throw new BadRequestException("User is not staff");
        }

        Complaint complaint = complaintRepository.findById(request.getComplaintId())
                .orElseThrow(() -> new BadRequestException("Complaint not found"));

        complaint.setStaff(staff);
        complaint.setStatus(ComplaintStatus.IN_PROGRESS);

        complaintRepository.save(complaint);
    }

    public List<Complaint> getStaffComplaints(Long staffId) {

        User staff = userRepository.findById(staffId)
                .orElseThrow(() -> new BadRequestException("Staff not found"));

        if (!staff.getRole().getName().equals("STAFF")) {
            throw new BadRequestException("Access denied. Not a staff user");
        }

        return complaintRepository.findByStaffId(staffId);
    }

    public void staffUpdateComplaintStatus(StaffUpdateStatusRequest request) {

        User staff = userRepository.findById(request.getStaffId())
                .orElseThrow(() -> new BadRequestException("Staff not found"));

        if (!staff.getRole().getName().equals("STAFF")) {
            throw new BadRequestException("Only staff can update complaint status");
        }

        Complaint complaint = complaintRepository.findById(request.getComplaintId())
                .orElseThrow(() -> new BadRequestException("Complaint not found"));

        // Optional: check if complaint is assigned to this staff
        if (complaint.getStaff() == null || !complaint.getStaff().getId().equals(staff.getId())) {
            throw new BadRequestException("This complaint is not assigned to this staff");
        }

        ComplaintStatus status = ComplaintStatus.valueOf(request.getStatus().toUpperCase());
        complaint.setStatus(status);

        complaintRepository.save(complaint);
    }



}
