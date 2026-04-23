package Repo;

import Domain.Flight;

import java.sql.PreparedStatement;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import Utils.JdbcTools;
import Utils.RepoException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.sql.Connection;
import java.util.Properties;

public class FlightRepo implements FlightRepository {

    private JdbcTools dbTools;

    private static final Logger logger= LogManager.getLogger(FlightRepo.class);

    public FlightRepo(Properties props){
        logger.info("Initializing FlightRepo with properties: {}", props);
        dbTools = new JdbcTools(props);
    }

    @Override
    public List<Flight> findAllWithAvailableSeats() {
        logger.traceEntry("finding all flights with available seats");
        List<Flight> flights = new ArrayList<>();
        try (Connection con= dbTools.getConnection();
             PreparedStatement preStmt = con.prepareStatement("SELECT * FROM flights WHERE available_seats > 0")) {
            try (var result = preStmt.executeQuery()) {
                while (result.next()) {
                    Long id = result.getLong("id");
                    String destination = result.getString("destination");
                    LocalDateTime departureDate = result.getTimestamp("departure_time").toLocalDateTime();
                    String airport = result.getString("airport");
                    Integer availableSeats = result.getInt("available_seats");
                    Flight flight = new Flight(id, destination, departureDate, airport, availableSeats);
                    flights.add(flight);
                }
            }
        } catch (Exception ex) {
            logger.error(ex);
            System.out.println("Error DB " + ex);
        }
        logger.traceExit(flights);
        return flights;
    }

    @Override
    public List<Flight> findByDestinationAndDate(String destination, LocalDateTime departureDate) {
        logger.traceEntry("finding by destination and date {} {}", destination, departureDate.toLocalDate());
        List<Flight> flights = new ArrayList<>();
        try (Connection con= dbTools.getConnection();
             PreparedStatement preStmt = con.prepareStatement("SELECT * FROM flights WHERE destination=? AND DATE(departure_time)=?")) {
            preStmt.setString(1, destination);
            preStmt.setString(2, departureDate.toLocalDate().toString());
            try (var result = preStmt.executeQuery()) {
                while (result.next()) {
                    Long id = result.getLong("id");
                    String destinationDB = result.getString("destination");
                    LocalDateTime departureDateDB = result.getTimestamp("departure_time").toLocalDateTime();
                    String airport = result.getString("airport");
                    Integer availableSeats = result.getInt("available_seats");
                    Flight flight = new Flight(id, destinationDB, departureDateDB, airport, availableSeats);
                    flights.add(flight);
                }
            }
        } catch (Exception ex) {
            logger.error(ex);
            System.out.println("Error DB " + ex);
        }
        logger.traceExit(flights);
        return flights;
    }

    @Override
    public boolean decreaseAvailableSeats(Long flightId, Integer amount) {
        logger.traceEntry("decreasing available seats for flight {} by {}", flightId, amount);
        try (Connection con= dbTools.getConnection();
             PreparedStatement preStmt = con.prepareStatement("UPDATE flights SET available_seats = available_seats - ? WHERE id = ? AND available_seats >= ?")) {
            preStmt.setInt(1, amount);
            preStmt.setLong(2, flightId);
            preStmt.setInt(3, amount);
            int result = preStmt.executeUpdate();
            logger.traceExit("Decreased available seats for {} flights", result);
            return result > 0;
        } catch (Exception ex) {
            logger.error(ex);
            System.out.println("Error DB " + ex);
            return false;
        }
    }

    @Override
    public List<Flight> findAll() {
        throw new RepoException("Not Implemented");
    }

    @Override
    public Flight findById(Long id) {
        throw new RepoException("Not Implemented");
    }

    @Override
    public boolean save(Flight entity) {
        throw new RepoException("Not Implemented");
    }

    @Override
    public Flight delete(Long id) {
        throw new RepoException("Not Implemented");
    }

    @Override
    public boolean update(Flight entity) {
        throw new RepoException("Not Implemented");
    }
}
