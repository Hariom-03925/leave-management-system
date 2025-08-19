package org.example.leaveManagement.repository;

import org.example.leaveManagement.model.LeaveRequest;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;


    public interface LeaveRequestRepository extends JpaRepository<LeaveRequest, Long> {

        List<LeaveRequest> findByEmployee_IdAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
                Long employeeId, LocalDate end, LocalDate start);
    }
