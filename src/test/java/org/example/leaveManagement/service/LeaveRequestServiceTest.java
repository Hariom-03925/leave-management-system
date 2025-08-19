package org.example.leaveManagement.service;

import org.example.leaveManagement.model.Employee;
import org.example.leaveManagement.model.LeaveRequest;
import org.example.leaveManagement.repository.EmployeeRepository;
import org.example.leaveManagement.repository.LeaveRequestRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class LeaveRequestServiceTest {

    @Mock
    private LeaveRequestRepository leaveRepo;

    @Mock
    private EmployeeRepository employeeRepo;

    @InjectMocks
    private LeaveRequestService leaveRequestService;

    private Employee employee;

    @BeforeEach
    public void setup() {
        MockitoAnnotations.openMocks(this);
        employee = new Employee();
        employee.setId(1L);
        employee.setLeaveBalance(20);
    }

    @Test
    public void applyLeave_success() {
        LocalDate start = LocalDate.of(2025, 8, 20);
        LocalDate end = LocalDate.of(2025, 8, 22);

        when(employeeRepo.findById(1L)).thenReturn(Optional.of(employee));
        when(leaveRepo.save(any(LeaveRequest.class))).thenAnswer(i -> i.getArgument(0));

        LeaveRequest leaveRequest = leaveRequestService.applyLeave(1L, start, end);

        assertNotNull(leaveRequest);
        assertEquals(employee, leaveRequest.getEmployee());
        assertEquals(start, leaveRequest.getStartDate());
        assertEquals(end, leaveRequest.getEndDate());
        assertEquals(LeaveRequest.Status.PENDING, leaveRequest.getStatus());
    }

    @Test
    public void applyLeave_throwsException_whenDatesInvalid() {
        assertThrows(IllegalArgumentException.class, () ->
                leaveRequestService.applyLeave(1L, null, LocalDate.now()));

        assertThrows(IllegalArgumentException.class, () ->
                leaveRequestService.applyLeave(1L, LocalDate.now(), LocalDate.of(2024,1,1)));
    }

    @Test
    public void applyLeave_throwsException_whenEmployeeNotFound() {
        when(employeeRepo.findById(anyLong())).thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class, () ->
                leaveRequestService.applyLeave(99L, LocalDate.now(), LocalDate.now().plusDays(1)));
        assertEquals("Employee not found", ex.getMessage());
    }

    @Test
    public void approveLeave_success() {
        LeaveRequest leave = LeaveRequest.builder()
                .id(1L)
                .employee(employee)
                .startDate(LocalDate.of(2025, 8, 20))
                .endDate(LocalDate.of(2025, 8, 22))
                .status(LeaveRequest.Status.PENDING)
                .build();

        when(leaveRepo.findById(1L)).thenReturn(Optional.of(leave));
        when(employeeRepo.save(any(Employee.class))).thenAnswer(i -> i.getArgument(0));
        when(leaveRepo.save(any(LeaveRequest.class))).thenAnswer(i -> i.getArgument(0));

        LeaveRequest approved = leaveRequestService.approveLeave(1L);

        assertEquals(LeaveRequest.Status.APPROVED, approved.getStatus());
        assertEquals(17, approved.getEmployee().getLeaveBalance()); // 20 - 3 days
    }

    @Test
    public void approveLeave_throwsException_whenLeaveRequestNotFound() {
        when(leaveRepo.findById(anyLong())).thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> leaveRequestService.approveLeave(123L));
        assertEquals("Leave request not found", ex.getMessage());
    }

    @Test
    public void approveLeave_throwsException_whenAlreadyProcessed() {
        LeaveRequest leave = LeaveRequest.builder()
                .status(LeaveRequest.Status.APPROVED).build();

        when(leaveRepo.findById(anyLong())).thenReturn(Optional.of(leave));

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> leaveRequestService.approveLeave(1L));
        assertEquals("Leave already processed", ex.getMessage());
    }

    @Test
    public void rejectLeave_success() {
        LeaveRequest leave = LeaveRequest.builder()
                .id(1L)
                .status(LeaveRequest.Status.PENDING)
                .build();

        when(leaveRepo.findById(1L)).thenReturn(Optional.of(leave));
        when(leaveRepo.save(any(LeaveRequest.class))).thenAnswer(i -> i.getArgument(0));

        LeaveRequest rejected = leaveRequestService.rejectLeave(1L);

        assertEquals(LeaveRequest.Status.REJECTED, rejected.getStatus());
    }

    @Test
    public void rejectLeave_throwsException_whenLeaveRequestNotFound() {
        when(leaveRepo.findById(anyLong())).thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> leaveRequestService.rejectLeave(123L));
        assertEquals("Leave request not found", ex.getMessage());
    }

    @Test
    public void getLeaveBalance_success() {
        when(employeeRepo.findById(1L)).thenReturn(Optional.of(employee));

        int balance = leaveRequestService.getLeaveBalance(1L);

        assertEquals(20, balance);
    }

    @Test
    public void getLeaveBalance_throwsException_whenEmployeeNotFound() {
        when(employeeRepo.findById(anyLong())).thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> leaveRequestService.getLeaveBalance(123L));
        assertEquals("Employee not found", ex.getMessage());
    }
}
