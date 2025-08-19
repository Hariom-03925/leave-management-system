package org.example.leaveManagement.controller;

import org.example.leaveManagement.model.LeaveRequest;
import org.example.leaveManagement.service.LeaveRequestService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

import java.time.LocalDate;

import static org.mockito.BDDMockito.given;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(LeaveRequestController.class)
public class LeaveRequestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private LeaveRequestService leaveService;

    @Test
    public void applyLeave_returnsLeaveRequest_whenSuccess() throws Exception {
        LeaveRequest stub = new LeaveRequest();
        stub.setId(1L);
        stub.setStartDate(LocalDate.of(2025, 8, 20));
        stub.setEndDate(LocalDate.of(2025, 8, 22));

        given(leaveService.applyLeave(eq(10L), any(LocalDate.class), any(LocalDate.class))).willReturn(stub);

        mockMvc.perform(MockMvcRequestBuilders.post("/leaves/apply")
                        .param("empId", "10")
                        .param("startDate", "2025-08-20")
                        .param("endDate", "2025-08-22")
                        .contentType(MediaType.APPLICATION_JSON)
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L));
    }
    @Test
    public void approveLeave_returnsLeaveRequest_whenSuccess() throws Exception {
        LeaveRequest stub = new LeaveRequest();
        stub.setId(2L);
        stub.setStatus(LeaveRequest.Status.APPROVED);

        given(leaveService.approveLeave(2L)).willReturn(stub);

        mockMvc.perform(MockMvcRequestBuilders.post("/leaves/2/approve"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("APPROVED"));
    }

    @Test
    public void rejectLeave_returnsLeaveRequest_whenSuccess() throws Exception {
        LeaveRequest stub = new LeaveRequest();
        stub.setId(3L);
        stub.setStatus(LeaveRequest.Status.REJECTED);

        given(leaveService.rejectLeave(3L)).willReturn(stub);

        mockMvc.perform(MockMvcRequestBuilders.post("/leaves/3/reject"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("REJECTED"));
    }

    @Test
    public void getLeaveBalance_returnsBalance_whenSuccess() throws Exception {
        given(leaveService.getLeaveBalance(99L)).willReturn(13);

        mockMvc.perform(MockMvcRequestBuilders.get("/leaves/balance/99"))
                .andExpect(status().isOk())
                .andExpect(content().string("13"));
    }

}
