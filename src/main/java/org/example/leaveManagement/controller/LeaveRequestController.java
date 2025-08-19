package org.example.leaveManagement.controller;

import org.example.leaveManagement.model.LeaveRequest;
import org.example.leaveManagement.service.LeaveRequestService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/leaves")
public class LeaveRequestController {
    @Autowired
    private LeaveRequestService leaveService;

    @PostMapping("/apply")
    public LeaveRequest applyLeave(@RequestParam Long empId,
                                   @RequestParam String startDate,
                                   @RequestParam String endDate) {
        return leaveService.applyLeave(empId,
                LocalDate.parse(startDate),
                LocalDate.parse(endDate));
    }

    @PostMapping("/{id}/approve")
    public LeaveRequest approveLeave(@PathVariable Long id) {
        return leaveService.approveLeave(id);
    }

    @PostMapping("/{id}/reject")
    public LeaveRequest rejectLeave(@PathVariable Long id) {
        return leaveService.rejectLeave(id);
    }

    @GetMapping("/balance/{empId}")
    public int getLeaveBalance(@PathVariable Long empId) {
        return leaveService.getLeaveBalance(empId);
    }
}
