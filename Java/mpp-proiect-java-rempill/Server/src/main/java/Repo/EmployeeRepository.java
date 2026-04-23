package Repo;

import Domain.Employee;

import java.util.Optional;

public interface EmployeeRepository extends Repository<Employee, Long> {
    Optional<Employee> findByUsername(String username);
}
