package Services;

import Domain.Employee;
import Domain.Flight;
import Domain.Ticket;

import java.time.LocalDateTime;
import java.util.List;

public interface ITravelAgencyService {
    Employee login(String username, String password, FlightObserver observer) throws Exception;
    void logout(Employee employee, FlightObserver observer) throws Exception;
    List<Flight> getAllWithAvailableSeats() throws Exception;
    List<Flight> searchFlights(String destination, LocalDateTime departureDate) throws Exception;
    boolean purchaseTicket(Flight flight, List<String> tourists, int numberOfSeats, Employee employee) throws Exception;
    boolean updateTourists(Ticket ticket, List<String> newTourists) throws Exception;
    List<Ticket> getTicketsForEmployee(Long employeeId) throws Exception;
}
