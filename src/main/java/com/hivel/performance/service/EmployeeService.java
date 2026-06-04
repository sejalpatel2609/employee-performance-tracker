package com.hivel.performance.service;

import com.hivel.performance.dto.Requests.CreateEmployeeRequest;
import com.hivel.performance.dto.Responses.EmployeeResponse;
import com.hivel.performance.entity.Employee;
import com.hivel.performance.exception.ResourceNotFoundException;
import com.hivel.performance.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EmployeeService {

    private final EmployeeRepository employeeRepository;

    @Transactional
    public EmployeeResponse createEmployee(CreateEmployeeRequest req) {
        Employee employee = Employee.builder()
                .name(req.name())
                .department(req.department())
                .role(req.role())
                .joiningDate(req.joiningDate())
                .build();
        return toResponse(employeeRepository.save(employee));
    }

    @Transactional(readOnly = true)
    public List<EmployeeResponse> filterByDepartmentAndMinRating(String department, double minRating) {
        if (minRating < 1 || minRating > 5) {
            throw new IllegalArgumentException("minRating must be between 1 and 5");
        }
        return employeeRepository
                .findByDepartmentAndMinAvgRating(department, minRating)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public Employee getOrThrow(Long id) {
        return employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee", id));
    }

    private EmployeeResponse toResponse(Employee e) {
        return new EmployeeResponse(e.getId(), e.getName(), e.getDepartment(), e.getRole(), e.getJoiningDate());
    }
}
