package Repo;

import Domain.Flight;

import java.time.LocalDateTime;
import java.util.List;

public interface FlightRepository extends Repository<Flight, Long> {
    List<Flight> findAllWithAvailableSeats();
    List<Flight> findByDestinationAndDate(String destination, LocalDateTime departureDate);
    boolean decreaseAvailableSeats(Long flightId, Integer amount);
}
