package Repo;

import Utils.JdbcTools;
import Utils.RepoException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.sql.Connection;
import java.util.List;
import java.util.Optional;
import java.util.Properties;

import Domain.Employee;

public class EmployeeRepo implements EmployeeRepository {

    private JdbcTools dbTools;

    private static final Logger logger = LogManager.getLogger(EmployeeRepo.class);

    public EmployeeRepo(Properties props){
        logger.info("Initializing EmployeeRepo with properties: {}", props);
        dbTools = new JdbcTools(props);
    }

    @Override
    public Optional<Employee> findByUsername(String username) {
        logger.traceEntry("Finding employee by username: {}", username);
        try (Connection con= dbTools.getConnection();
             var preStmt = con.prepareStatement("SELECT * FROM employees WHERE username=?")) {
            preStmt.setString(1, username);
            try (var result = preStmt.executeQuery()) {
                if (result.next()) {
                    Long id = result.getLong("id");
                    String usernameDB = result.getString("username");
                    String password = result.getString("password");
                    String agency = result.getString("agency");
                    Employee employee = new Employee(id,usernameDB, password, agency);
                    logger.traceExit(employee);
                    return Optional.of(employee);
                }
            }
        } catch (Exception ex) {
            logger.error(ex);
            System.out.println("Error DB " + ex);
        }
        return Optional.empty();
    }

    @Override
    public List<Employee> findAll() {
        throw new RepoException("Not Implemented");
    }

    @Override
    public Employee findById(Long id) {
        throw new RepoException("Not Implemented");
    }

    @Override
    public boolean save(Employee entity) {
        throw new RepoException("Not Implemented");
    }

    @Override
    public Employee delete(Long id) {
        throw new RepoException("Not Implemented");
    }

    @Override
    public boolean update(Employee entity) {
        throw new RepoException("Not Implemented");
    }
}
