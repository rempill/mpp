package Service;

import Domain.Employee;
import Domain.Flight;
import Domain.Ticket;
import Repo.EmployeeRepository;
import Repo.FlightRepository;
import Repo.TicketRepository;
import Services.FlightObserver;
import Services.ITravelAgencyService;
import Utils.RepoException;
import Utils.ValidationException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

public class TravelAgencyService implements ITravelAgencyService {
    private final EmployeeRepository employeeRepository;
    private final FlightRepository flightRepository;
    private final TicketRepository ticketRepository;
    private final List<FlightObserver> flightObservers = new CopyOnWriteArrayList<>();
    private final Set<String> loggedInUsers = ConcurrentHashMap.newKeySet();
    private static final Logger logger = LogManager.getLogger(TravelAgencyService.class);

    public TravelAgencyService(EmployeeRepository employeeRepository, FlightRepository flightRepository, TicketRepository ticketRepository) {
        this.employeeRepository = employeeRepository;
        this.flightRepository = flightRepository;
        this.ticketRepository = ticketRepository;
    }

    public Employee login(String username, String password) {
        logger.info("Login attempt for user: {}", username);
        if (loggedInUsers.contains(username)) {
            logger.warn("Login failed for user: {} (already logged in)", username);
            return null;
        }
        Optional<Employee> employeeOpt = employeeRepository.findByUsername(username);
        Employee employee = employeeOpt.filter(e -> e.getPassword().equals(password)).orElse(null);
        if (employee == null) {
            logger.warn("Login failed for user: {} (invalid credentials)", username);
        } else {
            logger.info("Login successful for user: {}", username);
            loggedInUsers.add(username);
        }
        return employee;
    }

    @Override
    public Employee login(String username, String password, FlightObserver observer) {
        Employee employee = login(username, password);
        if (employee != null) {
            addFlightObserver(observer);
            return employee;
        }
        return null;
    }

    @Override
    public void logout(Employee employee, FlightObserver observer) {
        removeFlightObserver(observer);
        if (employee != null) {
            loggedInUsers.remove(employee.getUsername());
        }
    }

    public List<Flight> getAllWithAvailableSeats() {
        logger.info("Fetching all flights with available seats");
        return flightRepository.findAllWithAvailableSeats();
    }

    public List<Flight> searchFlights(String destination, LocalDateTime departureDate) {
        logger.info("Searching flights for destination: {}, date: {}", destination, departureDate);
        return flightRepository.findByDestinationAndDate(destination, departureDate);
    }

    public boolean purchaseTicket(Flight flight, List<String> tourists, int numberOfSeats, Employee employee) throws RepoException, ValidationException {
        logger.info("Purchase ticket attempt for flight {} by employee {}", flight.getId(), employee.getUsername());
        if (numberOfSeats <= 0) {
            logger.warn("Invalid number of seats: {}", numberOfSeats);
            throw new ValidationException("Number of seats must be positive.\n");
        }
        if (tourists == null || tourists.size() != numberOfSeats) {
            throw new ValidationException("Number of tourist names must match the number of seats.");
        }
        boolean seatDecreased = flightRepository.decreaseAvailableSeats(flight.getId(), numberOfSeats);
        if (!seatDecreased) {
            logger.warn("Failed to decrease available seats for flight {}", flight.getId());
            throw new RepoException("Failed to decrease available seats.");
        }
        Ticket ticket = new Ticket(null, flight, employee, tourists);
        boolean saved = ticketRepository.save(ticket);
        if (!saved) {
            logger.warn("Failed to save ticket for flight {}", flight.getId());
            throw new RepoException("Failed to save ticket.");
        }
        logger.info("Ticket purchased successfully for flight {} by employee {}", flight.getId(), employee.getUsername());
        notifyFlightObservers();
        return true;
    }

    public boolean updateTourists(Ticket ticket, List<String> tourists) throws ValidationException {
        if (tourists == null || tourists.isEmpty() || tourists.stream().allMatch(String::isBlank)) {
            throw new ValidationException("At least one tourist name is required.");
        }
        int seatCount = ticket.getPassengers().size();
        if (tourists.size() != seatCount) {
            throw new ValidationException("Number of tourist names must match the number of seats for this ticket (" + seatCount + ").");
        }
        return ticketRepository.updateTourists(ticket.getId(), tourists);
    }

    public List<Ticket> getTicketsForEmployee(Long employeeId) {
        return ticketRepository.findByEmployeeId(employeeId);
    }

    public void addFlightObserver(FlightObserver observer) {
        flightObservers.add(observer);
    }

    public void removeFlightObserver(FlightObserver observer) {
        flightObservers.remove(observer);
    }

    public void notifyFlightObservers() {
        List<Flight> updatedFlights = getAllWithAvailableSeats();
        for (FlightObserver observer : flightObservers) {
            new Thread(() -> observer.flightsUpdated(updatedFlights)).start();
        }
    }
}
