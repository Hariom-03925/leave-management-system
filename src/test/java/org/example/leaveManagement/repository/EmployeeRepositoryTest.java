package org.example.leaveManagement.repository;

import org.example.leaveManagement.model.Employee;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
public class EmployeeRepositoryTest {

    @Autowired
    private EmployeeRepository employeeRepository;

    @Test
    public void findByEmail_returnsEmployee_whenEmailExists() {
        Employee employee = new Employee();
        employee.setName("Alice");
        employee.setEmail("alice@examplee.com");
        employee.setLeaveBalance(15);
        employeeRepository.save(employee);

        Optional<Employee> found = employeeRepository.findByEmail("alice@examplee.com");

        assertThat(found).isPresent();
        assertThat(found.get().getName()).isEqualTo("Alice");
    }

    @Test
    public void findByEmail_returnsEmpty_whenEmailDoesNotExist() {
        Optional<Employee> found = employeeRepository.findByEmail("nonexistent@example.com");

        assertThat(found).isNotPresent();
    }
}
