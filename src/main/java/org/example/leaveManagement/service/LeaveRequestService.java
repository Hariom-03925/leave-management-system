package org.example.leaveManagement.service;

import org.example.leaveManagement.model.Employee;
import org.example.leaveManagement.model.LeaveRequest;
import org.example.leaveManagement.repository.EmployeeRepository;
import org.example.leaveManagement.repository.LeaveRequestRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

@Service
public class LeaveRequestService {
    @Autowired
    private  LeaveRequestRepository leaveRepo;

    @Autowired
    private  EmployeeRepository employeeRepo;

    public LeaveRequest applyLeave(Long empId, LocalDate startDate, LocalDate endDate) {
        if (startDate == null || endDate == null) {
            throw new IllegalArgumentException("Start date and End date must not be null");
        }
        if (endDate.isBefore(startDate)) {
            throw new IllegalArgumentException("End date cannot be before start date");
        }

        Employee emp = employeeRepo.findById(empId)
                .orElseThrow(() -> new RuntimeException("Employee not found"));

        LeaveRequest leave = LeaveRequest.builder()
                .employee(emp)
                .startDate(startDate)
                .endDate(endDate)
                .status(LeaveRequest.Status.PENDING)
                .build();

        return leaveRepo.save(leave);
    }


    public LeaveRequest approveLeave(Long leaveId) {
        LeaveRequest leave = leaveRepo.findById(leaveId)
                .orElseThrow(() -> new RuntimeException("Leave request not found"));

        if (leave.getStatus() != LeaveRequest.Status.PENDING) {
            throw new RuntimeException("Leave already processed");
        }

        int days = (int) ChronoUnit.DAYS.between(leave.getStartDate(), leave.getEndDate()) + 1;
        Employee emp = leave.getEmployee();
        emp.setLeaveBalance(emp.getLeaveBalance() - days);
        employeeRepo.save(emp);

        leave.setStatus(LeaveRequest.Status.APPROVED);
        return leaveRepo.save(leave);
    }

    public LeaveRequest rejectLeave(Long leaveId) {
        LeaveRequest leave = leaveRepo.findById(leaveId)
                .orElseThrow(() -> new RuntimeException("Leave request not found"));
        leave.setStatus(LeaveRequest.Status.REJECTED);
        return leaveRepo.save(leave);
    }

    public int getLeaveBalance(Long empId) {
        return employeeRepo.findById(empId)
                .map(Employee::getLeaveBalance)
                .orElseThrow(() -> new RuntimeException("Employee not found"));
    }
}
