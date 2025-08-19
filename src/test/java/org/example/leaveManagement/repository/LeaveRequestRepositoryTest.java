package org.example.leaveManagement.repository;

import org.example.leaveManagement.model.Employee;
import org.example.leaveManagement.model.LeaveRequest;
import org.example.leaveManagement.model.LeaveRequest.Status;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
public class LeaveRequestRepositoryTest {

    @Autowired
    private LeaveRequestRepository leaveRequestRepository;

    @Autowired
    private EmployeeRepository employeeRepository;

    @Test
    public void findByEmployeeIdAndDateRange_returnsOverlappingLeaves() {
        Employee employee = new Employee();
        employee.setName("Alice");

        employee.setLeaveBalance(20);
        employee = employeeRepository.save(employee);


        LeaveRequest leave1 = LeaveRequest.builder()
                .employee(employee)
                .startDate(LocalDate.of(2025, 8, 10))
                .endDate(LocalDate.of(2025, 8, 15))
                .status(Status.PENDING)
                .build();
        leaveRequestRepository.save(leave1);

        LeaveRequest leave2 = LeaveRequest.builder()
                .employee(employee)
                .startDate(LocalDate.of(2025, 9, 1))
                .endDate(LocalDate.of(2025, 9, 5))
                .status(Status.PENDING)
                .build();
        leaveRequestRepository.save(leave2);


        List<LeaveRequest> results = leaveRequestRepository.findByEmployee_IdAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
                employee.getId(),
                LocalDate.of(2025, 8, 20),
                LocalDate.of(2025, 8, 12));


        assertThat(results).hasSize(1);
        assertThat(results.get(0).getId()).isEqualTo(leave1.getId());
    }
}
