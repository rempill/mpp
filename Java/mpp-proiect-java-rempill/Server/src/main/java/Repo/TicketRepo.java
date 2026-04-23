package Repo;

import Domain.Ticket;

import Utils.JdbcTools;
import Utils.RepoException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.sql.Connection;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

public class TicketRepo implements TicketRepository {

    private JdbcTools dbTools;

    private static final Logger logger = LogManager.getLogger(TicketRepo.class);

    public TicketRepo(Properties props){
        logger.info("Initializing TicketRepo with properties: {}", props);
        dbTools = new JdbcTools(props);
    }

    @Override
    public List<Ticket> findAll() {
        List<Ticket> tickets = new ArrayList<>();
        try (Connection con = dbTools.getConnection();
             var preStmt = con.prepareStatement("SELECT t.id, t.flight_id, t.employee_id, t.passengers, f.destination, f.departure_time, f.airport, f.available_seats, e.username, e.password, e.agency FROM tickets t JOIN flights f ON t.flight_id = f.id JOIN employees e ON t.employee_id = e.id")) {
            try (var result = preStmt.executeQuery()) {
                while (result.next()) {
                    Long id = result.getLong("id");
                    Long flightId = result.getLong("flight_id");
                    Long employeeId = result.getLong("employee_id");
                    String passengersStr = result.getString("passengers");
                    String destination = result.getString("destination");
                    java.time.LocalDateTime departureTime = result.getTimestamp("departure_time").toLocalDateTime();
                    String airport = result.getString("airport");
                    Integer availableSeats = result.getInt("available_seats");
                    String username = result.getString("username");
                    String password = result.getString("password");
                    String agency = result.getString("agency");
                    // Fix regex for Java string: use double backslash
                    List<String> passengers = java.util.Arrays.asList(passengersStr.replaceAll("[\\[\\]]", "").split(", "));
                    Domain.Flight flight = new Domain.Flight(flightId, destination, departureTime, airport, availableSeats);
                    Domain.Employee employee = new Domain.Employee(employeeId, username, password, agency);
                    Domain.Ticket ticket = new Domain.Ticket(id, flight, employee, passengers);
                    tickets.add(ticket);
                }
            }
        } catch (Exception ex) {
            logger.error(ex);
            System.out.println("Error DB " + ex);
        }
        return tickets;
    }

    @Override
    public Ticket findById(Long id) {
        throw new RepoException("Not Implemented");
    }

    @Override
    public boolean save(Ticket ticket) {
        logger.traceEntry("Saving ticket {}", ticket);
        try (Connection con= dbTools.getConnection();
             var preStmt = con.prepareStatement("INSERT INTO tickets (flight_id, employee_id,passengers) VALUES (?, ?, ?)", java.sql.Statement.RETURN_GENERATED_KEYS)) {
            preStmt.setLong(1, ticket.getFlight().getId());
            preStmt.setLong(2, ticket.getEmployee().getId());
            preStmt.setString(3, ticket.getPassengers().toString());
            int affectedRows = preStmt.executeUpdate();
            if (affectedRows == 0) {
                logger.error("Creating ticket failed, no rows affected.");
                return false;
            }
            try (var generatedKeys = preStmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    Long id = generatedKeys.getLong(1);
                    ticket.setId(id);
                    logger.traceExit(ticket);
                    return true;
                } else {
                    logger.error("Creating ticket failed, no ID obtained.");
                    return false;
                }
            }
        } catch (Exception ex) {
            logger.error(ex);
            System.out.println("Error DB " + ex);
        }
        return false;
    }

    @Override
    public Ticket delete(Long id) {
        throw new RepoException("Not Implemented");
    }

    @Override
    public boolean update(Ticket entity) {
        throw new RepoException("Not Implemented");
    }

    @Override
    public boolean updateTourists(Long ticketId, List<String> tourists) {
        logger.traceEntry("Updating tourists for ticket id {}: {}", ticketId, tourists);
        try (Connection con= dbTools.getConnection();
             var preStmt = con.prepareStatement("UPDATE tickets SET passengers=? WHERE id=?")) {
            preStmt.setString(1, tourists.toString());
            preStmt.setLong(2, ticketId);
            int affectedRows = preStmt.executeUpdate();
            boolean success = affectedRows > 0;
            logger.traceExit(success);
            return success;
        } catch (Exception ex) {
            logger.error(ex);
            System.out.println("Error DB " + ex);
        }
        return false;
    }

    @Override
    public List<Ticket> findByEmployeeId(Long employeeId) {
        List<Ticket> tickets = new ArrayList<>();
        try (Connection con = dbTools.getConnection();
             var preStmt = con.prepareStatement("SELECT t.id, t.flight_id, t.employee_id, t.passengers, f.destination, f.departure_time, f.airport, f.available_seats, e.username, e.password, e.agency FROM tickets t JOIN flights f ON t.flight_id = f.id JOIN employees e ON t.employee_id = e.id WHERE t.employee_id = ?")) {
            preStmt.setLong(1, employeeId);
            try (var result = preStmt.executeQuery()) {
                while (result.next()) {
                    Long id = result.getLong("id");
                    Long flightId = result.getLong("flight_id");
                    Long empId = result.getLong("employee_id");
                    String passengersStr = result.getString("passengers");
                    String destination = result.getString("destination");
                    java.time.LocalDateTime departureTime = result.getTimestamp("departure_time").toLocalDateTime();
                    String airport = result.getString("airport");
                    Integer availableSeats = result.getInt("available_seats");
                    String username = result.getString("username");
                    String password = result.getString("password");
                    String agency = result.getString("agency");
                    List<String> passengers = java.util.Arrays.asList(passengersStr.replaceAll("[\\[\\]]", "").split(", "));
                    Domain.Flight flight = new Domain.Flight(flightId, destination, departureTime, airport, availableSeats);
                    Domain.Employee employee = new Domain.Employee(empId, username, password, agency);
                    Domain.Ticket ticket = new Domain.Ticket(id, flight, employee, passengers);
                    tickets.add(ticket);
                }
            }
        } catch (Exception ex) {
            logger.error(ex);
            System.out.println("Error DB " + ex);
        }
        return tickets;
    }
}
