package com.academic.erp.security;

import com.academic.erp.entity.Employee;
import com.academic.erp.exception.ResourceNotFoundException;
import com.academic.erp.repository.EmployeeRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RoleService {
    private final EmployeeRepository employees;
    private final String adminDepartment;
    public RoleService(EmployeeRepository employees, @Value("${app.admin-department:Outreach}") String adminDepartment) {
        this.employees = employees; this.adminDepartment = adminDepartment;
    }
    @Transactional(readOnly = true)
    public String roleFor(String email) {
        if (email == null || email.isBlank()) throw new ResourceNotFoundException("Google account did not provide an e-mail address");
        Employee employee = employees.findByEmailIgnoreCase(email.trim())
            .orElseThrow(() -> new ResourceNotFoundException("This Google account is not registered as an employee"));
        return employee.getDepartment().getName().equalsIgnoreCase(adminDepartment) ? "ROLE_ADMIN" : "ROLE_USER";
    }
}
