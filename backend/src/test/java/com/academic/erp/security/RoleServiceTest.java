package com.academic.erp.security;

import com.academic.erp.entity.Department;
import com.academic.erp.entity.Employee;
import com.academic.erp.exception.ResourceNotFoundException;
import com.academic.erp.repository.EmployeeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RoleServiceTest {
    @Mock EmployeeRepository employees;
    private RoleService roleService;

    @BeforeEach void setUp() { roleService = new RoleService(employees, "Outreach"); }

    @Test void outreachEmployeeReceivesAdminRole() {
        Employee employee = mock(Employee.class);
        Department department = mock(Department.class);
        when(employees.findByEmailIgnoreCase("outreach@college.edu")).thenReturn(Optional.of(employee));
        when(employee.getDepartment()).thenReturn(department);
        when(department.getName()).thenReturn("Outreach");
        assertEquals("ROLE_ADMIN", roleService.roleFor("outreach@college.edu"));
    }

    @Test void outreachDepartmentMatchIsCaseInsensitiveAndEmailIsTrimmed() {
        Employee employee = mock(Employee.class);
        Department department = mock(Department.class);
        when(employees.findByEmailIgnoreCase("outreach@college.edu")).thenReturn(Optional.of(employee));
        when(employee.getDepartment()).thenReturn(department);
        when(department.getName()).thenReturn("OUTREACH");
        assertEquals("ROLE_ADMIN", roleService.roleFor("  outreach@college.edu  "));
    }

    @Test void otherDepartmentReceivesNormalUserRole() {
        Employee employee = mock(Employee.class);
        Department department = mock(Department.class);
        when(employees.findByEmailIgnoreCase("faculty@college.edu")).thenReturn(Optional.of(employee));
        when(employee.getDepartment()).thenReturn(department);
        when(department.getName()).thenReturn("Computer Science");
        assertEquals("ROLE_USER", roleService.roleFor("faculty@college.edu"));
    }

    @Test void unregisteredEmployeeIsRejected() {
        when(employees.findByEmailIgnoreCase("unknown@college.edu")).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> roleService.roleFor("unknown@college.edu"));
    }

    @Test void blankOrMissingEmailIsRejectedBeforeDatabaseLookup() {
        assertThrows(ResourceNotFoundException.class, () -> roleService.roleFor(" "));
        assertThrows(ResourceNotFoundException.class, () -> roleService.roleFor(null));
        verifyNoInteractions(employees);
    }
}
